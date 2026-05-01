package com.lightningwms.modules.inventory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryRecordListVO {

    private Long id;
    private String recordNo;
    private String productName;
    private String locationCode;
    private String bizType;
    private String bizTypeText;
    private String bizNo;
    private String changeType;
    private String changeTypeText;
    private BigDecimal qtyBefore;
    private BigDecimal qtyChange;
    private BigDecimal qtyAfter;
    private LocalDateTime operateTime;
}
