package com.lightningwms.modules.customer.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.customer.dto.CustomerForgotPasswordCodeRequest;
import com.lightningwms.modules.customer.dto.CustomerForgotPasswordRequest;
import com.lightningwms.modules.customer.dto.CustomerLoginRequest;
import com.lightningwms.modules.customer.dto.CustomerRegisterCodeRequest;
import com.lightningwms.modules.customer.dto.CustomerRegisterRequest;
import com.lightningwms.modules.customer.dto.CustomerWechatLoginRequest;
import com.lightningwms.modules.customer.service.CustomerAuthService;
import com.lightningwms.modules.customer.vo.CustomerLoginResponseVO;
import com.lightningwms.modules.customer.vo.CustomerProfileVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/customer/auth")
public class CustomerAuthController {

    private final CustomerAuthService customerAuthService;

    public CustomerAuthController(CustomerAuthService customerAuthService) {
        this.customerAuthService = customerAuthService;
    }

    @PostMapping("/register/code")
    public ApiResponse<Map<String, String>> sendRegisterCode(@Valid @RequestBody CustomerRegisterCodeRequest request) {
        return ApiResponse.success("验证码发送成功", customerAuthService.sendRegisterCode(request));
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody CustomerRegisterRequest request) {
        customerAuthService.register(request);
        return ApiResponse.success("注册成功", null);
    }

    @PostMapping("/login")
    public ApiResponse<CustomerLoginResponseVO> login(@Valid @RequestBody CustomerLoginRequest request) {
        return ApiResponse.success(customerAuthService.login(request));
    }

    @PostMapping("/wechat-login")
    public ApiResponse<CustomerLoginResponseVO> wechatLogin(@Valid @RequestBody CustomerWechatLoginRequest request) {
        return ApiResponse.success(customerAuthService.loginByWechat(request));
    }

    @PostMapping("/forgot-password/code")
    public ApiResponse<Map<String, String>> sendForgotPasswordCode(@Valid @RequestBody CustomerForgotPasswordCodeRequest request) {
        return ApiResponse.success("验证码发送成功", customerAuthService.sendForgotPasswordCode(request));
    }

    @PutMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody CustomerForgotPasswordRequest request) {
        customerAuthService.forgotPassword(request);
        return ApiResponse.success("密码重置成功", null);
    }

    @GetMapping("/me")
    public ApiResponse<CustomerProfileVO> currentUser(
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(customerAuthService.currentUser(authorization));
    }
}
