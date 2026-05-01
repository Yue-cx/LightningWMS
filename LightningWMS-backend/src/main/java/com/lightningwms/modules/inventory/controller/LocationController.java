package com.lightningwms.modules.inventory.controller;

import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.dto.LocationSaveDTO;
import com.lightningwms.modules.inventory.dto.LocationStatusDTO;
import com.lightningwms.modules.inventory.service.LocationService;
import com.lightningwms.modules.inventory.vo.LocationMapVO;
import com.lightningwms.modules.inventory.vo.LocationDetailVO;
import com.lightningwms.modules.inventory.vo.LocationListVO;
import com.lightningwms.modules.inventory.vo.LocationOptionVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RoleAllowed({"ADMIN", "MANAGER", "PURCHASER"})
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    @PermissionAllowed("inventory:location:view")
    public ApiResponse<PageResponse<LocationListVO>> page(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Long warehouseId,
        @RequestParam(required = false) String areaCode,
        @RequestParam(required = false) String status
    ) {
        return ApiResponse.success(locationService.pageLocations(current, size, keyword, warehouseId, areaCode, status));
    }

    @GetMapping("/map")
    @PermissionAllowed("inventory:location:view")
    public ApiResponse<LocationMapVO> map(@RequestParam(required = false) Long warehouseId) {
        return ApiResponse.success(locationService.getLocationMap(warehouseId));
    }

    @GetMapping("/{id}")
    @PermissionAllowed("inventory:location:view")
    public ApiResponse<LocationDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(locationService.getLocationDetail(id));
    }

    @PostMapping
    @PermissionAllowed("inventory:location:create")
    public ApiResponse<Void> create(@Valid @RequestBody LocationSaveDTO dto) {
        locationService.createLocation(dto);
        return ApiResponse.success("操作成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed("inventory:location:update")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody LocationSaveDTO dto) {
        locationService.updateLocation(id, dto);
        return ApiResponse.success("操作成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed("inventory:location:status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody LocationStatusDTO dto) {
        locationService.updateLocationStatus(id, dto.getStatus());
        return ApiResponse.success("操作成功", null);
    }

    @GetMapping("/options")
    @PermissionAllowed({"purchase:order:view", "inventory:stock:view", "inventory:location:view"})
    public ApiResponse<List<LocationOptionVO>> options(
        @RequestParam(required = false) Long warehouseId,
        @RequestParam(required = false) Long productId,
        @RequestParam(required = false) BigDecimal requiredQty
    ) {
        return ApiResponse.success(locationService.listLocationOptions(warehouseId, productId, requiredQty));
    }
}
