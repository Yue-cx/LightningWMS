package com.lightningwms.modules.inventory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationShelfMapVO {

    private Long id;
    private String locationCode;
    private String locationType;
    private String locationTypeText;
    private Long productId;
    private String productName;
    private String categoryName;
    private BigDecimal capacityQty;
    private String capacityUnit;
    private BigDecimal usedQty;
    private BigDecimal remainingQty;
    private String status;
    private String statusText;
    private String remark;
}
