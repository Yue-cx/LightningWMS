package com.lightningwms.modules.order.vo;

import java.math.BigDecimal;
import java.util.List;

public class OrderDetailVO {

    private Long id;
    private String orderNo;
    private String sourceType;
    private Long warehouseId;
    private Long waveId;
    private String waveNo;
    private String receiverName;
    private String receiverPhone;
    private String deliveryAddress;
    private String deliveryTimeSlot;
    private Integer priorityLevel;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal totalQty;
    private Integer lockStatus;
    private Integer exceptionFlag;
    private List<OrderItemVO> itemList;
    private String remark;

    public OrderDetailVO() {
    }

    public OrderDetailVO(Long id, String orderNo, String sourceType, Long warehouseId, Long waveId, String waveNo, String receiverName, String receiverPhone, String deliveryAddress, String deliveryTimeSlot, Integer priorityLevel, String status, BigDecimal totalAmount, BigDecimal totalQty, Integer lockStatus, Integer exceptionFlag, List<OrderItemVO> itemList, String remark) {
        this.id = id;
        this.orderNo = orderNo;
        this.sourceType = sourceType;
        this.warehouseId = warehouseId;
        this.waveId = waveId;
        this.waveNo = waveNo;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.deliveryAddress = deliveryAddress;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.priorityLevel = priorityLevel;
        this.status = status;
        this.totalAmount = totalAmount;
        this.totalQty = totalQty;
        this.lockStatus = lockStatus;
        this.exceptionFlag = exceptionFlag;
        this.itemList = itemList;
        this.remark = remark;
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

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public Long getWaveId() {
        return waveId;
    }

    public void setWaveId(Long waveId) {
        this.waveId = waveId;
    }

    public String getWaveNo() {
        return waveNo;
    }

    public void setWaveNo(String waveNo) {
        this.waveNo = waveNo;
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

    public Integer getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(Integer priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Integer getLockStatus() {
        return lockStatus;
    }

    public void setLockStatus(Integer lockStatus) {
        this.lockStatus = lockStatus;
    }

    public Integer getExceptionFlag() {
        return exceptionFlag;
    }

    public void setExceptionFlag(Integer exceptionFlag) {
        this.exceptionFlag = exceptionFlag;
    }

    public List<OrderItemVO> getItemList() {
        return itemList;
    }

    public void setItemList(List<OrderItemVO> itemList) {
        this.itemList = itemList;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
