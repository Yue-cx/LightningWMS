package com.lightningwms.modules.auth.vo;

public class LoginResponseVO {

    private String token;
    private LoginUserInfoVO userInfo;

    public LoginResponseVO() {
    }

    public LoginResponseVO(String token, LoginUserInfoVO userInfo) {
        this.token = token;
        this.userInfo = userInfo;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LoginUserInfoVO getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(LoginUserInfoVO userInfo) {
        this.userInfo = userInfo;
    }
}

