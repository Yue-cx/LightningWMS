package com.lightningwms.modules.inventory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryAlertSummaryVO {

    private long totalSkuCount;
    private long normalCount;
    private long lowStockCount;
    private long outOfStockCount;
    private long warningCount;
    private long todayInboundRecordCount;
}
