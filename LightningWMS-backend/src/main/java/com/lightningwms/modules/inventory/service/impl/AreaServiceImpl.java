package com.lightningwms.modules.inventory.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.inventory.dto.AreaSaveDTO;
import com.lightningwms.modules.inventory.entity.WhArea;
import com.lightningwms.modules.inventory.mapper.WhAreaMapper;
import com.lightningwms.modules.inventory.service.AreaService;
import com.lightningwms.modules.inventory.vo.AreaOptionVO;
import com.lightningwms.modules.product.entity.ProdCategory;
import com.lightningwms.modules.product.mapper.ProdCategoryMapper;
import com.lightningwms.modules.warehouse.entity.WhWarehouse;
import com.lightningwms.modules.warehouse.mapper.WhWarehouseMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AreaServiceImpl implements AreaService {

    private final WhAreaMapper whAreaMapper;
    private final WhWarehouseMapper whWarehouseMapper;
    private final ProdCategoryMapper prodCategoryMapper;

    public AreaServiceImpl(WhAreaMapper whAreaMapper, WhWarehouseMapper whWarehouseMapper, ProdCategoryMapper prodCategoryMapper) {
        this.whAreaMapper = whAreaMapper;
        this.whWarehouseMapper = whWarehouseMapper;
        this.prodCategoryMapper = prodCategoryMapper;
    }

    @Override
    public List<AreaOptionVO> listAreaOptions(Long warehouseId) {
        List<WhArea> areas = whAreaMapper.selectList(
            Wrappers.<WhArea>lambdaQuery()
                .eq(warehouseId != null, WhArea::getWarehouseId, warehouseId)
                .orderByAsc(WhArea::getWarehouseId)
                .orderByAsc(WhArea::getCreateTime)
                .orderByAsc(WhArea::getId)
                .orderByAsc(WhArea::getAreaCode)
        );
        if (areas.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, String> categoryNameMap = buildCategoryNameMap(areas);
        return areas.stream().map(area -> new AreaOptionVO(
            area.getId(),
            area.getWarehouseId(),
            area.getAreaCode(),
            area.getCategoryId(),
            categoryNameMap.getOrDefault(area.getCategoryId(), "")
        )).toList();
    }

    @Override
    public void createArea(AreaSaveDTO dto) {
        validateWarehouse(dto.getWarehouseId());
        validateCategory(dto.getCategoryId());
        validateAreaCode(dto.getWarehouseId(), dto.getAreaCode(), null);

        WhArea area = new WhArea();
        area.setWarehouseId(dto.getWarehouseId());
        area.setAreaCode(dto.getAreaCode().trim());
        area.setCategoryId(dto.getCategoryId());
        area.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null);
        whAreaMapper.insert(area);
    }

    private void validateWarehouse(Long warehouseId) {
        WhWarehouse warehouse = whWarehouseMapper.selectById(warehouseId);
        if (warehouse == null || warehouse.getStatus() == null || warehouse.getStatus() != 1) {
            throw new BusinessException(50017, "仓库不存在或已停用");
        }
    }

    private void validateCategory(Long categoryId) {
        ProdCategory category = prodCategoryMapper.selectById(categoryId);
        if (category == null || category.getStatus() == null || category.getStatus() != 1) {
            throw new BusinessException(50018, "分区分类不存在或已停用");
        }
    }

    private void validateAreaCode(Long warehouseId, String areaCode, Long excludedId) {
        if (!StringUtils.hasText(areaCode)) {
            throw new BusinessException(50019, "分区名称不能为空");
        }
        LambdaQueryWrapper<WhArea> wrapper = Wrappers.<WhArea>lambdaQuery()
            .eq(WhArea::getWarehouseId, warehouseId)
            .eq(WhArea::getAreaCode, areaCode.trim());
        if (excludedId != null) {
            wrapper.ne(WhArea::getId, excludedId);
        }
        Long count = whAreaMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(50020, "同仓库下分区名称已存在");
        }
    }

    private Map<Long, String> buildCategoryNameMap(List<WhArea> areas) {
        Set<Long> categoryIds = areas.stream()
            .map(WhArea::getCategoryId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (categoryIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodCategoryMapper.selectBatchIds(categoryIds).stream()
            .collect(Collectors.toMap(ProdCategory::getId, ProdCategory::getCategoryName));
    }
}
