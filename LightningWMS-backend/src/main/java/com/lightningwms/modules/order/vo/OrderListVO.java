package com.lightningwms.modules.order.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderListVO {

    private Long id;
    private String orderNo;
    private String sourceType;
    private String sourceTypeText;
    private Long waveId;
    private String waveNo;
    private String receiverName;
    private String deliveryTimeSlot;
    private BigDecimal totalQty;
    private String status;
    private String statusText;
}
