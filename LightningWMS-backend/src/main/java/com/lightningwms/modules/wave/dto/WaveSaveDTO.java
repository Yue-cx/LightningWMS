package com.lightningwms.modules.wave.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class WaveSaveDTO {

    @NotBlank(message = "波次号不能为空")
    @Size(max = 50, message = "波次号长度不能超过50个字符")
    private String waveNo;

    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    @Size(max = 100, message = "波次规则长度不能超过100个字符")
    private String waveRule;

    @NotNull(message = "订单数不能为空")
    @Min(value = 0, message = "订单数不能小于0")
    private Integer orderCount;

    @NotNull(message = "SKU数不能为空")
    @Min(value = 0, message = "SKU数不能小于0")
    private Integer skuCount;

    @NotBlank(message = "状态不能为空")
    private String status;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remark;

    public String getWaveNo() {
        return waveNo;
    }

    public void setWaveNo(String waveNo) {
        this.waveNo = waveNo;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getWaveRule() {
        return waveRule;
    }

    public void setWaveRule(String waveRule) {
        this.waveRule = waveRule;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public Integer getSkuCount() {
        return skuCount;
    }

    public void setSkuCount(Integer skuCount) {
        this.skuCount = skuCount;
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
