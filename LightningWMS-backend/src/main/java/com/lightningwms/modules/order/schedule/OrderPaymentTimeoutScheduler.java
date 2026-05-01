package com.lightningwms.modules.order.schedule;

import com.lightningwms.modules.order.service.SalesOrderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderPaymentTimeoutScheduler {

    private final SalesOrderService salesOrderService;

    public OrderPaymentTimeoutScheduler(SalesOrderService salesOrderService) {
        this.salesOrderService = salesOrderService;
    }

    @Scheduled(cron = "*/10 * * * * *", zone = "Asia/Hong_Kong")
    public void cancelExpiredWaitingPaymentOrders() {
        salesOrderService.cancelExpiredWaitingPaymentOrders();
    }
}
