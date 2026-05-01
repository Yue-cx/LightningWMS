package com.lightningwms.security;

import com.lightningwms.common.context.LoginUserContext;
import com.lightningwms.common.enums.ResponseCode;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.service.SysUserService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

@Component
public class LoginUserResolver {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String DEV_TOKEN_PREFIX = "dev-token-";

    private final SysUserService sysUserService;

    public LoginUserResolver(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    public LoginUserContext resolve(String authorization) {
        Long userId = parseUserId(authorization);
        if (userId == null) {
            return null;
        }
        SysUser user = sysUserService.getById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return null;
        }
        List<String> roles = sysUserService.listRoleCodesByUserId(userId);
        List<String> permissions = sysUserService.listPermissionCodesByUserId(userId);
        return new LoginUserContext(user.getId(), user.getUsername(), user.getRealName(), user.getAvatar(), roles, permissions);
    }

    public LoginUserContext require(String authorization) {
        LoginUserContext loginUser = resolve(authorization);
        if (loginUser == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED.getCode(), ResponseCode.UNAUTHORIZED.getMessage());
        }
        return loginUser;
    }

    private Long parseUserId(String authorization) {
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(BEARER_PREFIX)) {
            return null;
        }
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (!token.startsWith(DEV_TOKEN_PREFIX)) {
            return null;
        }
        String userIdText = token.substring(DEV_TOKEN_PREFIX.length());
        try {
            return Long.parseLong(userIdText);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
