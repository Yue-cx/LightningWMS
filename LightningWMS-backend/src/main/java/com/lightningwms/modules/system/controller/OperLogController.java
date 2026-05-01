package com.lightningwms.modules.system.controller;

import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.OperLogQueryDTO;
import com.lightningwms.modules.system.service.SysOperLogService;
import com.lightningwms.modules.system.vo.OperLogDetailVO;
import com.lightningwms.modules.system.vo.OperLogListVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/logs/operate")
@RoleAllowed({"ADMIN"})
@PermissionAllowed({"system:oper-log:view"})
public class OperLogController {

    private final SysOperLogService sysOperLogService;

    public OperLogController(SysOperLogService sysOperLogService) {
        this.sysOperLogService = sysOperLogService;
    }

    @GetMapping
    public ApiResponse<PageResponse<OperLogListVO>> list(OperLogQueryDTO query) {
        return ApiResponse.success(sysOperLogService.pageOperateLogs(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<OperLogDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(sysOperLogService.getOperateLogDetail(id));
    }

    @GetMapping("/export")
    public void export(
        OperLogQueryDTO query,
        HttpServletResponse response
    ) throws IOException {
        List<OperLogListVO> records = sysOperLogService.listOperateLogsForExport(query);
        CsvExportUtils.writeCsv(
            response,
            "operate-log-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("操作时间", "模块", "类型", "操作账号", "请求方式", "请求地址", "IP", "说明"),
            records.stream().map(item -> List.of(
                safe(item.getOperateTime() == null ? null : item.getOperateTime().toString()),
                safe(item.getModuleName()),
                safe(item.getBusinessTypeText()),
                safe(item.getOperatorName()),
                safe(item.getRequestMethod()),
                safe(item.getRequestUrl()),
                safe(item.getIp()),
                safe(item.getRemark())
            )).toList()
        );
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
