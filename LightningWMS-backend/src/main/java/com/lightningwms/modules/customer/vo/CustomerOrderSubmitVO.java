package com.lightningwms.modules.customer.vo;

import java.time.LocalDateTime;

public class CustomerOrderSubmitVO {

    private Long orderId;
    private String orderNo;
    private String status;
    private String statusText;
    private LocalDateTime paymentExpiresAt;
    private long paymentRemainingSeconds;

    public CustomerOrderSubmitVO() {
    }

    public CustomerOrderSubmitVO(Long orderId, String orderNo) {
        this.orderId = orderId;
        this.orderNo = orderNo;
    }

    public CustomerOrderSubmitVO(
        Long orderId,
        String orderNo,
        String status,
        String statusText,
        LocalDateTime paymentExpiresAt,
        long paymentRemainingSeconds
    ) {
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.status = status;
        this.statusText = statusText;
        this.paymentExpiresAt = paymentExpiresAt;
        this.paymentRemainingSeconds = paymentRemainingSeconds;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public LocalDateTime getPaymentExpiresAt() {
        return paymentExpiresAt;
    }

    public void setPaymentExpiresAt(LocalDateTime paymentExpiresAt) {
        this.paymentExpiresAt = paymentExpiresAt;
    }

    public long getPaymentRemainingSeconds() {
        return paymentRemainingSeconds;
    }

    public void setPaymentRemainingSeconds(long paymentRemainingSeconds) {
        this.paymentRemainingSeconds = paymentRemainingSeconds;
    }
}
