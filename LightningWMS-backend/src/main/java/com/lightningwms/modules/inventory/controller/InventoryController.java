package com.lightningwms.modules.inventory.controller;

import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.inventory.dto.InventorySafetyStockDTO;
import com.lightningwms.modules.inventory.service.InventoryService;
import com.lightningwms.modules.inventory.vo.InventoryAlertProductVO;
import com.lightningwms.modules.inventory.vo.InventoryAlertSummaryVO;
import com.lightningwms.modules.inventory.vo.InventoryListVO;
import com.lightningwms.modules.inventory.vo.InventoryRecordListVO;
import com.lightningwms.modules.inventory.vo.ProductStockLocationVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/inventories")
@RoleAllowed({"ADMIN", "MANAGER", "PURCHASER"})
@PermissionAllowed({"inventory:stock:view"})
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ApiResponse<PageResponse<InventoryListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String skuCode,
        @RequestParam(required = false) String productName,
        @RequestParam(required = false) String warningStatus
    ) {
        return ApiResponse.success(inventoryService.pageStocks(current, size, skuCode, productName, warningStatus));
    }

    @GetMapping("/export")
    @PermissionAllowed({"inventory:stock:view"})
    @OperationLog(module = "库存总览", businessType = "EXPORT", remark = "导出库存总览")
    public void export(
        @RequestParam(required = false) String skuCode,
        @RequestParam(required = false) String productName,
        @RequestParam(required = false) String warningStatus,
        HttpServletResponse response
    ) throws IOException {
        List<InventoryListVO> records = inventoryService.listStocksForExport(skuCode, productName, warningStatus);
        CsvExportUtils.writeCsv(
            response,
            "inventories-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("SKU编码", "商品名称", "单位", "库位数", "现存量", "锁定量", "可用量", "安全库存", "预警状态"),
            records.stream().map(item -> List.of(
                excelText(item.getSkuCode()),
                safe(item.getProductName()),
                safe(item.getUnit()),
                safe(item.getLocationCount() == null ? null : String.valueOf(item.getLocationCount())),
                decimalText(item.getQtyOnHand()),
                decimalText(item.getQtyLocked()),
                decimalText(item.getQtyAvailable()),
                decimalText(item.getSafetyStock()),
                safe(item.getWarningText())
            )).toList()
        );
    }

    @GetMapping("/records")
    public ApiResponse<PageResponse<InventoryRecordListVO>> listRecords(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String recordNo,
        @RequestParam(required = false) String productName,
        @RequestParam(required = false) String locationCode,
        @RequestParam(required = false) String bizType,
        @RequestParam(required = false) String bizNo,
        @RequestParam(required = false) String changeType
    ) {
        return ApiResponse.success(inventoryService.pageStockRecords(current, size, recordNo, productName, locationCode, bizType, bizNo, changeType));
    }

    @GetMapping("/alerts/summary")
    public ApiResponse<InventoryAlertSummaryVO> alertSummary() {
        return ApiResponse.success(inventoryService.getAlertSummary());
    }

    @GetMapping("/alerts/products")
    public ApiResponse<PageResponse<InventoryAlertProductVO>> alertProducts(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam String scene
    ) {
        return ApiResponse.success(inventoryService.pageAlertProducts(current, size, scene));
    }

    @GetMapping("/product/{productId}")
    public ApiResponse<List<ProductStockLocationVO>> getProductStock(@PathVariable Long productId) {
        return ApiResponse.success(inventoryService.listProductStocks(productId));
    }

    @PutMapping("/product/{productId}/safety-stock")
    @PermissionAllowed({"inventory:stock:update"})
    @OperationLog(module = "库存总览", businessType = "UPDATE", remark = "设置安全库存")
    public ApiResponse<Void> updateSafetyStock(
        @PathVariable Long productId,
        @Valid @RequestBody InventorySafetyStockDTO dto
    ) {
        inventoryService.updateProductSafetyStock(productId, dto.getSafetyStock());
        return ApiResponse.success("安全库存设置成功", null);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String excelText(String value) {
        String safeValue = safe(value);
        return safeValue.isEmpty() ? "" : "\t" + safeValue;
    }

    private String decimalText(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }
}
