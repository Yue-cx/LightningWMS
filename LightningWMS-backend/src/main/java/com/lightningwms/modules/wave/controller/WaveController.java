package com.lightningwms.modules.wave.controller;

import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.wave.dto.WaveSaveDTO;
import com.lightningwms.modules.wave.dto.WaveStatusDTO;
import com.lightningwms.modules.wave.service.WaveService;
import com.lightningwms.modules.wave.vo.WaveDetailVO;
import com.lightningwms.modules.wave.vo.WaveListVO;
import com.lightningwms.modules.wave.vo.WaveOptionVO;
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
@RequestMapping("/api/waves")
@RoleAllowed({"ADMIN", "MANAGER"})
@PermissionAllowed({"order:wave:view"})
public class WaveController {

    private final WaveService waveService;

    public WaveController(WaveService waveService) {
        this.waveService = waveService;
    }

    @GetMapping
    public ApiResponse<PageResponse<WaveListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String waveNo,
        @RequestParam(required = false) Long warehouseId,
        @RequestParam(required = false) Long areaId,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String generateMode
    ) {
        return ApiResponse.success(waveService.pageWaves(current, size, waveNo, warehouseId, areaId, status, generateMode));
    }

    @GetMapping("/export")
    @OperationLog(module = "波次管理", businessType = "EXPORT", remark = "导出波次")
    public void export(
        @RequestParam(required = false) String waveNo,
        @RequestParam(required = false) Long warehouseId,
        @RequestParam(required = false) Long areaId,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String generateMode,
        HttpServletResponse response
    ) throws IOException {
        List<WaveListVO> records = waveService.listWavesForExport(waveNo, warehouseId, areaId, status, generateMode);
        CsvExportUtils.writeCsv(
            response,
            "waves-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("波次号", "仓库", "分区", "检测时间窗", "生成方式", "订单数", "SKU数", "状态"),
            records.stream().map(item -> List.of(
                excelText(item.getWaveNo()),
                safe(item.getWarehouseName()),
                safe(item.getAreaName()),
                safe(item.getWindowLabel()),
                safe(translateGenerateMode(item.getGenerateMode())),
                safe(item.getOrderCount() == null ? null : String.valueOf(item.getOrderCount())),
                safe(item.getSkuCount() == null ? null : String.valueOf(item.getSkuCount())),
                safe(item.getStatusText())
            )).toList()
        );
    }

    @GetMapping("/options")
    public ApiResponse<List<WaveOptionVO>> options() {
        return ApiResponse.success(waveService.listWaveOptions());
    }

    @GetMapping("/{id}")
    public ApiResponse<WaveDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(waveService.getWaveDetail(id));
    }

    @PostMapping
    @PermissionAllowed({"order:wave:create"})
    @OperationLog(module = "波次管理", businessType = "CREATE", remark = "新增波次")
    public ApiResponse<Void> create(@Valid @RequestBody WaveSaveDTO dto) {
        waveService.createWave(dto);
        return ApiResponse.success("新增波次成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"order:wave:update"})
    @OperationLog(module = "波次管理", businessType = "UPDATE", remark = "更新波次")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody WaveSaveDTO dto) {
        waveService.updateWave(id, dto);
        return ApiResponse.success("更新波次成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"order:wave:status"})
    @OperationLog(module = "波次管理", businessType = "STATUS", remark = "更新波次状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody WaveStatusDTO dto) {
        waveService.updateStatus(id, dto.getStatus());
        return ApiResponse.success("更新波次状态成功", null);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String excelText(String value) {
        String safeValue = safe(value);
        return safeValue.isEmpty() ? "" : "\t" + safeValue;
    }

    private String translateGenerateMode(String generateMode) {
        return "AUTO".equals(generateMode) ? "自动生成" : "手工创建";
    }
}
