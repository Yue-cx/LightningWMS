package com.lightningwms.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.RoleSaveDTO;
import com.lightningwms.modules.system.entity.SysRole;
import com.lightningwms.modules.system.vo.RoleDetailVO;
import com.lightningwms.modules.system.vo.RoleListVO;
import com.lightningwms.modules.system.vo.RoleMenuVO;
import com.lightningwms.modules.system.vo.RoleOptionVO;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    PageResponse<RoleListVO> pageRoles(long current, long size, String keyword);

    RoleDetailVO getRoleDetail(Long roleId);

    void createRole(RoleSaveDTO dto);

    void updateRole(Long roleId, RoleSaveDTO dto);

    void updateStatus(Long roleId, Integer status);

    List<RoleOptionVO> listRoleOptions();

    RoleMenuVO getRoleMenus(Long roleId);

    void updateRoleMenus(Long roleId, List<Long> menuIds);
}
