package com.lightningwms.modules.outbound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class OutboundSaveDTO {

    @NotBlank(message = "出库单号不能为空")
    @Size(max = 50, message = "出库单号长度不能超过50个字符")
    private String outboundNo;

    @NotNull(message = "关联波次不能为空")
    private Long waveId;

    private String reviewStatus;

    private String outboundStatus;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remark;

    public String getOutboundNo() {
        return outboundNo;
    }

    public void setOutboundNo(String outboundNo) {
        this.outboundNo = outboundNo;
    }

    public Long getWaveId() {
        return waveId;
    }

    public void setWaveId(Long waveId) {
        this.waveId = waveId;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getOutboundStatus() {
        return outboundStatus;
    }

    public void setOutboundStatus(String outboundStatus) {
        this.outboundStatus = outboundStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
