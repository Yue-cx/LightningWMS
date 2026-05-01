package com.lightningwms.modules.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OrderSaveDTO {

    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    @NotBlank(message = "收货人不能为空")
    @Size(max = 50, message = "收货人长度不能超过50个字符")
    private String receiverName;

    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String receiverPhone;

    @Size(max = 255, message = "收货地址长度不能超过255个字符")
    private String deliveryAddress;

    @NotBlank(message = "请选择配送时段")
    @Size(max = 50, message = "配送时段长度不能超过50个字符")
    private String deliveryTimeSlot;

    @Valid
    private List<OrderItemSaveDTO> itemList;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remark;

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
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

    public List<OrderItemSaveDTO> getItemList() {
        return itemList;
    }

    public void setItemList(List<OrderItemSaveDTO> itemList) {
        this.itemList = itemList;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
