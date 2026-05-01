package com.lightningwms.common.context;

import com.lightningwms.common.enums.ResponseCode;
import com.lightningwms.common.exception.BusinessException;

public final class LoginUserContextHolder {

    private static final ThreadLocal<LoginUserContext> HOLDER = new ThreadLocal<>();

    private LoginUserContextHolder() {
    }

    public static void set(LoginUserContext loginUser) {
        HOLDER.set(loginUser);
    }

    public static LoginUserContext get() {
        return HOLDER.get();
    }

    public static LoginUserContext require() {
        LoginUserContext loginUser = get();
        if (loginUser == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED.getCode(), ResponseCode.UNAUTHORIZED.getMessage());
        }
        return loginUser;
    }

    public static Long requireUserId() {
        return require().getUserId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
