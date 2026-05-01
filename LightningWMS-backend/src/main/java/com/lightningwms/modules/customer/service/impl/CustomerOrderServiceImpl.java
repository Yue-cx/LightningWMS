package com.lightningwms.modules.customer.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.customer.dto.CustomerOrderCreateRequest;
import com.lightningwms.modules.customer.entity.CustUserAddress;
import com.lightningwms.modules.customer.service.CustomerAddressService;
import com.lightningwms.modules.customer.service.CustomerCartService;
import com.lightningwms.modules.customer.service.CustomerOrderService;
import com.lightningwms.modules.customer.vo.CustomerAddressVO;
import com.lightningwms.modules.customer.vo.CustomerCartItemVO;
import com.lightningwms.modules.customer.vo.CustomerCartSummaryVO;
import com.lightningwms.modules.customer.vo.CustomerCheckoutVO;
import com.lightningwms.modules.customer.vo.CustomerDeliverySlotVO;
import com.lightningwms.modules.customer.vo.CustomerOrderDetailVO;
import com.lightningwms.modules.customer.vo.CustomerOrderItemVO;
import com.lightningwms.modules.customer.vo.CustomerOrderListVO;
import com.lightningwms.modules.customer.vo.CustomerOrderStatusSummaryVO;
import com.lightningwms.modules.customer.vo.CustomerOrderSubmitVO;
import com.lightningwms.modules.order.dto.OrderItemSaveDTO;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.entity.SoOrderItem;
import com.lightningwms.modules.order.mapper.SoOrderItemMapper;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import com.lightningwms.modules.order.service.SalesOrderService;
import com.lightningwms.modules.outbound.entity.OutPickTask;
import com.lightningwms.modules.outbound.mapper.OutPickTaskMapper;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.warehouse.entity.WhWarehouse;
import com.lightningwms.modules.warehouse.mapper.WhWarehouseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CustomerOrderServiceImpl implements CustomerOrderService {

    private static final String IMMEDIATE_DELIVERY_VALUE = "IMMEDIATE";
    private static final int PAYMENT_TIMEOUT_MINUTES = 10;

    private final CustomerCartService customerCartService;
    private final CustomerAddressService customerAddressService;
    private final SalesOrderService salesOrderService;
    private final SoOrderMapper soOrderMapper;
    private final SoOrderItemMapper soOrderItemMapper;
    private final OutPickTaskMapper outPickTaskMapper;
    private final ProdProductMapper prodProductMapper;
    private final WhWarehouseMapper whWarehouseMapper;

    public CustomerOrderServiceImpl(
        CustomerCartService customerCartService,
        CustomerAddressService customerAddressService,
        SalesOrderService salesOrderService,
        SoOrderMapper soOrderMapper,
        SoOrderItemMapper soOrderItemMapper,
        OutPickTaskMapper outPickTaskMapper,
        ProdProductMapper prodProductMapper,
        WhWarehouseMapper whWarehouseMapper
    ) {
        this.customerCartService = customerCartService;
        this.customerAddressService = customerAddressService;
        this.salesOrderService = salesOrderService;
        this.soOrderMapper = soOrderMapper;
        this.soOrderItemMapper = soOrderItemMapper;
        this.outPickTaskMapper = outPickTaskMapper;
        this.prodProductMapper = prodProductMapper;
        this.whWarehouseMapper = whWarehouseMapper;
    }

    @Override
    public CustomerCheckoutVO getCheckout(Long userId, Long warehouseId) {
        WhWarehouse warehouse = resolveWarehouse(warehouseId);
        CustomerCartSummaryVO cartSummary = customerCartService.getCartSummary(userId, warehouse.getId());
        List<CustomerAddressVO> addressList = customerAddressService.listAddresses(userId);
        List<CustomerDeliverySlotVO> deliveryTimeSlots = buildDeliverySlotOptions(LocalDateTime.now());
        String defaultSlot = deliveryTimeSlots.isEmpty() ? null : deliveryTimeSlots.get(0).getValue();
        return new CustomerCheckoutVO(
            warehouse.getId(),
            warehouse.getWarehouseName(),
            cartSummary,
            addressList,
            defaultSlot,
            deliveryTimeSlots
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerOrderSubmitVO submitOrder(Long userId, CustomerOrderCreateRequest request) {
        WhWarehouse warehouse = resolveWarehouse(request.getWarehouseId());
        CustomerCartSummaryVO cartSummary = customerCartService.getCartSummary(userId, warehouse.getId());
        if (cartSummary.getItems() == null || cartSummary.getItems().isEmpty()) {
            throw new BusinessException(13021, "购物车为空，请先添加商品");
        }
        CustUserAddress address = customerAddressService.requireAddressEntity(userId, request.getAddressId());

        List<OrderItemSaveDTO> itemList = cartSummary.getItems().stream().map(item -> {
            OrderItemSaveDTO dto = new OrderItemSaveDTO();
            dto.setProductId(item.getProductId());
            dto.setOrderQty(item.getQuantity());
            dto.setUnitPrice(item.getSalePrice());
            return dto;
        }).toList();

        Long orderId = salesOrderService.createCustomerOrder(
            userId,
            warehouse.getId(),
            address.getReceiverName(),
            address.getReceiverPhone(),
            address.getAddress(),
            resolveSubmitDeliveryTimeSlot(request.getDeliveryTimeSlot()),
            itemList,
            request.getRemark()
        );
        customerCartService.clearCart(userId);
        SoOrder order = soOrderMapper.selectById(orderId);
        return new CustomerOrderSubmitVO(
            orderId,
            order == null ? null : order.getOrderNo(),
            order == null ? "WAIT_PAY" : order.getStatus(),
            order == null ? "待支付" : translateStatus(order.getStatus()),
            resolvePaymentExpiresAt(order),
            resolvePaymentRemainingSeconds(order, LocalDateTime.now())
        );
    }

    @Override
    public void payOrder(Long userId, Long orderId) {
        SoOrder order = requireOrder(userId, orderId);
        salesOrderService.payWaitingCustomerOrder(order.getId());
    }

    @Override
    public void cancelOrder(Long userId, Long orderId) {
        SoOrder order = requireOrder(userId, orderId);
        salesOrderService.cancelWaitingCustomerOrder(order.getId());
    }

    @Override
    public PageResponse<CustomerOrderListVO> pageOrders(Long userId, long current, long size, String status) {
        salesOrderService.cancelExpiredWaitingPaymentOrders();
        Page<SoOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<SoOrder> wrapper = Wrappers.<SoOrder>lambdaQuery()
            .eq(SoOrder::getCustomerId, userId);
        appendCustomerStatusCondition(wrapper, status);
        wrapper.orderByDesc(SoOrder::getCreateTime)
            .orderByDesc(SoOrder::getId);
        Page<SoOrder> result = soOrderMapper.selectPage(
            page,
            wrapper
        );
        Map<Long, String> itemSummaryMap = buildItemSummaryMap(result.getRecords());
        LocalDateTime now = LocalDateTime.now();
        List<CustomerOrderListVO> records = result.getRecords().stream().map(order -> new CustomerOrderListVO(
            order.getId(),
            order.getOrderNo(),
            order.getStatus(),
            translateStatus(order.getStatus()),
            order.getDeliveryTimeSlot(),
            order.getTotalAmount(),
            order.getTotalQty(),
            itemSummaryMap.getOrDefault(order.getId(), ""),
            order.getCreateTime(),
            resolvePaymentExpiresAt(order),
            resolvePaymentRemainingSeconds(order, now)
        )).toList();
        return new PageResponse<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    private void appendCustomerStatusCondition(LambdaQueryWrapper<SoOrder> wrapper, String status) {
        if (!StringUtils.hasText(status)) {
            return;
        }
        String normalizedStatus = status.trim();
        if ("PICKING".equals(normalizedStatus)) {
            wrapper.in(SoOrder::getStatus, Set.of("ALLOCATED", "PICKING"));
            return;
        }
        wrapper.eq(SoOrder::getStatus, normalizedStatus);
    }

    @Override
    public CustomerOrderDetailVO getOrderDetail(Long userId, Long orderId) {
        salesOrderService.cancelExpiredWaitingPaymentOrders();
        SoOrder order = requireOrder(userId, orderId);
        List<CustomerOrderItemVO> itemList = buildOrderItemVOList(List.of(order.getId())).getOrDefault(order.getId(), List.of());
        LocalDateTime pickTime = resolveOrderPickTime(order);
        LocalDateTime now = LocalDateTime.now();
        return new CustomerOrderDetailVO(
            order.getId(),
            order.getOrderNo(),
            order.getStatus(),
            translateStatus(order.getStatus()),
            order.getReceiverName(),
            order.getReceiverPhone(),
            order.getDeliveryAddress(),
            order.getDeliveryTimeSlot(),
            order.getTotalAmount(),
            order.getTotalQty(),
            order.getCreateTime(),
            pickTime,
            resolveDeliveredTime(order),
            resolvePaymentExpiresAt(order),
            resolvePaymentRemainingSeconds(order, now),
            order.getRemark(),
            itemList
        );
    }

    @Override
    public CustomerOrderStatusSummaryVO getOrderStatusSummary(Long userId) {
        salesOrderService.cancelExpiredWaitingPaymentOrders();
        List<SoOrder> orders = soOrderMapper.selectList(
            Wrappers.<SoOrder>lambdaQuery()
                .eq(SoOrder::getCustomerId, userId)
        );
        long waitPayCount = orders.stream().filter(order -> "WAIT_PAY".equals(order.getStatus())).count();
        long pendingCount = orders.stream().filter(order -> "PENDING".equals(order.getStatus())).count();
        long processingCount = orders.stream()
            .filter(order -> Set.of("ALLOCATED", "PICKING").contains(order.getStatus()))
            .count();
        long waitOutboundCount = orders.stream().filter(order -> "WAIT_OUTBOUND".equals(order.getStatus())).count();
        long finishedCount = orders.stream().filter(order -> "FINISHED".equals(order.getStatus())).count();
        return new CustomerOrderStatusSummaryVO(waitPayCount, pendingCount, processingCount, waitOutboundCount, finishedCount);
    }

    private SoOrder requireOrder(Long userId, Long orderId) {
        SoOrder order = soOrderMapper.selectOne(
            Wrappers.<SoOrder>lambdaQuery()
                .eq(SoOrder::getId, orderId)
                .eq(SoOrder::getCustomerId, userId)
                .last("LIMIT 1")
        );
        if (order == null) {
            throw new BusinessException(13022, "订单不存在");
        }
        return order;
    }

    private LocalDateTime resolveOrderPickTime(SoOrder order) {
        Set<Long> waveIds = new HashSet<>();
        if (order.getWaveId() != null) {
            waveIds.add(order.getWaveId());
        }
        List<SoOrderItem> orderItems = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getSoOrderId, order.getId())
        );
        orderItems.stream()
            .map(SoOrderItem::getWaveId)
            .filter(java.util.Objects::nonNull)
            .forEach(waveIds::add);
        if (waveIds.isEmpty()) {
            return null;
        }
        List<OutPickTask> tasks = outPickTaskMapper.selectList(
            Wrappers.<OutPickTask>lambdaQuery()
                .in(OutPickTask::getWaveId, waveIds)
                .orderByAsc(OutPickTask::getId)
        );
        if (tasks.isEmpty() || tasks.stream().anyMatch(task -> task.getFinishTime() == null)) {
            return null;
        }
        return tasks.stream()
            .map(OutPickTask::getFinishTime)
            .max(LocalDateTime::compareTo)
            .orElse(null);
    }

    private LocalDateTime resolveDeliveredTime(SoOrder order) {
        if (!"FINISHED".equals(order.getStatus())) {
            return null;
        }
        return order.getDeliveredTime() != null ? order.getDeliveredTime() : order.getUpdateTime();
    }

    private WhWarehouse resolveWarehouse(Long warehouseId) {
        if (warehouseId != null) {
            WhWarehouse selectedWarehouse = whWarehouseMapper.selectOne(
                Wrappers.<WhWarehouse>lambdaQuery()
                    .eq(WhWarehouse::getId, warehouseId)
                    .eq(WhWarehouse::getStatus, 1)
                    .last("LIMIT 1")
            );
            if (selectedWarehouse == null) {
                throw new BusinessException(13023, "所选仓库不可用，请重新选择");
            }
            return selectedWarehouse;
        }
        WhWarehouse warehouse = whWarehouseMapper.selectOne(
            Wrappers.<WhWarehouse>lambdaQuery()
                .eq(WhWarehouse::getStatus, 1)
                .orderByAsc(WhWarehouse::getId)
                .last("LIMIT 1")
        );
        if (warehouse == null) {
            throw new BusinessException(13023, "当前没有可用仓库，请稍后再试");
        }
        return warehouse;
    }

    private List<CustomerDeliverySlotVO> buildDeliverySlotOptions(LocalDateTime now) {
        if (now == null) {
            return List.of();
        }
        LocalDateTime immediateStart = now.plusMinutes(10).truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime immediateEnd = immediateStart.plusMinutes(30);
        List<CustomerDeliverySlotVO> slots = new java.util.ArrayList<>();
        slots.add(new CustomerDeliverySlotVO(
            IMMEDIATE_DELIVERY_VALUE,
            "立即送出（" + formatTimeRange(immediateStart, immediateEnd) + "）"
        ));

        LocalDateTime slotCursor = alignToNextHalfHour(now);
        LocalDateTime endLimit = now.toLocalDate().plusDays(2).atStartOfDay();
        while (slotCursor.isBefore(endLimit)) {
            LocalDateTime slotEnd = slotCursor.plusMinutes(30);
            String value = formatSlotValue(slotCursor, slotEnd);
            if (slots.stream().noneMatch(item -> value.equals(item.getValue()))) {
                slots.add(new CustomerDeliverySlotVO(value, formatSlotLabel(slotCursor, slotEnd)));
            }
            slotCursor = slotCursor.plusMinutes(30);
        }
        return slots;
    }

    private String resolveSubmitDeliveryTimeSlot(String deliveryTimeSlot) {
        if (!IMMEDIATE_DELIVERY_VALUE.equals(deliveryTimeSlot)) {
            return deliveryTimeSlot;
        }
        LocalDateTime immediateStart = LocalDateTime.now().plusMinutes(10).truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime immediateEnd = immediateStart.plusMinutes(30);
        return formatTimeRange(immediateStart, immediateEnd);
    }

    private LocalDateTime alignToNextHalfHour(LocalDateTime time) {
        LocalDateTime truncated = time.truncatedTo(ChronoUnit.MINUTES);
        int minute = truncated.getMinute();
        if (minute == 0 || minute == 30) {
            return truncated;
        }
        if (minute < 30) {
            return truncated.withMinute(30);
        }
        return truncated.plusHours(1).withMinute(0);
    }

    private String formatSlotValue(LocalDateTime start, LocalDateTime end) {
        return formatSlotPrefix(start.toLocalDate()) + start.toLocalTime().toString().substring(0, 5) + "-" + end.toLocalTime().toString().substring(0, 5);
    }

    private String formatTimeRange(LocalDateTime start, LocalDateTime end) {
        return start.toLocalTime().toString().substring(0, 5) + "-" + end.toLocalTime().toString().substring(0, 5);
    }

    private String formatSlotLabel(LocalDateTime start, LocalDateTime end) {
        return formatSlotPrefix(start.toLocalDate()) + start.toLocalTime().toString().substring(0, 5) + " - " + end.toLocalTime().toString().substring(0, 5);
    }

    private String formatSlotPrefix(LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.isEqual(today)) {
            return "今日 ";
        }
        if (date.isEqual(today.plusDays(1))) {
            return "明日 ";
        }
        return "";
    }

    private Map<Long, String> buildItemSummaryMap(List<SoOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, List<CustomerOrderItemVO>> orderItems = buildOrderItemVOList(
            orders.stream().map(SoOrder::getId).toList()
        );
        Map<Long, String> summaryMap = new HashMap<>();
        for (Map.Entry<Long, List<CustomerOrderItemVO>> entry : orderItems.entrySet()) {
            List<String> names = entry.getValue().stream()
                .map(CustomerOrderItemVO::getProductName)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
            if (names.isEmpty()) {
                summaryMap.put(entry.getKey(), "");
                continue;
            }
            String summary = names.stream().limit(2).collect(Collectors.joining("、"));
            if (names.size() > 2) {
                summary = summary + " 等" + names.size() + "件商品";
            }
            summaryMap.put(entry.getKey(), summary);
        }
        return summaryMap;
    }

    private Map<Long, List<CustomerOrderItemVO>> buildOrderItemVOList(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SoOrderItem> orderItems = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .in(SoOrderItem::getSoOrderId, orderIds)
                .orderByAsc(SoOrderItem::getId)
        );
        if (orderItems.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, ProdProduct> productMap = prodProductMapper.selectBatchIds(
            orderItems.stream().map(SoOrderItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, Function.identity()));
        return orderItems.stream().collect(Collectors.groupingBy(
            SoOrderItem::getSoOrderId,
            Collectors.mapping(item -> {
                ProdProduct product = productMap.get(item.getProductId());
                return new CustomerOrderItemVO(
                    item.getProductId(),
                    product == null ? "" : product.getProductName(),
                    product == null ? "" : product.getImageUrl(),
                    product == null ? "" : product.getSpec(),
                    product == null ? "" : product.getUnit(),
                    item.getOrderQty(),
                    item.getUnitPrice(),
                    item.getAmount()
                );
            }, Collectors.toList())
        ));
    }

    private String translateStatus(String status) {
        if ("WAIT_PAY".equals(status)) {
            return "待支付";
        }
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
        if ("CANCELLED".equals(status)) {
            return "已取消";
        }
        return "已下单";
    }

    private LocalDateTime resolvePaymentExpiresAt(SoOrder order) {
        if (order == null || !"WAIT_PAY".equals(order.getStatus()) || order.getCreateTime() == null) {
            return null;
        }
        return order.getCreateTime().plusMinutes(PAYMENT_TIMEOUT_MINUTES);
    }

    private long resolvePaymentRemainingSeconds(SoOrder order, LocalDateTime now) {
        LocalDateTime expiresAt = resolvePaymentExpiresAt(order);
        if (expiresAt == null || now == null) {
            return 0L;
        }
        long seconds = Duration.between(now, expiresAt).getSeconds();
        return Math.max(seconds, 0L);
    }
}
