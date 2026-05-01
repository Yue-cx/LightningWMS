package com.lightningwms.modules.auth.controller;

import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.auth.dto.ForgotPasswordCodeRequest;
import com.lightningwms.modules.auth.dto.ForgotPasswordRequest;
import com.lightningwms.modules.auth.dto.LoginRequest;
import com.lightningwms.modules.auth.dto.RegisterCodeRequest;
import com.lightningwms.modules.auth.dto.RegisterRequest;
import com.lightningwms.modules.auth.dto.UpdatePasswordRequest;
import com.lightningwms.modules.auth.dto.UpdateProfileRequest;
import com.lightningwms.modules.auth.service.AuthService;
import com.lightningwms.modules.auth.vo.AuthProfileVO;
import com.lightningwms.modules.auth.vo.LoginResponseVO;
import com.lightningwms.modules.auth.vo.LoginUserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponseVO> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.success("注册成功，请使用新账号登录", null);
    }

    @PostMapping("/register/code")
    public ApiResponse<Map<String, String>> registerCode(@Valid @RequestBody RegisterCodeRequest request) {
        Map<String, String> data = authService.sendRegisterCode(request);
        return ApiResponse.success("验证码已发送，请注意查收", data);
    }

    @PutMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ApiResponse.success("密码重置成功，请重新登录", null);
    }

    @PostMapping("/forgot-password/code")
    public ApiResponse<Map<String, String>> forgotPasswordCode(@Valid @RequestBody ForgotPasswordCodeRequest request) {
        Map<String, String> data = authService.sendForgotPasswordCode(request);
        return ApiResponse.success("验证码已发送，请注意查收", data);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.success("退出成功", null);
    }

    @GetMapping("/me")
    public ApiResponse<LoginUserInfoVO> me(
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(authService.currentUser(authorization));
    }

    @GetMapping("/profile")
    public ApiResponse<AuthProfileVO> profile(
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(authService.currentProfile(authorization));
    }

    @PutMapping("/profile")
    @OperationLog(module = "个人中心", businessType = "UPDATE", remark = "更新个人信息")
    public ApiResponse<Void> updateProfile(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @Valid @RequestBody UpdateProfileRequest request
    ) {
        authService.updateProfile(authorization, request);
        return ApiResponse.success("个人信息更新成功", null);
    }

    @GetMapping("/routers")
    public ApiResponse<List<Map<String, Object>>> routers() {
        return ApiResponse.success(authService.routes());
    }

    @PutMapping("/password")
    public ApiResponse<Void> updatePassword(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @Valid @RequestBody UpdatePasswordRequest request
    ) {
        authService.updatePassword(authorization, request);
        return ApiResponse.success("密码修改成功，请重新登录", null);
    }
}
