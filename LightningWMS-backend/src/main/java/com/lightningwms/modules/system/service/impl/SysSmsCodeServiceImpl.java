package com.lightningwms.modules.system.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.system.entity.SysSmsCode;
import com.lightningwms.modules.system.mapper.SysSmsCodeMapper;
import com.lightningwms.modules.system.service.SysSmsCodeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class SysSmsCodeServiceImpl extends ServiceImpl<SysSmsCodeMapper, SysSmsCode> implements SysSmsCodeService {

    private static final String BIZ_FORGOT_PASSWORD = "FORGOT_PASSWORD";
    private static final String BIZ_REGISTER = "REGISTER";
    private static final String STATUS_UNUSED = "UNUSED";
    private static final String STATUS_USED = "USED";
    private static final String STATUS_EXPIRED = "EXPIRED";
    private static final int CODE_BOUND = 1_000_000;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${lightning.sms.code-expire-minutes:5}")
    private long codeExpireMinutes;

    @Value("${lightning.sms.resend-interval-seconds:60}")
    private long resendIntervalSeconds;

    @Value("${lightning.sms.max-verify-fail-count:5}")
    private int maxVerifyFailCount;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String sendCode(String bizType, String username, String phone) {
        return doSendCode(bizType, username, phone);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verifyCode(String bizType, String username, String phone, String code) {
        doVerifyCode(bizType, username, phone, code);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String sendForgotPasswordCode(String username, String phone) {
        return doSendCode(BIZ_FORGOT_PASSWORD, username, phone);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verifyForgotPasswordCode(String username, String phone, String code) {
        doVerifyCode(BIZ_FORGOT_PASSWORD, username, phone, code);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String sendRegisterCode(String username, String phone) {
        return doSendCode(BIZ_REGISTER, username, phone);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verifyRegisterCode(String username, String phone, String code) {
        doVerifyCode(BIZ_REGISTER, username, phone, code);
    }

    private String doSendCode(String bizType, String username, String phone) {
        LocalDateTime now = LocalDateTime.now();
        SysSmsCode latest = findLatestByAccount(bizType, username, phone);
        if (latest != null && STATUS_UNUSED.equals(latest.getStatus()) && latest.getCreateTime() != null
            && latest.getCreateTime().plusSeconds(resendIntervalSeconds).isAfter(now)) {
            throw new BusinessException(10010, "验证码发送过于频繁，请稍后再试");
        }

        expireUnusedCodes(bizType, username, phone);

        String code = generateSixDigitCode();
        SysSmsCode smsCode = new SysSmsCode();
        smsCode.setBizType(bizType);
        smsCode.setUsername(username);
        smsCode.setPhone(phone);
        smsCode.setCode(code);
        smsCode.setStatus(STATUS_UNUSED);
        smsCode.setVerifyFailCount(0);
        smsCode.setExpireTime(now.plusMinutes(codeExpireMinutes));
        save(smsCode);
        return code;
    }

    private void doVerifyCode(String bizType, String username, String phone, String code) {
        LocalDateTime now = LocalDateTime.now();
        SysSmsCode latest = findLatestUnusedByAccount(bizType, username, phone);
        if (latest == null) {
            throw new BusinessException(10011, "验证码错误或已失效");
        }
        if (latest.getExpireTime() == null || latest.getExpireTime().isBefore(now)) {
            latest.setStatus(STATUS_EXPIRED);
            updateById(latest);
            throw new BusinessException(10011, "验证码错误或已失效");
        }
        if (!latest.getCode().equals(code)) {
            int failCount = latest.getVerifyFailCount() == null ? 1 : latest.getVerifyFailCount() + 1;
            latest.setVerifyFailCount(failCount);
            if (failCount >= maxVerifyFailCount) {
                latest.setStatus(STATUS_EXPIRED);
            }
            updateById(latest);
            throw new BusinessException(10011, "验证码错误或已失效");
        }

        latest.setStatus(STATUS_USED);
        latest.setUsedTime(now);
        updateById(latest);
    }

    private SysSmsCode findLatestByAccount(String bizType, String username, String phone) {
        return getOne(
            Wrappers.<SysSmsCode>lambdaQuery()
                .eq(SysSmsCode::getBizType, bizType)
                .eq(SysSmsCode::getUsername, username)
                .eq(SysSmsCode::getPhone, phone)
                .orderByDesc(SysSmsCode::getId)
                .last("limit 1"),
            false
        );
    }

    private SysSmsCode findLatestUnusedByAccount(String bizType, String username, String phone) {
        return getOne(
            Wrappers.<SysSmsCode>lambdaQuery()
                .eq(SysSmsCode::getBizType, bizType)
                .eq(SysSmsCode::getUsername, username)
                .eq(SysSmsCode::getPhone, phone)
                .eq(SysSmsCode::getStatus, STATUS_UNUSED)
                .orderByDesc(SysSmsCode::getId)
                .last("limit 1"),
            false
        );
    }

    private void expireUnusedCodes(String bizType, String username, String phone) {
        SysSmsCode updateEntity = new SysSmsCode();
        updateEntity.setStatus(STATUS_EXPIRED);
        update(
            updateEntity,
            Wrappers.<SysSmsCode>lambdaUpdate()
                .eq(SysSmsCode::getBizType, bizType)
                .eq(SysSmsCode::getUsername, username)
                .eq(SysSmsCode::getPhone, phone)
                .eq(SysSmsCode::getStatus, STATUS_UNUSED)
        );
    }

    private String generateSixDigitCode() {
        return String.format("%06d", SECURE_RANDOM.nextInt(CODE_BOUND));
    }
}
