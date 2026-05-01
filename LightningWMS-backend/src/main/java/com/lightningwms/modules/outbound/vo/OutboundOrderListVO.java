package com.lightningwms.modules.outbound.vo;

import java.time.LocalDateTime;

public class OutboundOrderListVO {

    private Long id;
    private String outboundNo;
    private String waveNo;
    private String reviewStatus;
    private String reviewStatusText;
    private String outboundStatus;
    private String outboundStatusText;
    private String reviewerName;
    private LocalDateTime reviewTime;
    private LocalDateTime outboundTime;

    public OutboundOrderListVO() {
    }

    public OutboundOrderListVO(Long id, String outboundNo, String waveNo, String reviewStatus, String reviewStatusText, String outboundStatus, String outboundStatusText, String reviewerName, LocalDateTime reviewTime, LocalDateTime outboundTime) {
        this.id = id;
        this.outboundNo = outboundNo;
        this.waveNo = waveNo;
        this.reviewStatus = reviewStatus;
        this.reviewStatusText = reviewStatusText;
        this.outboundStatus = outboundStatus;
        this.outboundStatusText = outboundStatusText;
        this.reviewerName = reviewerName;
        this.reviewTime = reviewTime;
        this.outboundTime = outboundTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOutboundNo() {
        return outboundNo;
    }

    public void setOutboundNo(String outboundNo) {
        this.outboundNo = outboundNo;
    }

    public String getWaveNo() {
        return waveNo;
    }

    public void setWaveNo(String waveNo) {
        this.waveNo = waveNo;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getReviewStatusText() {
        return reviewStatusText;
    }

    public void setReviewStatusText(String reviewStatusText) {
        this.reviewStatusText = reviewStatusText;
    }

    public String getOutboundStatus() {
        return outboundStatus;
    }

    public void setOutboundStatus(String outboundStatus) {
        this.outboundStatus = outboundStatus;
    }

    public String getOutboundStatusText() {
        return outboundStatusText;
    }

    public void setOutboundStatusText(String outboundStatusText) {
        this.outboundStatusText = outboundStatusText;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public LocalDateTime getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(LocalDateTime reviewTime) {
        this.reviewTime = reviewTime;
    }

    public LocalDateTime getOutboundTime() {
        return outboundTime;
    }

    public void setOutboundTime(LocalDateTime outboundTime) {
        this.outboundTime = outboundTime;
    }
}
