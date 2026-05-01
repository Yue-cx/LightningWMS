package com.lightningwms.modules.system.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class UserRoleAssignDTO {

    @NotEmpty(message = "请至少选择一个角色")
    private List<Long> roleIds;

    public List<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(List<Long> roleIds) {
        this.roleIds = roleIds;
    }
}
