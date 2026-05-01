package com.lightningwms.modules.customer.service.impl;

import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.customer.dto.CustomerForgotPasswordCodeRequest;
import com.lightningwms.modules.customer.dto.CustomerForgotPasswordRequest;
import com.lightningwms.modules.customer.dto.CustomerLoginRequest;
import com.lightningwms.modules.customer.dto.CustomerRegisterCodeRequest;
import com.lightningwms.modules.customer.dto.CustomerRegisterRequest;
import com.lightningwms.modules.customer.dto.CustomerWechatLoginRequest;
import com.lightningwms.modules.customer.entity.CustUser;
import com.lightningwms.modules.customer.service.CustomerAuthService;
import com.lightningwms.modules.customer.service.CustomerUserService;
import com.lightningwms.modules.customer.support.CustomerLoginResolver;
import com.lightningwms.modules.customer.vo.CustomerLoginResponseVO;
import com.lightningwms.modules.customer.vo.CustomerProfileVO;
import com.lightningwms.modules.system.service.SysSmsCodeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class CustomerAuthServiceImpl implements CustomerAuthService {

    private static final String BIZ_CUSTOMER_REGISTER = "CUSTOMER_REGISTER";
    private static final String BIZ_CUSTOMER_FORGOT_PASSWORD = "CUSTOMER_FORGOT_PASSWORD";

    private final CustomerUserService customerUserService;
    private final SysSmsCodeService sysSmsCodeService;
    private final PasswordEncoder passwordEncoder;
    private final CustomerLoginResolver customerLoginResolver;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${lightning.sms.mock-code-visible:true}")
    private boolean mockCodeVisible;

    @Value("${lightning.wechat.miniapp.app-id:}")
    private String wechatMiniappAppId;

    @Value("${lightning.wechat.miniapp.app-secret:}")
    private String wechatMiniappAppSecret;

    @Value("${lightning.wechat.miniapp.code2session-url:https://api.weixin.qq.com/sns/jscode2session}")
    private String wechatMiniappCode2SessionUrl;

    public CustomerAuthServiceImpl(
        CustomerUserService customerUserService,
        SysSmsCodeService sysSmsCodeService,
        PasswordEncoder passwordEncoder,
        CustomerLoginResolver customerLoginResolver,
        ObjectMapper objectMapper
    ) {
        this.customerUserService = customerUserService;
        this.sysSmsCodeService = sysSmsCodeService;
        this.passwordEncoder = passwordEncoder;
        this.customerLoginResolver = customerLoginResolver;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> sendRegisterCode(CustomerRegisterCodeRequest request) {
        String phone = normalizeText(request.getPhone());
        if (customerUserService.getByPhone(phone).isPresent()) {
            throw new BusinessException(11001, "该手机号已注册");
        }
        String code = sysSmsCodeService.sendCode(BIZ_CUSTOMER_REGISTER, phone, phone);
        if (mockCodeVisible) {
            return Map.of("mockCode", code);
        }
        return Map.of();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(CustomerRegisterRequest request) {
        String phone = normalizeText(request.getPhone());
        if (customerUserService.getByPhone(phone).isPresent()) {
            throw new BusinessException(11001, "该手机号已注册");
        }
        sysSmsCodeService.verifyCode(BIZ_CUSTOMER_REGISTER, phone, phone, normalizeText(request.getCode()));

        CustUser user = new CustUser();
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(resolveNickname(normalizeText(request.getNickname()), phone));
        user.setAvatar(null);
        user.setStatus(1);
        user.setRemark("普通用户注册");
        customerUserService.save(user);
    }

    @Override
    public CustomerLoginResponseVO login(CustomerLoginRequest request) {
        String phone = normalizeText(request.getPhone());
        CustUser user = customerUserService.getByPhone(phone).orElse(null);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(11002, "手机号或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(11002, "手机号或密码错误");
        }
        user.setLastLoginTime(LocalDateTime.now());
        customerUserService.updateById(user);
        return new CustomerLoginResponseVO("customer-token-" + user.getId(), toProfile(user));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerLoginResponseVO loginByWechat(CustomerWechatLoginRequest request) {
        validateWechatConfig();
        String openid = resolveWechatOpenid(normalizeText(request.getCode()));
        CustUser user = customerUserService.getByOpenid(openid).orElse(null);
        if (user == null) {
            user = new CustUser();
            user.setOpenid(openid);
            user.setPhone(null);
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setNickname("微信用户" + openid.substring(Math.max(0, openid.length() - 6)));
            user.setAvatar(null);
            user.setStatus(1);
            user.setRemark("微信小程序登录创建");
            customerUserService.save(user);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(11004, "该微信账号已停用");
        }
        user.setLastLoginTime(LocalDateTime.now());
        customerUserService.updateById(user);
        return new CustomerLoginResponseVO("customer-token-" + user.getId(), toProfile(user));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> sendForgotPasswordCode(CustomerForgotPasswordCodeRequest request) {
        String phone = normalizeText(request.getPhone());
        CustUser user = customerUserService.getByPhone(phone).orElse(null);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(11003, "该手机号未注册");
        }
        String code = sysSmsCodeService.sendCode(BIZ_CUSTOMER_FORGOT_PASSWORD, phone, phone);
        if (mockCodeVisible) {
            return Map.of("mockCode", code);
        }
        return Map.of();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forgotPassword(CustomerForgotPasswordRequest request) {
        String phone = normalizeText(request.getPhone());
        CustUser user = customerUserService.getByPhone(phone).orElse(null);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(11003, "该手机号未注册");
        }
        sysSmsCodeService.verifyCode(BIZ_CUSTOMER_FORGOT_PASSWORD, phone, phone, normalizeText(request.getCode()));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        customerUserService.updateById(user);
    }

    @Override
    public CustomerProfileVO currentUser(String authorization) {
        return toProfile(customerLoginResolver.require(authorization));
    }

    private CustomerProfileVO toProfile(CustUser user) {
        return new CustomerProfileVO(
            user.getId(),
            user.getPhone(),
            user.getNickname(),
            user.getAvatar()
        );
    }

    private String resolveNickname(String nickname, String phone) {
        if (StringUtils.hasText(nickname)) {
            return nickname.trim();
        }
        String suffix = phone.length() >= 4 ? phone.substring(phone.length() - 4) : phone;
        return "用户" + suffix;
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private void validateWechatConfig() {
        if (!StringUtils.hasText(wechatMiniappAppId) && !StringUtils.hasText(wechatMiniappAppSecret)) {
            throw new BusinessException(11005, "微信登录未配置，请先设置小程序 AppID 和 AppSecret");
        }
        if (!StringUtils.hasText(wechatMiniappAppId)) {
            throw new BusinessException(11005, "微信登录未配置：缺少小程序 AppID");
        }
        if (!StringUtils.hasText(wechatMiniappAppSecret)) {
            throw new BusinessException(11005, "微信登录未配置：缺少小程序 AppSecret");
        }
    }

    private String resolveWechatOpenid(String code) {
        try {
            String url = wechatMiniappCode2SessionUrl
                + "?appid=" + URLEncoder.encode(wechatMiniappAppId, StandardCharsets.UTF_8)
                + "&secret=" + URLEncoder.encode(wechatMiniappAppSecret, StandardCharsets.UTF_8)
                + "&js_code=" + URLEncoder.encode(code, StandardCharsets.UTF_8)
                + "&grant_type=authorization_code";
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new BusinessException(11006, "微信登录请求失败，请稍后重试");
            }
            JsonNode jsonNode = objectMapper.readTree(response.body());
            if (jsonNode.hasNonNull("errcode") && jsonNode.get("errcode").asInt() != 0) {
                throw new BusinessException(
                    11007,
                    "微信登录失败：" + jsonNode.path("errmsg").asText("code2Session 调用异常")
                );
            }
            String openid = jsonNode.path("openid").asText("");
            if (!StringUtils.hasText(openid)) {
                throw new BusinessException(11008, "微信登录失败，未获取到 openid");
            }
            return openid.trim();
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(11009, "微信登录失败，请稍后重试");
        }
    }
}
