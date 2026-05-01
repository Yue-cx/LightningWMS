package com.lightningwms.common.aspect;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.context.LoginUserContext;
import com.lightningwms.common.context.LoginUserContextHolder;
import com.lightningwms.modules.system.entity.SysOperLog;
import com.lightningwms.modules.system.mapper.SysOperLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Aspect
@Component
public class OperationLogAspect {

    private final SysOperLogMapper sysOperLogMapper;
    private final ObjectMapper objectMapper;

    public OperationLogAspect(SysOperLogMapper sysOperLogMapper, ObjectMapper objectMapper) {
        this.sysOperLogMapper = sysOperLogMapper;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(operationLog)")
    public Object recordOperationLog(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        Object result = joinPoint.proceed();
        saveLog(joinPoint, operationLog, result);
        return result;
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OperationLog operationLog, Object result) {
        HttpServletRequest request = currentRequest();
        LoginUserContext loginUser = LoginUserContextHolder.get();

        SysOperLog log = new SysOperLog();
        log.setModuleName(operationLog.module());
        log.setBusinessType(operationLog.businessType());
        log.setRequestMethod(request == null ? null : request.getMethod());
        log.setRequestUrl(request == null ? null : request.getRequestURI());
        log.setRequestParam(writeJson(buildArgsMap(joinPoint)));
        log.setResponseData(writeJson(result));
        log.setOperatorId(loginUser == null ? null : loginUser.getUserId());
        log.setOperatorName(loginUser == null ? null : loginUser.getUsername());
        log.setIp(request == null ? null : request.getRemoteAddr());
        log.setOperateTime(LocalDateTime.now());
        log.setRemark(operationLog.remark());
        sysOperLogMapper.insert(log);
    }

    private Map<String, Object> buildArgsMap(ProceedingJoinPoint joinPoint) {
        String[] parameterNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
        Object[] args = joinPoint.getArgs();
        Map<String, Object> values = new LinkedHashMap<>();
        for (int index = 0; index < args.length; index++) {
            Object arg = args[index];
            if (arg == null || isIgnoredArgument(arg)) {
                continue;
            }
            String key = parameterNames != null && parameterNames.length > index ? parameterNames[index] : "arg" + index;
            values.put(key, arg);
        }
        return values;
    }

    private boolean isIgnoredArgument(Object arg) {
        return arg instanceof HttpServletRequest
            || arg instanceof jakarta.servlet.http.HttpServletResponse
            || arg instanceof org.springframework.validation.BindingResult;
    }

    private String writeJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            String json = objectMapper.writeValueAsString(value);
            return json.length() > 4000 ? json.substring(0, 4000) : json;
        } catch (JsonProcessingException ex) {
            return Arrays.stream(String.valueOf(value).split("\\R"))
                .collect(Collectors.joining(" "));
        }
    }

    private HttpServletRequest currentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletRequestAttributes) {
            return servletRequestAttributes.getRequest();
        }
        return null;
    }
}
