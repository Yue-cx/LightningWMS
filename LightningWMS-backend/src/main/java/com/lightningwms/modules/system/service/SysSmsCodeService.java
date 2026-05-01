package com.lightningwms.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.modules.system.entity.SysSmsCode;

public interface SysSmsCodeService extends IService<SysSmsCode> {

    String sendCode(String bizType, String username, String phone);

    void verifyCode(String bizType, String username, String phone, String code);

    String sendForgotPasswordCode(String username, String phone);

    void verifyForgotPasswordCode(String username, String phone, String code);

    String sendRegisterCode(String username, String phone);

    void verifyRegisterCode(String username, String phone, String code);
}
