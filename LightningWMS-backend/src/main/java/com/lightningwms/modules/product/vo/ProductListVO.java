package com.lightningwms.modules.product.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductListVO {

    private Long id;
    private String skuCode;
    private String productName;
    private String imageUrl;
    private String categoryName;
    private String unit;
    private BigDecimal salePrice;
    private Integer status;
    private String statusText;
}
