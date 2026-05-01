package com.lightningwms.modules.customer.vo;

import java.math.BigDecimal;

public class CustomerProductDetailVO {

    private Long id;
    private String skuCode;
    private String productName;
    private String shortName;
    private String imageUrl;
    private Long categoryId;
    private String categoryName;
    private String spec;
    private String unit;
    private Integer shelfLifeDays;
    private BigDecimal salePrice;
    private BigDecimal availableQty;
    private String remark;

    public CustomerProductDetailVO() {
    }

    public CustomerProductDetailVO(
        Long id,
        String skuCode,
        String productName,
        String shortName,
        String imageUrl,
        Long categoryId,
        String categoryName,
        String spec,
        String unit,
        Integer shelfLifeDays,
        BigDecimal salePrice,
        BigDecimal availableQty,
        String remark
    ) {
        this.id = id;
        this.skuCode = skuCode;
        this.productName = productName;
        this.shortName = shortName;
        this.imageUrl = imageUrl;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.spec = spec;
        this.unit = unit;
        this.shelfLifeDays = shelfLifeDays;
        this.salePrice = salePrice;
        this.availableQty = availableQty;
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

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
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

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public BigDecimal getAvailableQty() {
        return availableQty;
    }

    public void setAvailableQty(BigDecimal availableQty) {
        this.availableQty = availableQty;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
