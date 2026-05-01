package com.lightningwms.security;

import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.context.LoginUserContext;
import com.lightningwms.common.context.LoginUserContextHolder;
import com.lightningwms.common.enums.ResponseCode;
import com.lightningwms.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleAuthorizationInterceptor implements HandlerInterceptor {

    private final LoginUserResolver loginUserResolver;

    public RoleAuthorizationInterceptor(LoginUserResolver loginUserResolver) {
        this.loginUserResolver = loginUserResolver;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            if (!"OPTIONS".equalsIgnoreCase(request.getMethod())) {
                LoginUserContext loginUser = loginUserResolver.require(request.getHeader("Authorization"));
                LoginUserContextHolder.set(loginUser);
                if (handler instanceof HandlerMethod handlerMethod) {
                    validateRole(loginUser, AnnotationUtils.findAnnotation(handlerMethod.getBeanType(), RoleAllowed.class));
                    validateRole(loginUser, AnnotationUtils.findAnnotation(handlerMethod.getMethod(), RoleAllowed.class));
                    validatePermission(loginUser, AnnotationUtils.findAnnotation(handlerMethod.getBeanType(), PermissionAllowed.class));
                    validatePermission(loginUser, AnnotationUtils.findAnnotation(handlerMethod.getMethod(), PermissionAllowed.class));
                }
            }
        } catch (RuntimeException ex) {
            LoginUserContextHolder.clear();
            throw ex;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUserContextHolder.clear();
    }

    private void validateRole(LoginUserContext loginUser, RoleAllowed roleAllowed) {
        if (roleAllowed == null) {
            return;
        }
        Set<String> allowedRoles = Arrays.stream(roleAllowed.value())
            .filter(role -> role != null && !role.isBlank())
            .collect(Collectors.toSet());
        if (!allowedRoles.isEmpty() && !loginUser.hasAnyRole(allowedRoles)) {
            throw new BusinessException(ResponseCode.FORBIDDEN.getCode(), ResponseCode.FORBIDDEN.getMessage());
        }
    }

    private void validatePermission(LoginUserContext loginUser, PermissionAllowed permissionAllowed) {
        if (permissionAllowed == null) {
            return;
        }
        Set<String> allowedPermissions = Arrays.stream(permissionAllowed.value())
            .filter(permission -> permission != null && !permission.isBlank())
            .collect(Collectors.toSet());
        if (!allowedPermissions.isEmpty() && !loginUser.hasAnyPermission(allowedPermissions)) {
            throw new BusinessException(ResponseCode.FORBIDDEN.getCode(), ResponseCode.FORBIDDEN.getMessage());
        }
    }
}
