package com.lightningwms.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.entity.SysLoginLog;
import com.lightningwms.modules.system.vo.LoginLogDetailVO;
import com.lightningwms.modules.system.vo.LoginLogListVO;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface SysLoginLogService extends IService<SysLoginLog> {

    void recordLogin(String username, String actionType, String loginStatus, String message, HttpServletRequest request);

    PageResponse<LoginLogListVO> pageLoginLogs(
        long current,
        long size,
        String username,
        String actionType,
        String loginStatus,
        String ip,
        String message,
        LocalDateTime startTime,
        LocalDateTime endTime
    );

    LoginLogDetailVO getLoginLogDetail(Long id);

    List<LoginLogListVO> listLoginLogsForExport(
        String username,
        String actionType,
        String loginStatus,
        String ip,
        String message,
        LocalDateTime startTime,
        LocalDateTime endTime
    );
}
