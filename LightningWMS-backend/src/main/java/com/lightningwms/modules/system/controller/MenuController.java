package com.lightningwms.modules.system.controller;

import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.system.dto.MenuSaveDTO;
import com.lightningwms.modules.system.dto.MenuStatusDTO;
import com.lightningwms.modules.system.service.SysMenuService;
import com.lightningwms.modules.system.vo.MenuDetailVO;
import com.lightningwms.modules.system.vo.MenuTreeVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/menus")
@RoleAllowed({"ADMIN"})
public class MenuController {

    private final SysMenuService sysMenuService;

    public MenuController(SysMenuService sysMenuService) {
        this.sysMenuService = sysMenuService;
    }

    @GetMapping("/tree")
    @PermissionAllowed({"system:role:menu", "system:menu:view"})
    public ApiResponse<List<MenuTreeVO>> tree() {
        return ApiResponse.success(sysMenuService.listMenuTree());
    }

    @GetMapping("/{id}")
    @PermissionAllowed({"system:menu:view"})
    public ApiResponse<MenuDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(sysMenuService.getMenuDetail(id));
    }

    @PostMapping
    @PermissionAllowed({"system:menu:create"})
    @OperationLog(module = "菜单管理", businessType = "CREATE", remark = "新增菜单")
    public ApiResponse<Void> create(@Valid @RequestBody MenuSaveDTO dto) {
        sysMenuService.createMenu(dto);
        return ApiResponse.success("新增菜单成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"system:menu:update"})
    @OperationLog(module = "菜单管理", businessType = "UPDATE", remark = "更新菜单")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody MenuSaveDTO dto) {
        sysMenuService.updateMenu(id, dto);
        return ApiResponse.success("更新菜单成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"system:menu:status"})
    @OperationLog(module = "菜单管理", businessType = "STATUS", remark = "更新菜单状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody MenuStatusDTO dto) {
        sysMenuService.updateStatus(id, dto.getStatus());
        return ApiResponse.success("更新菜单状态成功", null);
    }
}
