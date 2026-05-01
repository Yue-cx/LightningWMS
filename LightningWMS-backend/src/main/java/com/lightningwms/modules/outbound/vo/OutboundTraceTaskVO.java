package com.lightningwms.modules.outbound.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboundTraceTaskVO {

    private Long id;
    private String taskNo;
    private String assigneeName;
    private String status;
    private String statusText;
    private BigDecimal totalQty;
    private LocalDateTime startTime;
    private LocalDateTime finishTime;
}
