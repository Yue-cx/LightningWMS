package com.lightningwms.modules.purchase.vo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderDetailVO {

    private Long id;
    private String orderNo;
    private Long warehouseId;
    private LocalDate expectedArrivalDate;
    private BigDecimal totalAmount;
    private String status;
    private List<PurchaseOrderItemVO> itemList;
    private String remark;

    public PurchaseOrderDetailVO() {
    }

    public PurchaseOrderDetailVO(Long id, String orderNo, Long warehouseId, LocalDate expectedArrivalDate, BigDecimal totalAmount, String status, List<PurchaseOrderItemVO> itemList, String remark) {
        this.id = id;
        this.orderNo = orderNo;
        this.warehouseId = warehouseId;
        this.expectedArrivalDate = expectedArrivalDate;
        this.totalAmount = totalAmount;
        this.status = status;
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

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public LocalDate getExpectedArrivalDate() {
        return expectedArrivalDate;
    }

    public void setExpectedArrivalDate(LocalDate expectedArrivalDate) {
        this.expectedArrivalDate = expectedArrivalDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<PurchaseOrderItemVO> getItemList() {
        return itemList;
    }

    public void setItemList(List<PurchaseOrderItemVO> itemList) {
        this.itemList = itemList;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
