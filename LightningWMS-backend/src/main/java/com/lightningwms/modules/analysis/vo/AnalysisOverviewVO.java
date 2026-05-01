package com.lightningwms.modules.analysis.vo;

import com.lightningwms.modules.inventory.vo.InventoryAlertSummaryVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisOverviewVO {

    private InventoryAlertSummaryVO alertSummary;
    private AnalysisFinanceSummaryVO financeSummary;
    private List<DashboardStatCardVO> summaryCards;
    private List<AnalysisNameValueVO> warningDistribution;
    private List<AnalysisNameValueVO> orderStatusDistribution;
    private List<AnalysisTrendPointVO> trendPoints;
    private List<AnalysisWarningProductVO> warningProducts;
    private List<AnalysisRecentRecordVO> recentRecords;
}
