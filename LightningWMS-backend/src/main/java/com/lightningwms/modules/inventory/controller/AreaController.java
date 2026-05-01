package com.lightningwms.modules.inventory.controller;

import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.inventory.dto.AreaSaveDTO;
import com.lightningwms.modules.inventory.service.AreaService;
import com.lightningwms.modules.inventory.vo.AreaOptionVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/areas")
@RoleAllowed({"ADMIN", "MANAGER", "PURCHASER"})
public class AreaController {

    private final AreaService areaService;

    public AreaController(AreaService areaService) {
        this.areaService = areaService;
    }

    @GetMapping("/options")
    @PermissionAllowed({"inventory:location:view", "purchase:order:view"})
    public ApiResponse<List<AreaOptionVO>> options(@RequestParam(required = false) Long warehouseId) {
        return ApiResponse.success(areaService.listAreaOptions(warehouseId));
    }

    @PostMapping
    @PermissionAllowed("inventory:location:create")
    public ApiResponse<Void> create(@Valid @RequestBody AreaSaveDTO dto) {
        areaService.createArea(dto);
        return ApiResponse.success("新增分区成功", null);
    }
}
