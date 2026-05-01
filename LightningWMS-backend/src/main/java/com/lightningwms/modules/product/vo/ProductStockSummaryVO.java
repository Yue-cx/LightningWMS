package com.lightningwms.modules.product.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockSummaryVO {

    private Long productId;
    private String productName;
    private BigDecimal totalOnHand;
    private BigDecimal totalLocked;
    private BigDecimal totalAvailable;
}

