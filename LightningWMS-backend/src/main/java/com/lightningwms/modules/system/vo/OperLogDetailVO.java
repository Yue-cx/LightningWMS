package com.lightningwms.modules.system.vo;

import java.time.LocalDateTime;

public class OperLogDetailVO {

    private Long id;
    private String moduleName;
    private String businessType;
    private String businessTypeText;
    private Long operatorId;
    private String operatorName;
    private String requestMethod;
    private String requestUrl;
    private String requestParam;
    private String responseData;
    private String ip;
    private LocalDateTime operateTime;
    private String remark;

    public OperLogDetailVO() {
    }

    public OperLogDetailVO(
        Long id,
        String moduleName,
        String businessType,
        String businessTypeText,
        Long operatorId,
        String operatorName,
        String requestMethod,
        String requestUrl,
        String requestParam,
        String responseData,
        String ip,
        LocalDateTime operateTime,
        String remark
    ) {
        this.id = id;
        this.moduleName = moduleName;
        this.businessType = businessType;
        this.businessTypeText = businessTypeText;
        this.operatorId = operatorId;
        this.operatorName = operatorName;
        this.requestMethod = requestMethod;
        this.requestUrl = requestUrl;
        this.requestParam = requestParam;
        this.responseData = responseData;
        this.ip = ip;
        this.operateTime = operateTime;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getBusinessTypeText() {
        return businessTypeText;
    }

    public void setBusinessTypeText(String businessTypeText) {
        this.businessTypeText = businessTypeText;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }

    public String getRequestParam() {
        return requestParam;
    }

    public void setRequestParam(String requestParam) {
        this.requestParam = requestParam;
    }

    public String getResponseData() {
        return responseData;
    }

    public void setResponseData(String responseData) {
        this.responseData = responseData;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public LocalDateTime getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(LocalDateTime operateTime) {
        this.operateTime = operateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
