package com.lightningwms.modules.outbound.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.outbound.service.PickTaskService;
import com.lightningwms.modules.outbound.vo.PickTaskDetailVO;
import com.lightningwms.modules.outbound.vo.PickTaskListVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/picks/tasks")
@RoleAllowed({"ADMIN", "MANAGER", "PICKER"})
@PermissionAllowed({"outbound:task:view"})
public class OutboundController {

    private final PickTaskService pickTaskService;

    public OutboundController(PickTaskService pickTaskService) {
        this.pickTaskService = pickTaskService;
    }

    @GetMapping
    public ApiResponse<PageResponse<PickTaskListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String taskNo,
        @RequestParam(required = false) String waveNo,
        @RequestParam(required = false) String assigneeName,
        @RequestParam(required = false) String status
    ) {
        return ApiResponse.success(pickTaskService.pageTasks(current, size, taskNo, waveNo, assigneeName, status));
    }

    @GetMapping("/export")
    @OperationLog(module = "拣货任务", businessType = "EXPORT", remark = "导出拣货任务")
    public void export(
        @RequestParam(required = false) String taskNo,
        @RequestParam(required = false) String waveNo,
        @RequestParam(required = false) String assigneeName,
        @RequestParam(required = false) String status,
        HttpServletResponse response
    ) throws IOException {
        List<PickTaskListVO> records = pickTaskService.listTasksForExport(taskNo, waveNo, assigneeName, status);
        CsvExportUtils.writeCsv(
            response,
            "pick-tasks-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("任务号", "波次号", "执行人", "总数量", "状态"),
            records.stream().map(item -> List.of(
                excelText(item.getTaskNo()),
                safe(item.getWaveNo()),
                safe(item.getAssigneeName()),
                decimalText(item.getTotalQty()),
                safe(item.getStatusText())
            )).toList()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<PickTaskDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(pickTaskService.getTaskDetail(id));
    }

    @PutMapping("/{id}/receive")
    @PermissionAllowed({"outbound:task:receive"})
    @OperationLog(module = "拣货任务", businessType = "RECEIVE", remark = "领取拣货任务")
    public ApiResponse<Void> receive(@PathVariable Long id) {
        pickTaskService.receiveTask(id);
        return ApiResponse.success("领取任务成功", null);
    }

    @PutMapping("/{id}/start")
    @PermissionAllowed({"outbound:task:start"})
    @OperationLog(module = "拣货任务", businessType = "START", remark = "开始拣货任务")
    public ApiResponse<Void> start(@PathVariable Long id) {
        pickTaskService.startTask(id);
        return ApiResponse.success("任务已开始", null);
    }

    @PutMapping("/{id}/finish")
    @PermissionAllowed({"outbound:task:finish"})
    @OperationLog(module = "拣货任务", businessType = "FINISH", remark = "完成拣货任务")
    public ApiResponse<Void> finish(@PathVariable Long id) {
        pickTaskService.finishTask(id);
        return ApiResponse.success("任务已完成，待复核", null);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String excelText(String value) {
        String safeValue = safe(value);
        return safeValue.isEmpty() ? "" : "\t" + safeValue;
    }

    private String decimalText(java.math.BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }
}
