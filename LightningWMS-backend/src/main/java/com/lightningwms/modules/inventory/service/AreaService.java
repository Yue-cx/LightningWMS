package com.lightningwms.modules.inventory.service;

import com.lightningwms.modules.inventory.dto.AreaSaveDTO;
import com.lightningwms.modules.inventory.vo.AreaOptionVO;

import java.util.List;

public interface AreaService {

    List<AreaOptionVO> listAreaOptions(Long warehouseId);

    void createArea(AreaSaveDTO dto);
}
