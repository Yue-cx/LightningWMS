package com.lightningwms.modules.warehouse.service;

import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.warehouse.dto.WarehouseSaveDTO;
import com.lightningwms.modules.warehouse.vo.WarehouseDetailVO;
import com.lightningwms.modules.warehouse.vo.WarehouseListVO;
import com.lightningwms.modules.warehouse.vo.WarehouseManagerOptionVO;
import com.lightningwms.modules.warehouse.vo.WarehouseOptionVO;

import java.util.List;

public interface WarehouseService {

    PageResponse<WarehouseListVO> pageWarehouses(
        long current,
        long size,
        String warehouseCode,
        String warehouseName,
        String managerName,
        Integer status,
        String address
    );

    List<WarehouseListVO> listWarehousesForExport(
        String warehouseCode,
        String warehouseName,
        String managerName,
        Integer status,
        String address
    );

    WarehouseDetailVO getWarehouseDetail(Long warehouseId);

    void createWarehouse(WarehouseSaveDTO dto);

    void updateWarehouse(Long warehouseId, WarehouseSaveDTO dto);

    void updateWarehouseStatus(Long warehouseId, Integer status);

    List<WarehouseManagerOptionVO> listWarehouseManagerOptions();

    List<WarehouseOptionVO> listWarehouseOptions();
}
