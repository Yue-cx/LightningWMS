package com.lightningwms.modules.inventory.service;

import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.dto.LocationSaveDTO;
import com.lightningwms.modules.inventory.vo.LocationDetailVO;
import com.lightningwms.modules.inventory.vo.LocationListVO;
import com.lightningwms.modules.inventory.vo.LocationMapVO;
import com.lightningwms.modules.inventory.vo.LocationOptionVO;

import java.math.BigDecimal;
import java.util.List;

public interface LocationService {

    PageResponse<LocationListVO> pageLocations(long current, long size, String keyword, Long warehouseId, String areaCode, String status);

    LocationMapVO getLocationMap(Long warehouseId);

    LocationDetailVO getLocationDetail(Long id);

    void createLocation(LocationSaveDTO dto);

    void updateLocation(Long id, LocationSaveDTO dto);

    void updateLocationStatus(Long id, String status);

    List<LocationOptionVO> listLocationOptions(Long warehouseId, Long productId, BigDecimal requiredQty);
}
