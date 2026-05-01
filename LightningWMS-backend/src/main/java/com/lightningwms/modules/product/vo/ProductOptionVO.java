package com.lightningwms.modules.product.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductOptionVO {

    private Long id;
    private String skuCode;
    private String productName;
    private Long categoryId;
    private String categoryName;
    private String unit;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
}
