package com.lightningwms.modules.system.vo;

public class ConfigDetailVO {

    private Long id;
    private String configKey;
    private String configName;
    private String configValue;
    private String configType;
    private Integer status;
    private String remark;

    public ConfigDetailVO() {
    }

    public ConfigDetailVO(Long id, String configKey, String configName, String configValue, String configType, Integer status, String remark) {
        this.id = id;
        this.configKey = configKey;
        this.configName = configName;
        this.configValue = configValue;
        this.configType = configType;
        this.status = status;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConfigKey() {
        return configKey;
    }

    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public String getConfigValue() {
        return configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }

    public String getConfigType() {
        return configType;
    }

    public void setConfigType(String configType) {
        this.configType = configType;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
