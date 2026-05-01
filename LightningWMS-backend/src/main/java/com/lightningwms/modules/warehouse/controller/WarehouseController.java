package com.lightningwms.modules.warehouse.controller;

import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.warehouse.dto.WarehouseSaveDTO;
import com.lightningwms.modules.warehouse.dto.WarehouseStatusDTO;
import com.lightningwms.modules.warehouse.service.WarehouseService;
import com.lightningwms.modules.warehouse.vo.WarehouseDetailVO;
import com.lightningwms.modules.warehouse.vo.WarehouseListVO;
import com.lightningwms.modules.warehouse.vo.WarehouseManagerOptionVO;
import com.lightningwms.modules.warehouse.vo.WarehouseOptionVO;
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
@RequestMapping("/api/warehouses")
@RoleAllowed({"ADMIN", "MANAGER", "PURCHASER"})
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"inventory:warehouse:view"})
    public ApiResponse<PageResponse<WarehouseListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String warehouseCode,
        @RequestParam(required = false) String warehouseName,
        @RequestParam(required = false) String managerName,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String address
    ) {
        return ApiResponse.success(warehouseService.pageWarehouses(current, size, warehouseCode, warehouseName, managerName, status, address));
    }

    @GetMapping("/export")
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"inventory:warehouse:view"})
    @OperationLog(module = "仓库管理", businessType = "EXPORT", remark = "导出仓库")
    public void export(
        @RequestParam(required = false) String warehouseCode,
        @RequestParam(required = false) String warehouseName,
        @RequestParam(required = false) String managerName,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String address,
        HttpServletResponse response
    ) throws IOException {
        List<WarehouseListVO> records = warehouseService.listWarehousesForExport(
            warehouseCode,
            warehouseName,
            managerName,
            status,
            address
        );
        CsvExportUtils.writeCsv(
            response,
            "warehouses-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("仓库编码", "仓库名称", "负责人", "联系电话", "仓库地址", "状态", "备注"),
            records.stream().map(item -> List.of(
                excelText(item.getWarehouseCode()),
                safe(item.getWarehouseName()),
                safe(item.getManagerName()),
                excelText(item.getContactPhone()),
                safe(item.getAddress()),
                safe(item.getStatusText()),
                safe(item.getRemark())
            )).toList()
        );
    }

    @GetMapping("/{id}")
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"inventory:warehouse:view"})
    public ApiResponse<WarehouseDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(warehouseService.getWarehouseDetail(id));
    }

    @GetMapping("/manager-options")
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"inventory:warehouse:view"})
    public ApiResponse<List<WarehouseManagerOptionVO>> managerOptions() {
        return ApiResponse.success(warehouseService.listWarehouseManagerOptions());
    }

    @GetMapping("/options")
    @PermissionAllowed({"purchase:order:view", "inventory:stock:view", "inventory:location:view", "inventory:warehouse:view"})
    public ApiResponse<List<WarehouseOptionVO>> options() {
        return ApiResponse.success(warehouseService.listWarehouseOptions());
    }

    @PostMapping
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"inventory:warehouse:create"})
    @OperationLog(module = "仓库管理", businessType = "CREATE", remark = "新增仓库")
    public ApiResponse<Void> create(@Valid @RequestBody WarehouseSaveDTO dto) {
        warehouseService.createWarehouse(dto);
        return ApiResponse.success("新增仓库成功", null);
    }

    @PutMapping("/{id}")
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"inventory:warehouse:update"})
    @OperationLog(module = "仓库管理", businessType = "UPDATE", remark = "更新仓库")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody WarehouseSaveDTO dto) {
        warehouseService.updateWarehouse(id, dto);
        return ApiResponse.success("更新仓库成功", null);
    }

    @PutMapping("/{id}/status")
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"inventory:warehouse:status"})
    @OperationLog(module = "仓库管理", businessType = "STATUS", remark = "更新仓库状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody WarehouseStatusDTO dto) {
        warehouseService.updateWarehouseStatus(id, dto.getStatus());
        return ApiResponse.success("更新仓库状态成功", null);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String excelText(String value) {
        String safeValue = safe(value);
        return safeValue.isEmpty() ? "" : "\t" + safeValue;
    }
}
