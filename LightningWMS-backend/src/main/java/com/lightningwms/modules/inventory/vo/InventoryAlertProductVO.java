package com.lightningwms.modules.inventory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryAlertProductVO {

    private Long productId;
    private String skuCode;
    private String productName;
    private String unit;
    private BigDecimal qtyAvailable;
    private BigDecimal safetyStock;
    private String warningText;
    private BigDecimal todayInboundQty;
    private Long todayInboundRecordCount;
}
