package com.lightningwms.modules.outbound.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PickTaskListVO {

    private Long id;
    private String taskNo;
    private String waveNo;
    private String assigneeName;
    private BigDecimal totalQty;
    private String status;
    private String statusText;
}
