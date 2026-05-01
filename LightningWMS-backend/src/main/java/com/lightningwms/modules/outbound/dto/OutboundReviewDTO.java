package com.lightningwms.modules.outbound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OutboundReviewDTO {

    @NotBlank(message = "复核结果不能为空")
    private String reviewStatus;

    @Size(max = 255, message = "复核备注长度不能超过255个字符")
    private String remark;

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
