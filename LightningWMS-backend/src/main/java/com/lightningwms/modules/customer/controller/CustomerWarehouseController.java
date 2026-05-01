package com.lightningwms.modules.customer.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.customer.vo.CustomerWarehouseVO;
import com.lightningwms.modules.warehouse.entity.WhWarehouse;
import com.lightningwms.modules.warehouse.mapper.WhWarehouseMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/warehouses")
public class CustomerWarehouseController {

    private final WhWarehouseMapper whWarehouseMapper;

    public CustomerWarehouseController(WhWarehouseMapper whWarehouseMapper) {
        this.whWarehouseMapper = whWarehouseMapper;
    }

    @GetMapping
    public ApiResponse<List<CustomerWarehouseVO>> list() {
        List<CustomerWarehouseVO> records = whWarehouseMapper.selectList(
            Wrappers.<WhWarehouse>lambdaQuery()
                .eq(WhWarehouse::getStatus, 1)
                .orderByAsc(WhWarehouse::getWarehouseCode)
                .orderByAsc(WhWarehouse::getId)
        ).stream().map(item -> new CustomerWarehouseVO(
            item.getId(),
            item.getWarehouseCode(),
            item.getWarehouseName(),
            item.getAddress(),
            item.getContactPhone(),
            item.getLongitude(),
            item.getLatitude()
        )).toList();
        return ApiResponse.success(records);
    }
}
