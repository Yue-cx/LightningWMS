package com.lightningwms.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.OperLogQueryDTO;
import com.lightningwms.modules.system.entity.SysOperLog;
import com.lightningwms.modules.system.vo.OperLogDetailVO;
import com.lightningwms.modules.system.vo.OperLogListVO;

import java.util.List;

public interface SysOperLogService extends IService<SysOperLog> {

    PageResponse<OperLogListVO> pageOperateLogs(OperLogQueryDTO query);

    OperLogDetailVO getOperateLogDetail(Long id);

    List<OperLogListVO> listOperateLogsForExport(OperLogQueryDTO query);
}
