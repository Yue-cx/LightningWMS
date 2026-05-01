package com.lightningwms.modules.analysis.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisTrendPointVO {

    private String date;
    private Long inboundCount;
    private Long outboundCount;
    private BigDecimal inboundQty;
    private BigDecimal outboundQty;
    private BigDecimal incomeAmount;
    private BigDecimal expenseAmount;
}
