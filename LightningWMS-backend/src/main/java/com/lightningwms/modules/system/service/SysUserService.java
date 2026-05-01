package com.lightningwms.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.UserSaveDTO;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.vo.RoleOptionVO;
import com.lightningwms.modules.system.vo.UserDetailVO;
import com.lightningwms.modules.system.vo.UserExportVO;
import com.lightningwms.modules.system.vo.UserListVO;

import java.util.List;
import java.util.Optional;

public interface SysUserService extends IService<SysUser> {

    Optional<SysUser> getByUsername(String username);

    List<String> listRoleCodesByUserId(Long userId);

    List<String> listPermissionCodesByUserId(Long userId);

    PageResponse<UserListVO> pageUsers(
        long current,
        long size,
        String username,
        String realName,
        Long roleId,
        Integer status,
        String phone,
        String email
    );

    List<UserExportVO> listUsersForExport(
        String username,
        String realName,
        Long roleId,
        Integer status,
        String phone,
        String email
    );

    UserDetailVO getUserDetail(Long userId);

    void createUser(UserSaveDTO dto);

    void updateUser(Long userId, UserSaveDTO dto);

    void updateUserRoles(Long userId, List<Long> roleIds);

    void updateStatus(Long userId, Integer status);

    List<RoleOptionVO> listRoleOptions();
}
