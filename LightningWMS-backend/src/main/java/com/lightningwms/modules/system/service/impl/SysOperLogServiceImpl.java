package com.lightningwms.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.OperLogQueryDTO;
import com.lightningwms.modules.system.entity.SysOperLog;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.mapper.SysOperLogMapper;
import com.lightningwms.modules.system.service.SysOperLogService;
import com.lightningwms.modules.system.service.SysUserService;
import com.lightningwms.modules.system.vo.OperLogDetailVO;
import com.lightningwms.modules.system.vo.OperLogListVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements SysOperLogService {

    private final SysUserService sysUserService;

    public SysOperLogServiceImpl(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @Override
    public PageResponse<OperLogListVO> pageOperateLogs(OperLogQueryDTO query) {
        LambdaQueryWrapper<SysOperLog> wrapper = buildQueryWrapper(query);

        Page<SysOperLog> page = page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        Map<Long, String> operatorAccountMap = buildOperatorAccountMap(page.getRecords());
        return new PageResponse<>(
            page.getRecords().stream().map(log -> toListVO(log, operatorAccountMap)).toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public OperLogDetailVO getOperateLogDetail(Long id) {
        SysOperLog log = getById(id);
        if (log == null) {
            throw new BusinessException(91001, "操作日志不存在");
        }
        String operatorAccount = resolveOperatorAccount(log);
        return new OperLogDetailVO(
            log.getId(),
            log.getModuleName(),
            log.getBusinessType(),
            translateBusinessType(log.getBusinessType()),
            log.getOperatorId(),
            operatorAccount,
            log.getRequestMethod(),
            log.getRequestUrl(),
            log.getRequestParam(),
            log.getResponseData(),
            log.getIp(),
            log.getOperateTime(),
            log.getRemark()
        );
    }

    @Override
    public List<OperLogListVO> listOperateLogsForExport(OperLogQueryDTO query) {
        List<SysOperLog> records = list(buildQueryWrapper(query));
        Map<Long, String> operatorAccountMap = buildOperatorAccountMap(records);
        return records.stream()
            .map(log -> toListVO(log, operatorAccountMap))
            .toList();
    }

    private OperLogListVO toListVO(SysOperLog log, Map<Long, String> operatorAccountMap) {
        return new OperLogListVO(
            log.getId(),
            log.getModuleName(),
            log.getBusinessType(),
            translateBusinessType(log.getBusinessType()),
            resolveOperatorAccount(log, operatorAccountMap),
            log.getRequestMethod(),
            log.getRequestUrl(),
            log.getIp(),
            log.getOperateTime(),
            log.getRemark()
        );
    }

    private LambdaQueryWrapper<SysOperLog> buildQueryWrapper(OperLogQueryDTO query) {
        LambdaQueryWrapper<SysOperLog> wrapper = Wrappers.lambdaQuery();
        if (query == null) {
            wrapper.orderByDesc(SysOperLog::getOperateTime).orderByDesc(SysOperLog::getId);
            return wrapper;
        }

        String keyword = normalizeText(query.getKeyword());
        if (StringUtils.hasText(keyword)) {
            wrapper.and(item -> item
                .like(SysOperLog::getModuleName, keyword)
                .or()
                .like(SysOperLog::getOperatorName, keyword)
                .or()
                .like(SysOperLog::getRequestUrl, keyword)
                .or()
                .like(SysOperLog::getRemark, keyword)
            );
        }
        wrapper.like(StringUtils.hasText(query.getModuleName()), SysOperLog::getModuleName, normalizeText(query.getModuleName()));
        wrapper.eq(StringUtils.hasText(query.getBusinessType()), SysOperLog::getBusinessType, normalizeText(query.getBusinessType()));
        appendOperatorAccountCondition(wrapper, query.getOperatorName());
        wrapper.eq(StringUtils.hasText(query.getRequestMethod()), SysOperLog::getRequestMethod, normalizeText(query.getRequestMethod()));
        wrapper.like(StringUtils.hasText(query.getRequestUrl()), SysOperLog::getRequestUrl, normalizeText(query.getRequestUrl()));
        wrapper.like(StringUtils.hasText(query.getIp()), SysOperLog::getIp, normalizeText(query.getIp()));
        wrapper.like(StringUtils.hasText(query.getRemark()), SysOperLog::getRemark, normalizeText(query.getRemark()));
        wrapper.ge(query.getStartTime() != null, SysOperLog::getOperateTime, query.getStartTime());
        wrapper.le(query.getEndTime() != null, SysOperLog::getOperateTime, query.getEndTime());
        wrapper.orderByDesc(SysOperLog::getOperateTime).orderByDesc(SysOperLog::getId);
        return wrapper;
    }

    private void appendOperatorAccountCondition(LambdaQueryWrapper<SysOperLog> wrapper, String operatorAccount) {
        String keyword = normalizeText(operatorAccount);
        if (!StringUtils.hasText(keyword)) {
            return;
        }
        List<Long> userIds = sysUserService.list(
            Wrappers.<SysUser>lambdaQuery()
                .like(SysUser::getUsername, keyword)
        ).stream().map(SysUser::getId).toList();
        wrapper.and(item -> {
            item.like(SysOperLog::getOperatorName, keyword);
            if (!userIds.isEmpty()) {
                item.or().in(SysOperLog::getOperatorId, userIds);
            }
        });
    }

    private Map<Long, String> buildOperatorAccountMap(List<SysOperLog> records) {
        List<Long> operatorIds = records.stream()
            .map(SysOperLog::getOperatorId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (operatorIds.isEmpty()) {
            return Map.of();
        }
        return sysUserService.listByIds(operatorIds).stream()
            .collect(Collectors.toMap(SysUser::getId, SysUser::getUsername, (left, right) -> left));
    }

    private String resolveOperatorAccount(SysOperLog log) {
        if (log.getOperatorId() == null) {
            return log.getOperatorName();
        }
        SysUser user = sysUserService.getById(log.getOperatorId());
        return user == null ? log.getOperatorName() : user.getUsername();
    }

    private String resolveOperatorAccount(SysOperLog log, Map<Long, String> operatorAccountMap) {
        if (log.getOperatorId() == null) {
            return log.getOperatorName();
        }
        return operatorAccountMap.getOrDefault(log.getOperatorId(), log.getOperatorName());
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private String translateBusinessType(String businessType) {
        if ("CREATE".equals(businessType)) {
            return "新增";
        }
        if ("UPDATE".equals(businessType)) {
            return "更新";
        }
        if ("STATUS".equals(businessType)) {
            return "状态变更";
        }
        if ("INBOUND".equals(businessType)) {
            return "确认入库";
        }
        if ("REVIEW".equals(businessType)) {
            return "复核";
        }
        if ("CONFIRM".equals(businessType)) {
            return "确认";
        }
        if ("RECEIVE".equals(businessType)) {
            return "领取任务";
        }
        if ("START".equals(businessType)) {
            return "开始执行";
        }
        if ("FINISH".equals(businessType)) {
            return "完成执行";
        }
        if ("EXPORT".equals(businessType)) {
            return "导出";
        }
        if ("ROLE".equals(businessType)) {
            return "分配角色";
        }
        return businessType;
    }
}
