package com.lightningwms.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.entity.SysLoginLog;
import com.lightningwms.modules.system.mapper.SysLoginLogMapper;
import com.lightningwms.modules.system.service.SysLoginLogService;
import com.lightningwms.modules.system.vo.LoginLogDetailVO;
import com.lightningwms.modules.system.vo.LoginLogListVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SysLoginLogServiceImpl extends ServiceImpl<SysLoginLogMapper, SysLoginLog> implements SysLoginLogService {

    @Override
    public void recordLogin(String username, String actionType, String loginStatus, String message, HttpServletRequest request) {
        SysLoginLog log = new SysLoginLog();
        log.setUsername(StringUtils.hasText(username) ? username.trim() : "-");
        log.setActionType(StringUtils.hasText(actionType) ? actionType.trim() : "LOGIN");
        log.setLoginStatus(loginStatus);
        log.setMessage(message);
        log.setLoginTime(LocalDateTime.now());
        log.setIp(resolveIp(request));
        log.setBrowser(resolveBrowser(request));
        log.setOs(resolveOs(request));
        save(log);
    }

    @Override
    public PageResponse<LoginLogListVO> pageLoginLogs(
        long current,
        long size,
        String username,
        String actionType,
        String loginStatus,
        String ip,
        String message,
        LocalDateTime startTime,
        LocalDateTime endTime
    ) {
        LambdaQueryWrapper<SysLoginLog> wrapper = buildQueryWrapper(username, actionType, loginStatus, ip, message, startTime, endTime);

        Page<SysLoginLog> page = page(new Page<>(current, size), wrapper);
        return new PageResponse<>(
            page.getRecords().stream().map(this::toListVO).toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public LoginLogDetailVO getLoginLogDetail(Long id) {
        SysLoginLog log = getById(id);
        if (log == null) {
            throw new BusinessException(92001, "登录日志不存在");
        }
        return new LoginLogDetailVO(
            log.getId(),
            log.getUsername(),
            log.getActionType(),
            translateActionType(log.getActionType()),
            log.getLoginStatus(),
            translateStatus(log.getLoginStatus()),
            log.getIp(),
            log.getBrowser(),
            log.getOs(),
            log.getMessage(),
            log.getLoginTime()
        );
    }

    @Override
    public List<LoginLogListVO> listLoginLogsForExport(
        String username,
        String actionType,
        String loginStatus,
        String ip,
        String message,
        LocalDateTime startTime,
        LocalDateTime endTime
    ) {
        return list(buildQueryWrapper(username, actionType, loginStatus, ip, message, startTime, endTime)).stream()
            .map(this::toListVO)
            .toList();
    }

    private LoginLogListVO toListVO(SysLoginLog log) {
        return new LoginLogListVO(
            log.getId(),
            log.getUsername(),
            log.getActionType(),
            translateActionType(log.getActionType()),
            log.getLoginStatus(),
            translateStatus(log.getLoginStatus()),
            log.getIp(),
            log.getBrowser(),
            log.getOs(),
            log.getMessage(),
            log.getLoginTime()
        );
    }

    private LambdaQueryWrapper<SysLoginLog> buildQueryWrapper(
        String username,
        String actionType,
        String loginStatus,
        String ip,
        String message,
        LocalDateTime startTime,
        LocalDateTime endTime
    ) {
        LambdaQueryWrapper<SysLoginLog> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(username), SysLoginLog::getUsername, normalizeText(username));
        wrapper.eq(StringUtils.hasText(actionType), SysLoginLog::getActionType, normalizeText(actionType));
        if (StringUtils.hasText(loginStatus)) {
            wrapper.eq(SysLoginLog::getLoginStatus, loginStatus.trim());
        }
        wrapper.like(StringUtils.hasText(ip), SysLoginLog::getIp, normalizeText(ip));
        wrapper.like(StringUtils.hasText(message), SysLoginLog::getMessage, normalizeText(message));
        wrapper.ge(startTime != null, SysLoginLog::getLoginTime, startTime);
        wrapper.le(endTime != null, SysLoginLog::getLoginTime, endTime);
        wrapper.orderByDesc(SysLoginLog::getLoginTime).orderByDesc(SysLoginLog::getId);
        return wrapper;
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private String translateActionType(String actionType) {
        if (!StringUtils.hasText(actionType)) {
            return "-";
        }
        return switch (actionType) {
            case "LOGIN" -> "登录";
            case "REGISTER" -> "注册";
            case "FORGOT_PASSWORD" -> "找回密码";
            case "UPDATE_PASSWORD" -> "修改密码";
            default -> actionType;
        };
    }

    private String translateStatus(String loginStatus) {
        return "SUCCESS".equals(loginStatus) ? "成功" : "失败";
    }

    private String resolveIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return request.getRemoteAddr();
    }

    private String resolveBrowser(HttpServletRequest request) {
        String userAgent = resolveUserAgent(request);
        if (!StringUtils.hasText(userAgent)) {
            return "Unknown";
        }
        if (userAgent.contains("Edg")) {
            return "Edge";
        }
        if (userAgent.contains("Chrome")) {
            return "Chrome";
        }
        if (userAgent.contains("Firefox")) {
            return "Firefox";
        }
        if (userAgent.contains("Safari")) {
            return "Safari";
        }
        return "Other";
    }

    private String resolveOs(HttpServletRequest request) {
        String userAgent = resolveUserAgent(request);
        if (!StringUtils.hasText(userAgent)) {
            return "Unknown";
        }
        if (userAgent.contains("Windows")) {
            return "Windows";
        }
        if (userAgent.contains("Mac OS")) {
            return "macOS";
        }
        if (userAgent.contains("Linux")) {
            return "Linux";
        }
        if (userAgent.contains("Android")) {
            return "Android";
        }
        if (userAgent.contains("iPhone") || userAgent.contains("iPad")) {
            return "iOS";
        }
        return "Other";
    }

    private String resolveUserAgent(HttpServletRequest request) {
        return request == null ? null : request.getHeader("User-Agent");
    }
}
