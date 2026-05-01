package com.lightningwms.modules.outbound.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboundTraceEventVO {

    private LocalDateTime eventTime;
    private String title;
    private String description;
}
