package com.lightningwms.modules.system.vo;

public class RoleListVO {

    private Long id;
    private String roleCode;
    private String roleName;
    private String dataScope;
    private String dataScopeText;
    private Integer status;
    private String statusText;
    private Integer userCount;
    private String remark;

    public RoleListVO() {
    }

    public RoleListVO(
        Long id,
        String roleCode,
        String roleName,
        String dataScope,
        String dataScopeText,
        Integer status,
        String statusText,
        Integer userCount,
        String remark
    ) {
        this.id = id;
        this.roleCode = roleCode;
        this.roleName = roleName;
        this.dataScope = dataScope;
        this.dataScopeText = dataScopeText;
        this.status = status;
        this.statusText = statusText;
        this.userCount = userCount;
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

    public String getDataScopeText() {
        return dataScopeText;
    }

    public void setDataScopeText(String dataScopeText) {
        this.dataScopeText = dataScopeText;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public Integer getUserCount() {
        return userCount;
    }

    public void setUserCount(Integer userCount) {
        this.userCount = userCount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
