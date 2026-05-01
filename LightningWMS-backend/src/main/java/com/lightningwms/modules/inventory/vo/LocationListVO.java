package com.lightningwms.modules.inventory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationListVO {

    private Long id;
    private Long warehouseId;
    private String warehouseName;
    private String locationCode;
    private Long areaId;
    private String areaCode;
    private String locationType;
    private Long categoryId;
    private String categoryName;
    private Long productId;
    private String productName;
    private BigDecimal capacityQty;
    private String capacityUnit;
    private BigDecimal usedQty;
    private BigDecimal remainingQty;
    private String status;
    private String statusText;
    private String remark;
}
