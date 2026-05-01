package com.lightningwms.modules.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderSaveDTO {

    @Size(max = 50, message = "采购单号长度不能超过50个字符")
    private String orderNo;

    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    private LocalDate expectedArrivalDate;

    private BigDecimal totalAmount;

    private String status;

    @Valid
    @NotEmpty(message = "请至少维护一条采购明细")
    private List<PurchaseOrderItemSaveDTO> itemList;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remark;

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

    public List<PurchaseOrderItemSaveDTO> getItemList() {
        return itemList;
    }

    public void setItemList(List<PurchaseOrderItemSaveDTO> itemList) {
        this.itemList = itemList;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
