package com.lightningwms.modules.system.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RoleMenuSaveDTO {

    @NotNull(message = "菜单列表不能为空")
    private List<Long> menuIds;

    public List<Long> getMenuIds() {
        return menuIds;
    }

    public void setMenuIds(List<Long> menuIds) {
        this.menuIds = menuIds;
    }
}
