package com.lightningwms.modules.wave.dto;

import jakarta.validation.constraints.NotBlank;

public class WaveStatusDTO {

    @NotBlank(message = "状态不能为空")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
