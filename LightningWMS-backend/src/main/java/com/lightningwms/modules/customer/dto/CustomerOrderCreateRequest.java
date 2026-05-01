package com.lightningwms.modules.customer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CustomerOrderCreateRequest {

    @NotNull(message = "请选择收货地址")
    private Long addressId;

    private Long warehouseId;

    @NotBlank(message = "请选择配送时段")
    @Size(max = 50, message = "配送时段长度不能超过50个字符")
    private String deliveryTimeSlot;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remark;

    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public void setDeliveryTimeSlot(String deliveryTimeSlot) {
        this.deliveryTimeSlot = deliveryTimeSlot;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
