package com.lightningwms.modules.analysis.service;

import com.lightningwms.modules.analysis.vo.AnalysisOverviewVO;
import com.lightningwms.modules.analysis.vo.DashboardRecentLogsVO;
import com.lightningwms.modules.analysis.vo.DashboardStatCardVO;
import com.lightningwms.modules.analysis.vo.DashboardTodoVO;

import java.util.List;

public interface DashboardStatsService {

    List<DashboardStatCardVO> overview();

    List<DashboardTodoVO> todoList();

    DashboardRecentLogsVO recentLogs();

    AnalysisOverviewVO analysisOverview();
}
