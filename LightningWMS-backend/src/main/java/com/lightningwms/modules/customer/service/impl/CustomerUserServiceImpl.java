package com.lightningwms.modules.customer.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.modules.customer.entity.CustUser;
import com.lightningwms.modules.customer.mapper.CustUserMapper;
import com.lightningwms.modules.customer.service.CustomerUserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
public class CustomerUserServiceImpl extends ServiceImpl<CustUserMapper, CustUser> implements CustomerUserService {

    @Override
    public Optional<CustUser> getByPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return Optional.empty();
        }
        return Optional.ofNullable(getOne(
            Wrappers.<CustUser>lambdaQuery()
                .eq(CustUser::getPhone, phone.trim())
                .last("limit 1"),
            false
        ));
    }

    @Override
    public Optional<CustUser> getByOpenid(String openid) {
        if (!StringUtils.hasText(openid)) {
            return Optional.empty();
        }
        return Optional.ofNullable(getOne(
            Wrappers.<CustUser>lambdaQuery()
                .eq(CustUser::getOpenid, openid.trim())
                .last("limit 1"),
            false
        ));
    }
}
