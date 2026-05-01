package com.lightningwms.modules.product.vo;

public class CategoryListVO {

    private Long id;
    private String categoryCode;
    private String categoryName;
    private Integer status;
    private String statusText;
    private String remark;

    public CategoryListVO() {
    }

    public CategoryListVO(Long id, String categoryCode, String categoryName, Integer status, String statusText, String remark) {
        this.id = id;
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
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

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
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
