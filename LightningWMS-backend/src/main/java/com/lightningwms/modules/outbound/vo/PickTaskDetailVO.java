package com.lightningwms.modules.outbound.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PickTaskDetailVO {

    private Long id;
    private String taskNo;
    private String waveNo;
    private Long assigneeId;
    private String assigneeName;
    private String status;
    private String statusText;
    private BigDecimal totalQty;
    private LocalDateTime startTime;
    private LocalDateTime finishTime;
    private List<PickTaskItemVO> itemList;
    private String remark;

    public PickTaskDetailVO() {
    }

    public PickTaskDetailVO(Long id, String taskNo, String waveNo, Long assigneeId, String assigneeName, String status, String statusText, BigDecimal totalQty, LocalDateTime startTime, LocalDateTime finishTime, List<PickTaskItemVO> itemList, String remark) {
        this.id = id;
        this.taskNo = taskNo;
        this.waveNo = waveNo;
        this.assigneeId = assigneeId;
        this.assigneeName = assigneeName;
        this.status = status;
        this.statusText = statusText;
        this.totalQty = totalQty;
        this.startTime = startTime;
        this.finishTime = finishTime;
        this.itemList = itemList;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTaskNo() {
        return taskNo;
    }

    public void setTaskNo(String taskNo) {
        this.taskNo = taskNo;
    }

    public String getWaveNo() {
        return waveNo;
    }

    public void setWaveNo(String waveNo) {
        this.waveNo = waveNo;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public String getAssigneeName() {
        return assigneeName;
    }

    public void setAssigneeName(String assigneeName) {
        this.assigneeName = assigneeName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public BigDecimal getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(BigDecimal totalQty) {
        this.totalQty = totalQty;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(LocalDateTime finishTime) {
        this.finishTime = finishTime;
    }

    public List<PickTaskItemVO> getItemList() {
        return itemList;
    }

    public void setItemList(List<PickTaskItemVO> itemList) {
        this.itemList = itemList;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
