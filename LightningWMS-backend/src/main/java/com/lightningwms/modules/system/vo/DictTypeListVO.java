package com.lightningwms.modules.system.vo;

public class DictTypeListVO {

    private Long id;
    private String dictName;
    private String dictCode;
    private Integer dataCount;
    private Integer status;
    private String statusText;
    private String remark;

    public DictTypeListVO() {
    }

    public DictTypeListVO(Long id, String dictName, String dictCode, Integer dataCount, Integer status, String statusText, String remark) {
        this.id = id;
        this.dictName = dictName;
        this.dictCode = dictCode;
        this.dataCount = dataCount;
        this.status = status;
        this.statusText = statusText;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDictName() {
        return dictName;
    }

    public void setDictName(String dictName) {
        this.dictName = dictName;
    }

    public String getDictCode() {
        return dictCode;
    }

    public void setDictCode(String dictCode) {
        this.dictCode = dictCode;
    }

    public Integer getDataCount() {
        return dataCount;
    }

    public void setDataCount(Integer dataCount) {
        this.dataCount = dataCount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
