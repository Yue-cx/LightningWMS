package com.lightningwms.modules.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AreaSaveDTO {

    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    @NotBlank(message = "分区名称不能为空")
    @Size(max = 50, message = "分区名称长度不能超过50个字符")
    private String areaCode;

    @NotNull(message = "分区分类不能为空")
    private Long categoryId;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remark;

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
