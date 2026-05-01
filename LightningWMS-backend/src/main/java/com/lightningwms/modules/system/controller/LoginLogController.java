package com.lightningwms.modules.system.controller;

import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.system.service.SysLoginLogService;
import com.lightningwms.modules.system.vo.LoginLogDetailVO;
import com.lightningwms.modules.system.vo.LoginLogListVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/logs/login")
@RoleAllowed({"ADMIN"})
@PermissionAllowed({"system:login-log:view"})
public class LoginLogController {

    private final SysLoginLogService sysLoginLogService;

    public LoginLogController(SysLoginLogService sysLoginLogService) {
        this.sysLoginLogService = sysLoginLogService;
    }

    @GetMapping
    public ApiResponse<PageResponse<LoginLogListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String actionType,
        @RequestParam(required = false) String loginStatus,
        @RequestParam(required = false) String ip,
        @RequestParam(required = false) String message,
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) LocalDateTime startTime,
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) LocalDateTime endTime
    ) {
        return ApiResponse.success(sysLoginLogService.pageLoginLogs(current, size, username, actionType, loginStatus, ip, message, startTime, endTime));
    }

    @GetMapping("/{id}")
    public ApiResponse<LoginLogDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(sysLoginLogService.getLoginLogDetail(id));
    }

    @GetMapping("/export")
    public void export(
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String actionType,
        @RequestParam(required = false) String loginStatus,
        @RequestParam(required = false) String ip,
        @RequestParam(required = false) String message,
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) LocalDateTime startTime,
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) LocalDateTime endTime,
        HttpServletResponse response
    ) throws IOException {
        List<LoginLogListVO> records = sysLoginLogService.listLoginLogsForExport(username, actionType, loginStatus, ip, message, startTime, endTime);
        CsvExportUtils.writeCsv(
            response,
            "login-log-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("发生时间", "行为类型", "账号", "结果", "IP", "浏览器", "系统", "结果信息"),
            records.stream().map(item -> List.of(
                safe(item.getLoginTime() == null ? null : item.getLoginTime().toString()),
                safe(item.getActionTypeText()),
                safe(item.getUsername()),
                safe(item.getLoginStatusText()),
                safe(item.getIp()),
                safe(item.getBrowser()),
                safe(item.getOs()),
                safe(item.getMessage())
            )).toList()
        );
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
