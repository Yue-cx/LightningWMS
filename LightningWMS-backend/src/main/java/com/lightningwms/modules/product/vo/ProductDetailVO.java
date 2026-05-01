package com.lightningwms.modules.product.vo;

import java.math.BigDecimal;

public class ProductDetailVO {

    private Long id;
    private String skuCode;
    private String productName;
    private String shortName;
    private String imageUrl;
    private Long categoryId;
    private String spec;
    private String unit;
    private Integer shelfLifeDays;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private Integer status;
    private String remark;

    public ProductDetailVO() {
    }

    public ProductDetailVO(Long id, String skuCode, String productName, String shortName, String imageUrl, Long categoryId, String spec, String unit, Integer shelfLifeDays, BigDecimal purchasePrice, BigDecimal salePrice, Integer status, String remark) {
        this.id = id;
        this.skuCode = skuCode;
        this.productName = productName;
        this.shortName = shortName;
        this.imageUrl = imageUrl;
        this.categoryId = categoryId;
        this.spec = spec;
        this.unit = unit;
        this.shelfLifeDays = shelfLifeDays;
        this.purchasePrice = purchasePrice;
        this.salePrice = salePrice;
        this.status = status;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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

    public Integer getShelfLifeDays() {
        return shelfLifeDays;
    }

    public void setShelfLifeDays(Integer shelfLifeDays) {
        this.shelfLifeDays = shelfLifeDays;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
