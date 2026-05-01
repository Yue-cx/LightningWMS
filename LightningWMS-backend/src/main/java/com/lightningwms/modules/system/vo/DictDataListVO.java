package com.lightningwms.modules.system.vo;

public class DictDataListVO {

    private Long id;
    private String dictTypeCode;
    private String dictTypeName;
    private String label;
    private String value;
    private Integer sortNo;
    private Integer status;
    private String statusText;
    private String remark;

    public DictDataListVO() {
    }

    public DictDataListVO(
        Long id,
        String dictTypeCode,
        String dictTypeName,
        String label,
        String value,
        Integer sortNo,
        Integer status,
        String statusText,
        String remark
    ) {
        this.id = id;
        this.dictTypeCode = dictTypeCode;
        this.dictTypeName = dictTypeName;
        this.label = label;
        this.value = value;
        this.sortNo = sortNo;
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

    public String getDictTypeCode() {
        return dictTypeCode;
    }

    public void setDictTypeCode(String dictTypeCode) {
        this.dictTypeCode = dictTypeCode;
    }

    public String getDictTypeName() {
        return dictTypeName;
    }

    public void setDictTypeName(String dictTypeName) {
        this.dictTypeName = dictTypeName;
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
