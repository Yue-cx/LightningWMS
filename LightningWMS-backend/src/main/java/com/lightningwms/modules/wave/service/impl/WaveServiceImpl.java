package com.lightningwms.modules.wave.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.WhArea;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.WhAreaMapper;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.entity.SoOrderItem;
import com.lightningwms.modules.order.mapper.SoOrderItemMapper;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import com.lightningwms.modules.order.service.OrderProgressService;
import com.lightningwms.modules.outbound.entity.OutPickTask;
import com.lightningwms.modules.outbound.entity.OutPickTaskItem;
import com.lightningwms.modules.outbound.mapper.OutPickTaskItemMapper;
import com.lightningwms.modules.outbound.mapper.OutPickTaskMapper;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.warehouse.entity.WhWarehouse;
import com.lightningwms.modules.warehouse.mapper.WhWarehouseMapper;
import com.lightningwms.modules.wave.dto.WaveSaveDTO;
import com.lightningwms.modules.wave.entity.WaveBatch;
import com.lightningwms.modules.wave.mapper.WaveBatchMapper;
import com.lightningwms.modules.wave.service.WaveService;
import com.lightningwms.modules.wave.vo.WaveDetailVO;
import com.lightningwms.modules.wave.vo.WaveListVO;
import com.lightningwms.modules.wave.vo.WaveOptionVO;
import com.lightningwms.modules.wave.vo.WaveProductVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WaveServiceImpl extends ServiceImpl<WaveBatchMapper, WaveBatch> implements WaveService {

    private static final String AUTO_MODE = "AUTO";
    private static final String MANUAL_MODE = "MANUAL";
    private static final String AUTO_WAVE_RULE = "按5分钟波次窗+分区自动建波次（立即送出按下单时间，预订单按配送开始时间）";
    private static final DateTimeFormatter WAVE_NO_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
    private static final DateTimeFormatter WINDOW_LABEL_FORMATTER = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private final WhWarehouseMapper whWarehouseMapper;
    private final WhAreaMapper whAreaMapper;
    private final SoOrderMapper soOrderMapper;
    private final SoOrderItemMapper soOrderItemMapper;
    private final OutPickTaskMapper outPickTaskMapper;
    private final OutPickTaskItemMapper outPickTaskItemMapper;
    private final InvStockMapper invStockMapper;
    private final ProdProductMapper prodProductMapper;
    private final OrderProgressService orderProgressService;

    public WaveServiceImpl(
        WhWarehouseMapper whWarehouseMapper,
        WhAreaMapper whAreaMapper,
        SoOrderMapper soOrderMapper,
        SoOrderItemMapper soOrderItemMapper,
        OutPickTaskMapper outPickTaskMapper,
        OutPickTaskItemMapper outPickTaskItemMapper,
        InvStockMapper invStockMapper,
        ProdProductMapper prodProductMapper,
        OrderProgressService orderProgressService
    ) {
        this.whWarehouseMapper = whWarehouseMapper;
        this.whAreaMapper = whAreaMapper;
        this.soOrderMapper = soOrderMapper;
        this.soOrderItemMapper = soOrderItemMapper;
        this.outPickTaskMapper = outPickTaskMapper;
        this.outPickTaskItemMapper = outPickTaskItemMapper;
        this.invStockMapper = invStockMapper;
        this.prodProductMapper = prodProductMapper;
        this.orderProgressService = orderProgressService;
    }

    @Override
    public PageResponse<WaveListVO> pageWaves(
        long current,
        long size,
        String waveNo,
        Long warehouseId,
        Long areaId,
        String status,
        String generateMode
    ) {
        Page<WaveBatch> page = page(new Page<>(current, size), buildWaveQueryWrapper(waveNo, warehouseId, areaId, status, generateMode));
        Map<Long, String> warehouseNameMap = buildWarehouseNameMap(page.getRecords().stream()
            .map(WaveBatch::getWarehouseId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));
        Map<Long, String> areaNameMap = buildAreaNameMap(page.getRecords().stream()
            .map(WaveBatch::getAreaId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));

        return new PageResponse<>(
            page.getRecords().stream()
                .map(wave -> toWaveListVO(wave, warehouseNameMap, areaNameMap))
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public List<WaveListVO> listWavesForExport(
        String waveNo,
        Long warehouseId,
        Long areaId,
        String status,
        String generateMode
    ) {
        List<WaveBatch> waves = list(buildWaveQueryWrapper(waveNo, warehouseId, areaId, status, generateMode));
        Map<Long, String> warehouseNameMap = buildWarehouseNameMap(waves.stream()
            .map(WaveBatch::getWarehouseId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));
        Map<Long, String> areaNameMap = buildAreaNameMap(waves.stream()
            .map(WaveBatch::getAreaId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));
        return waves.stream()
            .map(wave -> toWaveListVO(wave, warehouseNameMap, areaNameMap))
            .toList();
    }

    @Override
    public WaveDetailVO getWaveDetail(Long id) {
        WaveBatch wave = getById(id);
        if (wave == null) {
            throw new BusinessException(70001, "波次不存在");
        }
        Map<Long, String> warehouseNameMap = buildWarehouseNameMap(Set.of(wave.getWarehouseId()));
        Map<Long, String> areaNameMap = wave.getAreaId() == null
            ? Collections.emptyMap()
            : buildAreaNameMap(Set.of(wave.getAreaId()));
        List<WaveProductVO> itemList = buildWaveProductItems(id);
        return new WaveDetailVO(
            wave.getId(),
            wave.getWaveNo(),
            wave.getWarehouseId(),
            wave.getAreaId(),
            warehouseNameMap.getOrDefault(wave.getWarehouseId(), ""),
            areaNameMap.getOrDefault(wave.getAreaId(), ""),
            wave.getWaveRule(),
            wave.getOrderCount(),
            wave.getSkuCount(),
            wave.getStatus(),
            translateStatus(wave.getStatus()),
            wave.getGenerateMode(),
            wave.getWindowStart(),
            wave.getWindowEnd(),
            wave.getReleaseTime(),
            itemList,
            wave.getRemark()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createWave(WaveSaveDTO dto) {
        validateWaveNo(dto.getWaveNo(), null);
        validateWarehouse(dto.getWarehouseId());
        validateStatus(dto.getStatus());

        WaveBatch wave = new WaveBatch();
        applyManualChanges(wave, dto);
        wave.setGenerateMode(MANUAL_MODE);
        wave.setCreatorId(2L);
        if ("RELEASED".equals(wave.getStatus()) && wave.getReleaseTime() == null) {
            wave.setReleaseTime(LocalDateTime.now());
        }
        save(wave);
        if ("RELEASED".equals(wave.getStatus())) {
            releaseWave(wave.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWave(Long id, WaveSaveDTO dto) {
        WaveBatch wave = getById(id);
        if (wave == null) {
            throw new BusinessException(70001, "波次不存在");
        }
        validateWaveNo(dto.getWaveNo(), id);
        validateWarehouse(dto.getWarehouseId());
        validateStatus(dto.getStatus());

        applyManualChanges(wave, dto);
        if (!StringUtils.hasText(wave.getGenerateMode())) {
            wave.setGenerateMode(MANUAL_MODE);
        }
        if ("RELEASED".equals(wave.getStatus()) && wave.getReleaseTime() == null) {
            wave.setReleaseTime(LocalDateTime.now());
        }
        updateById(wave);
        if ("RELEASED".equals(wave.getStatus())) {
            releaseWave(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        WaveBatch wave = getById(id);
        if (wave == null) {
            throw new BusinessException(70001, "波次不存在");
        }
        validateStatus(status);
        if (Objects.equals(wave.getStatus(), status)) {
            return;
        }
        if ("RELEASED".equals(status) && !"GENERATED".equals(wave.getStatus())) {
            throw new BusinessException(70008, "只有已生成波次才能下发");
        }
        if ("CANCELLED".equals(status) && !"GENERATED".equals(wave.getStatus())) {
            throw new BusinessException(70009, "只有已生成波次才能取消");
        }
        if (!Set.of("RELEASED", "CANCELLED").contains(status)) {
            throw new BusinessException(70010, "波次状态仅支持下发或取消");
        }
        wave.setStatus(status);
        if ("RELEASED".equals(status) && wave.getReleaseTime() == null) {
            wave.setReleaseTime(LocalDateTime.now());
        }
        updateById(wave);
        if ("RELEASED".equals(status)) {
            releaseWave(id);
        } else {
            clearWaveAssignments(id);
        }
    }

    @Override
    public List<WaveOptionVO> listWaveOptions() {
        return list(
            Wrappers.<WaveBatch>lambdaQuery()
                .ne(WaveBatch::getStatus, "GENERATED")
                .ne(WaveBatch::getStatus, "CANCELLED")
                .orderByDesc(WaveBatch::getWindowStart)
                .orderByDesc(WaveBatch::getCreateTime)
        ).stream().map(item -> new WaveOptionVO(item.getId(), item.getWaveNo())).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateAutoWaves() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentWindowStart = alignWindowStart(now);

        List<SoOrder> orders = soOrderMapper.selectList(
            Wrappers.<SoOrder>lambdaQuery()
                .eq(SoOrder::getStatus, "PENDING")
                .orderByAsc(SoOrder::getCreateTime)
                .orderByAsc(SoOrder::getId)
        );
        if (orders.isEmpty()) {
            return;
        }

        Map<Long, SoOrder> orderMap = orders.stream().collect(Collectors.toMap(SoOrder::getId, order -> order));
        List<SoOrderItem> pendingItems = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .in(SoOrderItem::getSoOrderId, orderMap.keySet())
                .isNull(SoOrderItem::getWaveId)
                .orderByAsc(SoOrderItem::getId)
        );
        if (pendingItems.isEmpty()) {
            return;
        }

        Map<Long, ProdProduct> productMap = prodProductMapper.selectBatchIds(
            pendingItems.stream().map(SoOrderItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, product -> product));

        Map<Long, List<WhArea>> warehouseAreaMap = whAreaMapper.selectList(
            Wrappers.<WhArea>lambdaQuery()
                .in(WhArea::getWarehouseId, orders.stream().map(SoOrder::getWarehouseId).collect(Collectors.toSet()))
                .orderByAsc(WhArea::getCreateTime)
                .orderByAsc(WhArea::getId)
        ).stream().collect(Collectors.groupingBy(WhArea::getWarehouseId, LinkedHashMap::new, Collectors.toList()));

        Map<WaveGroupKey, List<SoOrderItem>> groupedItems = new LinkedHashMap<>();
        for (SoOrderItem item : pendingItems) {
            SoOrder order = orderMap.get(item.getSoOrderId());
            ProdProduct product = productMap.get(item.getProductId());
            if (order == null || product == null) {
                continue;
            }
            WhArea area = resolveArea(order.getWarehouseId(), product.getCategoryId(), warehouseAreaMap);
            if (area == null) {
                continue;
            }
            LocalDateTime windowStart = resolveAutoWaveWindowStart(order);
            if (windowStart == null || windowStart.isAfter(currentWindowStart)) {
                continue;
            }
            LocalDateTime windowEnd = windowStart.plusMinutes(5);
            groupedItems.computeIfAbsent(new WaveGroupKey(order.getWarehouseId(), area, windowStart, windowEnd), key -> new ArrayList<>()).add(item);
        }

        if (groupedItems.isEmpty()) {
            return;
        }

        Set<Long> affectedOrderIds = groupedItems.values().stream()
            .flatMap(List::stream)
            .map(SoOrderItem::getSoOrderId)
            .collect(Collectors.toSet());

        for (Map.Entry<WaveGroupKey, List<SoOrderItem>> entry : groupedItems.entrySet()) {
            WaveGroupKey key = entry.getKey();
            List<SoOrderItem> items = entry.getValue();
            WaveBatch wave = findOrCreateAutoWave(key.warehouseId(), key.area(), key.windowStart(), key.windowEnd(), items);
            for (SoOrderItem item : items) {
                item.setWaveId(wave.getId());
                soOrderItemMapper.updateById(item);
            }
            refreshWaveMetrics(wave.getId());
            if ("GENERATED".equals(wave.getStatus())) {
                releaseWave(wave.getId());
            }
        }

        orderProgressService.refreshOrders(affectedOrderIds);
    }

    private String translateStatus(String status) {
        if ("RELEASED".equals(status)) {
            return "已下发";
        }
        if ("PICKING".equals(status)) {
            return "拣货中";
        }
        if ("FINISHED".equals(status)) {
            return "已完成";
        }
        if ("CANCELLED".equals(status)) {
            return "已取消";
        }
        return "已生成";
    }

    private void validateWaveNo(String waveNo, Long excludedId) {
        if (!StringUtils.hasText(waveNo)) {
            throw new BusinessException(70002, "波次号不能为空");
        }
        LambdaQueryWrapper<WaveBatch> wrapper = Wrappers.<WaveBatch>lambdaQuery()
            .eq(WaveBatch::getWaveNo, waveNo.trim());
        if (excludedId != null) {
            wrapper.ne(WaveBatch::getId, excludedId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException(70003, "波次号已存在");
        }
    }

    private void validateWarehouse(Long warehouseId) {
        WhWarehouse warehouse = whWarehouseMapper.selectById(warehouseId);
        if (warehouse == null || warehouse.getStatus() == null || warehouse.getStatus() != 1) {
            throw new BusinessException(70004, "仓库不存在或已停用");
        }
    }

    private void validateStatus(String status) {
        if (!Set.of("GENERATED", "RELEASED", "PICKING", "FINISHED", "CANCELLED").contains(status)) {
            throw new BusinessException(70005, "波次状态无效");
        }
    }

    private void releaseWave(Long waveId) {
        WaveBatch wave = getById(waveId);
        if (wave == null) {
            throw new BusinessException(70001, "波次不存在");
        }

        List<SoOrderItem> orderItems = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
                .orderByAsc(SoOrderItem::getId)
        );
        if (orderItems.isEmpty()) {
            throw new BusinessException(70006, "当前波次没有关联订单明细，无法下发");
        }

        Set<Long> orderIds = orderItems.stream().map(SoOrderItem::getSoOrderId).collect(Collectors.toSet());
        List<SoOrder> orders = soOrderMapper.selectBatchIds(orderIds).stream()
            .filter(order -> !"WAIT_PAY".equals(order.getStatus()) && !"CANCELLED".equals(order.getStatus()))
            .toList();
        if (orders.isEmpty()) {
            throw new BusinessException(70007, "当前波次没有可下发订单");
        }

        refreshWaveMetrics(waveId);
        wave = getById(waveId);
        wave.setStatus("RELEASED");
        if (wave.getReleaseTime() == null) {
            wave.setReleaseTime(LocalDateTime.now());
        }
        updateById(wave);

        OutPickTask task = outPickTaskMapper.selectOne(
            Wrappers.<OutPickTask>lambdaQuery()
                .eq(OutPickTask::getWaveId, waveId)
                .orderByAsc(OutPickTask::getId)
                .last("LIMIT 1")
        );
        BigDecimal totalQty = orderItems.stream()
            .map(SoOrderItem::getOrderQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (task == null) {
            task = new OutPickTask();
            task.setTaskNo(buildTaskNo(waveId));
            task.setWaveId(waveId);
            task.setStatus("WAIT_RECEIVE");
            task.setTotalQty(totalQty);
            task.setRemark("波次下发自动生成拣货任务");
            outPickTaskMapper.insert(task);
        } else {
            task.setTotalQty(totalQty);
            if (!StringUtils.hasText(task.getStatus())) {
                task.setStatus("WAIT_RECEIVE");
            }
            outPickTaskMapper.updateById(task);
        }

        Long itemCount = outPickTaskItemMapper.selectCount(
            Wrappers.<OutPickTaskItem>lambdaQuery()
                .eq(OutPickTaskItem::getTaskId, task.getId())
        );
        if (itemCount == null || itemCount == 0) {
            for (SoOrderItem orderItem : orderItems) {
                BigDecimal shouldPickQty = safe(orderItem.getOrderQty()).subtract(safe(orderItem.getPickedQty()));
                if (shouldPickQty.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                List<InvStock> matchedStocks = findMatchedStocks(wave.getWarehouseId(), orderItem.getProductId());
                BigDecimal remainingQty = shouldPickQty;
                for (InvStock stock : matchedStocks) {
                    if (remainingQty.compareTo(BigDecimal.ZERO) <= 0) {
                        break;
                    }
                    BigDecimal allocatableQty = safe(stock.getQtyLocked()).compareTo(BigDecimal.ZERO) > 0
                        ? safe(stock.getQtyLocked())
                        : safe(stock.getQtyAvailable());
                    if (allocatableQty.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    BigDecimal allocateQty = min(remainingQty, allocatableQty);
                    OutPickTaskItem taskItem = new OutPickTaskItem();
                    taskItem.setTaskId(task.getId());
                    taskItem.setOrderId(orderItem.getSoOrderId());
                    taskItem.setProductId(orderItem.getProductId());
                    taskItem.setLocationId(stock.getLocationId());
                    taskItem.setShouldPickQty(allocateQty);
                    taskItem.setActualPickQty(BigDecimal.ZERO);
                    taskItem.setShortageQty(BigDecimal.ZERO);
                    taskItem.setStatus("WAIT_PICK");
                    taskItem.setRemark("波次下发自动生成任务明细");
                    outPickTaskItemMapper.insert(taskItem);
                    remainingQty = remainingQty.subtract(allocateQty);
                }
                if (remainingQty.compareTo(BigDecimal.ZERO) > 0) {
                    throw new BusinessException(70011, "当前波次商品库存锁定不足，无法生成完整拣货任务");
                }
            }
        }

        orderProgressService.refreshOrders(orderIds);
    }

    private void clearWaveAssignments(Long waveId) {
        List<SoOrderItem> items = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
        );
        if (items.isEmpty()) {
            return;
        }
        Set<Long> orderIds = items.stream().map(SoOrderItem::getSoOrderId).collect(Collectors.toSet());
        for (SoOrderItem item : items) {
            item.setWaveId(null);
            soOrderItemMapper.updateById(item);
        }
        orderProgressService.refreshOrders(orderIds);
    }

    private void refreshWaveMetrics(Long waveId) {
        List<SoOrderItem> items = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
        );
        WaveBatch wave = getById(waveId);
        if (wave == null) {
            return;
        }
        wave.setOrderCount((int) items.stream().map(SoOrderItem::getSoOrderId).distinct().count());
        wave.setSkuCount((int) items.stream().map(SoOrderItem::getProductId).distinct().count());
        updateById(wave);
    }

    private Map<Long, String> buildWarehouseNameMap(Set<Long> warehouseIds) {
        if (warehouseIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return whWarehouseMapper.selectBatchIds(warehouseIds).stream()
            .collect(Collectors.toMap(WhWarehouse::getId, WhWarehouse::getWarehouseName));
    }

    private LambdaQueryWrapper<WaveBatch> buildWaveQueryWrapper(
        String waveNo,
        Long warehouseId,
        Long areaId,
        String status,
        String generateMode
    ) {
        LambdaQueryWrapper<WaveBatch> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(waveNo), WaveBatch::getWaveNo, normalizeText(waveNo));
        wrapper.eq(warehouseId != null, WaveBatch::getWarehouseId, warehouseId);
        wrapper.eq(areaId != null, WaveBatch::getAreaId, areaId);
        wrapper.eq(StringUtils.hasText(status), WaveBatch::getStatus, normalizeText(status));
        wrapper.eq(StringUtils.hasText(generateMode), WaveBatch::getGenerateMode, normalizeText(generateMode));
        wrapper.orderByDesc(WaveBatch::getWindowStart)
            .orderByDesc(WaveBatch::getCreateTime)
            .orderByAsc(WaveBatch::getId);
        return wrapper;
    }

    private WaveListVO toWaveListVO(WaveBatch wave, Map<Long, String> warehouseNameMap, Map<Long, String> areaNameMap) {
        return new WaveListVO(
            wave.getId(),
            wave.getWaveNo(),
            warehouseNameMap.getOrDefault(wave.getWarehouseId(), ""),
            areaNameMap.getOrDefault(wave.getAreaId(), ""),
            formatWindowLabel(wave.getWindowStart(), wave.getWindowEnd()),
            wave.getGenerateMode(),
            wave.getOrderCount(),
            wave.getSkuCount(),
            wave.getStatus(),
            translateStatus(wave.getStatus())
        );
    }

    private Map<Long, String> buildAreaNameMap(Set<Long> areaIds) {
        if (areaIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return whAreaMapper.selectBatchIds(areaIds).stream()
            .collect(Collectors.toMap(WhArea::getId, WhArea::getAreaCode));
    }

    private String formatWindowLabel(LocalDateTime windowStart, LocalDateTime windowEnd) {
        if (windowStart == null || windowEnd == null) {
            return "手工波次";
        }
        return WINDOW_LABEL_FORMATTER.format(windowStart) + " - " + windowEnd.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    private List<WaveProductVO> buildWaveProductItems(Long waveId) {
        List<SoOrderItem> items = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
                .orderByAsc(SoOrderItem::getId)
        );
        if (items.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, ProdProduct> productMap = prodProductMapper.selectBatchIds(
            items.stream().map(SoOrderItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, product -> product));

        Map<Long, List<SoOrderItem>> groupedItems = items.stream()
            .collect(Collectors.groupingBy(SoOrderItem::getProductId, LinkedHashMap::new, Collectors.toList()));

        List<WaveProductVO> result = new ArrayList<>();
        for (Map.Entry<Long, List<SoOrderItem>> entry : groupedItems.entrySet()) {
            ProdProduct product = productMap.get(entry.getKey());
            List<SoOrderItem> productItems = entry.getValue();
            result.add(new WaveProductVO(
                entry.getKey(),
                product == null ? "" : product.getSkuCode(),
                product == null ? "" : product.getProductName(),
                product == null ? "" : product.getSpec(),
                product == null ? "" : product.getUnit(),
                (int) productItems.stream().map(SoOrderItem::getSoOrderId).distinct().count(),
                productItems.stream().map(SoOrderItem::getOrderQty).reduce(BigDecimal.ZERO, this::safeAdd),
                productItems.stream().map(SoOrderItem::getPickedQty).reduce(BigDecimal.ZERO, this::safeAdd),
                productItems.stream().map(SoOrderItem::getShippedQty).reduce(BigDecimal.ZERO, this::safeAdd)
            ));
        }

        result.sort(java.util.Comparator.comparing(WaveProductVO::getSkuCode, java.util.Comparator.nullsLast(String::compareTo)));
        return result;
    }

    private List<InvStock> findMatchedStocks(Long warehouseId, Long productId) {
        return invStockMapper.selectList(
            Wrappers.<InvStock>lambdaQuery()
                .eq(InvStock::getWarehouseId, warehouseId)
                .eq(InvStock::getProductId, productId)
                .orderByDesc(InvStock::getQtyLocked)
                .orderByDesc(InvStock::getQtyAvailable)
                .orderByAsc(InvStock::getId)
        );
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal min(BigDecimal left, BigDecimal right) {
        return left.compareTo(right) <= 0 ? left : right;
    }

    private BigDecimal safeAdd(BigDecimal left, BigDecimal right) {
        return safe(left).add(safe(right));
    }

    private String buildTaskNo(Long waveId) {
        return "PT" + System.currentTimeMillis() + String.format("%03d", waveId == null ? 0L : waveId % 1000);
    }

    private void applyManualChanges(WaveBatch wave, WaveSaveDTO dto) {
        wave.setWaveNo(dto.getWaveNo().trim());
        wave.setWarehouseId(dto.getWarehouseId());
        wave.setWaveRule(StringUtils.hasText(dto.getWaveRule()) ? dto.getWaveRule().trim() : null);
        wave.setOrderCount(dto.getOrderCount());
        wave.setSkuCount(dto.getSkuCount());
        wave.setStatus(dto.getStatus());
        wave.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null);
    }

    private LocalDateTime alignWindowStart(LocalDateTime referenceTime) {
        LocalDateTime minuteAligned = referenceTime.withSecond(0).withNano(0);
        int minute = minuteAligned.getMinute();
        int alignedMinute = (minute / 5) * 5;
        return minuteAligned.withMinute(alignedMinute);
    }

    private LocalDateTime resolveAutoWaveWindowStart(SoOrder order) {
        if (order == null || order.getCreateTime() == null) {
            return null;
        }
        String deliveryTimeSlot = StringUtils.hasText(order.getDeliveryTimeSlot()) ? order.getDeliveryTimeSlot().trim() : "";
        if (!StringUtils.hasText(deliveryTimeSlot)) {
            return alignWindowStart(order.getCreateTime());
        }
        if (deliveryTimeSlot.startsWith("今日 ") || deliveryTimeSlot.startsWith("明日 ")) {
            LocalDateTime deliveryStart = resolveScheduledDeliveryStart(order.getCreateTime(), deliveryTimeSlot);
            if (deliveryStart == null) {
                return null;
            }
            return alignWindowStart(deliveryStart);
        }
        return alignWindowStart(order.getCreateTime());
    }

    private LocalDateTime resolveScheduledDeliveryStart(LocalDateTime createTime, String deliveryTimeSlot) {
        if (createTime == null || !StringUtils.hasText(deliveryTimeSlot)) {
            return null;
        }
        String prefix = deliveryTimeSlot.startsWith("明日 ") ? "明日" : "今日";
        String rangeText = deliveryTimeSlot.substring(3).trim();
        String[] rangeParts = rangeText.split("-");
        if (rangeParts.length != 2) {
            return null;
        }
        try {
            LocalTime startTime = LocalTime.parse(rangeParts[0].trim());
            LocalDateTime baseDateTime = "明日".equals(prefix)
                ? createTime.toLocalDate().plusDays(1).atTime(startTime)
                : createTime.toLocalDate().atTime(startTime);
            return baseDateTime;
        } catch (Exception exception) {
            return null;
        }
    }

    private WhArea resolveArea(Long warehouseId, Long categoryId, Map<Long, List<WhArea>> warehouseAreaMap) {
        return warehouseAreaMap.getOrDefault(warehouseId, Collections.emptyList()).stream()
            .filter(area -> Objects.equals(area.getCategoryId(), categoryId))
            .findFirst()
            .orElse(null);
    }

    private WaveBatch findOrCreateAutoWave(
        Long warehouseId,
        WhArea area,
        LocalDateTime windowStart,
        LocalDateTime windowEnd,
        List<SoOrderItem> items
    ) {
        WaveBatch existing = getOne(
            Wrappers.<WaveBatch>lambdaQuery()
                .eq(WaveBatch::getWarehouseId, warehouseId)
                .eq(WaveBatch::getAreaId, area.getId())
                .eq(WaveBatch::getGenerateMode, AUTO_MODE)
                .eq(WaveBatch::getWindowStart, windowStart)
                .eq(WaveBatch::getWindowEnd, windowEnd)
                .last("LIMIT 1"),
            false
        );
        if (existing != null) {
            existing.setOrderCount((int) items.stream().map(SoOrderItem::getSoOrderId).distinct().count());
            existing.setSkuCount((int) items.stream().map(SoOrderItem::getProductId).distinct().count());
            updateById(existing);
            return existing;
        }

        WaveBatch wave = new WaveBatch();
        wave.setWaveNo(buildAutoWaveNo(warehouseId, area.getId(), windowStart));
        wave.setWarehouseId(warehouseId);
        wave.setAreaId(area.getId());
        wave.setWaveRule(AUTO_WAVE_RULE);
        wave.setOrderCount((int) items.stream().map(SoOrderItem::getSoOrderId).distinct().count());
        wave.setSkuCount((int) items.stream().map(SoOrderItem::getProductId).distinct().count());
        wave.setStatus("GENERATED");
        wave.setWindowStart(windowStart);
        wave.setWindowEnd(windowEnd);
        wave.setGenerateMode(AUTO_MODE);
        wave.setCreatorId(1L);
        wave.setRemark(area.getAreaCode() + " 自动波次");
        save(wave);
        return wave;
    }

    private String buildAutoWaveNo(Long warehouseId, Long areaId, LocalDateTime windowStart) {
        return "WB" + WAVE_NO_TIME_FORMATTER.format(windowStart)
            + String.format("%02d", warehouseId == null ? 0L : warehouseId % 100)
            + String.format("%02d", areaId == null ? 0L : areaId % 100);
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private record WaveGroupKey(Long warehouseId, WhArea area, LocalDateTime windowStart, LocalDateTime windowEnd) {
    }
}
