package com.lightningwms.modules.wave.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WaveListVO {

    private Long id;
    private String waveNo;
    private String warehouseName;
    private String areaName;
    private String windowLabel;
    private String generateMode;
    private Integer orderCount;
    private Integer skuCount;
    private String status;
    private String statusText;
}
