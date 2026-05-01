package com.lightningwms.modules.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.context.LoginUserContextHolder;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.InvStockRecord;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.InvStockRecordMapper;
import com.lightningwms.modules.order.dto.OrderItemSaveDTO;
import com.lightningwms.modules.order.dto.OrderSaveDTO;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.entity.SoOrderItem;
import com.lightningwms.modules.order.mapper.SoOrderItemMapper;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import com.lightningwms.modules.order.service.OrderProgressService;
import com.lightningwms.modules.order.service.SalesOrderService;
import com.lightningwms.modules.order.vo.OrderDetailVO;
import com.lightningwms.modules.order.vo.OrderItemVO;
import com.lightningwms.modules.order.vo.OrderListVO;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.warehouse.entity.WhWarehouse;
import com.lightningwms.modules.warehouse.mapper.WhWarehouseMapper;
import com.lightningwms.modules.wave.entity.WaveBatch;
import com.lightningwms.modules.wave.mapper.WaveBatchMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class SalesOrderServiceImpl extends ServiceImpl<SoOrderMapper, SoOrder> implements SalesOrderService {

    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final DateTimeFormatter INVENTORY_RECORD_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final int PAYMENT_TIMEOUT_MINUTES = 10;
    private static final Pattern DELIVERY_TIME_SLOT_PATTERN = Pattern.compile(
        "^(?:\\d{2}:\\d{2}-\\d{2}:\\d{2}|今日\\s\\d{2}:\\d{2}-\\d{2}:\\d{2}|明日\\s\\d{2}:\\d{2}-\\d{2}:\\d{2})$"
    );

    private final WhWarehouseMapper whWarehouseMapper;
    private final InvStockMapper invStockMapper;
    private final InvStockRecordMapper invStockRecordMapper;
    private final SoOrderItemMapper soOrderItemMapper;
    private final ProdProductMapper prodProductMapper;
    private final WaveBatchMapper waveBatchMapper;
    private final OrderProgressService orderProgressService;

    public SalesOrderServiceImpl(
        WhWarehouseMapper whWarehouseMapper,
        InvStockMapper invStockMapper,
        InvStockRecordMapper invStockRecordMapper,
        SoOrderItemMapper soOrderItemMapper,
        ProdProductMapper prodProductMapper,
        WaveBatchMapper waveBatchMapper,
        OrderProgressService orderProgressService
    ) {
        this.whWarehouseMapper = whWarehouseMapper;
        this.invStockMapper = invStockMapper;
        this.invStockRecordMapper = invStockRecordMapper;
        this.soOrderItemMapper = soOrderItemMapper;
        this.prodProductMapper = prodProductMapper;
        this.waveBatchMapper = waveBatchMapper;
        this.orderProgressService = orderProgressService;
    }

    @Override
    public PageResponse<OrderListVO> pageOrders(
        long current,
        long size,
        String orderNo,
        String receiverName,
        String receiverPhone,
        String status,
        String deliveryTimeSlot
    ) {
        Page<SoOrder> page = page(new Page<>(current, size), buildOrderQueryWrapper(orderNo, receiverName, receiverPhone, status, deliveryTimeSlot));
        Map<Long, String> waveSummaryMap = buildWaveSummaryMap(page.getRecords());
        return new PageResponse<>(
            page.getRecords().stream()
                .map(order -> toOrderListVO(order, waveSummaryMap))
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public java.util.List<OrderListVO> listOrdersForExport(
        String orderNo,
        String receiverName,
        String receiverPhone,
        String status,
        String deliveryTimeSlot
    ) {
        java.util.List<SoOrder> orders = list(buildOrderQueryWrapper(orderNo, receiverName, receiverPhone, status, deliveryTimeSlot));
        Map<Long, String> waveSummaryMap = buildWaveSummaryMap(orders);
        return orders.stream()
            .map(order -> toOrderListVO(order, waveSummaryMap))
            .toList();
    }

    @Override
    public OrderDetailVO getOrderDetail(Long id) {
        SoOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(50001, "订单不存在");
        }
        String waveNo = buildWaveSummaryMap(List.of(order)).getOrDefault(order.getId(), "未生成");
        List<OrderItemVO> itemList = buildOrderItems(order.getId());
        return new OrderDetailVO(
            order.getId(),
            order.getOrderNo(),
            order.getSourceType(),
            order.getWarehouseId(),
            null,
            waveNo,
            order.getReceiverName(),
            order.getReceiverPhone(),
            order.getDeliveryAddress(),
            order.getDeliveryTimeSlot(),
            order.getPriorityLevel(),
            order.getStatus(),
            order.getTotalAmount(),
            order.getTotalQty(),
            order.getLockStatus(),
            order.getExceptionFlag(),
            itemList,
            order.getRemark()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createOrder(OrderSaveDTO dto) {
        createOrderInternal(
            "MANUAL",
            null,
            dto.getWarehouseId(),
            dto.getReceiverName(),
            dto.getReceiverPhone(),
            dto.getDeliveryAddress(),
            dto.getDeliveryTimeSlot(),
            dto.getItemList(),
            dto.getRemark(),
            "订单创建锁定库存",
            "PENDING",
            true
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCustomerOrder(
        Long customerId,
        Long warehouseId,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String deliveryTimeSlot,
        List<OrderItemSaveDTO> itemList,
        String remark
    ) {
        return createOrderInternal(
            "MINIAPP",
            customerId,
            warehouseId,
            receiverName,
            receiverPhone,
            deliveryAddress,
            deliveryTimeSlot,
            itemList,
            remark,
            "普通用户待支付锁定库存",
            "WAIT_PAY",
            false
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payWaitingCustomerOrder(Long id) {
        SoOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(50001, "订单不存在");
        }
        if ("PENDING".equals(order.getStatus())) {
            return;
        }
        if (!"WAIT_PAY".equals(order.getStatus())) {
            throw new BusinessException(50026, "当前订单不是待支付状态，无法确认支付");
        }
        if (isPaymentExpired(order, LocalDateTime.now())) {
            cancelOrder(order, "待支付订单超时释放锁定库存", "订单待支付超过10分钟，系统自动取消");
            throw new BusinessException(50027, "订单支付超时，已自动取消");
        }
        order.setStatus("PENDING");
        order.setRemark(appendRemark(order.getRemark(), "模拟微信支付成功"));
        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelWaitingCustomerOrder(Long id) {
        SoOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(50001, "订单不存在");
        }
        if ("CANCELLED".equals(order.getStatus())) {
            return;
        }
        if (!"WAIT_PAY".equals(order.getStatus())) {
            throw new BusinessException(50028, "当前订单不是待支付状态，无法取消");
        }
        cancelOrder(order, "用户取消待支付订单释放锁定库存", "用户取消待支付订单");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelExpiredWaitingPaymentOrders() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(PAYMENT_TIMEOUT_MINUTES);
        List<SoOrder> expiredOrders = list(
            Wrappers.<SoOrder>lambdaQuery()
                .eq(SoOrder::getStatus, "WAIT_PAY")
                .le(SoOrder::getCreateTime, cutoffTime)
                .orderByAsc(SoOrder::getCreateTime)
                .orderByAsc(SoOrder::getId)
                .last("LIMIT 100")
        );
        for (SoOrder order : expiredOrders) {
            cancelOrder(order, "待支付订单超时释放锁定库存", "订单待支付超过10分钟，系统自动取消");
        }
    }

    private Long createOrderInternal(
        String sourceType,
        Long customerId,
        Long warehouseId,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String deliveryTimeSlot,
        List<OrderItemSaveDTO> itemList,
        String remark,
        String inventoryRemark,
        String initialStatus,
        boolean refreshProgress
    ) {
        validateWarehouse(warehouseId);
        validateDeliveryTimeSlot(deliveryTimeSlot);
        Map<Long, ProdProduct> productMap = validateItemList(itemList);

        SoOrder order = new SoOrder();
        applyCreateChanges(
            order,
            sourceType,
            customerId,
            warehouseId,
            receiverName,
            receiverPhone,
            deliveryAddress,
            deliveryTimeSlot,
            itemList,
            remark,
            initialStatus
        );
        save(order);
        saveOrderItems(order.getId(), itemList);
        lockOrderInventory(order, itemList, productMap, inventoryRemark);
        if (refreshProgress) {
            orderProgressService.refreshOrders(List.of(order.getId()));
        }
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(Long id, OrderSaveDTO dto) {
        SoOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(50001, "订单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(50013, "订单已进入波次或出库流程，不可编辑");
        }
        validateWarehouse(dto.getWarehouseId());
        validateDeliveryTimeSlot(dto.getDeliveryTimeSlot());
        Map<Long, ProdProduct> productMap = validateItemList(dto.getItemList());

        unlockOrderInventory(order, "订单编辑释放原锁定库存");
        applyUpdateChanges(order, dto);
        updateById(order);
        saveOrderItems(id, dto.getItemList());
        lockOrderInventory(order, dto.getItemList(), productMap, "订单编辑重新锁定库存");
        orderProgressService.refreshOrders(List.of(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        SoOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(50001, "订单不存在");
        }
        if (!"CANCELLED".equals(status)) {
            throw new BusinessException(50006, "订单状态由系统自动推进，仅支持手工取消");
        }
        if (!Set.of("WAIT_PAY", "PENDING").contains(order.getStatus())) {
            throw new BusinessException(50024, "订单已进入波次或出库流程，不可手工取消");
        }
        cancelOrder(order, "订单取消释放锁定库存", "订单手工取消");
    }

    private String translateStatus(String status) {
        if ("ALLOCATED".equals(status)) {
            return "拣货中";
        }
        if ("PICKING".equals(status)) {
            return "拣货中";
        }
        if ("WAIT_OUTBOUND".equals(status)) {
            return "配送中";
        }
        if ("FINISHED".equals(status)) {
            return "已完成";
        }
        if ("WAIT_PAY".equals(status)) {
            return "待支付";
        }
        if ("CANCELLED".equals(status)) {
            return "已取消";
        }
        return "待处理";
    }

    private LambdaQueryWrapper<SoOrder> buildOrderQueryWrapper(
        String orderNo,
        String receiverName,
        String receiverPhone,
        String status,
        String deliveryTimeSlot
    ) {
        LambdaQueryWrapper<SoOrder> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(orderNo), SoOrder::getOrderNo, normalizeText(orderNo));
        wrapper.like(StringUtils.hasText(receiverName), SoOrder::getReceiverName, normalizeText(receiverName));
        wrapper.like(StringUtils.hasText(receiverPhone), SoOrder::getReceiverPhone, normalizeText(receiverPhone));
        wrapper.eq(StringUtils.hasText(status), SoOrder::getStatus, normalizeText(status));
        wrapper.like(StringUtils.hasText(deliveryTimeSlot), SoOrder::getDeliveryTimeSlot, normalizeText(deliveryTimeSlot));
        wrapper.orderByDesc(SoOrder::getCreateTime);
        return wrapper;
    }

    private OrderListVO toOrderListVO(SoOrder order, Map<Long, String> waveSummaryMap) {
        return new OrderListVO(
            order.getId(),
            order.getOrderNo(),
            order.getSourceType(),
            translateSourceType(order.getSourceType()),
            null,
            waveSummaryMap.getOrDefault(order.getId(), "未生成"),
            order.getReceiverName(),
            order.getDeliveryTimeSlot(),
            order.getTotalQty(),
            order.getStatus(),
            translateStatus(order.getStatus())
        );
    }

    private String translateSourceType(String sourceType) {
        if ("MINIAPP".equals(sourceType)) {
            return "小程序订单";
        }
        return "手工录入";
    }

    private void validateWarehouse(Long warehouseId) {
        WhWarehouse warehouse = whWarehouseMapper.selectById(warehouseId);
        if (warehouse == null || warehouse.getStatus() == null || warehouse.getStatus() != 1) {
            throw new BusinessException(50004, "仓库不存在或已停用");
        }
    }

    private void validateDeliveryTimeSlot(String deliveryTimeSlot) {
        if (!StringUtils.hasText(deliveryTimeSlot)
            || !DELIVERY_TIME_SLOT_PATTERN.matcher(deliveryTimeSlot.trim()).matches()) {
            throw new BusinessException(50022, "配送时段无效，请从系统提供的时段中选择");
        }
    }

    private Map<Long, String> buildWaveSummaryMap(List<SoOrder> orders) {
        if (orders.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> orderIds = orders.stream().map(SoOrder::getId).toList();
        List<SoOrderItem> items = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .in(SoOrderItem::getSoOrderId, orderIds)
                .isNotNull(SoOrderItem::getWaveId)
                .orderByAsc(SoOrderItem::getId)
        );
        if (items.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, WaveBatch> waveMap = waveBatchMapper.selectBatchIds(
            items.stream().map(SoOrderItem::getWaveId).filter(Objects::nonNull).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(WaveBatch::getId, wave -> wave));

        Map<Long, List<String>> orderWaveNames = new HashMap<>();
        for (SoOrderItem item : items) {
            WaveBatch wave = waveMap.get(item.getWaveId());
            if (wave == null) {
                continue;
            }
            orderWaveNames.computeIfAbsent(item.getSoOrderId(), key -> new java.util.ArrayList<>()).add(wave.getWaveNo());
        }
        return orderWaveNames.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().distinct().collect(Collectors.joining(" / "))
            ));
    }

    private List<OrderItemVO> buildOrderItems(Long orderId) {
        List<SoOrderItem> items = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getSoOrderId, orderId)
                .orderByAsc(SoOrderItem::getId)
        );
        if (items.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ProdProduct> productMap = prodProductMapper.selectBatchIds(
            items.stream().map(SoOrderItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, item -> item));

        return items.stream().map(item -> {
            ProdProduct product = productMap.get(item.getProductId());
            return new OrderItemVO(
                item.getId(),
                item.getProductId(),
                product == null ? "" : product.getProductName(),
                product == null ? "" : product.getUnit(),
                item.getOrderQty(),
                item.getPickedQty(),
                item.getShippedQty(),
                item.getUnitPrice(),
                item.getAmount()
            );
        }).toList();
    }

    private Map<Long, ProdProduct> validateItemList(List<OrderItemSaveDTO> itemList) {
        if (itemList == null || itemList.isEmpty()) {
            throw new BusinessException(50008, "订单明细不能为空");
        }
        Set<Long> productIdSet = new java.util.HashSet<>();
        Set<Long> productIds = new java.util.HashSet<>();
        for (OrderItemSaveDTO item : itemList) {
            if (item.getProductId() == null) {
                throw new BusinessException(50008, "订单明细商品不能为空");
            }
            if (!productIdSet.add(item.getProductId())) {
                throw new BusinessException(50012, "同一订单内不允许重复选择同一商品");
            }
            productIds.add(item.getProductId());
        }

        Map<Long, ProdProduct> productMap = prodProductMapper.selectBatchIds(productIds).stream()
            .collect(Collectors.toMap(ProdProduct::getId, product -> product));
        for (OrderItemSaveDTO item : itemList) {
            ProdProduct product = productMap.get(item.getProductId());
            if (product == null || product.getStatus() == null || product.getStatus() != 1) {
                throw new BusinessException(50009, "订单明细商品不存在或已下架");
            }
            if (item.getOrderQty() == null || item.getOrderQty().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException(50010, "订单明细数量必须大于0");
            }
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(50011, "订单明细单价不能小于0");
            }
        }
        return productMap;
    }

    private void saveOrderItems(Long orderId, List<OrderItemSaveDTO> itemList) {
        if (orderId == null || itemList == null) {
            return;
        }
        Map<Long, SoOrderItem> existingItemMap = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getSoOrderId, orderId)
        ).stream().collect(Collectors.toMap(SoOrderItem::getProductId, item -> item, (left, right) -> left));
        soOrderItemMapper.delete(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getSoOrderId, orderId)
        );
        for (OrderItemSaveDTO item : itemList) {
            SoOrderItem existingItem = existingItemMap.get(item.getProductId());
            SoOrderItem entity = new SoOrderItem();
            entity.setSoOrderId(orderId);
            entity.setProductId(item.getProductId());
            entity.setWaveId(existingItem == null ? null : existingItem.getWaveId());
            entity.setOrderQty(item.getOrderQty());
            entity.setPickedQty(existingItem == null ? BigDecimal.ZERO : existingItem.getPickedQty());
            entity.setShippedQty(existingItem == null ? BigDecimal.ZERO : existingItem.getShippedQty());
            entity.setUnitPrice(item.getUnitPrice());
            entity.setAmount(item.getUnitPrice().multiply(item.getOrderQty()));
            soOrderItemMapper.insert(entity);
        }
    }

    private void applyCreateChanges(
        SoOrder order,
        String sourceType,
        Long customerId,
        Long warehouseId,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String deliveryTimeSlot,
        List<OrderItemSaveDTO> itemList,
        String remark,
        String initialStatus
    ) {
        BigDecimal totalAmount = itemList.stream()
            .map(item -> item.getUnitPrice().multiply(item.getOrderQty()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalQty = itemList.stream()
            .map(OrderItemSaveDTO::getOrderQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setOrderNo(generateOrderNo());
        order.setSourceType(sourceType);
        order.setCustomerId(customerId);
        order.setWarehouseId(warehouseId);
        order.setWaveId(null);
        order.setReceiverName(receiverName.trim());
        order.setReceiverPhone(StringUtils.hasText(receiverPhone) ? receiverPhone.trim() : null);
        order.setDeliveryAddress(StringUtils.hasText(deliveryAddress) ? deliveryAddress.trim() : null);
        order.setDeliveryTimeSlot(StringUtils.hasText(deliveryTimeSlot) ? deliveryTimeSlot.trim() : null);
        order.setPriorityLevel(2);
        order.setStatus(StringUtils.hasText(initialStatus) ? initialStatus : "PENDING");
        order.setTotalAmount(totalAmount);
        order.setTotalQty(totalQty);
        order.setLockStatus(0);
        order.setExceptionFlag(0);
        order.setRemark(StringUtils.hasText(remark) ? remark.trim() : null);
    }

    private void applyUpdateChanges(SoOrder order, OrderSaveDTO dto) {
        BigDecimal totalAmount = dto.getItemList().stream()
            .map(item -> item.getUnitPrice().multiply(item.getOrderQty()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalQty = dto.getItemList().stream()
            .map(OrderItemSaveDTO::getOrderQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setWarehouseId(dto.getWarehouseId());
        order.setReceiverName(dto.getReceiverName().trim());
        order.setReceiverPhone(StringUtils.hasText(dto.getReceiverPhone()) ? dto.getReceiverPhone().trim() : null);
        order.setDeliveryAddress(StringUtils.hasText(dto.getDeliveryAddress()) ? dto.getDeliveryAddress().trim() : null);
        order.setDeliveryTimeSlot(StringUtils.hasText(dto.getDeliveryTimeSlot()) ? dto.getDeliveryTimeSlot().trim() : null);
        order.setTotalAmount(totalAmount);
        order.setTotalQty(totalQty);
        order.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null);
    }

    private void lockOrderInventory(
        SoOrder order,
        List<OrderItemSaveDTO> itemList,
        Map<Long, ProdProduct> productMap,
        String remark
    ) {
        if (order == null || order.getId() == null || itemList == null || itemList.isEmpty()) {
            return;
        }
        Long operatorId = resolveOperatorId();
        LocalDateTime now = LocalDateTime.now();

        for (OrderItemSaveDTO item : itemList) {
            List<InvStock> stocks = invStockMapper.selectList(
                Wrappers.<InvStock>lambdaQuery()
                    .eq(InvStock::getWarehouseId, order.getWarehouseId())
                    .eq(InvStock::getProductId, item.getProductId())
                    .orderByDesc(InvStock::getQtyAvailable)
                    .orderByAsc(InvStock::getId)
            );

            BigDecimal requiredQty = safe(item.getOrderQty());
            BigDecimal totalAvailable = stocks.stream()
                .map(stock -> safe(stock.getQtyAvailable()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (totalAvailable.compareTo(requiredQty) < 0) {
                ProdProduct product = productMap.get(item.getProductId());
                String productName = product == null ? "未知商品" : product.getProductName();
                throw new BusinessException(
                    50025,
                    "商品「" + productName + "」库存不足，当前可用 "
                        + formatQuantity(totalAvailable)
                        + "，订单需要 "
                        + formatQuantity(requiredQty)
                );
            }

            BigDecimal remaining = requiredQty;
            for (InvStock stock : stocks) {
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }
                remaining = lockStockFromOneRow(order, stock.getId(), remaining, operatorId, now, remark);
            }

            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                ProdProduct product = productMap.get(item.getProductId());
                String productName = product == null ? "未知商品" : product.getProductName();
                throw new BusinessException(
                    50025,
                    "商品「" + productName + "」库存已被其他订单占用，当前库存不足，请刷新后重试"
                );
            }
        }

        order.setLockStatus(1);
        updateById(order);
    }

    private BigDecimal lockStockFromOneRow(
        SoOrder order,
        Long stockId,
        BigDecimal remaining,
        Long operatorId,
        LocalDateTime operateTime,
        String remark
    ) {
        BigDecimal currentRemaining = remaining;
        for (int attempt = 0; attempt < 3 && currentRemaining.compareTo(BigDecimal.ZERO) > 0; attempt++) {
            InvStock latestStock = invStockMapper.selectById(stockId);
            if (latestStock == null) {
                break;
            }
            BigDecimal available = safe(latestStock.getQtyAvailable());
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal lockQty = min(currentRemaining, available);
            int updatedRows = invStockMapper.update(
                null,
                Wrappers.<InvStock>lambdaUpdate()
                    .eq(InvStock::getId, latestStock.getId())
                    .ge(InvStock::getQtyAvailable, lockQty)
                    .setSql("qty_locked = qty_locked + " + decimalSql(lockQty)
                        + ", qty_available = qty_available - " + decimalSql(lockQty)
                        + ", update_time = NOW()")
            );
            if (updatedRows <= 0) {
                continue;
            }
            InvStock updatedStock = invStockMapper.selectById(latestStock.getId());
            BigDecimal afterLocked = updatedStock == null
                ? safe(latestStock.getQtyLocked()).add(lockQty)
                : safe(updatedStock.getQtyLocked());
            insertLockRecord(
                updatedStock == null ? latestStock : updatedStock,
                order.getOrderNo(),
                afterLocked.subtract(lockQty),
                lockQty,
                afterLocked,
                operatorId,
                operateTime,
                remark
            );
            currentRemaining = currentRemaining.subtract(lockQty);
        }
        return currentRemaining;
    }

    private void insertLockRecord(
        InvStock stock,
        String orderNo,
        BigDecimal beforeLocked,
        BigDecimal lockQty,
        BigDecimal afterLocked,
        Long operatorId,
        LocalDateTime operateTime,
        String remark
    ) {
        InvStockRecord record = new InvStockRecord();
        record.setRecordNo(buildInventoryRecordNo(stock.getId()));
        record.setWarehouseId(stock.getWarehouseId());
        record.setLocationId(stock.getLocationId());
        record.setProductId(stock.getProductId());
        record.setBizType("LOCK");
        record.setBizNo(orderNo);
        record.setChangeType("LOCK");
        record.setQtyBefore(beforeLocked);
        record.setQtyChange(lockQty);
        record.setQtyAfter(afterLocked);
        record.setOperatorId(operatorId);
        record.setOperateTime(operateTime);
        record.setRemark(remark);
        invStockRecordMapper.insert(record);
    }

    private void unlockOrderInventory(SoOrder order, String remark) {
        if (order == null || !StringUtils.hasText(order.getOrderNo())) {
            return;
        }
        List<InvStockRecord> records = invStockRecordMapper.selectList(
            Wrappers.<InvStockRecord>lambdaQuery()
                .eq(InvStockRecord::getBizNo, order.getOrderNo())
                .in(InvStockRecord::getBizType, Set.of("LOCK", "UNLOCK"))
                .orderByAsc(InvStockRecord::getId)
        );
        if (records.isEmpty()) {
            order.setLockStatus(0);
            updateById(order);
            return;
        }

        Map<String, BigDecimal> lockedMap = new LinkedHashMap<>();
        for (InvStockRecord record : records) {
            String key = buildStockKey(record.getWarehouseId(), record.getLocationId(), record.getProductId());
            BigDecimal delta = safe(record.getQtyChange());
            lockedMap.put(key, safe(lockedMap.get(key)).add(delta));
        }

        Long operatorId = resolveOperatorId();
        LocalDateTime now = LocalDateTime.now();
        for (Map.Entry<String, BigDecimal> entry : lockedMap.entrySet()) {
            BigDecimal remainingLocked = safe(entry.getValue());
            if (remainingLocked.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            StockKey stockKey = parseStockKey(entry.getKey());
            InvStock stock = invStockMapper.selectOne(
                Wrappers.<InvStock>lambdaQuery()
                    .eq(InvStock::getWarehouseId, stockKey.warehouseId())
                    .eq(InvStock::getLocationId, stockKey.locationId())
                    .eq(InvStock::getProductId, stockKey.productId())
                    .last("LIMIT 1")
            );
            if (stock == null) {
                continue;
            }
            BigDecimal beforeLocked = safe(stock.getQtyLocked());
            BigDecimal unlockQty = min(remainingLocked, beforeLocked);
            if (unlockQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            stock.setQtyLocked(beforeLocked.subtract(unlockQty));
            stock.setQtyAvailable(safe(stock.getQtyAvailable()).add(unlockQty));
            invStockMapper.updateById(stock);

            InvStockRecord record = new InvStockRecord();
            record.setRecordNo(buildInventoryRecordNo(stock.getId()));
            record.setWarehouseId(stock.getWarehouseId());
            record.setLocationId(stock.getLocationId());
            record.setProductId(stock.getProductId());
            record.setBizType("UNLOCK");
            record.setBizNo(order.getOrderNo());
            record.setChangeType("UNLOCK");
            record.setQtyBefore(beforeLocked);
            record.setQtyChange(unlockQty.negate());
            record.setQtyAfter(stock.getQtyLocked());
            record.setOperatorId(operatorId);
            record.setOperateTime(now);
            record.setRemark(remark);
            invStockRecordMapper.insert(record);
        }

        order.setLockStatus(0);
        updateById(order);
    }

    private void cancelOrder(SoOrder order, String inventoryRemark, String orderRemark) {
        unlockOrderInventory(order, inventoryRemark);
        order.setStatus("CANCELLED");
        order.setLockStatus(0);
        order.setRemark(appendRemark(order.getRemark(), orderRemark));
        updateById(order);
    }

    private boolean isPaymentExpired(SoOrder order, LocalDateTime now) {
        return order.getCreateTime() != null
            && !order.getCreateTime().plusMinutes(PAYMENT_TIMEOUT_MINUTES).isAfter(now);
    }

    private String appendRemark(String remark, String nextRemark) {
        if (!StringUtils.hasText(nextRemark)) {
            return remark;
        }
        if (!StringUtils.hasText(remark)) {
            return nextRemark;
        }
        if (remark.contains(nextRemark)) {
            return remark;
        }
        return remark + "；" + nextRemark;
    }

    private String buildStockKey(Long warehouseId, Long locationId, Long productId) {
        return warehouseId + ":" + locationId + ":" + productId;
    }

    private StockKey parseStockKey(String stockKey) {
        String[] parts = stockKey.split(":");
        return new StockKey(Long.parseLong(parts[0]), Long.parseLong(parts[1]), Long.parseLong(parts[2]));
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal min(BigDecimal left, BigDecimal right) {
        return left.compareTo(right) <= 0 ? left : right;
    }

    private Long resolveOperatorId() {
        return LoginUserContextHolder.get() == null ? null : LoginUserContextHolder.get().getUserId();
    }

    private String formatQuantity(BigDecimal value) {
        return safe(value).stripTrailingZeros().toPlainString();
    }

    private String decimalSql(BigDecimal value) {
        return safe(value).stripTrailingZeros().toPlainString();
    }

    private String buildInventoryRecordNo(Long stockId) {
        return "IR" + LocalDateTime.now().format(INVENTORY_RECORD_FORMATTER)
            + String.format("%03d", stockId == null ? 0L : stockId % 1000);
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private String generateOrderNo() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = "SO"
                + LocalDateTime.now().format(ORDER_NO_FORMATTER)
                + String.format("%04d", ThreadLocalRandom.current().nextInt(1000, 10000));
            long exists = count(Wrappers.<SoOrder>lambdaQuery().eq(SoOrder::getOrderNo, candidate));
            if (exists == 0) {
                return candidate;
            }
        }
        throw new BusinessException(50023, "订单号生成失败，请稍后重试");
    }

    private record StockKey(Long warehouseId, Long locationId, Long productId) {
    }
}
