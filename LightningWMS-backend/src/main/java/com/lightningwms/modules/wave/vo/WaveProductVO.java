package com.lightningwms.modules.wave.vo;

import java.math.BigDecimal;

public class WaveProductVO {

    private Long productId;
    private String skuCode;
    private String productName;
    private String spec;
    private String unit;
    private Integer relatedOrderCount;
    private BigDecimal totalOrderQty;
    private BigDecimal totalPickedQty;
    private BigDecimal totalShippedQty;

    public WaveProductVO() {
    }

    public WaveProductVO(
        Long productId,
        String skuCode,
        String productName,
        String spec,
        String unit,
        Integer relatedOrderCount,
        BigDecimal totalOrderQty,
        BigDecimal totalPickedQty,
        BigDecimal totalShippedQty
    ) {
        this.productId = productId;
        this.skuCode = skuCode;
        this.productName = productName;
        this.spec = spec;
        this.unit = unit;
        this.relatedOrderCount = relatedOrderCount;
        this.totalOrderQty = totalOrderQty;
        this.totalPickedQty = totalPickedQty;
        this.totalShippedQty = totalShippedQty;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSpec() {
        return spec;
    }

    public void setSpec(String spec) {
        this.spec = spec;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Integer getRelatedOrderCount() {
        return relatedOrderCount;
    }

    public void setRelatedOrderCount(Integer relatedOrderCount) {
        this.relatedOrderCount = relatedOrderCount;
    }

    public BigDecimal getTotalOrderQty() {
        return totalOrderQty;
    }

    public void setTotalOrderQty(BigDecimal totalOrderQty) {
        this.totalOrderQty = totalOrderQty;
    }

    public BigDecimal getTotalPickedQty() {
        return totalPickedQty;
    }

    public void setTotalPickedQty(BigDecimal totalPickedQty) {
        this.totalPickedQty = totalPickedQty;
    }

    public BigDecimal getTotalShippedQty() {
        return totalShippedQty;
    }

    public void setTotalShippedQty(BigDecimal totalShippedQty) {
        this.totalShippedQty = totalShippedQty;
    }
}
