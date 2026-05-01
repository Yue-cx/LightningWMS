package com.lightningwms.modules.outbound.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboundOrderItemVO {

    private Long id;
    private String orderNo;
    private Long productId;
    private String productName;
    private BigDecimal shouldOutQty;
    private BigDecimal actualOutQty;
}
