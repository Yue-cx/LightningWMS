package com.lightningwms.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.RoleSaveDTO;
import com.lightningwms.modules.system.entity.SysRole;
import com.lightningwms.modules.system.entity.SysRoleMenu;
import com.lightningwms.modules.system.entity.SysUserRole;
import com.lightningwms.modules.system.mapper.SysMenuMapper;
import com.lightningwms.modules.system.mapper.SysRoleMapper;
import com.lightningwms.modules.system.mapper.SysRoleMenuMapper;
import com.lightningwms.modules.system.mapper.SysUserRoleMapper;
import com.lightningwms.modules.system.service.SysRoleService;
import com.lightningwms.modules.system.vo.RoleDetailVO;
import com.lightningwms.modules.system.vo.RoleListVO;
import com.lightningwms.modules.system.vo.RoleMenuVO;
import com.lightningwms.modules.system.vo.RoleOptionVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysMenuMapper sysMenuMapper;

    public SysRoleServiceImpl(
        SysUserRoleMapper sysUserRoleMapper,
        SysRoleMenuMapper sysRoleMenuMapper,
        SysMenuMapper sysMenuMapper
    ) {
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.sysMenuMapper = sysMenuMapper;
    }

    @Override
    public PageResponse<RoleListVO> pageRoles(long current, long size, String keyword) {
        LambdaQueryWrapper<SysRole> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query
                .like(SysRole::getRoleCode, keyword)
                .or()
                .like(SysRole::getRoleName, keyword));
        }
        wrapper.orderByAsc(SysRole::getId);

        Page<SysRole> page = page(new Page<>(current, size), wrapper);
        Map<Long, Integer> userCountMap = buildUserCountMap(page.getRecords());

        return new PageResponse<>(
            page.getRecords().stream().map(role -> new RoleListVO(
                role.getId(),
                role.getRoleCode(),
                role.getRoleName(),
                role.getDataScope(),
                translateDataScope(role.getDataScope()),
                role.getStatus(),
                role.getStatus() != null && role.getStatus() == 1 ? "启用" : "停用",
                userCountMap.getOrDefault(role.getId(), 0),
                role.getRemark()
            )).toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public RoleDetailVO getRoleDetail(Long roleId) {
        SysRole role = getById(roleId);
        if (role == null) {
            throw new BusinessException(21001, "角色不存在");
        }
        return new RoleDetailVO(
            role.getId(),
            role.getRoleCode(),
            role.getRoleName(),
            role.getDataScope(),
            role.getStatus(),
            role.getRemark()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRole(RoleSaveDTO dto) {
        validateRoleCode(dto.getRoleCode(), null);
        validateRoleName(dto.getRoleName(), null);
        validateDataScope(dto.getDataScope());

        SysRole role = new SysRole();
        role.setRoleCode(dto.getRoleCode().trim());
        role.setRoleName(dto.getRoleName().trim());
        role.setDataScope(dto.getDataScope().trim());
        role.setStatus(dto.getStatus());
        role.setRemark(normalizeText(dto.getRemark()));
        save(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long roleId, RoleSaveDTO dto) {
        SysRole role = getById(roleId);
        if (role == null) {
            throw new BusinessException(21001, "角色不存在");
        }
        if ("ADMIN".equals(role.getRoleCode()) && !"ADMIN".equals(dto.getRoleCode().trim())) {
            throw new BusinessException(21007, "系统管理员角色编码不允许修改");
        }
        validateRoleCode(dto.getRoleCode(), roleId);
        validateRoleName(dto.getRoleName(), roleId);
        validateDataScope(dto.getDataScope());

        role.setRoleCode(dto.getRoleCode().trim());
        role.setRoleName(dto.getRoleName().trim());
        role.setDataScope(dto.getDataScope().trim());
        role.setStatus(dto.getStatus());
        role.setRemark(normalizeText(dto.getRemark()));
        updateById(role);
    }

    @Override
    public void updateStatus(Long roleId, Integer status) {
        SysRole role = getById(roleId);
        if (role == null) {
            throw new BusinessException(21001, "角色不存在");
        }
        if ("ADMIN".equals(role.getRoleCode()) && status != null && status == 0) {
            throw new BusinessException(21008, "系统管理员角色不允许停用");
        }
        role.setStatus(status);
        updateById(role);
    }

    @Override
    public List<RoleOptionVO> listRoleOptions() {
        return list(
            Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getId)
        ).stream().map(role -> new RoleOptionVO(role.getId(), role.getRoleCode(), role.getRoleName())).toList();
    }

    @Override
    public RoleMenuVO getRoleMenus(Long roleId) {
        ensureRoleExists(roleId);
        List<Long> menuIds = sysRoleMenuMapper.selectList(
            Wrappers.<SysRoleMenu>lambdaQuery()
                .eq(SysRoleMenu::getRoleId, roleId)
                .orderByAsc(SysRoleMenu::getMenuId)
        ).stream().map(SysRoleMenu::getMenuId).toList();
        return new RoleMenuVO(roleId, menuIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoleMenus(Long roleId, List<Long> menuIds) {
        ensureRoleExists(roleId);
        List<Long> normalizedMenuIds = normalizeMenuIds(menuIds);
        validateMenusExist(normalizedMenuIds);

        sysRoleMenuMapper.delete(
            Wrappers.<SysRoleMenu>lambdaQuery()
                .eq(SysRoleMenu::getRoleId, roleId)
        );

        for (Long menuId : normalizedMenuIds) {
            SysRoleMenu roleMenu = new SysRoleMenu();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            sysRoleMenuMapper.insert(roleMenu);
        }
    }

    private Map<Long, Integer> buildUserCountMap(List<SysRole> roles) {
        if (roles.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> roleIds = roles.stream().map(SysRole::getId).collect(Collectors.toSet());
        return sysUserRoleMapper.selectList(
            Wrappers.<SysUserRole>lambdaQuery()
                .in(SysUserRole::getRoleId, roleIds)
        ).stream().collect(Collectors.toMap(
            SysUserRole::getRoleId,
            item -> 1,
            Integer::sum
        ));
    }

    private void validateRoleCode(String roleCode, Long excludedId) {
        if (!StringUtils.hasText(roleCode)) {
            throw new BusinessException(21002, "角色编码不能为空");
        }
        LambdaQueryWrapper<SysRole> wrapper = Wrappers.<SysRole>lambdaQuery()
            .eq(SysRole::getRoleCode, roleCode.trim());
        if (excludedId != null) {
            wrapper.ne(SysRole::getId, excludedId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException(21003, "角色编码已存在");
        }
    }

    private void validateRoleName(String roleName, Long excludedId) {
        if (!StringUtils.hasText(roleName)) {
            throw new BusinessException(21004, "角色名称不能为空");
        }
        LambdaQueryWrapper<SysRole> wrapper = Wrappers.<SysRole>lambdaQuery()
            .eq(SysRole::getRoleName, roleName.trim());
        if (excludedId != null) {
            wrapper.ne(SysRole::getId, excludedId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException(21005, "角色名称已存在");
        }
    }

    private void validateDataScope(String dataScope) {
        if (!Set.of("ALL", "SELF").contains(normalizeScope(dataScope))) {
            throw new BusinessException(21006, "数据范围无效");
        }
    }

    private SysRole ensureRoleExists(Long roleId) {
        SysRole role = getById(roleId);
        if (role == null) {
            throw new BusinessException(21001, "角色不存在");
        }
        return role;
    }

    private List<Long> normalizeMenuIds(List<Long> menuIds) {
        if (menuIds == null || menuIds.isEmpty()) {
            return Collections.emptyList();
        }
        return new LinkedHashSet<>(menuIds).stream().filter(item -> item != null && item > 0).toList();
    }

    private void validateMenusExist(List<Long> menuIds) {
        if (menuIds.isEmpty()) {
            return;
        }
        Long menuCount = sysMenuMapper.selectCount(
            Wrappers.<com.lightningwms.modules.system.entity.SysMenu>lambdaQuery()
                .in(com.lightningwms.modules.system.entity.SysMenu::getId, menuIds)
        );
        if (menuCount == null || menuCount != menuIds.size()) {
            throw new BusinessException(21009, "存在无效菜单");
        }
    }

    private String normalizeScope(String dataScope) {
        return StringUtils.hasText(dataScope) ? dataScope.trim() : "";
    }

    private String normalizeText(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }

    private String translateDataScope(String dataScope) {
        if ("ALL".equals(dataScope)) {
            return "全部数据";
        }
        return "仅本人数据";
    }
}
