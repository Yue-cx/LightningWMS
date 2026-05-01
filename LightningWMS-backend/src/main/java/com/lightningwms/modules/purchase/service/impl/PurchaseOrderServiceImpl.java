package com.lightningwms.modules.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.context.LoginUserContextHolder;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.InvStockRecord;
import com.lightningwms.modules.inventory.entity.WhLocation;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.InvStockRecordMapper;
import com.lightningwms.modules.inventory.mapper.WhLocationMapper;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.purchase.dto.PurchaseInboundConfirmDTO;
import com.lightningwms.modules.purchase.dto.PurchaseInboundItemDTO;
import com.lightningwms.modules.purchase.dto.PurchaseOrderItemSaveDTO;
import com.lightningwms.modules.purchase.dto.PurchaseOrderSaveDTO;
import com.lightningwms.modules.purchase.entity.PurInboundOrder;
import com.lightningwms.modules.purchase.entity.PurInboundOrderItem;
import com.lightningwms.modules.purchase.entity.PurOrder;
import com.lightningwms.modules.purchase.entity.PurOrderItem;
import com.lightningwms.modules.purchase.mapper.PurInboundOrderItemMapper;
import com.lightningwms.modules.purchase.mapper.PurInboundOrderMapper;
import com.lightningwms.modules.purchase.mapper.PurOrderMapper;
import com.lightningwms.modules.purchase.mapper.PurOrderItemMapper;
import com.lightningwms.modules.purchase.service.PurchaseOrderService;
import com.lightningwms.modules.purchase.vo.PurchaseInboundItemVO;
import com.lightningwms.modules.purchase.vo.PurchaseInboundRecordVO;
import com.lightningwms.modules.purchase.vo.PurchaseOrderDetailVO;
import com.lightningwms.modules.purchase.vo.PurchaseOrderItemVO;
import com.lightningwms.modules.purchase.vo.PurchaseOrderListVO;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.mapper.SysUserMapper;
import com.lightningwms.modules.warehouse.entity.WhWarehouse;
import com.lightningwms.modules.warehouse.mapper.WhWarehouseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurOrderMapper, PurOrder> implements PurchaseOrderService {

    private static final DateTimeFormatter PURCHASE_ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final ProdProductMapper prodProductMapper;
    private final WhWarehouseMapper whWarehouseMapper;
    private final WhLocationMapper whLocationMapper;
    private final InvStockMapper invStockMapper;
    private final InvStockRecordMapper invStockRecordMapper;
    private final PurInboundOrderMapper purInboundOrderMapper;
    private final PurInboundOrderItemMapper purInboundOrderItemMapper;
    private final PurOrderItemMapper purOrderItemMapper;
    private final SysUserMapper sysUserMapper;

    public PurchaseOrderServiceImpl(
        ProdProductMapper prodProductMapper,
        WhWarehouseMapper whWarehouseMapper,
        WhLocationMapper whLocationMapper,
        InvStockMapper invStockMapper,
        InvStockRecordMapper invStockRecordMapper,
        PurInboundOrderMapper purInboundOrderMapper,
        PurInboundOrderItemMapper purInboundOrderItemMapper,
        PurOrderItemMapper purOrderItemMapper,
        SysUserMapper sysUserMapper
    ) {
        this.prodProductMapper = prodProductMapper;
        this.whWarehouseMapper = whWarehouseMapper;
        this.whLocationMapper = whLocationMapper;
        this.invStockMapper = invStockMapper;
        this.invStockRecordMapper = invStockRecordMapper;
        this.purInboundOrderMapper = purInboundOrderMapper;
        this.purInboundOrderItemMapper = purInboundOrderItemMapper;
        this.purOrderItemMapper = purOrderItemMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public PageResponse<PurchaseOrderListVO> pageOrders(
        long current,
        long size,
        String orderNo,
        String status,
        Long warehouseId,
        LocalDate expectedStartDate,
        LocalDate expectedEndDate
    ) {
        Page<PurOrder> page = page(new Page<>(current, size), buildPurchaseOrderQueryWrapper(orderNo, status, warehouseId, expectedStartDate, expectedEndDate));
        Map<Long, String> warehouseNameMap = buildPurchaseWarehouseNameMap(page.getRecords());

        return new PageResponse<>(
            page.getRecords().stream()
                .map(order -> toPurchaseOrderListVO(order, warehouseNameMap))
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public List<PurchaseOrderListVO> listOrdersForExport(
        String orderNo,
        String status,
        Long warehouseId,
        LocalDate expectedStartDate,
        LocalDate expectedEndDate
    ) {
        List<PurOrder> orders = list(buildPurchaseOrderQueryWrapper(orderNo, status, warehouseId, expectedStartDate, expectedEndDate));
        Map<Long, String> warehouseNameMap = buildPurchaseWarehouseNameMap(orders);
        return orders.stream()
            .map(order -> toPurchaseOrderListVO(order, warehouseNameMap))
            .toList();
    }

    @Override
    public PurchaseOrderDetailVO getOrderDetail(Long id) {
        PurOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(40001, "采购单不存在");
        }
        List<PurchaseOrderItemVO> itemList = buildPurchaseOrderItems(order.getId());
        return new PurchaseOrderDetailVO(
            order.getId(),
            order.getOrderNo(),
            order.getWarehouseId(),
            order.getExpectedArrivalDate(),
            order.getTotalAmount(),
            order.getStatus(),
            itemList,
            order.getRemark()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createOrder(PurchaseOrderSaveDTO dto) {
        validateWarehouse(dto.getWarehouseId());
        validateExpectedArrivalDateForCreate(dto.getExpectedArrivalDate());
        validatePurchaseItemList(dto.getItemList());

        PurOrder order = new PurOrder();
        order.setOrderNo(generatePurchaseOrderNo());
        applyChanges(order, dto);
        order.setStatus("DRAFT");
        order.setCreatorId(1L);
        save(order);
        savePurchaseOrderItems(order.getId(), dto.getItemList(), Collections.emptyMap());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(Long id, PurchaseOrderSaveDTO dto) {
        PurOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(40001, "采购单不存在");
        }
        validateEditableStatus(order.getStatus());
        validateWarehouse(dto.getWarehouseId());
        validatePurchaseItemList(dto.getItemList());

        Map<Long, PurOrderItem> existingItemMap = buildPurchaseOrderItemMap(id);
        if (existingItemMap.values().stream().anyMatch(item -> safe(item.getReceivedQty()).compareTo(BigDecimal.ZERO) > 0)) {
            throw new BusinessException(40017, "采购单已有入库记录，不能再修改采购明细");
        }

        applyChanges(order, dto);
        updateById(order);
        savePurchaseOrderItems(id, dto.getItemList(), existingItemMap);
    }

    @Override
    public void updateStatus(Long id, String status) {
        PurOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(40001, "采购单不存在");
        }
        validateStatus(status);
        validateNextStatusTransition(order.getStatus(), status);
        order.setStatus(status);
        if ("PENDING_APPROVAL".equals(status) && order.getSubmitTime() == null) {
            order.setSubmitTime(LocalDateTime.now());
        }
        if (Set.of("WAIT_ARRIVAL", "INBOUNDING", "FINISHED").contains(status)) {
            order.setReviewerId(order.getReviewerId() == null ? 2L : order.getReviewerId());
            if (order.getReviewTime() == null) {
                order.setReviewTime(LocalDateTime.now());
            }
        }
        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmInbound(Long id, PurchaseInboundConfirmDTO dto) {
        PurOrder order = getPurchaseOrder(id);
        if (!"INBOUNDING".equals(order.getStatus())) {
            throw new BusinessException(40007, "采购单推进到入库中后才能确认入库");
        }
        Long operatorId = LoginUserContextHolder.requireUserId();
        validateInboundNo(dto.getInboundNo());
        validateWarehouse(order.getWarehouseId());
        Map<Long, PurOrderItem> purchaseItemMap = buildPurchaseOrderItemMap(order.getId());
        if (purchaseItemMap.isEmpty()) {
            throw new BusinessException(40018, "当前采购单没有采购明细，无法执行入库");
        }
        validateInboundAgainstPurchaseItems(dto.getItemList(), purchaseItemMap);
        Map<Long, BigDecimal> currentLocationQtyMap = buildCurrentLocationQtyMap(dto.getItemList());
        Map<Long, BigDecimal> requestInboundQtyMap = new HashMap<>();
        Map<Long, BigDecimal> requestInboundProductQtyMap = new HashMap<>();

        PurInboundOrder inboundOrder = new PurInboundOrder();
        inboundOrder.setInboundNo(dto.getInboundNo().trim());
        inboundOrder.setPurOrderId(order.getId());
        inboundOrder.setWarehouseId(order.getWarehouseId());
        inboundOrder.setStatus("FINISHED");
        inboundOrder.setInboundTime(LocalDateTime.now());
        inboundOrder.setOperatorId(operatorId);
        inboundOrder.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null);
        purInboundOrderMapper.insert(inboundOrder);

        for (PurchaseInboundItemDTO itemDTO : dto.getItemList()) {
            validateProduct(itemDTO.getProductId());
            BigDecimal inboundQty = safe(itemDTO.getInboundQty());
            WhLocation location = validateLocation(
                itemDTO.getLocationId(),
                order.getWarehouseId(),
                itemDTO.getProductId(),
                inboundQty,
                currentLocationQtyMap,
                requestInboundQtyMap
            );
            requestInboundQtyMap.merge(location.getId(), inboundQty, BigDecimal::add);
            requestInboundProductQtyMap.merge(itemDTO.getProductId(), inboundQty, BigDecimal::add);

            PurInboundOrderItem inboundItem = new PurInboundOrderItem();
            inboundItem.setInboundOrderId(inboundOrder.getId());
            inboundItem.setProductId(itemDTO.getProductId());
            inboundItem.setLocationId(location.getId());
            inboundItem.setInboundQty(inboundQty);
            inboundItem.setRemark("采购入库明细");
            purInboundOrderItemMapper.insert(inboundItem);

            increaseInventory(order, inboundOrder, inboundItem, inboundQty);
        }

        requestInboundProductQtyMap.forEach((productId, inboundQty) -> {
            PurOrderItem orderItem = purchaseItemMap.get(productId);
            orderItem.setReceivedQty(safe(orderItem.getReceivedQty()).add(inboundQty));
            purOrderItemMapper.updateById(orderItem);
        });

        boolean finished = purchaseItemMap.values().stream()
            .allMatch(item -> safe(item.getReceivedQty()).compareTo(safe(item.getPlanQty())) >= 0);
        order.setStatus(finished ? "FINISHED" : "INBOUNDING");
        order.setReviewerId(order.getReviewerId() == null ? 2L : order.getReviewerId());
        if (order.getReviewTime() == null) {
            order.setReviewTime(LocalDateTime.now());
        }
        updateById(order);
    }

    @Override
    public List<PurchaseInboundRecordVO> listInboundRecords(Long id) {
        getPurchaseOrder(id);
        List<PurInboundOrder> inboundOrders = purInboundOrderMapper.selectList(
            Wrappers.<PurInboundOrder>lambdaQuery()
                .eq(PurInboundOrder::getPurOrderId, id)
                .orderByDesc(PurInboundOrder::getInboundTime)
                .orderByDesc(PurInboundOrder::getId)
        );
        if (inboundOrders.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> operatorNameMap = buildOperatorNameMap(inboundOrders);
        Map<Long, List<PurchaseInboundItemVO>> itemMap = buildInboundItemMap(inboundOrders);

        return inboundOrders.stream()
            .map(record -> new PurchaseInboundRecordVO(
                record.getId(),
                record.getInboundNo(),
                record.getStatus(),
                translateInboundStatus(record.getStatus()),
                operatorNameMap.getOrDefault(record.getOperatorId(), ""),
                record.getInboundTime(),
                record.getRemark(),
                itemMap.getOrDefault(record.getId(), Collections.emptyList())
            ))
            .toList();
    }

    private Map<Long, String> buildOperatorNameMap(List<PurInboundOrder> inboundOrders) {
        Set<Long> operatorIds = inboundOrders.stream()
            .map(PurInboundOrder::getOperatorId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (operatorIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return sysUserMapper.selectBatchIds(operatorIds).stream()
            .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
    }

    private LambdaQueryWrapper<PurOrder> buildPurchaseOrderQueryWrapper(
        String orderNo,
        String status,
        Long warehouseId,
        LocalDate expectedStartDate,
        LocalDate expectedEndDate
    ) {
        LambdaQueryWrapper<PurOrder> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(orderNo), PurOrder::getOrderNo, normalizeText(orderNo));
        wrapper.eq(StringUtils.hasText(status), PurOrder::getStatus, normalizeText(status));
        wrapper.eq(warehouseId != null, PurOrder::getWarehouseId, warehouseId);
        wrapper.ge(expectedStartDate != null, PurOrder::getExpectedArrivalDate, expectedStartDate);
        wrapper.le(expectedEndDate != null, PurOrder::getExpectedArrivalDate, expectedEndDate);
        wrapper.orderByDesc(PurOrder::getCreateTime);
        return wrapper;
    }

    private Map<Long, String> buildPurchaseWarehouseNameMap(List<PurOrder> orders) {
        Set<Long> warehouseIds = orders.stream()
            .map(PurOrder::getWarehouseId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (warehouseIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return whWarehouseMapper.selectBatchIds(warehouseIds).stream()
            .collect(Collectors.toMap(WhWarehouse::getId, WhWarehouse::getWarehouseName));
    }

    private PurchaseOrderListVO toPurchaseOrderListVO(PurOrder order, Map<Long, String> warehouseNameMap) {
        return new PurchaseOrderListVO(
            order.getId(),
            order.getOrderNo(),
            warehouseNameMap.getOrDefault(order.getWarehouseId(), ""),
            order.getExpectedArrivalDate(),
            order.getTotalAmount(),
            order.getStatus(),
            translateStatus(order.getStatus())
        );
    }

    private List<PurchaseOrderItemVO> buildPurchaseOrderItems(Long purchaseOrderId) {
        List<PurOrderItem> items = purOrderItemMapper.selectList(
            Wrappers.<PurOrderItem>lambdaQuery()
                .eq(PurOrderItem::getPurOrderId, purchaseOrderId)
                .orderByAsc(PurOrderItem::getId)
        );
        if (items.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ProdProduct> productMap = prodProductMapper.selectBatchIds(
            items.stream().map(PurOrderItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, item -> item));
        return items.stream().map(item -> {
            ProdProduct product = productMap.get(item.getProductId());
            BigDecimal remainingQty = safe(item.getPlanQty()).subtract(safe(item.getReceivedQty())).max(BigDecimal.ZERO);
            return new PurchaseOrderItemVO(
                item.getId(),
                item.getProductId(),
                product == null ? "" : product.getProductName(),
                product == null ? "" : product.getUnit(),
                safe(item.getPlanQty()),
                safe(item.getReceivedQty()),
                remainingQty,
                safe(item.getUnitPrice()),
                safe(item.getAmount())
            );
        }).toList();
    }

    private Map<Long, List<PurchaseInboundItemVO>> buildInboundItemMap(List<PurInboundOrder> inboundOrders) {
        Set<Long> inboundOrderIds = inboundOrders.stream()
            .map(PurInboundOrder::getId)
            .collect(Collectors.toSet());
        List<PurInboundOrderItem> inboundItems = purInboundOrderItemMapper.selectList(
            Wrappers.<PurInboundOrderItem>lambdaQuery()
                .in(PurInboundOrderItem::getInboundOrderId, inboundOrderIds)
                .orderByAsc(PurInboundOrderItem::getId)
        );
        if (inboundItems.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, String> productNameMap = prodProductMapper.selectBatchIds(
            inboundItems.stream().map(PurInboundOrderItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, ProdProduct::getProductName));

        Map<Long, String> locationCodeMap = whLocationMapper.selectBatchIds(
            inboundItems.stream().map(PurInboundOrderItem::getLocationId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(WhLocation::getId, WhLocation::getLocationCode));

        return inboundItems.stream()
            .collect(Collectors.groupingBy(
                PurInboundOrderItem::getInboundOrderId,
                Collectors.mapping(item -> new PurchaseInboundItemVO(
                    item.getId(),
                    item.getProductId(),
                    productNameMap.getOrDefault(item.getProductId(), ""),
                    item.getLocationId(),
                    locationCodeMap.getOrDefault(item.getLocationId(), ""),
                    item.getInboundQty()
                ), Collectors.toList())
            ));
    }

    private String translateStatus(String status) {
        if ("PENDING_APPROVAL".equals(status)) {
            return "待审核";
        }
        if ("WAIT_ARRIVAL".equals(status)) {
            return "待到货";
        }
        if ("INBOUNDING".equals(status)) {
            return "入库中";
        }
        if ("FINISHED".equals(status)) {
            return "已完成";
        }
        if ("CANCELLED".equals(status)) {
            return "已取消";
        }
        return "草稿";
    }

    private void validatePurchaseItemList(List<PurchaseOrderItemSaveDTO> itemList) {
        if (itemList == null || itemList.isEmpty()) {
            throw new BusinessException(40019, "请至少维护一条采购明细");
        }
        Set<Long> productIds = itemList.stream()
            .map(PurchaseOrderItemSaveDTO::getProductId)
            .collect(Collectors.toSet());
        if (productIds.size() != itemList.size()) {
            throw new BusinessException(40020, "同一采购单内不能重复选择相同商品");
        }
        itemList.forEach(item -> {
            validateProduct(item.getProductId());
            if (safe(item.getPlanQty()).compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException(40021, "采购数量必须大于0");
            }
        });
    }

    private String translateInboundStatus(String status) {
        if ("FINISHED".equals(status)) {
            return "已入库";
        }
        return "处理中";
    }

    private PurOrder getPurchaseOrder(Long id) {
        PurOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(40001, "采购单不存在");
        }
        return order;
    }

    private Map<Long, PurOrderItem> buildPurchaseOrderItemMap(Long purchaseOrderId) {
        return purOrderItemMapper.selectList(
            Wrappers.<PurOrderItem>lambdaQuery()
                .eq(PurOrderItem::getPurOrderId, purchaseOrderId)
        ).stream().collect(Collectors.toMap(
            PurOrderItem::getProductId,
            item -> item,
            (left, right) -> left,
            LinkedHashMap::new
        ));
    }

    private void validateOrderNo(String orderNo, Long excludedId) {
        if (!StringUtils.hasText(orderNo)) {
            throw new BusinessException(40002, "采购单号不能为空");
        }
        LambdaQueryWrapper<PurOrder> wrapper = Wrappers.<PurOrder>lambdaQuery()
            .eq(PurOrder::getOrderNo, orderNo.trim());
        if (excludedId != null) {
            wrapper.ne(PurOrder::getId, excludedId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException(40003, "采购单号已存在");
        }
    }

    private void validateInboundNo(String inboundNo) {
        if (!StringUtils.hasText(inboundNo)) {
            throw new BusinessException(40008, "入库单号不能为空");
        }
        Long duplicateCount = purInboundOrderMapper.selectCount(
            Wrappers.<PurInboundOrder>lambdaQuery()
                .eq(PurInboundOrder::getInboundNo, inboundNo.trim())
        );
        if (duplicateCount != null && duplicateCount > 0) {
            throw new BusinessException(40009, "入库单号已存在");
        }
    }

    private void validateInboundAgainstPurchaseItems(List<PurchaseInboundItemDTO> itemList, Map<Long, PurOrderItem> purchaseItemMap) {
        Map<Long, BigDecimal> requestQtyMap = new HashMap<>();
        for (PurchaseInboundItemDTO item : itemList) {
            PurOrderItem purchaseItem = purchaseItemMap.get(item.getProductId());
            if (purchaseItem == null) {
                throw new BusinessException(40023, "存在不属于当前采购单的商品，无法入库");
            }
            requestQtyMap.merge(item.getProductId(), safe(item.getInboundQty()), BigDecimal::add);
        }
        requestQtyMap.forEach((productId, requestQty) -> {
            PurOrderItem purchaseItem = purchaseItemMap.get(productId);
            BigDecimal remainingQty = safe(purchaseItem.getPlanQty()).subtract(safe(purchaseItem.getReceivedQty()));
            if (remainingQty.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException(40024, "商品已全部完成入库，请不要重复入库");
            }
            if (remainingQty.compareTo(requestQty) < 0) {
                throw new BusinessException(
                    40025,
                    "商品累计入库数量不能超过采购数量，当前剩余可入库数量为 " + remainingQty.stripTrailingZeros().toPlainString()
                );
            }
        });
    }

    private void validateProduct(Long productId) {
        ProdProduct product = prodProductMapper.selectById(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException(40010, "商品不存在或已停用");
        }
    }

    private void validateWarehouse(Long warehouseId) {
        WhWarehouse warehouse = whWarehouseMapper.selectById(warehouseId);
        if (warehouse == null || warehouse.getStatus() == null || warehouse.getStatus() != 1) {
            throw new BusinessException(40005, "仓库不存在或已停用");
        }
    }

    private WhLocation validateLocation(
        Long locationId,
        Long warehouseId,
        Long productId,
        BigDecimal inboundQty,
        Map<Long, BigDecimal> currentLocationQtyMap,
        Map<Long, BigDecimal> requestInboundQtyMap
    ) {
        WhLocation location = whLocationMapper.selectById(locationId);
        if (location == null || !Objects.equals(location.getWarehouseId(), warehouseId)) {
            throw new BusinessException(40011, "库位不存在或不属于当前仓库");
        }
        if ("DISABLED".equals(location.getStatus())) {
            throw new BusinessException(40012, "库位已停用，无法执行入库");
        }
        if (location.getProductId() == null) {
            throw new BusinessException(40013, "当前库位尚未绑定商品，请先在库位管理中完成绑定");
        }
        if (!Objects.equals(location.getProductId(), productId)) {
            throw new BusinessException(40014, "当前库位只能存放指定商品，请选择对应商品库位");
        }
        BigDecimal capacityQty = safe(location.getCapacityQty());
        if (capacityQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(40015, "当前库位未配置有效容量，请先完善库位信息");
        }
        BigDecimal currentQty = safe(currentLocationQtyMap.get(locationId));
        BigDecimal requestQty = safe(requestInboundQtyMap.get(locationId));
        BigDecimal remainingQty = capacityQty.subtract(currentQty).subtract(requestQty);
        if (remainingQty.compareTo(inboundQty) < 0) {
            throw new BusinessException(
                40016,
                String.format(
                    Locale.ROOT,
                    "库位「%s」剩余容量不足，当前剩余 %s %s，请新增对应商品库位后再入库",
                    location.getLocationCode(),
                    remainingQty.max(BigDecimal.ZERO).stripTrailingZeros().toPlainString(),
                    StringUtils.hasText(location.getCapacityUnit()) ? location.getCapacityUnit() : ""
                ).trim()
            );
        }
        return location;
    }

    private void validateStatus(String status) {
        if (!Set.of("DRAFT", "PENDING_APPROVAL", "WAIT_ARRIVAL", "INBOUNDING", "FINISHED", "CANCELLED").contains(status)) {
            throw new BusinessException(40006, "采购单状态无效");
        }
    }

    private void validateExpectedArrivalDateForCreate(LocalDate expectedArrivalDate) {
        if (expectedArrivalDate != null && expectedArrivalDate.isBefore(LocalDate.now())) {
            throw new BusinessException(40028, "新建采购单时，预计到货日期不能早于当前日期");
        }
    }

    private void validateNextStatusTransition(String currentStatus, String nextStatus) {
        Map<String, String> statusFlow = Map.of(
            "DRAFT", "PENDING_APPROVAL",
            "PENDING_APPROVAL", "WAIT_ARRIVAL",
            "WAIT_ARRIVAL", "INBOUNDING"
        );
        String expectedNextStatus = statusFlow.get(currentStatus);
        if (!Objects.equals(expectedNextStatus, nextStatus)) {
            throw new BusinessException(40027, "采购单状态只能按 草稿 -> 待审核 -> 待到货 -> 入库中 顺序推进");
        }
    }

    private void validateEditableStatus(String status) {
        if (!Set.of("DRAFT", "PENDING_APPROVAL").contains(status)) {
            throw new BusinessException(40029, "采购单状态为待到货及之后时不可编辑");
        }
    }

    private void applyChanges(PurOrder order, PurchaseOrderSaveDTO dto) {
        order.setWarehouseId(dto.getWarehouseId());
        order.setExpectedArrivalDate(dto.getExpectedArrivalDate());
        order.setTotalAmount(calculatePurchaseTotalAmount(dto.getItemList()));
        order.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null);
    }

    private BigDecimal calculatePurchaseTotalAmount(List<PurchaseOrderItemSaveDTO> itemList) {
        if (itemList == null || itemList.isEmpty()) {
            return BigDecimal.ZERO;
        }
        Map<Long, BigDecimal> productPurchasePriceMap = buildProductPurchasePriceMap(itemList);
        return itemList.stream()
            .map(item -> safe(item.getPlanQty()).multiply(productPurchasePriceMap.getOrDefault(item.getProductId(), BigDecimal.ZERO)))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void savePurchaseOrderItems(Long purchaseOrderId, List<PurchaseOrderItemSaveDTO> itemList, Map<Long, PurOrderItem> existingItemMap) {
        Map<Long, BigDecimal> productPurchasePriceMap = buildProductPurchasePriceMap(itemList);
        purOrderItemMapper.delete(
            Wrappers.<PurOrderItem>lambdaQuery()
                .eq(PurOrderItem::getPurOrderId, purchaseOrderId)
        );
        itemList.forEach(item -> {
            PurOrderItem orderItem = new PurOrderItem();
            orderItem.setPurOrderId(purchaseOrderId);
            orderItem.setProductId(item.getProductId());
            orderItem.setPlanQty(item.getPlanQty());
            orderItem.setReceivedQty(resolveExistingReceivedQty(existingItemMap, item.getProductId()));
            BigDecimal productPurchasePrice = productPurchasePriceMap.getOrDefault(item.getProductId(), BigDecimal.ZERO);
            orderItem.setUnitPrice(productPurchasePrice);
            orderItem.setAmount(safe(item.getPlanQty()).multiply(productPurchasePrice));
            orderItem.setRemark("采购单商品明细");
            purOrderItemMapper.insert(orderItem);
        });
    }

    private Map<Long, BigDecimal> buildProductPurchasePriceMap(List<PurchaseOrderItemSaveDTO> itemList) {
        Set<Long> productIds = itemList.stream()
            .map(PurchaseOrderItemSaveDTO::getProductId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodProductMapper.selectBatchIds(productIds).stream()
            .collect(Collectors.toMap(ProdProduct::getId, product -> safe(product.getPurchasePrice())));
    }

    private BigDecimal resolveExistingReceivedQty(Map<Long, PurOrderItem> existingItemMap, Long productId) {
        if (existingItemMap == null || existingItemMap.isEmpty()) {
            return BigDecimal.ZERO;
        }
        PurOrderItem item = existingItemMap.get(productId);
        return item == null ? BigDecimal.ZERO : safe(item.getReceivedQty());
    }

    private String generatePurchaseOrderNo() {
        String orderNo;
        do {
            orderNo = "PO"
                + LocalDateTime.now().format(PURCHASE_ORDER_NO_FORMATTER)
                + String.format(Locale.ROOT, "%04d", ThreadLocalRandom.current().nextInt(10000));
        } while (count(Wrappers.<PurOrder>lambdaQuery().eq(PurOrder::getOrderNo, orderNo)) > 0);
        return orderNo;
    }

    private Map<Long, BigDecimal> buildCurrentLocationQtyMap(List<PurchaseInboundItemDTO> itemList) {
        Set<Long> locationIds = itemList.stream()
            .map(PurchaseInboundItemDTO::getLocationId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (locationIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return invStockMapper.selectList(
            Wrappers.<InvStock>lambdaQuery()
                .in(InvStock::getLocationId, locationIds)
        ).stream().collect(Collectors.groupingBy(
            InvStock::getLocationId,
            Collectors.mapping(stock -> safe(stock.getQtyOnHand()), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
        ));
    }

    private void increaseInventory(PurOrder order, PurInboundOrder inboundOrder, PurInboundOrderItem inboundItem, BigDecimal inboundQty) {
        LocalDateTime now = inboundOrder.getInboundTime() == null ? LocalDateTime.now() : inboundOrder.getInboundTime();
        InvStock stock = invStockMapper.selectOne(
            Wrappers.<InvStock>lambdaQuery()
                .eq(InvStock::getWarehouseId, order.getWarehouseId())
                .eq(InvStock::getLocationId, inboundItem.getLocationId())
                .eq(InvStock::getProductId, inboundItem.getProductId())
                .last("LIMIT 1")
        );

        BigDecimal qtyBefore;
        BigDecimal qtyAfter;
        Long stockId;
        if (stock == null) {
            stock = new InvStock();
            stock.setWarehouseId(order.getWarehouseId());
            stock.setLocationId(inboundItem.getLocationId());
            stock.setProductId(inboundItem.getProductId());
            stock.setQtyOnHand(inboundQty);
            stock.setQtyLocked(BigDecimal.ZERO);
            stock.setQtyAvailable(inboundQty);
            stock.setSafetyStock(resolveDefaultSafetyStock(inboundItem.getProductId()));
            stock.setLastInTime(now);
            stock.setVersion(0);
            stock.setRemark("采购入库创建库存");
            invStockMapper.insert(stock);
            qtyBefore = BigDecimal.ZERO;
            qtyAfter = inboundQty;
            stockId = stock.getId();
        } else {
            qtyBefore = safe(stock.getQtyOnHand());
            qtyAfter = qtyBefore.add(inboundQty);
            stock.setQtyOnHand(qtyAfter);
            stock.setQtyAvailable(safe(stock.getQtyAvailable()).add(inboundQty));
            stock.setLastInTime(now);
            invStockMapper.updateById(stock);
            stockId = stock.getId();
        }

        InvStockRecord record = new InvStockRecord();
        record.setRecordNo(buildInventoryRecordNo(stockId));
        record.setWarehouseId(order.getWarehouseId());
        record.setLocationId(inboundItem.getLocationId());
        record.setProductId(inboundItem.getProductId());
        record.setBizType("INBOUND");
        record.setBizNo(inboundOrder.getInboundNo());
        record.setChangeType("IN");
        record.setQtyBefore(qtyBefore);
        record.setQtyChange(inboundQty);
        record.setQtyAfter(qtyAfter);
        record.setOperatorId(inboundOrder.getOperatorId());
        record.setOperateTime(now);
        record.setRemark("采购单确认入库");
        invStockRecordMapper.insert(record);
    }

    private BigDecimal resolveDefaultSafetyStock(Long productId) {
        InvStock exists = invStockMapper.selectOne(
            Wrappers.<InvStock>lambdaQuery()
                .eq(InvStock::getProductId, productId)
                .last("LIMIT 1")
        );
        if (exists != null && exists.getSafetyStock() != null) {
            return exists.getSafetyStock();
        }
        return BigDecimal.TEN;
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private String buildInventoryRecordNo(Long stockId) {
        return "IR" + System.currentTimeMillis() + String.format("%03d", stockId == null ? 0L : stockId % 1000);
    }
}
