package com.lightningwms.modules.customer.support;

import com.lightningwms.common.enums.ResponseCode;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.customer.entity.CustUser;
import com.lightningwms.modules.customer.service.CustomerUserService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CustomerLoginResolver {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String TOKEN_PREFIX = "customer-token-";

    private final CustomerUserService customerUserService;

    public CustomerLoginResolver(CustomerUserService customerUserService) {
        this.customerUserService = customerUserService;
    }

    public CustUser resolve(String authorization) {
        Long userId = parseUserId(authorization);
        if (userId == null) {
            return null;
        }
        CustUser user = customerUserService.getById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return null;
        }
        return user;
    }

    public CustUser require(String authorization) {
        CustUser user = resolve(authorization);
        if (user == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED.getCode(), ResponseCode.UNAUTHORIZED.getMessage());
        }
        return user;
    }

    private Long parseUserId(String authorization) {
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(BEARER_PREFIX)) {
            return null;
        }
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (!token.startsWith(TOKEN_PREFIX)) {
            return null;
        }
        String userIdText = token.substring(TOKEN_PREFIX.length());
        try {
            return Long.parseLong(userIdText);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
