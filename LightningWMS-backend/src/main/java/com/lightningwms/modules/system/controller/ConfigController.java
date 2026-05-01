package com.lightningwms.modules.system.controller;

import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.ConfigSaveDTO;
import com.lightningwms.modules.system.dto.ConfigStatusDTO;
import com.lightningwms.modules.system.service.SysConfigService;
import com.lightningwms.modules.system.vo.ConfigDetailVO;
import com.lightningwms.modules.system.vo.ConfigListVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/configs")
@RoleAllowed({"ADMIN"})
@PermissionAllowed({"system:config:view"})
public class ConfigController {

    private final SysConfigService sysConfigService;

    public ConfigController(SysConfigService sysConfigService) {
        this.sysConfigService = sysConfigService;
    }

    @GetMapping
    public ApiResponse<PageResponse<ConfigListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String configType
    ) {
        return ApiResponse.success(sysConfigService.pageConfigs(current, size, keyword, configType));
    }

    @GetMapping("/{id}")
    public ApiResponse<ConfigDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(sysConfigService.getConfigDetail(id));
    }

    @PostMapping
    @PermissionAllowed({"system:config:create"})
    @OperationLog(module = "参数配置", businessType = "CREATE", remark = "新增系统参数")
    public ApiResponse<Void> create(@Valid @RequestBody ConfigSaveDTO dto) {
        sysConfigService.createConfig(dto);
        return ApiResponse.success("新增系统参数成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"system:config:update"})
    @OperationLog(module = "参数配置", businessType = "UPDATE", remark = "更新系统参数")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody ConfigSaveDTO dto) {
        sysConfigService.updateConfig(id, dto);
        return ApiResponse.success("更新系统参数成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"system:config:status"})
    @OperationLog(module = "参数配置", businessType = "STATUS", remark = "更新系统参数状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody ConfigStatusDTO dto) {
        sysConfigService.updateConfigStatus(id, dto.getStatus());
        return ApiResponse.success("更新系统参数状态成功", null);
    }
}
