package com.lightningwms.modules.analysis.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatCardVO {

    private String label;
    private Long value;
    private String desc;
}
