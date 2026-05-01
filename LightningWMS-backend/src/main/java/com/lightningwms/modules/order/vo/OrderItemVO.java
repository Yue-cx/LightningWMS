package com.lightningwms.modules.order.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemVO {

    private Long id;
    private Long productId;
    private String productName;
    private String unit;
    private BigDecimal orderQty;
    private BigDecimal pickedQty;
    private BigDecimal shippedQty;
    private BigDecimal unitPrice;
    private BigDecimal amount;
}
