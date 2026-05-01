package com.lightningwms.modules.analysis.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisRecentRecordVO {

    private String recordNo;
    private String bizType;
    private String bizTypeText;
    private String bizNo;
    private String productName;
    private String locationCode;
    private BigDecimal qtyChange;
    private LocalDateTime operateTime;
}
