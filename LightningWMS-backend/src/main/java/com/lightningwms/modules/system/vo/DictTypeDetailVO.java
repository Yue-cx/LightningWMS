package com.lightningwms.modules.system.vo;

public class DictTypeDetailVO {

    private Long id;
    private String dictName;
    private String dictCode;
    private Integer status;
    private String remark;

    public DictTypeDetailVO() {
    }

    public DictTypeDetailVO(Long id, String dictName, String dictCode, Integer status, String remark) {
        this.id = id;
        this.dictName = dictName;
        this.dictCode = dictCode;
        this.status = status;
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
