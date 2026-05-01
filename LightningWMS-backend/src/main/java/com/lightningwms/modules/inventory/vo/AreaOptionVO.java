package com.lightningwms.modules.inventory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AreaOptionVO {

    private Long id;
    private Long warehouseId;
    private String areaCode;
    private Long categoryId;
    private String categoryName;
}
