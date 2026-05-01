package com.lightningwms.modules.auth.service.impl;

import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.auth.dto.ForgotPasswordCodeRequest;
import com.lightningwms.modules.auth.dto.ForgotPasswordRequest;
import com.lightningwms.modules.auth.dto.LoginRequest;
import com.lightningwms.modules.auth.dto.RegisterCodeRequest;
import com.lightningwms.modules.auth.dto.RegisterRequest;
import com.lightningwms.modules.auth.dto.UpdatePasswordRequest;
import com.lightningwms.modules.auth.dto.UpdateProfileRequest;
import com.lightningwms.modules.auth.service.AuthService;
import com.lightningwms.modules.auth.vo.AuthProfileVO;
import com.lightningwms.modules.auth.vo.LoginResponseVO;
import com.lightningwms.modules.auth.vo.LoginUserInfoVO;
import com.lightningwms.modules.system.entity.SysRole;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.entity.SysUserRole;
import com.lightningwms.modules.system.mapper.SysRoleMapper;
import com.lightningwms.modules.system.mapper.SysUserRoleMapper;
import com.lightningwms.modules.system.service.SysMenuService;
import com.lightningwms.modules.system.service.SysLoginLogService;
import com.lightningwms.modules.system.service.SysSmsCodeService;
import com.lightningwms.modules.system.service.SysUserService;
import com.lightningwms.modules.system.vo.MenuTreeVO;
import com.lightningwms.security.LoginUserResolver;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String ACTION_LOGIN = "LOGIN";
    private static final String ACTION_REGISTER = "REGISTER";
    private static final String ACTION_FORGOT_PASSWORD = "FORGOT_PASSWORD";
    private static final String ACTION_UPDATE_PASSWORD = "UPDATE_PASSWORD";
    private static final Set<String> REGISTER_ROLE_CODES = Set.of("PURCHASER", "PICKER");

    private final SysUserService sysUserService;
    private final PasswordEncoder passwordEncoder;
    private final LoginUserResolver loginUserResolver;
    private final SysLoginLogService sysLoginLogService;
    private final SysMenuService sysMenuService;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysSmsCodeService sysSmsCodeService;

    @Value("${lightning.sms.mock-code-visible:true}")
    private boolean mockCodeVisible;

    public AuthServiceImpl(
        SysUserService sysUserService,
        PasswordEncoder passwordEncoder,
        LoginUserResolver loginUserResolver,
        SysLoginLogService sysLoginLogService,
        SysMenuService sysMenuService,
        SysRoleMapper sysRoleMapper,
        SysUserRoleMapper sysUserRoleMapper,
        SysSmsCodeService sysSmsCodeService
    ) {
        this.sysUserService = sysUserService;
        this.passwordEncoder = passwordEncoder;
        this.loginUserResolver = loginUserResolver;
        this.sysLoginLogService = sysLoginLogService;
        this.sysMenuService = sysMenuService;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysSmsCodeService = sysSmsCodeService;
    }

    @Override
    public LoginResponseVO login(LoginRequest request) {
        HttpServletRequest httpServletRequest = currentRequest();
        SysUser user = sysUserService.getByUsername(request.getUsername())
            .orElse(null);

        if (user == null) {
            recordLogin(request.getUsername(), ACTION_LOGIN, "FAIL", "用户名或密码错误", httpServletRequest);
            throw new BusinessException(10001, "用户名或密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            recordLogin(user.getUsername(), ACTION_LOGIN, "FAIL", "账号已停用", httpServletRequest);
            throw new BusinessException(10002, "账号已停用");
        }

        if (!passwordMatched(request.getPassword(), user.getPassword())) {
            recordLogin(user.getUsername(), ACTION_LOGIN, "FAIL", "用户名或密码错误", httpServletRequest);
            throw new BusinessException(10001, "用户名或密码错误");
        }

        user.setLastLoginTime(LocalDateTime.now());
        sysUserService.updateById(user);
        recordLogin(user.getUsername(), ACTION_LOGIN, "SUCCESS", "登录成功", httpServletRequest);

        LoginUserInfoVO userInfo = buildLoginUserInfo(user);

        return new LoginResponseVO("dev-token-" + user.getId(), userInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> sendRegisterCode(RegisterCodeRequest request) {
        HttpServletRequest httpServletRequest = currentRequest();
        String username = normalizeText(request.getUsername());
        String phone = normalizeText(request.getPhone());
        if (sysUserService.getByUsername(username).isPresent()) {
            recordLogin(username, ACTION_REGISTER, "FAIL", "账号已存在，注册验证码发送失败", httpServletRequest);
            throw new BusinessException(10003, "账号已存在");
        }
        String code = sysSmsCodeService.sendRegisterCode(username, phone);
        recordLogin(username, ACTION_REGISTER, "SUCCESS", "注册验证码发送成功", httpServletRequest);
        if (mockCodeVisible) {
            return Map.of("mockCode", code);
        }
        return Map.of();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        HttpServletRequest httpServletRequest = currentRequest();
        String username = normalizeText(request.getUsername());
        if (sysUserService.getByUsername(username).isPresent()) {
            recordLogin(username, ACTION_REGISTER, "FAIL", "账号已存在", httpServletRequest);
            throw new BusinessException(10003, "账号已存在");
        }
        String roleCode = normalizeText(request.getRoleCode());
        if (!REGISTER_ROLE_CODES.contains(roleCode)) {
            recordLogin(username, ACTION_REGISTER, "FAIL", "当前角色不支持自注册", httpServletRequest);
            throw new BusinessException(10004, "当前角色不支持自注册");
        }
        SysRole role = sysRoleMapper.selectOne(
            Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getRoleCode, roleCode)
                .eq(SysRole::getStatus, 1)
                .last("limit 1")
        );
        if (role == null) {
            recordLogin(username, ACTION_REGISTER, "FAIL", "注册角色不存在或已停用", httpServletRequest);
            throw new BusinessException(10005, "注册角色不存在或已停用");
        }
        String phone = normalizeText(request.getPhone());
        sysSmsCodeService.verifyRegisterCode(username, phone, normalizeText(request.getCode()));

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(normalizeText(request.getRealName()));
        user.setPhone(phone);
        user.setEmail(normalizeText(request.getEmail()));
        String avatar = normalizeText(request.getAvatar());
        user.setAvatar(StringUtils.hasText(avatar) ? avatar : null);
        user.setStatus(1);
        user.setRemark("注册用户");
        sysUserService.save(user);

        SysUserRole relation = new SysUserRole();
        relation.setUserId(user.getId());
        relation.setRoleId(role.getId());
        sysUserRoleMapper.insert(relation);
        recordLogin(user.getUsername(), ACTION_REGISTER, "SUCCESS", "注册成功", httpServletRequest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> sendForgotPasswordCode(ForgotPasswordCodeRequest request) {
        HttpServletRequest httpServletRequest = currentRequest();
        String username = normalizeText(request.getUsername());
        String phone = normalizeText(request.getPhone());
        SysUser user = sysUserService.getByUsername(username).orElse(null);
        if (user == null || !StringUtils.hasText(user.getPhone()) || !phone.equals(user.getPhone())) {
            recordLogin(username, ACTION_FORGOT_PASSWORD, "FAIL", "账号或手机号不正确，验证码发送失败", httpServletRequest);
            throw new BusinessException(10006, "账号或手机号不正确");
        }
        String code = sysSmsCodeService.sendForgotPasswordCode(username, phone);
        recordLogin(username, ACTION_FORGOT_PASSWORD, "SUCCESS", "找回密码验证码发送成功", httpServletRequest);
        if (mockCodeVisible) {
            return Map.of("mockCode", code);
        }
        return Map.of();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forgotPassword(ForgotPasswordRequest request) {
        HttpServletRequest httpServletRequest = currentRequest();
        String username = normalizeText(request.getUsername());
        String phone = normalizeText(request.getPhone());
        SysUser user = sysUserService.getByUsername(username).orElse(null);
        if (user == null) {
            recordLogin(username, ACTION_FORGOT_PASSWORD, "FAIL", "账号或手机号不正确", httpServletRequest);
            throw new BusinessException(10006, "账号或手机号不正确");
        }
        if (!StringUtils.hasText(user.getPhone()) || !phone.equals(user.getPhone())) {
            recordLogin(username, ACTION_FORGOT_PASSWORD, "FAIL", "账号或手机号不正确", httpServletRequest);
            throw new BusinessException(10006, "账号或手机号不正确");
        }
        sysSmsCodeService.verifyForgotPasswordCode(username, phone, normalizeText(request.getCode()));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        sysUserService.updateById(user);
        recordLogin(user.getUsername(), ACTION_FORGOT_PASSWORD, "SUCCESS", "找回密码成功", httpServletRequest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(String authorization, UpdatePasswordRequest request) {
        HttpServletRequest httpServletRequest = currentRequest();
        com.lightningwms.common.context.LoginUserContext loginUser = loginUserResolver.require(authorization);
        SysUser user = sysUserService.getById(loginUser.getUserId());
        if (user == null) {
            recordLogin(loginUser.getUsername(), ACTION_UPDATE_PASSWORD, "FAIL", "当前用户不存在", httpServletRequest);
            throw new BusinessException(10007, "当前用户不存在");
        }
        if (!passwordMatched(request.getOldPassword(), user.getPassword())) {
            recordLogin(user.getUsername(), ACTION_UPDATE_PASSWORD, "FAIL", "原密码不正确", httpServletRequest);
            throw new BusinessException(10008, "原密码不正确");
        }
        if (request.getOldPassword().equals(request.getNewPassword())) {
            recordLogin(user.getUsername(), ACTION_UPDATE_PASSWORD, "FAIL", "新密码不能与原密码相同", httpServletRequest);
            throw new BusinessException(10009, "新密码不能与原密码相同");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        sysUserService.updateById(user);
        recordLogin(user.getUsername(), ACTION_UPDATE_PASSWORD, "SUCCESS", "修改密码成功", httpServletRequest);
    }

    @Override
    public LoginUserInfoVO currentUser(String authorization) {
        com.lightningwms.common.context.LoginUserContext loginUser = loginUserResolver.require(authorization);
        return new LoginUserInfoVO(
            loginUser.getUserId(),
            loginUser.getUsername(),
            loginUser.getRealName(),
            loginUser.getAvatar(),
            loginUser.getRoles(),
            loginUser.getPermissions(),
            appendProfileMenu(sysMenuService.listMenusByUserId(loginUser.getUserId()))
        );
    }

    @Override
    public AuthProfileVO currentProfile(String authorization) {
        com.lightningwms.common.context.LoginUserContext loginUser = loginUserResolver.require(authorization);
        SysUser user = sysUserService.getById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException(10007, "当前用户不存在");
        }
        List<String> roles = sysUserService.listRoleCodesByUserId(user.getId());
        List<String> permissions = sysUserService.listPermissionCodesByUserId(user.getId());
        List<String> roleNames = listRoleNamesByCodes(roles);
        return new AuthProfileVO(
            user.getId(),
            user.getUsername(),
            user.getRealName(),
            user.getPhone(),
            user.getEmail(),
            user.getAvatar(),
            user.getStatus(),
            user.getStatus() != null && user.getStatus() == 1 ? "启用" : "停用",
            user.getLastLoginTime(),
            user.getCreateTime(),
            roles,
            roleNames,
            permissions
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(String authorization, UpdateProfileRequest request) {
        com.lightningwms.common.context.LoginUserContext loginUser = loginUserResolver.require(authorization);
        SysUser user = sysUserService.getById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException(10007, "当前用户不存在");
        }

        user.setRealName(normalizeText(request.getRealName()));
        user.setPhone(normalizeText(request.getPhone()));
        user.setEmail(normalizeText(request.getEmail()));
        user.setAvatar(normalizeText(request.getAvatar()));
        sysUserService.updateById(user);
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
                "meta", Map.of("title", "商品管理")
            ),
            Map.of(
                "path", "/inventory/stock",
                "name", "InventoryStock",
                "meta", Map.of("title", "库存总览")
            )
        );
    }

    private boolean passwordMatched(String rawPassword, String dbPassword) {
        if (!StringUtils.hasText(dbPassword)) {
            return false;
        }
        if (dbPassword.startsWith("$2a$") || dbPassword.startsWith("$2b$") || dbPassword.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, dbPassword);
        }
        return rawPassword.equals(dbPassword);
    }

    private void recordLogin(String username, String actionType, String loginStatus, String message, HttpServletRequest request) {
        sysLoginLogService.recordLogin(username, actionType, loginStatus, message, request);
    }

    private LoginUserInfoVO buildLoginUserInfo(SysUser user) {
        List<String> roles = sysUserService.listRoleCodesByUserId(user.getId());
        List<String> permissions = sysUserService.listPermissionCodesByUserId(user.getId());
        return new LoginUserInfoVO(
            user.getId(),
            user.getUsername(),
            user.getRealName(),
            user.getAvatar(),
            roles,
            permissions,
            appendProfileMenu(sysMenuService.listMenusByUserId(user.getId()))
        );
    }

    private List<MenuTreeVO> appendProfileMenu(List<MenuTreeVO> menus) {
        List<MenuTreeVO> nextMenus = new java.util.ArrayList<>(menus == null ? List.of() : menus);
        boolean exists = nextMenus.stream().anyMatch(menu -> "/profile".equals(menu.getPath()));
        if (!exists) {
            nextMenus.add(new MenuTreeVO(
                74L,
                0L,
                "个人中心",
                "MENU",
                "/profile",
                "@/views/profile/index.vue",
                "profile:view",
                "el-icon-user",
                9,
                1,
                "启用",
                "个人中心"
            ));
        }
        return nextMenus;
    }

    private List<String> listRoleNamesByCodes(List<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) {
            return List.of();
        }
        return sysRoleMapper.selectList(
            Wrappers.<SysRole>lambdaQuery()
                .in(SysRole::getRoleCode, roleCodes)
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getId)
        ).stream().map(SysRole::getRoleName).toList();
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }
}
