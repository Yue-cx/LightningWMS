package com.lightningwms.modules.inventory.vo;

import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationOptionVO {

    private Long id;
    private Long warehouseId;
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
    private Boolean capacityEnough;
}
