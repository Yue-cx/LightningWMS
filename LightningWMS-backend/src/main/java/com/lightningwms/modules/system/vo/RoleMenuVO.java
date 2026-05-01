package com.lightningwms.modules.system.vo;

import java.util.Collections;
import java.util.List;

public class RoleMenuVO {

    private Long roleId;
    private List<Long> checkedMenuIds = Collections.emptyList();

    public RoleMenuVO() {
    }

    public RoleMenuVO(Long roleId, List<Long> checkedMenuIds) {
        this.roleId = roleId;
        this.checkedMenuIds = checkedMenuIds;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public List<Long> getCheckedMenuIds() {
        return checkedMenuIds;
    }

    public void setCheckedMenuIds(List<Long> checkedMenuIds) {
        this.checkedMenuIds = checkedMenuIds;
    }
}
