package com.lightningwms.modules.system.controller;

import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.DictDataSaveDTO;
import com.lightningwms.modules.system.dto.DictDataStatusDTO;
import com.lightningwms.modules.system.dto.DictTypeSaveDTO;
import com.lightningwms.modules.system.dto.DictTypeStatusDTO;
import com.lightningwms.modules.system.service.SysDictService;
import com.lightningwms.modules.system.vo.DictDataDetailVO;
import com.lightningwms.modules.system.vo.DictDataListVO;
import com.lightningwms.modules.system.vo.DictTypeDetailVO;
import com.lightningwms.modules.system.vo.DictTypeListVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dicts")
@RoleAllowed({"ADMIN"})
@PermissionAllowed({"system:dict:view"})
public class DictController {

    private final SysDictService sysDictService;

    public DictController(SysDictService sysDictService) {
        this.sysDictService = sysDictService;
    }

    @GetMapping("/types")
    public ApiResponse<PageResponse<DictTypeListVO>> listTypes(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(sysDictService.pageDictTypes(current, size, keyword));
    }

    @GetMapping("/types/{id}")
    public ApiResponse<DictTypeDetailVO> typeDetail(@PathVariable Long id) {
        return ApiResponse.success(sysDictService.getDictTypeDetail(id));
    }

    @PostMapping("/types")
    @PermissionAllowed({"system:dict:create"})
    @OperationLog(module = "字典管理", businessType = "CREATE", remark = "新增字典类型")
    public ApiResponse<Void> createType(@Valid @RequestBody DictTypeSaveDTO dto) {
        sysDictService.createDictType(dto);
        return ApiResponse.success("新增字典类型成功", null);
    }

    @PutMapping("/types/{id}")
    @PermissionAllowed({"system:dict:update"})
    @OperationLog(module = "字典管理", businessType = "UPDATE", remark = "更新字典类型")
    public ApiResponse<Void> updateType(@PathVariable Long id, @Valid @RequestBody DictTypeSaveDTO dto) {
        sysDictService.updateDictType(id, dto);
        return ApiResponse.success("更新字典类型成功", null);
    }

    @PutMapping("/types/{id}/status")
    @PermissionAllowed({"system:dict:status"})
    @OperationLog(module = "字典管理", businessType = "STATUS", remark = "更新字典类型状态")
    public ApiResponse<Void> updateTypeStatus(@PathVariable Long id, @Valid @RequestBody DictTypeStatusDTO dto) {
        sysDictService.updateDictTypeStatus(id, dto.getStatus());
        return ApiResponse.success("更新字典类型状态成功", null);
    }

    @GetMapping("/data")
    public ApiResponse<PageResponse<DictDataListVO>> listData(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String dictTypeCode,
        @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(sysDictService.pageDictData(current, size, dictTypeCode, keyword));
    }

    @GetMapping("/data/{id}")
    public ApiResponse<DictDataDetailVO> dataDetail(@PathVariable Long id) {
        return ApiResponse.success(sysDictService.getDictDataDetail(id));
    }

    @PostMapping("/data")
    @PermissionAllowed({"system:dict:create"})
    @OperationLog(module = "字典管理", businessType = "CREATE", remark = "新增字典数据")
    public ApiResponse<Void> createData(@Valid @RequestBody DictDataSaveDTO dto) {
        sysDictService.createDictData(dto);
        return ApiResponse.success("新增字典数据成功", null);
    }

    @PutMapping("/data/{id}")
    @PermissionAllowed({"system:dict:update"})
    @OperationLog(module = "字典管理", businessType = "UPDATE", remark = "更新字典数据")
    public ApiResponse<Void> updateData(@PathVariable Long id, @Valid @RequestBody DictDataSaveDTO dto) {
        sysDictService.updateDictData(id, dto);
        return ApiResponse.success("更新字典数据成功", null);
    }

    @PutMapping("/data/{id}/status")
    @PermissionAllowed({"system:dict:status"})
    @OperationLog(module = "字典管理", businessType = "STATUS", remark = "更新字典数据状态")
    public ApiResponse<Void> updateDataStatus(@PathVariable Long id, @Valid @RequestBody DictDataStatusDTO dto) {
        sysDictService.updateDictDataStatus(id, dto.getStatus());
        return ApiResponse.success("更新字典数据状态成功", null);
    }
}
