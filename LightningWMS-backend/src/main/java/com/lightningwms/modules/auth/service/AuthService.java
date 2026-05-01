package com.lightningwms.modules.auth.service;

import com.lightningwms.modules.auth.dto.LoginRequest;
import com.lightningwms.modules.auth.dto.RegisterCodeRequest;
import com.lightningwms.modules.auth.dto.RegisterRequest;
import com.lightningwms.modules.auth.dto.ForgotPasswordCodeRequest;
import com.lightningwms.modules.auth.dto.ForgotPasswordRequest;
import com.lightningwms.modules.auth.dto.UpdateProfileRequest;
import com.lightningwms.modules.auth.dto.UpdatePasswordRequest;
import com.lightningwms.modules.auth.vo.AuthProfileVO;
import com.lightningwms.modules.auth.vo.LoginResponseVO;
import com.lightningwms.modules.auth.vo.LoginUserInfoVO;

import java.util.List;
import java.util.Map;

public interface AuthService {

    LoginResponseVO login(LoginRequest request);

    Map<String, String> sendRegisterCode(RegisterCodeRequest request);

    void register(RegisterRequest request);

    Map<String, String> sendForgotPasswordCode(ForgotPasswordCodeRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void updatePassword(String authorization, UpdatePasswordRequest request);

    LoginUserInfoVO currentUser(String authorization);

    AuthProfileVO currentProfile(String authorization);

    void updateProfile(String authorization, UpdateProfileRequest request);

    List<Map<String, Object>> routes();
}
