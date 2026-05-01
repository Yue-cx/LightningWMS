package com.lightningwms.modules.inventory.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.InvStockRecord;
import com.lightningwms.modules.inventory.entity.WhLocation;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.InvStockRecordMapper;
import com.lightningwms.modules.inventory.mapper.WhLocationMapper;
import com.lightningwms.modules.inventory.service.InventoryService;
import com.lightningwms.modules.inventory.vo.InventoryAlertProductVO;
import com.lightningwms.modules.inventory.vo.InventoryAlertSummaryVO;
import com.lightningwms.modules.inventory.vo.InventoryListVO;
import com.lightningwms.modules.inventory.vo.InventoryRecordListVO;
import com.lightningwms.modules.inventory.vo.ProductStockLocationVO;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InventoryServiceImpl extends ServiceImpl<InvStockMapper, InvStock> implements InventoryService {

    private final ProdProductMapper prodProductMapper;
    private final WhLocationMapper whLocationMapper;
    private final InvStockRecordMapper invStockRecordMapper;

    public InventoryServiceImpl(
        ProdProductMapper prodProductMapper,
        WhLocationMapper whLocationMapper,
        InvStockRecordMapper invStockRecordMapper
    ) {
        this.prodProductMapper = prodProductMapper;
        this.whLocationMapper = whLocationMapper;
        this.invStockRecordMapper = invStockRecordMapper;
    }

    @Override
    public PageResponse<InventoryListVO> pageStocks(long current, long size, String skuCode, String productName, String warningStatus) {
        long safeCurrent = current <= 0 ? 1 : current;
        long safeSize = size <= 0 ? 10 : size;
        List<InventoryListVO> allRecords = buildInventoryListRecords(skuCode, productName, warningStatus);
        long total = allRecords.size();
        int fromIndex = (int) Math.min((safeCurrent - 1) * safeSize, total);
        int toIndex = (int) Math.min(fromIndex + safeSize, total);
        List<InventoryListVO> pageRecords = fromIndex >= toIndex
            ? Collections.emptyList()
            : allRecords.subList(fromIndex, toIndex);

        return new PageResponse<>(pageRecords, total, safeCurrent, safeSize);
    }

    @Override
    public List<InventoryListVO> listStocksForExport(String skuCode, String productName, String warningStatus) {
        return buildInventoryListRecords(skuCode, productName, warningStatus);
    }

    @Override
    public PageResponse<InventoryAlertProductVO> pageAlertProducts(long current, long size, String scene) {
        long safeCurrent = current <= 0 ? 1 : current;
        long safeSize = size <= 0 ? 10 : size;
        List<InventoryAlertProductVO> records = buildAlertProductRecords(scene);
        long total = records.size();
        int fromIndex = (int) Math.min((safeCurrent - 1) * safeSize, total);
        int toIndex = (int) Math.min(fromIndex + safeSize, total);
        List<InventoryAlertProductVO> pageRecords = fromIndex >= toIndex
            ? Collections.emptyList()
            : records.subList(fromIndex, toIndex);
        return new PageResponse<>(pageRecords, total, safeCurrent, safeSize);
    }

    private List<InventoryListVO> buildInventoryListRecords(String skuCode, String productName, String warningStatus) {
        var productWrapper = Wrappers.<ProdProduct>lambdaQuery();
        productWrapper.like(StringUtils.hasText(skuCode), ProdProduct::getSkuCode, normalizeText(skuCode));
        productWrapper.like(StringUtils.hasText(productName), ProdProduct::getProductName, normalizeText(productName));
        productWrapper.orderByAsc(ProdProduct::getSkuCode).orderByAsc(ProdProduct::getId);

        List<ProdProduct> products = prodProductMapper.selectList(productWrapper);
        if (products.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, AggregatedStock> aggregatedStockMap = aggregateStocksByProductIds(products.stream()
            .map(ProdProduct::getId)
            .collect(Collectors.toSet()));

        List<InventoryListVO> allRecords = products.stream()
            .map(product -> {
                AggregatedStock stock = aggregatedStockMap.get(product.getId());
                BigDecimal safetyStock = resolveProductSafetyStock(product);
                return new InventoryListVO(
                    product.getId(),
                    product.getSkuCode(),
                    product.getProductName(),
                    product.getUnit(),
                    stock == null ? 0 : stock.getLocationCount(),
                    stock == null ? BigDecimal.ZERO : stock.getQtyOnHand(),
                    stock == null ? BigDecimal.ZERO : stock.getQtyLocked(),
                    stock == null ? BigDecimal.ZERO : stock.getQtyAvailable(),
                    safetyStock,
                    buildWarningText(stock == null ? BigDecimal.ZERO : stock.getQtyAvailable(), safetyStock)
                );
            })
            .filter(record -> matchWarningStatus(record.getWarningText(), warningStatus))
            .toList();
        return allRecords;
    }

    private List<InventoryAlertProductVO> buildAlertProductRecords(String scene) {
        String normalizedScene = StringUtils.hasText(scene) ? scene.trim().toUpperCase() : "";
        return switch (normalizedScene) {
            case "TOTAL" -> buildInventoryListRecords("", "", "").stream()
                .map(this::toAlertProductVO)
                .toList();
            case "LOW" -> buildInventoryListRecords("", "", "LOW").stream()
                .map(this::toAlertProductVO)
                .toList();
            case "OUT" -> buildInventoryListRecords("", "", "OUT").stream()
                .map(this::toAlertProductVO)
                .toList();
            case "TODAY_INBOUND" -> buildTodayInboundAlertProductRecords();
            default -> throw new BusinessException(50022, "不支持的统计场景");
        };
    }

    private List<InventoryAlertProductVO> buildTodayInboundAlertProductRecords() {
        List<InvStockRecord> records = invStockRecordMapper.selectList(
            Wrappers.<InvStockRecord>lambdaQuery()
                .eq(InvStockRecord::getBizType, "INBOUND")
                .ge(InvStockRecord::getOperateTime, LocalDate.now().atStartOfDay())
                .orderByDesc(InvStockRecord::getOperateTime)
                .orderByDesc(InvStockRecord::getId)
        );
        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, TodayInboundAggregate> inboundAggregateMap = new LinkedHashMap<>();
        for (InvStockRecord record : records) {
            if (record.getProductId() == null) {
                continue;
            }
            inboundAggregateMap.computeIfAbsent(record.getProductId(), TodayInboundAggregate::new).add(record);
        }
        if (inboundAggregateMap.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, ProdProduct> productMap = buildProductMapByIds(inboundAggregateMap.keySet());
        Map<Long, AggregatedStock> aggregatedStockMap = aggregateStocksByProductIds(inboundAggregateMap.keySet());

        return inboundAggregateMap.entrySet().stream()
            .map(entry -> toTodayInboundAlertProductVO(
                productMap.get(entry.getKey()),
                aggregatedStockMap.get(entry.getKey()),
                entry.getValue()
            ))
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(InventoryAlertProductVO::getSkuCode, Comparator.nullsLast(String::compareTo))
                .thenComparing(InventoryAlertProductVO::getProductId, Comparator.nullsLast(Long::compareTo)))
            .toList();
    }

    private InventoryAlertProductVO toAlertProductVO(InventoryListVO record) {
        return new InventoryAlertProductVO(
            record.getProductId(),
            record.getSkuCode(),
            record.getProductName(),
            record.getUnit(),
            record.getQtyAvailable(),
            record.getSafetyStock(),
            record.getWarningText(),
            BigDecimal.ZERO,
            0L
        );
    }

    private InventoryAlertProductVO toTodayInboundAlertProductVO(
        ProdProduct product,
        AggregatedStock stock,
        TodayInboundAggregate aggregate
    ) {
        if (product == null || aggregate == null) {
            return null;
        }
        BigDecimal qtyAvailable = stock == null ? BigDecimal.ZERO : stock.getQtyAvailable();
        BigDecimal safetyStock = resolveProductSafetyStock(product);
        return new InventoryAlertProductVO(
            product.getId(),
            product.getSkuCode(),
            product.getProductName(),
            product.getUnit(),
            qtyAvailable,
            safetyStock,
            buildWarningText(qtyAvailable, safetyStock),
            aggregate.getTodayInboundQty(),
            aggregate.getTodayInboundRecordCount()
        );
    }

    @Override
    public List<ProductStockLocationVO> listProductStocks(Long productId) {
        List<InvStock> stocks = lambdaQuery()
            .eq(InvStock::getProductId, productId)
            .list();
        Map<Long, String> locationCodeMap = buildLocationCodeMap(stocks);
        return stocks.stream()
            .sorted(Comparator.comparing(stock -> locationCodeMap.getOrDefault(stock.getLocationId(), "")))
            .map(stock -> new ProductStockLocationVO(
                stock.getProductId(),
                locationCodeMap.getOrDefault(stock.getLocationId(), ""),
                stock.getQtyOnHand(),
                stock.getQtyLocked(),
                stock.getQtyAvailable()
            ))
            .toList();
    }

    @Override
    public PageResponse<InventoryRecordListVO> pageStockRecords(
        long current,
        long size,
        String recordNo,
        String productName,
        String locationCode,
        String bizType,
        String bizNo,
        String changeType
    ) {
        var wrapper = Wrappers.<InvStockRecord>lambdaQuery();
        wrapper.like(StringUtils.hasText(recordNo), InvStockRecord::getRecordNo, normalizeText(recordNo));
        wrapper.eq(StringUtils.hasText(bizType), InvStockRecord::getBizType, normalizeText(bizType));
        wrapper.like(StringUtils.hasText(bizNo), InvStockRecord::getBizNo, normalizeText(bizNo));
        wrapper.eq(StringUtils.hasText(changeType), InvStockRecord::getChangeType, normalizeText(changeType));
        if (StringUtils.hasText(productName)) {
            Set<Long> productIds = prodProductMapper.selectList(
                Wrappers.<ProdProduct>lambdaQuery()
                    .select(ProdProduct::getId)
                    .like(ProdProduct::getProductName, productName.trim())
            ).stream().map(ProdProduct::getId).collect(Collectors.toSet());
            if (productIds.isEmpty()) {
                return new PageResponse<>(Collections.emptyList(), 0, current, size);
            }
            wrapper.in(InvStockRecord::getProductId, productIds);
        }
        if (StringUtils.hasText(locationCode)) {
            Set<Long> locationIds = whLocationMapper.selectList(
                Wrappers.<WhLocation>lambdaQuery()
                    .select(WhLocation::getId)
                    .like(WhLocation::getLocationCode, locationCode.trim())
            ).stream().map(WhLocation::getId).collect(Collectors.toSet());
            if (locationIds.isEmpty()) {
                return new PageResponse<>(Collections.emptyList(), 0, current, size);
            }
            wrapper.in(InvStockRecord::getLocationId, locationIds);
        }

        Page<InvStockRecord> page = invStockRecordMapper.selectPage(
            new Page<>(current, size),
            wrapper.orderByDesc(InvStockRecord::getOperateTime)
        );
        List<InvStockRecord> records = page.getRecords();

        Map<Long, String> productNameMap = buildProductNameMapByIds(records.stream()
            .map(InvStockRecord::getProductId)
            .collect(Collectors.toSet()));
        Map<Long, String> locationCodeMap = buildLocationCodeMapByIds(records.stream()
            .map(InvStockRecord::getLocationId)
            .collect(Collectors.toSet()));

        return new PageResponse<>(
            records.stream()
                .map(record -> new InventoryRecordListVO(
                    record.getId(),
                    record.getRecordNo(),
                    productNameMap.getOrDefault(record.getProductId(), ""),
                    locationCodeMap.getOrDefault(record.getLocationId(), ""),
                    record.getBizType(),
                    translateBizType(record.getBizType()),
                    record.getBizNo(),
                    record.getChangeType(),
                    translateChangeType(record.getChangeType()),
                    record.getQtyBefore(),
                    record.getQtyChange(),
                    record.getQtyAfter(),
                    record.getOperateTime()
                ))
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public InventoryAlertSummaryVO getAlertSummary() {
        List<AggregatedStock> aggregatedStocks = aggregateStocks(null);
        Map<Long, ProdProduct> productMap = buildProductMapByIds(aggregatedStocks.stream()
            .map(AggregatedStock::getProductId)
            .collect(Collectors.toSet()));
        long totalSkuCount = aggregatedStocks.size();
        long outOfStockCount = aggregatedStocks.stream()
            .filter(stock -> stock.getQtyAvailable().compareTo(BigDecimal.ZERO) <= 0)
            .count();
        long lowStockCount = aggregatedStocks.stream()
            .filter(stock -> stock.getQtyAvailable().compareTo(BigDecimal.ZERO) > 0)
            .filter(stock -> stock.getQtyAvailable().compareTo(resolveProductSafetyStock(productMap.get(stock.getProductId()))) <= 0)
            .count();
        long warningCount = outOfStockCount + lowStockCount;
        long normalCount = Math.max(totalSkuCount - warningCount, 0);
        Long todayInboundRecordCount = invStockRecordMapper.selectCount(
            Wrappers.<InvStockRecord>lambdaQuery()
                .eq(InvStockRecord::getBizType, "INBOUND")
                .ge(InvStockRecord::getOperateTime, LocalDate.now().atStartOfDay())
        );

        return new InventoryAlertSummaryVO(
            totalSkuCount,
            normalCount,
            lowStockCount,
            outOfStockCount,
            warningCount,
            todayInboundRecordCount == null ? 0 : todayInboundRecordCount
        );
    }

    @Override
    public void updateProductSafetyStock(Long productId, BigDecimal safetyStock) {
        ProdProduct product = prodProductMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(30001, "商品不存在");
        }

        BigDecimal normalizedSafetyStock = normalizeSafetyStock(safetyStock);
        product.setSafetyStock(normalizedSafetyStock);
        prodProductMapper.updateById(product);

        List<InvStock> stocks = lambdaQuery()
            .eq(InvStock::getProductId, productId)
            .orderByAsc(InvStock::getId)
            .list();
        if (stocks.isEmpty()) {
            return;
        }

        boolean firstStock = true;
        for (InvStock stock : stocks) {
            stock.setSafetyStock(firstStock ? normalizedSafetyStock : BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP));
            firstStock = false;
        }
        updateBatchById(stocks);
    }

    private List<AggregatedStock> aggregateStocks(String keyword) {
        var wrapper = Wrappers.<InvStock>lambdaQuery();
        applyKeywordFilter(wrapper, keyword);
        List<InvStock> stocks = list(wrapper
            .orderByDesc(InvStock::getUpdateTime)
            .orderByDesc(InvStock::getId));
        return aggregateStocksFromList(stocks);
    }

    private Map<Long, AggregatedStock> aggregateStocksByProductIds(Set<Long> productIds) {
        if (productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<InvStock> stocks = list(
            Wrappers.<InvStock>lambdaQuery()
                .in(InvStock::getProductId, productIds)
                .orderByDesc(InvStock::getUpdateTime)
                .orderByDesc(InvStock::getId)
        );
        return aggregateStocksFromList(stocks).stream()
            .collect(Collectors.toMap(AggregatedStock::getProductId, stock -> stock));
    }

    private List<AggregatedStock> aggregateStocksFromList(List<InvStock> stocks) {
        if (stocks.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, AggregatedStock> aggregatedMap = new LinkedHashMap<>();
        for (InvStock stock : stocks) {
            if (stock.getProductId() == null) {
                continue;
            }
            AggregatedStock aggregatedStock = aggregatedMap.computeIfAbsent(
                stock.getProductId(),
                AggregatedStock::new
            );
            aggregatedStock.add(stock);
        }
        return new ArrayList<>(aggregatedMap.values());
    }

    private Map<Long, ProdProduct> buildProductMapByIds(Set<Long> productIds) {
        if (productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodProductMapper.selectBatchIds(productIds).stream()
            .collect(Collectors.toMap(ProdProduct::getId, product -> product));
    }

    private Map<Long, String> buildProductNameMapByIds(Set<Long> productIds) {
        return buildProductMapByIds(productIds).values().stream()
            .collect(Collectors.toMap(ProdProduct::getId, ProdProduct::getProductName));
    }

    private Map<Long, String> buildLocationCodeMap(List<InvStock> stocks) {
        if (stocks.isEmpty()) {
            return Collections.emptyMap();
        }
        return buildLocationCodeMapByIds(stocks.stream()
            .map(InvStock::getLocationId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));
    }

    private Map<Long, String> buildLocationCodeMapByIds(Set<Long> locationIds) {
        if (locationIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return whLocationMapper.selectBatchIds(locationIds).stream()
            .collect(Collectors.toMap(WhLocation::getId, WhLocation::getLocationCode));
    }

    private void applyKeywordFilter(
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InvStock> wrapper,
        String keyword
    ) {
        if (!StringUtils.hasText(keyword)) {
            return;
        }

        Set<Long> productIds = prodProductMapper.selectList(
            Wrappers.<ProdProduct>lambdaQuery()
                .select(ProdProduct::getId)
                .and(query -> query.like(ProdProduct::getSkuCode, keyword)
                    .or()
                    .like(ProdProduct::getProductName, keyword))
        ).stream().map(ProdProduct::getId).collect(Collectors.toSet());

        if (productIds.isEmpty()) {
            wrapper.apply("1 = 0");
            return;
        }

        wrapper.in(InvStock::getProductId, productIds);
    }

    private String buildWarningText(BigDecimal qtyAvailable, BigDecimal safetyStock) {
        if (qtyAvailable == null) {
            return "未知";
        }
        if (qtyAvailable.compareTo(BigDecimal.ZERO) <= 0) {
            return "缺货";
        }
        if (safetyStock != null && qtyAvailable.compareTo(safetyStock) <= 0) {
            return "低库存";
        }
        return "正常";
    }

    private boolean matchWarningStatus(String warningText, String warningStatus) {
        if (!StringUtils.hasText(warningStatus)) {
            return true;
        }
        return switch (warningStatus.trim()) {
            case "OUT" -> "缺货".equals(warningText);
            case "LOW" -> "低库存".equals(warningText);
            case "NORMAL" -> "正常".equals(warningText);
            default -> true;
        };
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private BigDecimal resolveProductSafetyStock(ProdProduct product) {
        return product == null || product.getSafetyStock() == null
            ? BigDecimal.ZERO
            : product.getSafetyStock();
    }

    private BigDecimal normalizeSafetyStock(BigDecimal safetyStock) {
        if (safetyStock == null) {
            return BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        }
        if (safetyStock.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(50021, "安全库存不能小于0");
        }
        return safetyStock.setScale(3, RoundingMode.HALF_UP);
    }

    private String translateBizType(String bizType) {
        if ("OUTBOUND".equals(bizType)) {
            return "出库";
        }
        if ("LOCK".equals(bizType)) {
            return "锁库";
        }
        if ("UNLOCK".equals(bizType)) {
            return "解锁";
        }
        if ("INBOUND".equals(bizType)) {
            return "入库";
        }
        return "其他";
    }

    private String translateChangeType(String changeType) {
        if ("OUT".equals(changeType)) {
            return "扣减";
        }
        if ("LOCK".equals(changeType)) {
            return "锁定";
        }
        if ("UNLOCK".equals(changeType)) {
            return "释放";
        }
        if ("IN".equals(changeType)) {
            return "增加";
        }
        return "调整";
    }

    private static class AggregatedStock {

        private final Long productId;
        private BigDecimal qtyOnHand = BigDecimal.ZERO;
        private BigDecimal qtyLocked = BigDecimal.ZERO;
        private BigDecimal qtyAvailable = BigDecimal.ZERO;
        private int locationCount;

        private AggregatedStock(Long productId) {
            this.productId = productId;
        }

        private void add(InvStock stock) {
            qtyOnHand = qtyOnHand.add(safe(stock.getQtyOnHand()));
            qtyLocked = qtyLocked.add(safe(stock.getQtyLocked()));
            qtyAvailable = qtyAvailable.add(safe(stock.getQtyAvailable()));
            locationCount += 1;
        }

        private static BigDecimal safe(BigDecimal value) {
            return value == null ? BigDecimal.ZERO : value;
        }

        public Long getProductId() {
            return productId;
        }

        public BigDecimal getQtyOnHand() {
            return qtyOnHand;
        }

        public BigDecimal getQtyLocked() {
            return qtyLocked;
        }

        public BigDecimal getQtyAvailable() {
            return qtyAvailable;
        }

        public Integer getLocationCount() {
            return locationCount;
        }
    }

    private static class TodayInboundAggregate {

        private final Long productId;
        private BigDecimal todayInboundQty = BigDecimal.ZERO;
        private long todayInboundRecordCount;

        private TodayInboundAggregate(Long productId) {
            this.productId = productId;
        }

        private void add(InvStockRecord record) {
            todayInboundQty = todayInboundQty.add(record.getQtyChange() == null ? BigDecimal.ZERO : record.getQtyChange());
            todayInboundRecordCount += 1;
        }

        public Long getProductId() {
            return productId;
        }

        public BigDecimal getTodayInboundQty() {
            return todayInboundQty;
        }

        public Long getTodayInboundRecordCount() {
            return todayInboundRecordCount;
        }
    }
}
