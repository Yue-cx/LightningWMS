package com.lightningwms.modules.system.vo;

public class RoleDetailVO {

    private Long id;
    private String roleCode;
    private String roleName;
    private String dataScope;
    private Integer status;
    private String remark;

    public RoleDetailVO() {
    }

    public RoleDetailVO(Long id, String roleCode, String roleName, String dataScope, Integer status, String remark) {
        this.id = id;
        this.roleCode = roleCode;
        this.roleName = roleName;
        this.dataScope = dataScope;
        this.status = status;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getDataScope() {
        return dataScope;
    }

    public void setDataScope(String dataScope) {
        this.dataScope = dataScope;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
