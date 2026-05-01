package com.lightningwms.modules.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class OrderItemSaveDTO {

    @NotNull(message = "商品不能为空")
    private Long productId;

    @NotNull(message = "商品数量不能为空")
    @DecimalMin(value = "0.001", message = "商品数量必须大于0")
    private BigDecimal orderQty;

    @NotNull(message = "商品单价不能为空")
    @DecimalMin(value = "0.00", message = "商品单价不能小于0")
    private BigDecimal unitPrice;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public BigDecimal getOrderQty() {
        return orderQty;
    }

    public void setOrderQty(BigDecimal orderQty) {
        this.orderQty = orderQty;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
