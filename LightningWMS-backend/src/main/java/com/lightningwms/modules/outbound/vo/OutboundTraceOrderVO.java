package com.lightningwms.modules.outbound.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboundTraceOrderVO {

    private Long id;
    private String orderNo;
    private String receiverName;
    private String deliveryTimeSlot;
    private BigDecimal totalQty;
    private String status;
    private String statusText;
}
