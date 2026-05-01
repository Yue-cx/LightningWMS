package com.lightningwms.modules.wave.schedule;

import com.lightningwms.modules.wave.service.WaveService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WaveAutoScheduler {

    private final WaveService waveService;

    public WaveAutoScheduler(WaveService waveService) {
        this.waveService = waveService;
    }

    @Scheduled(cron = "0 */5 * * * *", zone = "Asia/Hong_Kong")
    public void generateAutoWaves() {
        waveService.generateAutoWaves();
    }
}
