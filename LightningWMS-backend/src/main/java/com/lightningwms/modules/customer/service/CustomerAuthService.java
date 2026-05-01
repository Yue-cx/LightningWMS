package com.lightningwms.modules.customer.service;

import com.lightningwms.modules.customer.dto.CustomerForgotPasswordCodeRequest;
import com.lightningwms.modules.customer.dto.CustomerForgotPasswordRequest;
import com.lightningwms.modules.customer.dto.CustomerLoginRequest;
import com.lightningwms.modules.customer.dto.CustomerRegisterCodeRequest;
import com.lightningwms.modules.customer.dto.CustomerRegisterRequest;
import com.lightningwms.modules.customer.dto.CustomerWechatLoginRequest;
import com.lightningwms.modules.customer.vo.CustomerLoginResponseVO;
import com.lightningwms.modules.customer.vo.CustomerProfileVO;

import java.util.Map;

public interface CustomerAuthService {

    Map<String, String> sendRegisterCode(CustomerRegisterCodeRequest request);

    void register(CustomerRegisterRequest request);

    CustomerLoginResponseVO login(CustomerLoginRequest request);

    CustomerLoginResponseVO loginByWechat(CustomerWechatLoginRequest request);

    Map<String, String> sendForgotPasswordCode(CustomerForgotPasswordCodeRequest request);

    void forgotPassword(CustomerForgotPasswordRequest request);

    CustomerProfileVO currentUser(String authorization);
}
