package com.lightningwms.modules.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class LocationSaveDTO {

    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    @NotBlank(message = "库位编码不能为空")
    @Size(max = 50, message = "库位编码长度不能超过50个字符")
    private String locationCode;

    @NotNull(message = "分区不能为空")
    private Long areaId;

    @NotBlank(message = "库位类型不能为空")
    @Size(max = 20, message = "库位类型长度不能超过20个字符")
    private String locationType;

    @NotNull(message = "库位容量不能为空")
    @DecimalMin(value = "0.001", message = "库位容量必须大于0")
    private BigDecimal capacityQty;

    @NotBlank(message = "容量单位不能为空")
    @Size(max = 20, message = "容量单位长度不能超过20个字符")
    private String capacityUnit;

    @NotNull(message = "绑定商品不能为空")
    private Long productId;

    @NotBlank(message = "状态不能为空")
    @Size(max = 20, message = "状态长度不能超过20个字符")
    private String status;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remark;

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    public BigDecimal getCapacityQty() {
        return capacityQty;
    }

    public void setCapacityQty(BigDecimal capacityQty) {
        this.capacityQty = capacityQty;
    }

    public String getCapacityUnit() {
        return capacityUnit;
    }

    public void setCapacityUnit(String capacityUnit) {
        this.capacityUnit = capacityUnit;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
