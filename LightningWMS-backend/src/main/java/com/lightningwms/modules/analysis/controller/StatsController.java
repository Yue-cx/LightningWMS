package com.lightningwms.modules.analysis.controller;

import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.analysis.service.DashboardStatsService;
import com.lightningwms.modules.analysis.vo.AnalysisOverviewVO;
import com.lightningwms.modules.analysis.vo.DashboardRecentLogsVO;
import com.lightningwms.modules.analysis.vo.DashboardStatCardVO;
import com.lightningwms.modules.analysis.vo.DashboardTodoVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final DashboardStatsService dashboardStatsService;

    public StatsController(DashboardStatsService dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
    }

    @GetMapping("/dashboard/overview")
    @RoleAllowed({"ADMIN", "MANAGER", "PURCHASER", "PICKER"})
    @PermissionAllowed({"dashboard:view"})
    public ApiResponse<List<DashboardStatCardVO>> dashboardOverview() {
        return ApiResponse.success(dashboardStatsService.overview());
    }

    @GetMapping("/dashboard/todo")
    @RoleAllowed({"ADMIN", "MANAGER", "PURCHASER", "PICKER"})
    @PermissionAllowed({"dashboard:view"})
    public ApiResponse<List<DashboardTodoVO>> dashboardTodo() {
        return ApiResponse.success(dashboardStatsService.todoList());
    }

    @GetMapping("/dashboard/recent-logs")
    @RoleAllowed({"ADMIN"})
    @PermissionAllowed({"dashboard:view"})
    public ApiResponse<DashboardRecentLogsVO> dashboardRecentLogs() {
        return ApiResponse.success(dashboardStatsService.recentLogs());
    }

    @GetMapping("/analysis/overview")
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"analysis:overview:view"})
    public ApiResponse<AnalysisOverviewVO> analysisOverview() {
        return ApiResponse.success(dashboardStatsService.analysisOverview());
    }
}
