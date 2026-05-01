package com.lightningwms.modules.purchase.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseInboundRecordVO {

    private Long id;
    private String inboundNo;
    private String status;
    private String statusText;
    private String operatorName;
    private LocalDateTime inboundTime;
    private String remark;
    private List<PurchaseInboundItemVO> itemList;
}
