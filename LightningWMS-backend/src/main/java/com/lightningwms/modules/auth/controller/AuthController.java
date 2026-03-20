package com.lightningwms.modules.auth.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.auth.dto.LoginRequest;
import com.lightningwms.modules.auth.service.AuthService;
import com.lightningwms.modules.auth.vo.LoginResponseVO;
import com.lightningwms.modules.auth.vo.LoginUserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.success("退出成功", null);
    }

    @GetMapping("/me")
    public ApiResponse<LoginUserInfoVO> me() {
        return ApiResponse.success(authService.currentUser());
    }

    @GetMapping("/routers")
    public ApiResponse<List<Map<String, Object>>> routers() {
        return ApiResponse.success(authService.routes());
    }

    @PutMapping("/password")
    public ApiResponse<Void> updatePassword() {
        return ApiResponse.success("密码修改接口骨架已就绪", null);
    }
}

