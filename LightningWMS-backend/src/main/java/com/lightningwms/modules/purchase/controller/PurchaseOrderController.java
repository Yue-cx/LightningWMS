package com.lightningwms.modules.purchase.controller;

import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.purchase.dto.PurchaseInboundConfirmDTO;
import com.lightningwms.modules.purchase.dto.PurchaseOrderSaveDTO;
import com.lightningwms.modules.purchase.dto.PurchaseOrderStatusDTO;
import com.lightningwms.modules.purchase.service.PurchaseOrderService;
import com.lightningwms.modules.purchase.vo.PurchaseInboundRecordVO;
import com.lightningwms.modules.purchase.vo.PurchaseOrderDetailVO;
import com.lightningwms.modules.purchase.vo.PurchaseOrderListVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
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
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/purchase-orders")
@RoleAllowed({"ADMIN", "MANAGER", "PURCHASER"})
@PermissionAllowed({"purchase:order:view"})
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @GetMapping
    public ApiResponse<PageResponse<PurchaseOrderListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String orderNo,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Long warehouseId,
        @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(required = false) LocalDate expectedStartDate,
        @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(required = false) LocalDate expectedEndDate
    ) {
        return ApiResponse.success(purchaseOrderService.pageOrders(current, size, orderNo, status, warehouseId, expectedStartDate, expectedEndDate));
    }

    @GetMapping("/export")
    @OperationLog(module = "采购管理", businessType = "EXPORT", remark = "导出采购单")
    public void export(
        @RequestParam(required = false) String orderNo,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Long warehouseId,
        @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(required = false) LocalDate expectedStartDate,
        @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(required = false) LocalDate expectedEndDate,
        HttpServletResponse response
    ) throws IOException {
        List<PurchaseOrderListVO> records = purchaseOrderService.listOrdersForExport(orderNo, status, warehouseId, expectedStartDate, expectedEndDate);
        CsvExportUtils.writeCsv(
            response,
            "purchase-orders-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("采购单号", "仓库", "预计到货", "总金额", "状态"),
            records.stream().map(item -> List.of(
                excelText(item.getOrderNo()),
                safe(item.getWarehouseName()),
                safe(item.getExpectedArrivalDate() == null ? null : item.getExpectedArrivalDate().toString()),
                decimalText(item.getTotalAmount()),
                safe(item.getStatusText())
            )).toList()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<PurchaseOrderDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(purchaseOrderService.getOrderDetail(id));
    }

    @PostMapping
    @PermissionAllowed({"purchase:order:create"})
    @OperationLog(module = "采购管理", businessType = "CREATE", remark = "新增采购单")
    public ApiResponse<Void> create(@Valid @RequestBody PurchaseOrderSaveDTO dto) {
        purchaseOrderService.createOrder(dto);
        return ApiResponse.success("新增采购单成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"purchase:order:update"})
    @OperationLog(module = "采购管理", businessType = "UPDATE", remark = "更新采购单")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody PurchaseOrderSaveDTO dto) {
        purchaseOrderService.updateOrder(id, dto);
        return ApiResponse.success("更新采购单成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"purchase:order:status"})
    @OperationLog(module = "采购管理", businessType = "STATUS", remark = "更新采购单状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody PurchaseOrderStatusDTO dto) {
        purchaseOrderService.updateStatus(id, dto.getStatus());
        return ApiResponse.success("更新采购单状态成功", null);
    }

    @PostMapping("/{id}/confirm-inbound")
    @PermissionAllowed({"purchase:order:inbound"})
    @OperationLog(module = "采购入库", businessType = "INBOUND", remark = "确认采购入库")
    public ApiResponse<Void> confirmInbound(@PathVariable Long id, @Valid @RequestBody PurchaseInboundConfirmDTO dto) {
        purchaseOrderService.confirmInbound(id, dto);
        return ApiResponse.success("采购入库完成", null);
    }

    @GetMapping("/{id}/inbounds")
    public ApiResponse<List<PurchaseInboundRecordVO>> inboundRecords(@PathVariable Long id) {
        return ApiResponse.success(purchaseOrderService.listInboundRecords(id));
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
