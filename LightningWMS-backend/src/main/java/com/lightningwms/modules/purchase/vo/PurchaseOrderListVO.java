package com.lightningwms.modules.purchase.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderListVO {

    private Long id;
    private String orderNo;
    private String warehouseName;
    private LocalDate expectedArrivalDate;
    private BigDecimal totalAmount;
    private String status;
    private String statusText;
}
