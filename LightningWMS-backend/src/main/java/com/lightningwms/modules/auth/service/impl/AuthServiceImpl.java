package com.lightningwms.modules.auth.service.impl;

import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.auth.dto.LoginRequest;
import com.lightningwms.modules.auth.service.AuthService;
import com.lightningwms.modules.auth.vo.LoginResponseVO;
import com.lightningwms.modules.auth.vo.LoginUserInfoVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    @Override
    public LoginResponseVO login(LoginRequest request) {
        if (!"admin".equals(request.getUsername()) || !"123456".equals(request.getPassword())) {
            throw new BusinessException(10001, "用户名或密码错误");
        }

        LoginUserInfoVO userInfo = new LoginUserInfoVO(
            1L,
            "admin",
            "系统管理员",
            List.of("ADMIN")
        );

        return new LoginResponseVO("dev-token", userInfo);
    }

    @Override
    public LoginUserInfoVO currentUser() {
        return new LoginUserInfoVO(
            1L,
            "admin",
            "系统管理员",
            List.of("ADMIN")
        );
    }

    @Override
    public List<Map<String, Object>> routes() {
        return List.of(
            Map.of(
                "path", "/dashboard",
                "name", "Dashboard",
                "meta", Map.of("title", "工作台")
            ),
            Map.of(
                "path", "/system/user",
                "name", "SystemUser",
                "meta", Map.of("title", "用户管理")
            ),
            Map.of(
                "path", "/product/goods",
                "name", "ProductGoods",
                "meta", Map.of("title", "商品档案")
            ),
            Map.of(
                "path", "/inventory/stock",
                "name", "InventoryStock",
                "meta", Map.of("title", "库存总览")
            )
        );
    }
}

