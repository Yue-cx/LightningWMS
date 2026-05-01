package com.lightningwms.modules.purchase.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseInboundItemVO {

    private Long id;
    private Long productId;
    private String productName;
    private Long locationId;
    private String locationCode;
    private BigDecimal inboundQty;
}
