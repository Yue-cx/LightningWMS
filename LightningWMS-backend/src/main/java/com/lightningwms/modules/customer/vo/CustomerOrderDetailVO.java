package com.lightningwms.modules.customer.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CustomerOrderDetailVO {

    private Long id;
    private String orderNo;
    private String status;
    private String statusText;
    private String receiverName;
    private String receiverPhone;
    private String deliveryAddress;
    private String deliveryTimeSlot;
    private BigDecimal totalAmount;
    private BigDecimal totalQty;
    private LocalDateTime createTime;
    private LocalDateTime pickTime;
    private LocalDateTime deliveredTime;
    private LocalDateTime paymentExpiresAt;
    private long paymentRemainingSeconds;
    private String remark;
    private List<CustomerOrderItemVO> itemList;

    public CustomerOrderDetailVO() {
    }

    public CustomerOrderDetailVO(
        Long id,
        String orderNo,
        String status,
        String statusText,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String deliveryTimeSlot,
        BigDecimal totalAmount,
        BigDecimal totalQty,
        LocalDateTime createTime,
        LocalDateTime pickTime,
        LocalDateTime deliveredTime,
        String remark,
        List<CustomerOrderItemVO> itemList
    ) {
        this.id = id;
        this.orderNo = orderNo;
        this.status = status;
        this.statusText = statusText;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.deliveryAddress = deliveryAddress;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.totalAmount = totalAmount;
        this.totalQty = totalQty;
        this.createTime = createTime;
        this.pickTime = pickTime;
        this.deliveredTime = deliveredTime;
        this.remark = remark;
        this.itemList = itemList;
    }

    public CustomerOrderDetailVO(
        Long id,
        String orderNo,
        String status,
        String statusText,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String deliveryTimeSlot,
        BigDecimal totalAmount,
        BigDecimal totalQty,
        LocalDateTime createTime,
        LocalDateTime pickTime,
        LocalDateTime deliveredTime,
        LocalDateTime paymentExpiresAt,
        long paymentRemainingSeconds,
        String remark,
        List<CustomerOrderItemVO> itemList
    ) {
        this.id = id;
        this.orderNo = orderNo;
        this.status = status;
        this.statusText = statusText;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.deliveryAddress = deliveryAddress;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.totalAmount = totalAmount;
        this.totalQty = totalQty;
        this.createTime = createTime;
        this.pickTime = pickTime;
        this.deliveredTime = deliveredTime;
        this.paymentExpiresAt = paymentExpiresAt;
        this.paymentRemainingSeconds = paymentRemainingSeconds;
        this.remark = remark;
        this.itemList = itemList;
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

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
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

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getPickTime() {
        return pickTime;
    }

    public void setPickTime(LocalDateTime pickTime) {
        this.pickTime = pickTime;
    }

    public LocalDateTime getDeliveredTime() {
        return deliveredTime;
    }

    public void setDeliveredTime(LocalDateTime deliveredTime) {
        this.deliveredTime = deliveredTime;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<CustomerOrderItemVO> getItemList() {
        return itemList;
    }

    public void setItemList(List<CustomerOrderItemVO> itemList) {
        this.itemList = itemList;
    }
}
