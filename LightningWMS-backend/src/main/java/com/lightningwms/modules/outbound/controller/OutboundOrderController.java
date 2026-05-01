package com.lightningwms.modules.outbound.controller;

import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.outbound.dto.OutboundReviewDTO;
import com.lightningwms.modules.outbound.dto.OutboundSaveDTO;
import com.lightningwms.modules.outbound.service.OutboundOrderService;
import com.lightningwms.modules.outbound.vo.OutboundOrderDetailVO;
import com.lightningwms.modules.outbound.vo.OutboundOrderListVO;
import com.lightningwms.modules.outbound.vo.OutboundTraceVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/outbounds")
@RoleAllowed({"ADMIN", "MANAGER"})
public class OutboundOrderController {

    private final OutboundOrderService outboundOrderService;

    public OutboundOrderController(OutboundOrderService outboundOrderService) {
        this.outboundOrderService = outboundOrderService;
    }

    @GetMapping
    @PermissionAllowed({"outbound:review:view", "outbound:record:view"})
    public ApiResponse<PageResponse<OutboundOrderListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String outboundNo,
        @RequestParam(required = false) String waveNo,
        @RequestParam(required = false) String reviewStatus,
        @RequestParam(required = false) String outboundStatus,
        @RequestParam(required = false) String reviewerName
    ) {
        return ApiResponse.success(outboundOrderService.pageOrders(current, size, outboundNo, waveNo, reviewStatus, outboundStatus, reviewerName));
    }

    @GetMapping("/export")
    @PermissionAllowed({"outbound:review:view", "outbound:record:view"})
    @OperationLog(module = "出库管理", businessType = "EXPORT", remark = "导出出库单")
    public void export(
        @RequestParam(required = false) String outboundNo,
        @RequestParam(required = false) String waveNo,
        @RequestParam(required = false) String reviewStatus,
        @RequestParam(required = false) String outboundStatus,
        @RequestParam(required = false) String reviewerName,
        HttpServletResponse response
    ) throws IOException {
        List<OutboundOrderListVO> records = outboundOrderService.listOrdersForExport(outboundNo, waveNo, reviewStatus, outboundStatus, reviewerName);
        CsvExportUtils.writeCsv(
            response,
            "outbounds-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("出库单号", "关联波次", "复核结果", "出库状态", "复核人", "复核时间", "出库时间"),
            records.stream().map(item -> List.of(
                excelText(item.getOutboundNo()),
                safe(item.getWaveNo()),
                safe(item.getReviewStatusText()),
                safe(item.getOutboundStatusText()),
                safe(item.getReviewerName()),
                safe(item.getReviewTime() == null ? null : item.getReviewTime().toString()),
                safe(item.getOutboundTime() == null ? null : item.getOutboundTime().toString())
            )).toList()
        );
    }

    @GetMapping("/{id}")
    @PermissionAllowed({"outbound:review:view", "outbound:record:view"})
    public ApiResponse<OutboundOrderDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(outboundOrderService.getOrderDetail(id));
    }

    @GetMapping("/{id}/trace")
    @PermissionAllowed({"outbound:review:view", "outbound:record:view"})
    public ApiResponse<OutboundTraceVO> trace(@PathVariable Long id) {
        return ApiResponse.success(outboundOrderService.getTrace(id));
    }

    @PostMapping
    @PermissionAllowed({"outbound:review:create"})
    @OperationLog(module = "出库复核", businessType = "CREATE", remark = "生成出库单")
    public ApiResponse<Void> create(@Valid @RequestBody OutboundSaveDTO dto) {
        outboundOrderService.createOrder(dto);
        return ApiResponse.success("生成出库单成功", null);
    }

    @PutMapping("/{id}/review")
    @PermissionAllowed({"outbound:review:review"})
    @OperationLog(module = "出库复核", businessType = "REVIEW", remark = "执行出库复核")
    public ApiResponse<Void> review(@PathVariable Long id, @Valid @RequestBody OutboundReviewDTO dto) {
        outboundOrderService.reviewOrder(id, dto);
        return ApiResponse.success("出库复核完成", null);
    }

    @PutMapping("/{id}/confirm")
    @PermissionAllowed({"outbound:review:confirm"})
    @OperationLog(module = "出库复核", businessType = "CONFIRM", remark = "确认出库")
    public ApiResponse<Void> confirm(@PathVariable Long id) {
        outboundOrderService.confirmOrder(id);
        return ApiResponse.success("出库确认完成", null);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String excelText(String value) {
        String safeValue = safe(value);
        return safeValue.isEmpty() ? "" : "\t" + safeValue;
    }
}
