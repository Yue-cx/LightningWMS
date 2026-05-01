package com.lightningwms.modules.order.schedule;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.entity.SoOrderItem;
import com.lightningwms.modules.order.mapper.SoOrderItemMapper;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderDeliveryAutoCompleteScheduler {

    private static final int DEFAULT_DELIVERY_MINUTES = 15;

    private final SoOrderMapper soOrderMapper;
    private final SoOrderItemMapper soOrderItemMapper;

    public OrderDeliveryAutoCompleteScheduler(SoOrderMapper soOrderMapper, SoOrderItemMapper soOrderItemMapper) {
        this.soOrderMapper = soOrderMapper;
        this.soOrderItemMapper = soOrderItemMapper;
    }

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Hong_Kong")
    @Transactional(rollbackFor = Exception.class)
    public void autoCompleteDeliveredOrders() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(DEFAULT_DELIVERY_MINUTES);
        List<SoOrder> orders = soOrderMapper.selectList(
            Wrappers.<SoOrder>lambdaQuery()
                .eq(SoOrder::getStatus, "WAIT_OUTBOUND")
                .isNotNull(SoOrder::getDeliveryStartTime)
                .le(SoOrder::getDeliveryStartTime, cutoffTime)
                .orderByAsc(SoOrder::getDeliveryStartTime)
                .orderByAsc(SoOrder::getId)
                .last("LIMIT 100")
        );
        if (orders.isEmpty()) {
            return;
        }

        LocalDateTime deliveredTime = LocalDateTime.now();
        for (SoOrder order : orders) {
            markItemsAsDelivered(order.getId());
            order.setStatus("FINISHED");
            order.setLockStatus(0);
            order.setDeliveredTime(deliveredTime);
            order.setRemark(appendAutoCompleteRemark(order.getRemark()));
            soOrderMapper.updateById(order);
        }
    }

    private void markItemsAsDelivered(Long orderId) {
        List<SoOrderItem> items = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getSoOrderId, orderId)
                .orderByAsc(SoOrderItem::getId)
        );
        for (SoOrderItem item : items) {
            BigDecimal orderQty = safe(item.getOrderQty());
            if (safe(item.getShippedQty()).compareTo(orderQty) >= 0) {
                continue;
            }
            item.setShippedQty(orderQty);
            soOrderItemMapper.updateById(item);
        }
    }

    private String appendAutoCompleteRemark(String remark) {
        String autoRemark = "配送中满15分钟，系统自动完成订单";
        if (remark == null || remark.isBlank()) {
            return autoRemark;
        }
        if (remark.contains(autoRemark)) {
            return remark;
        }
        return remark + "；" + autoRemark;
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
