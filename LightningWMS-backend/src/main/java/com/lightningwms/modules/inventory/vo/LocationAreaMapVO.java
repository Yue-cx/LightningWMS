package com.lightningwms.modules.inventory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationAreaMapVO {

    private String areaCode;
    private String categoryName;
    private Integer totalLocationCount;
    private Integer occupiedLocationCount;
    private Integer disabledLocationCount;
    private BigDecimal totalCapacityQty;
    private BigDecimal totalUsedQty;
    private BigDecimal totalRemainingQty;
    private List<LocationShelfMapVO> shelfList;
}
