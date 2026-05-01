package com.lightningwms.modules.system.vo;

public class DictDataDetailVO {

    private Long id;
    private String dictTypeCode;
    private String label;
    private String value;
    private Integer sortNo;
    private Integer status;
    private String remark;

    public DictDataDetailVO() {
    }

    public DictDataDetailVO(Long id, String dictTypeCode, String label, String value, Integer sortNo, Integer status, String remark) {
        this.id = id;
        this.dictTypeCode = dictTypeCode;
        this.label = label;
        this.value = value;
        this.sortNo = sortNo;
        this.status = status;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDictTypeCode() {
        return dictTypeCode;
    }

    public void setDictTypeCode(String dictTypeCode) {
        this.dictTypeCode = dictTypeCode;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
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
