package com.lightningwms.modules.outbound.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboundTraceWaveVO {

    private Long id;
    private String waveNo;
    private String waveRule;
    private String status;
    private String statusText;
    private LocalDateTime releaseTime;
}
