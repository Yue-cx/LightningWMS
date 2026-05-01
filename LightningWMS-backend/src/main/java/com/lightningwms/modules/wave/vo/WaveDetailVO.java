package com.lightningwms.modules.wave.vo;

import java.time.LocalDateTime;
import java.util.List;

public class WaveDetailVO {

    private Long id;
    private String waveNo;
    private Long warehouseId;
    private Long areaId;
    private String warehouseName;
    private String areaName;
    private String waveRule;
    private Integer orderCount;
    private Integer skuCount;
    private String status;
    private String statusText;
    private String generateMode;
    private LocalDateTime windowStart;
    private LocalDateTime windowEnd;
    private LocalDateTime releaseTime;
    private List<WaveProductVO> itemList;
    private String remark;

    public WaveDetailVO() {
    }

    public WaveDetailVO(Long id, String waveNo, Long warehouseId, Long areaId, String warehouseName, String areaName, String waveRule, Integer orderCount, Integer skuCount, String status, String statusText, String generateMode, LocalDateTime windowStart, LocalDateTime windowEnd, LocalDateTime releaseTime, List<WaveProductVO> itemList, String remark) {
        this.id = id;
        this.waveNo = waveNo;
        this.warehouseId = warehouseId;
        this.areaId = areaId;
        this.warehouseName = warehouseName;
        this.areaName = areaName;
        this.waveRule = waveRule;
        this.orderCount = orderCount;
        this.skuCount = skuCount;
        this.status = status;
        this.statusText = statusText;
        this.generateMode = generateMode;
        this.windowStart = windowStart;
        this.windowEnd = windowEnd;
        this.releaseTime = releaseTime;
        this.itemList = itemList;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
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

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public String getGenerateMode() {
        return generateMode;
    }

    public void setGenerateMode(String generateMode) {
        this.generateMode = generateMode;
    }

    public LocalDateTime getWindowStart() {
        return windowStart;
    }

    public void setWindowStart(LocalDateTime windowStart) {
        this.windowStart = windowStart;
    }

    public LocalDateTime getWindowEnd() {
        return windowEnd;
    }

    public void setWindowEnd(LocalDateTime windowEnd) {
        this.windowEnd = windowEnd;
    }

    public LocalDateTime getReleaseTime() {
        return releaseTime;
    }

    public void setReleaseTime(LocalDateTime releaseTime) {
        this.releaseTime = releaseTime;
    }

    public List<WaveProductVO> getItemList() {
        return itemList;
    }

    public void setItemList(List<WaveProductVO> itemList) {
        this.itemList = itemList;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
