package com.lightningwms.modules.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class InventorySafetyStockDTO {

    @NotNull(message = "安全库存不能为空")
    @DecimalMin(value = "0.000", message = "安全库存不能小于0")
    private BigDecimal safetyStock;

    public BigDecimal getSafetyStock() {
        return safetyStock;
    }

    public void setSafetyStock(BigDecimal safetyStock) {
        this.safetyStock = safetyStock;
    }
}
