package com.lightningwms.modules.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class PurchaseInboundConfirmDTO {

    @NotBlank(message = "入库单号不能为空")
    @Size(max = 50, message = "入库单号长度不能超过50个字符")
    private String inboundNo;

    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remark;

    @Valid
    @NotEmpty(message = "请至少维护一条入库明细")
    private List<PurchaseInboundItemDTO> itemList;

    public String getInboundNo() {
        return inboundNo;
    }

    public void setInboundNo(String inboundNo) {
        this.inboundNo = inboundNo;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<PurchaseInboundItemDTO> getItemList() {
        return itemList;
    }

    public void setItemList(List<PurchaseInboundItemDTO> itemList) {
        this.itemList = itemList;
    }
}
