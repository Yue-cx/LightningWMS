package com.lightningwms.modules.purchase.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderItemVO {

    private Long id;
    private Long productId;
    private String productName;
    private String unit;
    private BigDecimal planQty;
    private BigDecimal receivedQty;
    private BigDecimal remainingQty;
    private BigDecimal unitPrice;
    private BigDecimal amount;
}
