package com.lightningwms.modules.wave.vo;

public class WaveOptionVO {

    private Long id;
    private String waveNo;

    public WaveOptionVO() {
    }

    public WaveOptionVO(Long id, String waveNo) {
        this.id = id;
        this.waveNo = waveNo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWaveNo() {
        return waveNo;
    }

    public void setWaveNo(String waveNo) {
        this.waveNo = waveNo;
    }
}
