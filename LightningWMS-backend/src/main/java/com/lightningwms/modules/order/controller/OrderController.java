package com.lightningwms.modules.order.controller;

import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.order.dto.OrderSaveDTO;
import com.lightningwms.modules.order.dto.OrderStatusDTO;
import com.lightningwms.modules.order.service.SalesOrderService;
import com.lightningwms.modules.order.vo.OrderDetailVO;
import com.lightningwms.modules.order.vo.OrderListVO;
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
@RequestMapping("/api/orders")
@RoleAllowed({"ADMIN", "MANAGER"})
@PermissionAllowed({"order:list:view"})
public class OrderController {

    private final SalesOrderService salesOrderService;

    public OrderController(SalesOrderService salesOrderService) {
        this.salesOrderService = salesOrderService;
    }

    @GetMapping
    public ApiResponse<PageResponse<OrderListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String orderNo,
        @RequestParam(required = false) String receiverName,
        @RequestParam(required = false) String receiverPhone,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String deliveryTimeSlot
    ) {
        return ApiResponse.success(salesOrderService.pageOrders(current, size, orderNo, receiverName, receiverPhone, status, deliveryTimeSlot));
    }

    @GetMapping("/export")
    @OperationLog(module = "订单管理", businessType = "EXPORT", remark = "导出订单")
    public void export(
        @RequestParam(required = false) String orderNo,
        @RequestParam(required = false) String receiverName,
        @RequestParam(required = false) String receiverPhone,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String deliveryTimeSlot,
        HttpServletResponse response
    ) throws IOException {
        List<OrderListVO> records = salesOrderService.listOrdersForExport(orderNo, receiverName, receiverPhone, status, deliveryTimeSlot);
        CsvExportUtils.writeCsv(
            response,
            "orders-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("订单号", "订单来源", "自动波次", "收货人", "配送时段", "总数量", "状态"),
            records.stream().map(item -> List.of(
                excelText(item.getOrderNo()),
                safe(item.getSourceTypeText()),
                safe(item.getWaveNo()),
                safe(item.getReceiverName()),
                safe(item.getDeliveryTimeSlot()),
                decimalText(item.getTotalQty()),
                safe(item.getStatusText())
            )).toList()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(salesOrderService.getOrderDetail(id));
    }

    @PostMapping
    @PermissionAllowed({"order:list:create"})
    @OperationLog(module = "订单管理", businessType = "CREATE", remark = "新增订单")
    public ApiResponse<Void> create(@Valid @RequestBody OrderSaveDTO dto) {
        salesOrderService.createOrder(dto);
        return ApiResponse.success("新增订单成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"order:list:update"})
    @OperationLog(module = "订单管理", businessType = "UPDATE", remark = "更新订单")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody OrderSaveDTO dto) {
        salesOrderService.updateOrder(id, dto);
        return ApiResponse.success("更新订单成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"order:list:status"})
    @OperationLog(module = "订单管理", businessType = "STATUS", remark = "更新订单状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusDTO dto) {
        salesOrderService.updateStatus(id, dto.getStatus());
        return ApiResponse.success("更新订单状态成功", null);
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
