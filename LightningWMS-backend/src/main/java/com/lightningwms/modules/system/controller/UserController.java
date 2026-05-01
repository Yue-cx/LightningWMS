package com.lightningwms.modules.system.controller;

import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.system.dto.UserRoleAssignDTO;
import com.lightningwms.modules.system.dto.UserSaveDTO;
import com.lightningwms.modules.system.dto.UserStatusDTO;
import com.lightningwms.modules.system.service.SysUserService;
import com.lightningwms.modules.system.vo.UserDetailVO;
import com.lightningwms.modules.system.vo.UserExportVO;
import com.lightningwms.modules.system.vo.UserListVO;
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
@RequestMapping("/api/users")
@RoleAllowed({"ADMIN"})
@PermissionAllowed({"system:user:view"})
public class UserController {

    private final SysUserService sysUserService;

    public UserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @GetMapping
    public ApiResponse<PageResponse<UserListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String realName,
        @RequestParam(required = false) Long roleId,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String phone,
        @RequestParam(required = false) String email
    ) {
        return ApiResponse.success(sysUserService.pageUsers(current, size, username, realName, roleId, status, phone, email));
    }

    @GetMapping("/export")
    @PermissionAllowed({"system:user:view"})
    @OperationLog(module = "用户管理", businessType = "EXPORT", remark = "导出用户")
    public void export(
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String realName,
        @RequestParam(required = false) Long roleId,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String phone,
        @RequestParam(required = false) String email,
        HttpServletResponse response
    ) throws IOException {
        List<UserExportVO> records = sysUserService.listUsersForExport(username, realName, roleId, status, phone, email);
        CsvExportUtils.writeCsv(
            response,
            "users-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("账号", "姓名", "角色", "状态", "手机号", "邮箱", "最后登录时间", "创建时间", "备注"),
            records.stream().map(item -> List.of(
                safe(item.getUsername()),
                safe(item.getRealName()),
                safe(item.getRoleName()),
                safe(item.getStatusText()),
                excelText(item.getPhone()),
                safe(item.getEmail()),
                safe(item.getLastLoginTime() == null ? null : item.getLastLoginTime().toString()),
                safe(item.getCreateTime() == null ? null : item.getCreateTime().toString()),
                safe(item.getRemark())
            )).toList()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(sysUserService.getUserDetail(id));
    }

    @PostMapping
    @PermissionAllowed({"system:user:create"})
    @OperationLog(module = "用户管理", businessType = "CREATE", remark = "新增用户")
    public ApiResponse<Void> create(@Valid @RequestBody UserSaveDTO dto) {
        sysUserService.createUser(dto);
        return ApiResponse.success("新增用户成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"system:user:update"})
    @OperationLog(module = "用户管理", businessType = "UPDATE", remark = "更新用户")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody UserSaveDTO dto) {
        sysUserService.updateUser(id, dto);
        return ApiResponse.success("更新用户成功", null);
    }

    @PutMapping("/{id}/roles")
    @PermissionAllowed({"system:user:role"})
    @OperationLog(module = "用户管理", businessType = "ROLE", remark = "分配用户角色")
    public ApiResponse<Void> updateRoles(@PathVariable Long id, @Valid @RequestBody UserRoleAssignDTO dto) {
        sysUserService.updateUserRoles(id, dto.getRoleIds());
        return ApiResponse.success("更新用户角色成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"system:user:status"})
    @OperationLog(module = "用户管理", businessType = "STATUS", remark = "更新用户状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UserStatusDTO dto) {
        sysUserService.updateStatus(id, dto.getStatus());
        return ApiResponse.success("更新用户状态成功", null);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String excelText(String value) {
        String safeValue = safe(value);
        return safeValue.isEmpty() ? "" : "\t" + safeValue;
    }
}
