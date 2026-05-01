package com.lightningwms.modules.order.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.entity.SoOrderItem;
import com.lightningwms.modules.order.mapper.SoOrderItemMapper;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import com.lightningwms.modules.order.service.OrderProgressService;
import com.lightningwms.modules.wave.entity.WaveBatch;
import com.lightningwms.modules.wave.mapper.WaveBatchMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderProgressServiceImpl implements OrderProgressService {

    private final SoOrderMapper soOrderMapper;
    private final SoOrderItemMapper soOrderItemMapper;
    private final WaveBatchMapper waveBatchMapper;

    public OrderProgressServiceImpl(
        SoOrderMapper soOrderMapper,
        SoOrderItemMapper soOrderItemMapper,
        WaveBatchMapper waveBatchMapper
    ) {
        this.soOrderMapper = soOrderMapper;
        this.soOrderItemMapper = soOrderItemMapper;
        this.waveBatchMapper = waveBatchMapper;
    }

    @Override
    public void refreshOrders(Collection<Long> orderIds) {
        Set<Long> validOrderIds = orderIds == null
            ? Collections.emptySet()
            : orderIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (validOrderIds.isEmpty()) {
            return;
        }

        List<SoOrder> orders = soOrderMapper.selectBatchIds(validOrderIds);
        if (orders.isEmpty()) {
            return;
        }

        List<SoOrderItem> items = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .in(SoOrderItem::getSoOrderId, validOrderIds)
                .orderByAsc(SoOrderItem::getId)
        );
        Map<Long, List<SoOrderItem>> itemGroup = items.stream()
            .collect(Collectors.groupingBy(SoOrderItem::getSoOrderId));
        Set<Long> waveIds = items.stream()
            .map(SoOrderItem::getWaveId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, WaveBatch> waveMap = waveIds.isEmpty()
            ? Collections.emptyMap()
            : waveBatchMapper.selectBatchIds(waveIds).stream()
                .collect(Collectors.toMap(WaveBatch::getId, wave -> wave));

        for (SoOrder order : orders) {
            if (Set.of("WAIT_PAY", "CANCELLED").contains(order.getStatus())) {
                continue;
            }
            List<SoOrderItem> orderItems = itemGroup.getOrDefault(order.getId(), Collections.emptyList());
            String nextStatus = determineStatus(order, orderItems, waveMap);
            Integer nextLockStatus = determineLockStatus(orderItems);
            if (!Objects.equals(order.getStatus(), nextStatus) || !Objects.equals(order.getLockStatus(), nextLockStatus)) {
                order.setStatus(nextStatus);
                order.setLockStatus(nextLockStatus);
                order.setUpdateTime(LocalDateTime.now());
                soOrderMapper.updateById(order);
            }
        }
    }

    @Override
    public void refreshOrdersByWave(Long waveId) {
        if (waveId == null) {
            return;
        }
        List<Long> orderIds = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
                .select(SoOrderItem::getSoOrderId)
        ).stream().map(SoOrderItem::getSoOrderId).distinct().toList();
        refreshOrders(orderIds);
    }

    private String determineStatus(SoOrder order, List<SoOrderItem> items, Map<Long, WaveBatch> waveMap) {
        if (items.isEmpty()) {
            return "PENDING";
        }

        boolean anyAssigned = items.stream().anyMatch(item -> item.getWaveId() != null);
        boolean allPicked = items.stream().allMatch(item -> safe(item.getPickedQty()).compareTo(safe(item.getOrderQty())) >= 0);
        boolean allShipped = items.stream().allMatch(item -> safe(item.getShippedQty()).compareTo(safe(item.getOrderQty())) >= 0);
        boolean anyPicked = items.stream().anyMatch(item -> safe(item.getPickedQty()).compareTo(BigDecimal.ZERO) > 0);
        if ("FINISHED".equals(order.getStatus())) {
            return "FINISHED";
        }
        if (allShipped && order.getDeliveryStartTime() != null) {
            return "WAIT_OUTBOUND";
        }
        if (anyAssigned || anyPicked || allPicked || allShipped) {
            return "PICKING";
        }
        return "PENDING";
    }

    private Integer determineLockStatus(List<SoOrderItem> items) {
        if (items.isEmpty()) {
            return 0;
        }
        boolean allShipped = items.stream().allMatch(item -> safe(item.getShippedQty()).compareTo(safe(item.getOrderQty())) >= 0);
        return allShipped ? 0 : 1;
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
