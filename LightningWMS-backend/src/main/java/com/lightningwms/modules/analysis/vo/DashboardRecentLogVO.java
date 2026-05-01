package com.lightningwms.modules.analysis.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardRecentLogVO {

    private String title;
    private String description;
    private String tag;
    private String tagType;
    private LocalDateTime time;
}
