package com.lightningwms.modules.analysis.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardRecentLogsVO {

    private List<DashboardRecentLogVO> operateLogs;
    private List<DashboardRecentLogVO> loginLogs;
}
