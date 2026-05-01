package com.lightningwms.modules.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.modules.customer.entity.CustUser;

import java.util.Optional;

public interface CustomerUserService extends IService<CustUser> {

    Optional<CustUser> getByPhone(String phone);

    Optional<CustUser> getByOpenid(String openid);
}
