package com.lightningwms.modules.product.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductExportVO {

    private String skuCode;
    private String productName;
    private String shortName;
    private String categoryName;
    private String spec;
    private String unit;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private Integer shelfLifeDays;
    private String statusText;
    private String remark;
}
