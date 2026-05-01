package com.lightningwms.modules.customer.vo;

public class CustomerOrderStatusSummaryVO {

    private long waitPayCount;
    private long pendingCount;
    private long processingCount;
    private long waitOutboundCount;
    private long finishedCount;

    public CustomerOrderStatusSummaryVO() {
    }

    public CustomerOrderStatusSummaryVO(long pendingCount, long processingCount, long waitOutboundCount, long finishedCount) {
        this.pendingCount = pendingCount;
        this.processingCount = processingCount;
        this.waitOutboundCount = waitOutboundCount;
        this.finishedCount = finishedCount;
    }

    public CustomerOrderStatusSummaryVO(long waitPayCount, long pendingCount, long processingCount, long waitOutboundCount, long finishedCount) {
        this.waitPayCount = waitPayCount;
        this.pendingCount = pendingCount;
        this.processingCount = processingCount;
        this.waitOutboundCount = waitOutboundCount;
        this.finishedCount = finishedCount;
    }

    public long getWaitPayCount() {
        return waitPayCount;
    }

    public void setWaitPayCount(long waitPayCount) {
        this.waitPayCount = waitPayCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public long getProcessingCount() {
        return processingCount;
    }

    public void setProcessingCount(long processingCount) {
        this.processingCount = processingCount;
    }

    public long getWaitOutboundCount() {
        return waitOutboundCount;
    }

    public void setWaitOutboundCount(long waitOutboundCount) {
        this.waitOutboundCount = waitOutboundCount;
    }

    public long getFinishedCount() {
        return finishedCount;
    }

    public void setFinishedCount(long finishedCount) {
        this.finishedCount = finishedCount;
    }
}
