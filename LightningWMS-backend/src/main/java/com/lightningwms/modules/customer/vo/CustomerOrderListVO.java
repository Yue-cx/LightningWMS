package com.lightningwms.modules.customer.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CustomerOrderListVO {

    private Long id;
    private String orderNo;
    private String status;
    private String statusText;
    private String deliveryTimeSlot;
    private BigDecimal totalAmount;
    private BigDecimal totalQty;
    private String itemSummary;
    private LocalDateTime createTime;
    private LocalDateTime paymentExpiresAt;
    private long paymentRemainingSeconds;

    public CustomerOrderListVO() {
    }

    public CustomerOrderListVO(
        Long id,
        String orderNo,
        String status,
        String statusText,
        String deliveryTimeSlot,
        BigDecimal totalAmount,
        BigDecimal totalQty,
        String itemSummary,
        LocalDateTime createTime
    ) {
        this.id = id;
        this.orderNo = orderNo;
        this.status = status;
        this.statusText = statusText;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.totalAmount = totalAmount;
        this.totalQty = totalQty;
        this.itemSummary = itemSummary;
        this.createTime = createTime;
    }

    public CustomerOrderListVO(
        Long id,
        String orderNo,
        String status,
        String statusText,
        String deliveryTimeSlot,
        BigDecimal totalAmount,
        BigDecimal totalQty,
        String itemSummary,
        LocalDateTime createTime,
        LocalDateTime paymentExpiresAt,
        long paymentRemainingSeconds
    ) {
        this.id = id;
        this.orderNo = orderNo;
        this.status = status;
        this.statusText = statusText;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.totalAmount = totalAmount;
        this.totalQty = totalQty;
        this.itemSummary = itemSummary;
        this.createTime = createTime;
        this.paymentExpiresAt = paymentExpiresAt;
        this.paymentRemainingSeconds = paymentRemainingSeconds;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public void setDeliveryTimeSlot(String deliveryTimeSlot) {
        this.deliveryTimeSlot = deliveryTimeSlot;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(BigDecimal totalQty) {
        this.totalQty = totalQty;
    }

    public String getItemSummary() {
        return itemSummary;
    }

    public void setItemSummary(String itemSummary) {
        this.itemSummary = itemSummary;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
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
