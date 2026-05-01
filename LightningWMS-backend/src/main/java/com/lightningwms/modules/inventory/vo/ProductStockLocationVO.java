package com.lightningwms.modules.inventory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockLocationVO {

    private Long productId;
    private String locationCode;
    private BigDecimal qtyOnHand;
    private BigDecimal qtyLocked;
    private BigDecimal qtyAvailable;
}
