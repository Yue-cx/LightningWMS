package com.lightningwms.modules.customer.vo;

public class CustomerLoginResponseVO {

    private String token;
    private CustomerProfileVO userInfo;

    public CustomerLoginResponseVO() {
    }

    public CustomerLoginResponseVO(String token, CustomerProfileVO userInfo) {
        this.token = token;
        this.userInfo = userInfo;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public CustomerProfileVO getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(CustomerProfileVO userInfo) {
        this.userInfo = userInfo;
    }
}
