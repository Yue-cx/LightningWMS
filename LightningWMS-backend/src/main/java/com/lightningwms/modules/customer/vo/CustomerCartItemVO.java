package com.lightningwms.modules.customer.vo;

import java.math.BigDecimal;

public class CustomerCartItemVO {

    private Long id;
    private Long productId;
    private String productName;
    private String imageUrl;
    private String categoryName;
    private String spec;
    private String unit;
    private BigDecimal salePrice;
    private BigDecimal quantity;
    private BigDecimal availableQty;
    private BigDecimal amount;

    public CustomerCartItemVO() {
    }

    public CustomerCartItemVO(
        Long id,
        Long productId,
        String productName,
        String imageUrl,
        String categoryName,
        String spec,
        String unit,
        BigDecimal salePrice,
        BigDecimal quantity,
        BigDecimal availableQty,
        BigDecimal amount
    ) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.imageUrl = imageUrl;
        this.categoryName = categoryName;
        this.spec = spec;
        this.unit = unit;
        this.salePrice = salePrice;
        this.quantity = quantity;
        this.availableQty = availableQty;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getAvailableQty() {
        return availableQty;
    }

    public void setAvailableQty(BigDecimal availableQty) {
        this.availableQty = availableQty;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
