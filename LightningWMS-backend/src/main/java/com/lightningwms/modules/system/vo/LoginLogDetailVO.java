package com.lightningwms.modules.system.vo;

import java.time.LocalDateTime;

public class LoginLogDetailVO {

    private Long id;
    private String username;
    private String actionType;
    private String actionTypeText;
    private String loginStatus;
    private String loginStatusText;
    private String ip;
    private String browser;
    private String os;
    private String message;
    private LocalDateTime loginTime;

    public LoginLogDetailVO() {
    }

    public LoginLogDetailVO(
        Long id,
        String username,
        String actionType,
        String actionTypeText,
        String loginStatus,
        String loginStatusText,
        String ip,
        String browser,
        String os,
        String message,
        LocalDateTime loginTime
    ) {
        this.id = id;
        this.username = username;
        this.actionType = actionType;
        this.actionTypeText = actionTypeText;
        this.loginStatus = loginStatus;
        this.loginStatusText = loginStatusText;
        this.ip = ip;
        this.browser = browser;
        this.os = os;
        this.message = message;
        this.loginTime = loginTime;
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

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getActionTypeText() {
        return actionTypeText;
    }

    public void setActionTypeText(String actionTypeText) {
        this.actionTypeText = actionTypeText;
    }

    public String getLoginStatus() {
        return loginStatus;
    }

    public void setLoginStatus(String loginStatus) {
        this.loginStatus = loginStatus;
    }

    public String getLoginStatusText() {
        return loginStatusText;
    }

    public void setLoginStatusText(String loginStatusText) {
        this.loginStatusText = loginStatusText;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }
}
