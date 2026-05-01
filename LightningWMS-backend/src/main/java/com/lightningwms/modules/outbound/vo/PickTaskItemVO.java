package com.lightningwms.modules.outbound.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PickTaskItemVO {

    private Long id;
    private String orderNo;
    private Long productId;
    private String productName;
    private String locationCode;
    private BigDecimal shouldPickQty;
    private BigDecimal actualPickQty;
    private BigDecimal shortageQty;
    private String status;
    private String statusText;
}
