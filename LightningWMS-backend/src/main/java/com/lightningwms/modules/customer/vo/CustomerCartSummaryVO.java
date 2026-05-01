package com.lightningwms.modules.customer.vo;

import java.math.BigDecimal;
import java.util.List;

public class CustomerCartSummaryVO {

    private List<CustomerCartItemVO> items;
    private BigDecimal totalQty;
    private BigDecimal totalAmount;

    public CustomerCartSummaryVO() {
    }

    public CustomerCartSummaryVO(List<CustomerCartItemVO> items, BigDecimal totalQty, BigDecimal totalAmount) {
        this.items = items;
        this.totalQty = totalQty;
        this.totalAmount = totalAmount;
    }

    public List<CustomerCartItemVO> getItems() {
        return items;
    }

    public void setItems(List<CustomerCartItemVO> items) {
        this.items = items;
    }

    public BigDecimal getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(BigDecimal totalQty) {
        this.totalQty = totalQty;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
