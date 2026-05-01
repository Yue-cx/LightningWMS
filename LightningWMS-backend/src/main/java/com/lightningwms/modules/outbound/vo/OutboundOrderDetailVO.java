package com.lightningwms.modules.outbound.vo;

import java.time.LocalDateTime;
import java.util.List;

public class OutboundOrderDetailVO {

    private Long id;
    private String outboundNo;
    private Long waveId;
    private String waveNo;
    private String reviewStatus;
    private String reviewStatusText;
    private String outboundStatus;
    private String outboundStatusText;
    private Long reviewerId;
    private String reviewerName;
    private LocalDateTime reviewTime;
    private LocalDateTime outboundTime;
    private List<OutboundOrderItemVO> itemList;
    private String remark;

    public OutboundOrderDetailVO() {
    }

    public OutboundOrderDetailVO(Long id, String outboundNo, Long waveId, String waveNo, String reviewStatus, String reviewStatusText, String outboundStatus, String outboundStatusText, Long reviewerId, String reviewerName, LocalDateTime reviewTime, LocalDateTime outboundTime, List<OutboundOrderItemVO> itemList, String remark) {
        this.id = id;
        this.outboundNo = outboundNo;
        this.waveId = waveId;
        this.waveNo = waveNo;
        this.reviewStatus = reviewStatus;
        this.reviewStatusText = reviewStatusText;
        this.outboundStatus = outboundStatus;
        this.outboundStatusText = outboundStatusText;
        this.reviewerId = reviewerId;
        this.reviewerName = reviewerName;
        this.reviewTime = reviewTime;
        this.outboundTime = outboundTime;
        this.itemList = itemList;
        this.remark = remark;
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

    public Long getWaveId() {
        return waveId;
    }

    public void setWaveId(Long waveId) {
        this.waveId = waveId;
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

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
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

    public List<OutboundOrderItemVO> getItemList() {
        return itemList;
    }

    public void setItemList(List<OutboundOrderItemVO> itemList) {
        this.itemList = itemList;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
