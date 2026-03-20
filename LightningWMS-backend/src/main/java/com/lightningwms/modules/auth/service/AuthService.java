package com.lightningwms.modules.auth.service;

import com.lightningwms.modules.auth.dto.LoginRequest;
import com.lightningwms.modules.auth.vo.LoginResponseVO;
import com.lightningwms.modules.auth.vo.LoginUserInfoVO;

import java.util.List;
import java.util.Map;

public interface AuthService {

    LoginResponseVO login(LoginRequest request);

    LoginUserInfoVO currentUser();

    List<Map<String, Object>> routes();
}

