package com.lightningwms.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.UserSaveDTO;
import com.lightningwms.modules.system.entity.SysRole;
import com.lightningwms.modules.system.entity.SysRoleMenu;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.entity.SysUserRole;
import com.lightningwms.modules.system.entity.SysMenu;
import com.lightningwms.modules.system.mapper.SysMenuMapper;
import com.lightningwms.modules.system.mapper.SysRoleMapper;
import com.lightningwms.modules.system.mapper.SysRoleMenuMapper;
import com.lightningwms.modules.system.mapper.SysUserMapper;
import com.lightningwms.modules.system.mapper.SysUserRoleMapper;
import com.lightningwms.modules.system.service.SysUserService;
import com.lightningwms.modules.system.vo.RoleOptionVO;
import com.lightningwms.modules.system.vo.UserDetailVO;
import com.lightningwms.modules.system.vo.UserExportVO;
import com.lightningwms.modules.system.vo.UserListVO;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysMenuMapper sysMenuMapper;

    public SysUserServiceImpl(
        SysUserRoleMapper sysUserRoleMapper,
        SysRoleMapper sysRoleMapper,
        SysRoleMenuMapper sysRoleMenuMapper,
        SysMenuMapper sysMenuMapper
    ) {
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.sysMenuMapper = sysMenuMapper;
    }

    @Override
    public Optional<SysUser> getByUsername(String username) {
        SysUser user = lambdaQuery()
            .eq(SysUser::getUsername, username)
            .one();
        return Optional.ofNullable(user);
    }

    @Override
    public List<String> listRoleCodesByUserId(Long userId) {
        List<SysUserRole> relations = sysUserRoleMapper.selectList(
            Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId)
        );
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = relations.stream()
            .map(SysUserRole::getRoleId)
            .toList();
        return sysRoleMapper.selectBatchIds(roleIds).stream()
            .filter(role -> role.getStatus() != null && role.getStatus() == 1)
            .map(SysRole::getRoleCode)
            .filter(StringUtils::hasText)
            .toList();
    }

    @Override
    public List<String> listPermissionCodesByUserId(Long userId) {
        List<SysUserRole> relations = sysUserRoleMapper.selectList(
            Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId)
        );
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> roleIds = relations.stream().map(SysUserRole::getRoleId).collect(Collectors.toSet());
        List<SysRole> roles = sysRoleMapper.selectBatchIds(roleIds);
        Set<Long> enabledRoleIds = roles.stream()
            .filter(role -> role.getStatus() != null && role.getStatus() == 1)
            .map(SysRole::getId)
            .collect(Collectors.toSet());
        if (enabledRoleIds.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> menuIds = sysRoleMenuMapper.selectList(
            Wrappers.<SysRoleMenu>lambdaQuery().in(SysRoleMenu::getRoleId, enabledRoleIds)
        ).stream().map(SysRoleMenu::getMenuId).collect(Collectors.toSet());
        if (menuIds.isEmpty()) {
            return Collections.emptyList();
        }
        return sysMenuMapper.selectBatchIds(menuIds).stream()
            .filter(menu -> menu.getStatus() != null && menu.getStatus() == 1)
            .map(SysMenu::getPerms)
            .filter(StringUtils::hasText)
            .collect(Collectors.toCollection(LinkedHashSet::new))
            .stream()
            .toList();
    }

    @Override
    public PageResponse<UserListVO> pageUsers(
        long current,
        long size,
        String username,
        String realName,
        Long roleId,
        Integer status,
        String phone,
        String email
    ) {
        Set<Long> roleUserIds = findUserIdsByRole(roleId);
        if (roleId != null && (roleUserIds == null || roleUserIds.isEmpty())) {
            return new PageResponse<>(Collections.emptyList(), 0, current, size);
        }
        LambdaQueryWrapper<SysUser> wrapper = buildUserQueryWrapper(username, realName, roleUserIds, status, phone, email);
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> page = page(new Page<>(current, size), wrapper);
        List<SysUser> users = page.getRecords();

        Map<Long, String> roleNameMap = buildUserRoleNameMap(users);

        List<UserListVO> records = users.stream()
            .map(user -> new UserListVO(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                roleNameMap.getOrDefault(user.getId(), ""),
                user.getStatus(),
                user.getStatus() != null && user.getStatus() == 1 ? "启用" : "停用",
                user.getPhone(),
                user.getEmail(),
                user.getAvatar()
            ))
            .toList();

        return new PageResponse<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public List<UserExportVO> listUsersForExport(
        String username,
        String realName,
        Long roleId,
        Integer status,
        String phone,
        String email
    ) {
        Set<Long> roleUserIds = findUserIdsByRole(roleId);
        if (roleId != null && (roleUserIds == null || roleUserIds.isEmpty())) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<SysUser> wrapper = buildUserQueryWrapper(username, realName, roleUserIds, status, phone, email);
        wrapper.orderByAsc(SysUser::getId);
        List<SysUser> users = list(wrapper);
        Map<Long, String> roleNameMap = buildUserRoleNameMap(users);
        return users.stream()
            .map(user -> new UserExportVO(
                user.getUsername(),
                user.getRealName(),
                roleNameMap.getOrDefault(user.getId(), ""),
                user.getStatus() != null && user.getStatus() == 1 ? "启用" : "停用",
                user.getPhone(),
                user.getEmail(),
                user.getLastLoginTime(),
                user.getCreateTime(),
                user.getRemark()
            ))
            .toList();
    }

    @Override
    public UserDetailVO getUserDetail(Long userId) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(20001, "用户不存在");
        }
        List<Long> roleIds = sysUserRoleMapper.selectList(
            Wrappers.<SysUserRole>lambdaQuery()
                .eq(SysUserRole::getUserId, userId)
                .orderByAsc(SysUserRole::getRoleId)
        ).stream().map(SysUserRole::getRoleId).toList();
        Long roleId = roleIds.isEmpty() ? null : roleIds.get(0);
        return new UserDetailVO(
            user.getId(),
            user.getUsername(),
            user.getRealName(),
            user.getPhone(),
            user.getEmail(),
            user.getAvatar(),
            roleId,
            roleIds,
            user.getStatus(),
            user.getRemark()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(UserSaveDTO dto) {
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException(20002, "新增用户时密码不能为空");
        }
        validateUsernameUnique(dto.getUsername(), null);
        List<Long> roleIds = normalizeRoleIds(dto.getRoleId(), dto.getRoleIds());
        validateRoles(roleIds);

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername().trim());
        user.setPassword(dto.getPassword());
        user.setRealName(dto.getRealName().trim());
        user.setPhone(normalizeText(dto.getPhone()));
        user.setEmail(normalizeText(dto.getEmail()));
        user.setAvatar(normalizeText(dto.getAvatar()));
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        user.setRemark(normalizeText(dto.getRemark()));
        save(user);

        bindUserRoles(user.getId(), roleIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long userId, UserSaveDTO dto) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(20001, "用户不存在");
        }
        validateUsernameUnique(dto.getUsername(), userId);
        List<Long> roleIds = normalizeRoleIds(dto.getRoleId(), dto.getRoleIds());
        validateRoles(roleIds);

        user.setUsername(dto.getUsername().trim());
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(dto.getPassword());
        }
        user.setRealName(dto.getRealName().trim());
        user.setPhone(normalizeText(dto.getPhone()));
        user.setEmail(normalizeText(dto.getEmail()));
        user.setAvatar(normalizeText(dto.getAvatar()));
        user.setStatus(dto.getStatus() == null ? user.getStatus() : dto.getStatus());
        user.setRemark(normalizeText(dto.getRemark()));
        updateById(user);

        bindUserRoles(userId, roleIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserRoles(Long userId, List<Long> roleIds) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(20001, "用户不存在");
        }
        List<Long> normalizedRoleIds = normalizeRoleIds(null, roleIds);
        validateRoles(normalizedRoleIds);
        bindUserRoles(userId, normalizedRoleIds);
    }

    @Override
    public void updateStatus(Long userId, Integer status) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(20001, "用户不存在");
        }
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public List<RoleOptionVO> listRoleOptions() {
        return sysRoleMapper.selectList(
            Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getId)
        ).stream().map(role -> new RoleOptionVO(role.getId(), role.getRoleCode(), role.getRoleName())).toList();
    }

    private Map<Long, String> buildUserRoleNameMap(List<SysUser> users) {
        if (users.isEmpty()) {
            return Collections.emptyMap();
        }

        Set<Long> userIds = users.stream()
            .map(SysUser::getId)
            .collect(Collectors.toSet());

        List<SysUserRole> relations = sysUserRoleMapper.selectList(
            Wrappers.<SysUserRole>lambdaQuery().in(SysUserRole::getUserId, userIds)
        );
        if (relations.isEmpty()) {
            return Collections.emptyMap();
        }

        Set<Long> roleIds = relations.stream()
            .map(SysUserRole::getRoleId)
            .collect(Collectors.toSet());
        Map<Long, SysRole> roleMap = sysRoleMapper.selectBatchIds(roleIds).stream()
            .collect(Collectors.toMap(SysRole::getId, Function.identity()));

        return relations.stream()
            .collect(Collectors.groupingBy(
                SysUserRole::getUserId,
                Collectors.mapping(
                    relation -> {
                        SysRole role = roleMap.get(relation.getRoleId());
                        return role == null ? "" : role.getRoleName();
                    },
                    Collectors.collectingAndThen(
                        Collectors.filtering(StringUtils::hasText, Collectors.toList()),
                        roleNames -> String.join("、", roleNames)
                    )
                )
            ));
    }

    private LambdaQueryWrapper<SysUser> buildUserQueryWrapper(
        String username,
        String realName,
        Set<Long> roleUserIds,
        Integer status,
        String phone,
        String email
    ) {
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username.trim());
        }
        if (StringUtils.hasText(realName)) {
            wrapper.like(SysUser::getRealName, realName.trim());
        }
        if (roleUserIds != null) {
            wrapper.in(SysUser::getId, roleUserIds);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        if (StringUtils.hasText(phone)) {
            wrapper.like(SysUser::getPhone, phone.trim());
        }
        if (StringUtils.hasText(email)) {
            wrapper.like(SysUser::getEmail, email.trim());
        }
        return wrapper;
    }

    private Set<Long> findUserIdsByRole(Long roleId) {
        if (roleId == null) {
            return null;
        }
        return sysUserRoleMapper.selectList(
            Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getRoleId, roleId)
        ).stream().map(SysUserRole::getUserId).collect(Collectors.toSet());
    }

    private void validateUsernameUnique(String username, Long excludedId) {
        if (!StringUtils.hasText(username)) {
            throw new BusinessException(20003, "账号不能为空");
        }
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.<SysUser>lambdaQuery()
            .eq(SysUser::getUsername, username.trim());
        if (excludedId != null) {
            wrapper.ne(SysUser::getId, excludedId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException(20004, "账号已存在");
        }
    }

    private void validateRoles(List<Long> roleIds) {
        if (roleIds.isEmpty()) {
            throw new BusinessException(20005, "请至少选择一个有效角色");
        }
        List<SysRole> roles = sysRoleMapper.selectBatchIds(roleIds);
        if (roles.size() != roleIds.size()) {
            throw new BusinessException(20005, "所选角色不存在或已停用");
        }
        boolean hasInvalidRole = roles.stream().anyMatch(role -> role.getStatus() == null || role.getStatus() != 1);
        if (hasInvalidRole) {
            throw new BusinessException(20005, "所选角色不存在或已停用");
        }
    }

    private void bindUserRoles(Long userId, List<Long> roleIds) {
        sysUserRoleMapper.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId));
        for (Long roleId : roleIds) {
            SysUserRole relation = new SysUserRole();
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            sysUserRoleMapper.insert(relation);
        }
    }

    private List<Long> normalizeRoleIds(Long roleId, List<Long> roleIds) {
        if (roleIds != null && !roleIds.isEmpty()) {
            return new LinkedHashSet<>(roleIds).stream()
                .filter(item -> item != null && item > 0)
                .toList();
        }
        if (roleId != null && roleId > 0) {
            return List.of(roleId);
        }
        return Collections.emptyList();
    }

    private String normalizeText(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }
}
