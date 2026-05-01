package com.lightningwms.modules.auth.vo;

import com.lightningwms.modules.system.vo.MenuTreeVO;

import java.util.List;

public class LoginUserInfoVO {

    private Long id;
    private String username;
    private String realName;
    private String avatar;
    private List<String> roles;
    private List<String> permissions;
    private List<MenuTreeVO> menus;

    public LoginUserInfoVO() {
    }

    public LoginUserInfoVO(Long id, String username, String realName, String avatar, List<String> roles, List<String> permissions, List<MenuTreeVO> menus) {
        this.id = id;
        this.username = username;
        this.realName = realName;
        this.avatar = avatar;
        this.roles = roles;
        this.permissions = permissions;
        this.menus = menus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }

    public List<MenuTreeVO> getMenus() {
        return menus;
    }

    public void setMenus(List<MenuTreeVO> menus) {
        this.menus = menus;
    }
}
