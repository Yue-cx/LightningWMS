package com.lightningwms.modules.analysis.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisFinanceSummaryVO {

    private BigDecimal todayIncomeAmount;
    private BigDecimal todayExpenseAmount;
    private BigDecimal sevenDayIncomeAmount;
    private BigDecimal sevenDayExpenseAmount;
}
