package com.lightningwms.modules.customer.dto;

import jakarta.validation.constraints.NotBlank;

public class CustomerWechatLoginRequest {

    @NotBlank(message = "微信登录 code 不能为空")
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
