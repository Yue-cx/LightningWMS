package com.lightningwms.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.system.dto.MenuSaveDTO;
import com.lightningwms.modules.system.entity.SysMenu;
import com.lightningwms.modules.system.entity.SysRoleMenu;
import com.lightningwms.modules.system.entity.SysUserRole;
import com.lightningwms.modules.system.mapper.SysMenuMapper;
import com.lightningwms.modules.system.mapper.SysRoleMenuMapper;
import com.lightningwms.modules.system.mapper.SysUserRoleMapper;
import com.lightningwms.modules.system.service.SysMenuService;
import com.lightningwms.modules.system.vo.MenuDetailVO;
import com.lightningwms.modules.system.vo.MenuTreeVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl implements SysMenuService {

    private static final Set<String> HIDDEN_FRONTEND_PATHS = Set.of(
        "/system/menu",
        "/system/dict",
        "/system/config"
    );
    private static final List<String> HIDDEN_FRONTEND_PERMISSION_PREFIXES = List.of(
        "system:menu:",
        "system:dict:",
        "system:config:"
    );

    private final SysMenuMapper sysMenuMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;

    public SysMenuServiceImpl(
        SysMenuMapper sysMenuMapper,
        SysUserRoleMapper sysUserRoleMapper,
        SysRoleMenuMapper sysRoleMenuMapper
    ) {
        this.sysMenuMapper = sysMenuMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
    }

    @Override
    public List<MenuTreeVO> listMenuTree() {
        List<SysMenu> menuList = sysMenuMapper.selectList(
            Wrappers.<SysMenu>lambdaQuery()
                .orderByAsc(SysMenu::getSortNo)
                .orderByAsc(SysMenu::getId)
        ).stream()
            .filter(this::isFrontendVisibleMenu)
            .toList();
        return buildTree(menuList);
    }

    @Override
    public List<MenuTreeVO> listMenusByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }
        List<Long> roleIds = sysUserRoleMapper.selectList(
            Wrappers.<SysUserRole>lambdaQuery()
                .eq(SysUserRole::getUserId, userId)
        ).stream().map(SysUserRole::getRoleId).distinct().toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }

        Set<Long> selectedMenuIds = sysRoleMenuMapper.selectList(
            Wrappers.<SysRoleMenu>lambdaQuery()
                .in(SysRoleMenu::getRoleId, roleIds)
        ).stream().map(SysRoleMenu::getMenuId).collect(Collectors.toCollection(LinkedHashSet::new));
        if (selectedMenuIds.isEmpty()) {
            return List.of();
        }

        List<SysMenu> allEnabledMenus = sysMenuMapper.selectList(
            Wrappers.<SysMenu>lambdaQuery()
                .eq(SysMenu::getStatus, 1)
                .eq(SysMenu::getMenuType, "MENU")
                .orderByAsc(SysMenu::getSortNo)
                .orderByAsc(SysMenu::getId)
        ).stream()
            .filter(this::isFrontendVisibleMenu)
            .toList();
        if (allEnabledMenus.isEmpty()) {
            return List.of();
        }

        Map<Long, SysMenu> menuMap = allEnabledMenus.stream().collect(Collectors.toMap(SysMenu::getId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Set<Long> visibleMenuIds = new LinkedHashSet<>();
        for (Long menuId : selectedMenuIds) {
            appendMenuAncestors(menuId, menuMap, visibleMenuIds);
        }

        List<SysMenu> visibleMenus = allEnabledMenus.stream()
            .filter(menu -> visibleMenuIds.contains(menu.getId()))
            .toList();
        return buildTree(visibleMenus);
    }

    @Override
    public MenuDetailVO getMenuDetail(Long id) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException(24001, "菜单不存在");
        }
        return toDetailVO(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createMenu(MenuSaveDTO dto) {
        validateMenu(dto, null);
        SysMenu menu = new SysMenu();
        fillMenu(menu, dto);
        sysMenuMapper.insert(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMenu(Long id, MenuSaveDTO dto) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException(24001, "菜单不存在");
        }
        validateMenu(dto, id);
        fillMenu(menu, dto);
        sysMenuMapper.updateById(menu);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        validateStatus(status);
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException(24001, "菜单不存在");
        }
        menu.setStatus(status);
        sysMenuMapper.updateById(menu);
    }

    private void validateMenu(MenuSaveDTO dto, Long excludedId) {
        validateStatus(dto.getStatus());
        validateParent(dto.getParentId(), excludedId);
        validateMenuType(dto.getMenuType());
        validateMenuName(dto.getParentId(), dto.getMenuName(), excludedId);
    }

    private void validateParent(Long parentId, Long excludedId) {
        if (parentId == null || parentId < 0) {
            throw new BusinessException(24002, "父级菜单无效");
        }
        if (parentId == 0) {
            return;
        }
        SysMenu parentMenu = sysMenuMapper.selectById(parentId);
        if (parentMenu == null) {
            throw new BusinessException(24003, "父级菜单不存在");
        }
        if (excludedId != null && excludedId.equals(parentId)) {
            throw new BusinessException(24004, "父级菜单不能选择自身");
        }
        if (excludedId != null) {
            ensureNotDescendant(parentId, excludedId);
        }
    }

    private void validateMenuType(String menuType) {
        String normalizedType = normalizeText(menuType);
        if (!"MENU".equalsIgnoreCase(normalizedType) && !"BUTTON".equalsIgnoreCase(normalizedType)) {
            throw new BusinessException(24005, "菜单类型无效");
        }
    }

    private void validateMenuName(Long parentId, String menuName, Long excludedId) {
        String normalizedName = normalizeText(menuName);
        if (!StringUtils.hasText(normalizedName)) {
            throw new BusinessException(24006, "菜单名称不能为空");
        }
        LambdaQueryWrapper<SysMenu> wrapper = Wrappers.<SysMenu>lambdaQuery()
            .eq(SysMenu::getParentId, parentId == null ? 0L : parentId)
            .eq(SysMenu::getMenuName, normalizedName);
        if (excludedId != null) {
            wrapper.ne(SysMenu::getId, excludedId);
        }
        if (sysMenuMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(24007, "同级菜单名称已存在");
        }
    }

    private void validateStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(24008, "状态值无效");
        }
    }

    private void fillMenu(SysMenu menu, MenuSaveDTO dto) {
        menu.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        menu.setMenuName(normalizeText(dto.getMenuName()));
        menu.setMenuType(normalizeType(dto.getMenuType()));
        menu.setPath(normalizeText(dto.getPath()));
        menu.setComponent(normalizeText(dto.getComponent()));
        menu.setPerms(normalizeText(dto.getPerms()));
        menu.setIcon(normalizeText(dto.getIcon()));
        menu.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        menu.setStatus(dto.getStatus());
        menu.setRemark(normalizeText(dto.getRemark()));
    }

    private void ensureNotDescendant(Long parentId, Long currentId) {
        Long cursor = parentId;
        while (cursor != null && cursor > 0) {
            if (cursor.equals(currentId)) {
                throw new BusinessException(24009, "父级菜单不能选择当前菜单的子级");
            }
            SysMenu current = sysMenuMapper.selectById(cursor);
            if (current == null) {
                return;
            }
            cursor = current.getParentId();
        }
    }

    private List<MenuTreeVO> buildTree(List<SysMenu> menuList) {
        if (menuList.isEmpty()) {
            return List.of();
        }
        Map<Long, MenuTreeVO> menuMap = new LinkedHashMap<>();
        for (SysMenu menu : menuList) {
            menuMap.put(menu.getId(), toTreeVO(menu));
        }
        List<MenuTreeVO> rootList = new ArrayList<>();
        for (MenuTreeVO menu : menuMap.values()) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                rootList.add(menu);
                continue;
            }
            MenuTreeVO parent = menuMap.get(menu.getParentId());
            if (parent == null) {
                rootList.add(menu);
                continue;
            }
            parent.getChildren().add(menu);
        }
        sortTree(rootList);
        return rootList;
    }

    private void appendMenuAncestors(Long menuId, Map<Long, SysMenu> menuMap, Set<Long> visibleMenuIds) {
        Long cursor = menuId;
        while (cursor != null && cursor > 0) {
            SysMenu menu = menuMap.get(cursor);
            if (menu == null) {
                return;
            }
            visibleMenuIds.add(menu.getId());
            cursor = menu.getParentId();
        }
    }

    private void sortTree(List<MenuTreeVO> menus) {
        menus.sort(Comparator.comparing(MenuTreeVO::getSortNo).thenComparing(MenuTreeVO::getId));
        for (MenuTreeVO menu : menus) {
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                sortTree(menu.getChildren());
            }
        }
    }

    private MenuTreeVO toTreeVO(SysMenu menu) {
        return new MenuTreeVO(
            menu.getId(),
            menu.getParentId(),
            menu.getMenuName(),
            menu.getMenuType(),
            menu.getPath(),
            menu.getComponent(),
            menu.getPerms(),
            menu.getIcon(),
            menu.getSortNo(),
            menu.getStatus(),
            translateStatus(menu.getStatus()),
            menu.getRemark()
        );
    }

    private MenuDetailVO toDetailVO(SysMenu menu) {
        return new MenuDetailVO(
            menu.getId(),
            menu.getParentId(),
            menu.getMenuName(),
            menu.getMenuType(),
            menu.getPath(),
            menu.getComponent(),
            menu.getPerms(),
            menu.getIcon(),
            menu.getSortNo(),
            menu.getStatus(),
            menu.getRemark()
        );
    }

    private String normalizeType(String menuType) {
        return StringUtils.hasText(menuType) ? menuType.trim().toUpperCase() : "MENU";
    }

    private String normalizeText(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }

    private boolean isFrontendVisibleMenu(SysMenu menu) {
        if (menu == null) {
            return false;
        }
        if (HIDDEN_FRONTEND_PATHS.contains(menu.getPath())) {
            return false;
        }
        String perms = menu.getPerms();
        if (!StringUtils.hasText(perms)) {
            return true;
        }
        return HIDDEN_FRONTEND_PERMISSION_PREFIXES.stream().noneMatch(perms::startsWith);
    }

    private String translateStatus(Integer status) {
        return status != null && status == 1 ? "启用" : "停用";
    }
}
