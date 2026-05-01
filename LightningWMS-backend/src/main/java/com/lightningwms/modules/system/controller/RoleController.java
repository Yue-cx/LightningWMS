package com.lightningwms.modules.system.controller;

import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.RoleSaveDTO;
import com.lightningwms.modules.system.dto.RoleStatusDTO;
import com.lightningwms.modules.system.dto.RoleMenuSaveDTO;
import com.lightningwms.modules.system.service.SysRoleService;
import com.lightningwms.modules.system.vo.RoleDetailVO;
import com.lightningwms.modules.system.vo.RoleListVO;
import com.lightningwms.modules.system.vo.RoleMenuVO;
import com.lightningwms.modules.system.vo.RoleOptionVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RoleAllowed({"ADMIN"})
@PermissionAllowed({"system:role:view"})
public class RoleController {

    private final SysRoleService sysRoleService;

    public RoleController(SysRoleService sysRoleService) {
        this.sysRoleService = sysRoleService;
    }

    @GetMapping
    public ApiResponse<PageResponse<RoleListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(sysRoleService.pageRoles(current, size, keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<RoleDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(sysRoleService.getRoleDetail(id));
    }

    @GetMapping("/{id}/menus")
    public ApiResponse<RoleMenuVO> roleMenus(@PathVariable Long id) {
        return ApiResponse.success(sysRoleService.getRoleMenus(id));
    }

    @PostMapping
    @PermissionAllowed({"system:role:create"})
    @OperationLog(module = "角色管理", businessType = "CREATE", remark = "新增角色")
    public ApiResponse<Void> create(@Valid @RequestBody RoleSaveDTO dto) {
        sysRoleService.createRole(dto);
        return ApiResponse.success("新增角色成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"system:role:update"})
    @OperationLog(module = "角色管理", businessType = "UPDATE", remark = "更新角色")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody RoleSaveDTO dto) {
        sysRoleService.updateRole(id, dto);
        return ApiResponse.success("更新角色成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"system:role:status"})
    @OperationLog(module = "角色管理", businessType = "STATUS", remark = "更新角色状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody RoleStatusDTO dto) {
        sysRoleService.updateStatus(id, dto.getStatus());
        return ApiResponse.success("更新角色状态成功", null);
    }

    @PutMapping("/{id}/menus")
    @PermissionAllowed({"system:role:menu"})
    @OperationLog(module = "角色管理", businessType = "UPDATE", remark = "更新角色菜单")
    public ApiResponse<Void> updateRoleMenus(@PathVariable Long id, @Valid @RequestBody RoleMenuSaveDTO dto) {
        sysRoleService.updateRoleMenus(id, dto.getMenuIds());
        return ApiResponse.success("更新角色菜单成功", null);
    }

    @GetMapping("/options")
    public ApiResponse<List<RoleOptionVO>> options() {
        return ApiResponse.success(sysRoleService.listRoleOptions());
    }
}
