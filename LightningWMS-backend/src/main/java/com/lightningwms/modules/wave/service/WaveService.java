package com.lightningwms.modules.wave.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.wave.entity.WaveBatch;
import com.lightningwms.modules.wave.dto.WaveSaveDTO;
import com.lightningwms.modules.wave.vo.WaveDetailVO;
import com.lightningwms.modules.wave.vo.WaveListVO;
import com.lightningwms.modules.wave.vo.WaveOptionVO;

import java.util.List;

public interface WaveService extends IService<WaveBatch> {

    PageResponse<WaveListVO> pageWaves(
        long current,
        long size,
        String waveNo,
        Long warehouseId,
        Long areaId,
        String status,
        String generateMode
    );

    List<WaveListVO> listWavesForExport(
        String waveNo,
        Long warehouseId,
        Long areaId,
        String status,
        String generateMode
    );

    WaveDetailVO getWaveDetail(Long id);

    void createWave(WaveSaveDTO dto);

    void updateWave(Long id, WaveSaveDTO dto);

    void updateStatus(Long id, String status);

    List<WaveOptionVO> listWaveOptions();

    void generateAutoWaves();
}
