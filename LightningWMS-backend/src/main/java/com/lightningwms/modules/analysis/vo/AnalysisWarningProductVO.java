package com.lightningwms.modules.analysis.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisWarningProductVO {

    private Long productId;
    private String productName;
    private String locationCode;
    private BigDecimal qtyAvailable;
    private BigDecimal safetyStock;
    private String warningText;
}
