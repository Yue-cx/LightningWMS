package com.lightningwms.modules.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.dto.LocationSaveDTO;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.WhArea;
import com.lightningwms.modules.inventory.entity.WhLocation;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.WhAreaMapper;
import com.lightningwms.modules.inventory.mapper.WhLocationMapper;
import com.lightningwms.modules.inventory.service.LocationService;
import com.lightningwms.modules.inventory.vo.LocationAreaMapVO;
import com.lightningwms.modules.inventory.vo.LocationDetailVO;
import com.lightningwms.modules.inventory.vo.LocationListVO;
import com.lightningwms.modules.inventory.vo.LocationMapVO;
import com.lightningwms.modules.inventory.vo.LocationOptionVO;
import com.lightningwms.modules.inventory.vo.LocationShelfMapVO;
import com.lightningwms.modules.product.entity.ProdCategory;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdCategoryMapper;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.warehouse.entity.WhWarehouse;
import com.lightningwms.modules.warehouse.mapper.WhWarehouseMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl implements LocationService {

    private static final Set<String> VALID_STATUS = Set.of("IDLE", "DISABLED");
    private static final Set<String> VALID_LOCATION_TYPE = Set.of("PICK", "STORAGE", "TEMP");

    private final WhLocationMapper whLocationMapper;
    private final WhAreaMapper whAreaMapper;
    private final WhWarehouseMapper whWarehouseMapper;
    private final ProdProductMapper prodProductMapper;
    private final ProdCategoryMapper prodCategoryMapper;
    private final InvStockMapper invStockMapper;

    public LocationServiceImpl(
        WhLocationMapper whLocationMapper,
        WhAreaMapper whAreaMapper,
        WhWarehouseMapper whWarehouseMapper,
        ProdProductMapper prodProductMapper,
        ProdCategoryMapper prodCategoryMapper,
        InvStockMapper invStockMapper
    ) {
        this.whLocationMapper = whLocationMapper;
        this.whAreaMapper = whAreaMapper;
        this.whWarehouseMapper = whWarehouseMapper;
        this.prodProductMapper = prodProductMapper;
        this.prodCategoryMapper = prodCategoryMapper;
        this.invStockMapper = invStockMapper;
    }

    @Override
    public PageResponse<LocationListVO> pageLocations(long current, long size, String keyword, Long warehouseId, String areaCode, String status) {
        LambdaQueryWrapper<WhLocation> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            Set<Long> matchedAreaIds = resolveAreaIdsByKeyword(warehouseId, keyword.trim());
            wrapper.and(query -> {
                query.like(WhLocation::getLocationCode, keyword.trim());
                if (!matchedAreaIds.isEmpty()) {
                    query.or().in(WhLocation::getAreaId, matchedAreaIds);
                }
            });
        }
        if (warehouseId != null) {
            wrapper.eq(WhLocation::getWarehouseId, warehouseId);
        }
        if (StringUtils.hasText(areaCode)) {
            Set<Long> matchedAreaIds = resolveAreaIdsByKeyword(warehouseId, areaCode.trim());
            if (matchedAreaIds.isEmpty()) {
                return new PageResponse<>(Collections.emptyList(), 0, current, size);
            }
            wrapper.in(WhLocation::getAreaId, matchedAreaIds);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(WhLocation::getStatus, status.trim());
        }

        Page<WhLocation> page = whLocationMapper.selectPage(
            new Page<>(current, size),
            wrapper.orderByAsc(WhLocation::getWarehouseId)
                .orderByAsc(WhLocation::getAreaId)
                .orderByAsc(WhLocation::getLocationCode)
        );
        List<LocationListVO> records = buildLocationRecords(page.getRecords());

        return new PageResponse<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public LocationMapVO getLocationMap(Long warehouseId) {
        WhWarehouse warehouse = resolveWarehouse(warehouseId);
        if (warehouse == null) {
            return new LocationMapVO(null, "", 0, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, Collections.emptyList());
        }

        List<WhArea> areas = whAreaMapper.selectList(
            Wrappers.<WhArea>lambdaQuery()
                .eq(WhArea::getWarehouseId, warehouse.getId())
                .orderByAsc(WhArea::getCreateTime)
                .orderByAsc(WhArea::getId)
                .orderByAsc(WhArea::getAreaCode)
        );

        List<WhLocation> locations = whLocationMapper.selectList(
            Wrappers.<WhLocation>lambdaQuery()
                .eq(WhLocation::getWarehouseId, warehouse.getId())
                .orderByAsc(WhLocation::getAreaId)
                .orderByAsc(WhLocation::getLocationCode)
        );
        List<LocationListVO> records = buildLocationRecords(locations);
        Map<Long, List<LocationListVO>> areaMap = records.stream().collect(Collectors.groupingBy(
            LocationListVO::getAreaId,
            LinkedHashMap::new,
            Collectors.toList()
        ));

        List<LocationAreaMapVO> areaList = areas.stream()
            .map(area -> buildAreaMapVO(area, areaMap.getOrDefault(area.getId(), Collections.emptyList())))
            .toList();

        return new LocationMapVO(
            warehouse.getId(),
            warehouse.getWarehouseName(),
            areaList.size(),
            records.size(),
            (int) records.stream().filter(record -> safe(record.getUsedQty()).compareTo(BigDecimal.ZERO) > 0).count(),
            (int) records.stream().filter(record -> "DISABLED".equalsIgnoreCase(record.getStatus())).count(),
            records.stream().map(LocationListVO::getCapacityQty).reduce(BigDecimal.ZERO, BigDecimal::add),
            records.stream().map(LocationListVO::getUsedQty).reduce(BigDecimal.ZERO, BigDecimal::add),
            records.stream().map(LocationListVO::getRemainingQty).reduce(BigDecimal.ZERO, BigDecimal::add),
            areaList
        );
    }

    @Override
    public LocationDetailVO getLocationDetail(Long id) {
        WhLocation location = getLocation(id);
        BigDecimal usedQty = safe(buildLocationUsedQtyMap(Set.of(location.getId())).get(location.getId()));
        ProdProduct product = location.getProductId() == null ? null : prodProductMapper.selectById(location.getProductId());
        ProdCategory category = location.getCategoryId() == null ? null : prodCategoryMapper.selectById(location.getCategoryId());
        WhWarehouse warehouse = whWarehouseMapper.selectById(location.getWarehouseId());
        WhArea area = location.getAreaId() == null ? null : whAreaMapper.selectById(location.getAreaId());
        return new LocationDetailVO(
            location.getId(),
            location.getWarehouseId(),
            warehouse == null ? "" : warehouse.getWarehouseName(),
            location.getLocationCode(),
            location.getAreaId(),
            area == null ? "" : area.getAreaCode(),
            location.getLocationType(),
            location.getCategoryId(),
            category == null ? "" : category.getCategoryName(),
            location.getProductId(),
            product == null ? "" : product.getProductName(),
            safe(location.getCapacityQty()),
            location.getCapacityUnit(),
            usedQty,
            safe(location.getCapacityQty()).subtract(usedQty).max(BigDecimal.ZERO),
            location.getStatus(),
            location.getRemark()
        );
    }

    @Override
    public void createLocation(LocationSaveDTO dto) {
        ProdProduct product = validateAndGetProduct(dto.getProductId());
        validateWarehouse(dto.getWarehouseId());
        validateArea(dto.getAreaId(), dto.getWarehouseId(), product.getCategoryId());
        validateLocationType(dto.getLocationType());
        validateStatus(dto.getStatus());
        validateLocationCodeUnique(dto.getWarehouseId(), dto.getLocationCode(), null);

        WhLocation location = new WhLocation();
        applyChanges(location, dto, product);
        whLocationMapper.insert(location);
    }

    @Override
    public void updateLocation(Long id, LocationSaveDTO dto) {
        WhLocation location = getLocation(id);
        ProdProduct product = validateAndGetProduct(dto.getProductId());
        BigDecimal currentUsedQty = safe(buildLocationUsedQtyMap(Set.of(location.getId())).get(location.getId()));
        validateWarehouse(dto.getWarehouseId());
        validateArea(dto.getAreaId(), dto.getWarehouseId(), product.getCategoryId());
        validateLocationType(dto.getLocationType());
        validateStatus(dto.getStatus());
        validateLocationCodeUnique(dto.getWarehouseId(), dto.getLocationCode(), id);
        validateLocationUpdate(location, dto, product.getId(), currentUsedQty);

        applyChanges(location, dto, product);
        whLocationMapper.updateById(location);
    }

    @Override
    public void updateLocationStatus(Long id, String status) {
        validateStatus(status);
        WhLocation location = getLocation(id);
        if ("DISABLED".equalsIgnoreCase(status) && hasAnyStock(location.getId())) {
            throw new BusinessException(50008, "当前库位仍有库存，不能直接停用");
        }
        location.setStatus(status.trim().toUpperCase());
        whLocationMapper.updateById(location);
    }

    @Override
    public List<LocationOptionVO> listLocationOptions(Long warehouseId, Long productId, BigDecimal requiredQty) {
        LambdaQueryWrapper<WhLocation> wrapper = Wrappers.<WhLocation>lambdaQuery()
            .eq(warehouseId != null, WhLocation::getWarehouseId, warehouseId)
            .ne(WhLocation::getStatus, "DISABLED")
            .orderByAsc(WhLocation::getAreaId)
            .orderByAsc(WhLocation::getLocationCode);
        if (productId != null) {
            wrapper.eq(WhLocation::getProductId, productId);
        }

        List<WhLocation> locations = whLocationMapper.selectList(wrapper);
        if (locations.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, BigDecimal> usedQtyMap = buildLocationUsedQtyMap(locations.stream().map(WhLocation::getId).collect(Collectors.toSet()));
        Map<Long, String> areaCodeMap = buildAreaCodeMap(locations);
        Map<Long, String> productNameMap = buildProductNameMap(locations);
        Map<Long, String> categoryNameMap = buildCategoryNameMap(locations);
        BigDecimal normalizedRequiredQty = safe(requiredQty);

        return locations.stream().map(location -> {
            BigDecimal usedQty = safe(usedQtyMap.get(location.getId()));
            BigDecimal remainingQty = safe(location.getCapacityQty()).subtract(usedQty);
            boolean enough = normalizedRequiredQty.compareTo(BigDecimal.ZERO) <= 0 || remainingQty.compareTo(normalizedRequiredQty) >= 0;
            return LocationOptionVO.builder()
                .id(location.getId())
                .warehouseId(location.getWarehouseId())
                .locationCode(location.getLocationCode())
                .areaId(location.getAreaId())
                .areaCode(areaCodeMap.getOrDefault(location.getAreaId(), ""))
                .locationType(location.getLocationType())
                .categoryId(location.getCategoryId())
                .categoryName(categoryNameMap.getOrDefault(location.getCategoryId(), ""))
                .productId(location.getProductId())
                .productName(productNameMap.getOrDefault(location.getProductId(), ""))
                .capacityQty(safe(location.getCapacityQty()))
                .capacityUnit(location.getCapacityUnit())
                .usedQty(usedQty)
                .remainingQty(remainingQty.max(BigDecimal.ZERO))
                .capacityEnough(enough)
                .build();
        }).toList();
    }

    private void applyChanges(WhLocation location, LocationSaveDTO dto, ProdProduct product) {
        location.setWarehouseId(dto.getWarehouseId());
        location.setLocationCode(dto.getLocationCode().trim());
        location.setAreaId(dto.getAreaId());
        location.setLocationType(dto.getLocationType().trim().toUpperCase());
        location.setCategoryId(product.getCategoryId());
        location.setProductId(product.getId());
        location.setCapacityQty(dto.getCapacityQty());
        location.setCapacityUnit(StringUtils.hasText(product.getUnit()) ? product.getUnit().trim() : dto.getCapacityUnit().trim());
        location.setStatus(dto.getStatus().trim().toUpperCase());
        location.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null);
    }

    private List<LocationListVO> buildLocationRecords(List<WhLocation> locations) {
        if (locations == null || locations.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, BigDecimal> usedQtyMap = buildLocationUsedQtyMap(locations.stream().map(WhLocation::getId).collect(Collectors.toSet()));
        Map<Long, String> warehouseNameMap = buildWarehouseNameMap(locations);
        Map<Long, String> areaCodeMap = buildAreaCodeMap(locations);
        Map<Long, String> productNameMap = buildProductNameMap(locations);
        Map<Long, String> categoryNameMap = buildCategoryNameMap(locations);

        return locations.stream().map(location -> {
            BigDecimal usedQty = safe(usedQtyMap.get(location.getId()));
            BigDecimal remainingQty = safe(location.getCapacityQty()).subtract(usedQty);
            return new LocationListVO(
                location.getId(),
                location.getWarehouseId(),
                warehouseNameMap.getOrDefault(location.getWarehouseId(), ""),
                location.getLocationCode(),
                location.getAreaId(),
                areaCodeMap.getOrDefault(location.getAreaId(), ""),
                location.getLocationType(),
                location.getCategoryId(),
                categoryNameMap.getOrDefault(location.getCategoryId(), ""),
                location.getProductId(),
                productNameMap.getOrDefault(location.getProductId(), ""),
                safe(location.getCapacityQty()),
                location.getCapacityUnit(),
                usedQty,
                remainingQty.max(BigDecimal.ZERO),
                location.getStatus(),
                translateStatus(location.getStatus(), usedQty),
                location.getRemark()
            );
        }).toList();
    }

    private LocationAreaMapVO buildAreaMapVO(WhArea area, List<LocationListVO> locations) {
        List<LocationShelfMapVO> shelfList = locations.stream()
            .map(location -> new LocationShelfMapVO(
                location.getId(),
                location.getLocationCode(),
                location.getLocationType(),
                translateLocationType(location.getLocationType()),
                location.getProductId(),
                location.getProductName(),
                location.getCategoryName(),
                safe(location.getCapacityQty()),
                location.getCapacityUnit(),
                safe(location.getUsedQty()),
                safe(location.getRemainingQty()),
                location.getStatus(),
                location.getStatusText(),
                location.getRemark()
            ))
            .toList();
        ProdCategory category = area.getCategoryId() == null ? null : prodCategoryMapper.selectById(area.getCategoryId());
        String categoryName = category == null ? "" : category.getCategoryName();

        return new LocationAreaMapVO(
            area.getAreaCode(),
            categoryName,
            locations.size(),
            (int) locations.stream().filter(location -> safe(location.getUsedQty()).compareTo(BigDecimal.ZERO) > 0).count(),
            (int) locations.stream().filter(location -> "DISABLED".equalsIgnoreCase(location.getStatus())).count(),
            locations.stream().map(LocationListVO::getCapacityQty).reduce(BigDecimal.ZERO, BigDecimal::add),
            locations.stream().map(LocationListVO::getUsedQty).reduce(BigDecimal.ZERO, BigDecimal::add),
            locations.stream().map(LocationListVO::getRemainingQty).reduce(BigDecimal.ZERO, BigDecimal::add),
            shelfList
        );
    }

    private WhLocation getLocation(Long id) {
        WhLocation location = whLocationMapper.selectById(id);
        if (location == null) {
            throw new BusinessException(50001, "库位不存在");
        }
        return location;
    }

    private WhWarehouse resolveWarehouse(Long warehouseId) {
        if (warehouseId != null) {
            validateWarehouse(warehouseId);
            return whWarehouseMapper.selectById(warehouseId);
        }
        return whWarehouseMapper.selectList(
            Wrappers.<WhWarehouse>lambdaQuery()
                .eq(WhWarehouse::getStatus, 1)
                .orderByAsc(WhWarehouse::getId)
                .last("LIMIT 1")
        ).stream().findFirst().orElse(null);
    }

    private void validateWarehouse(Long warehouseId) {
        WhWarehouse warehouse = whWarehouseMapper.selectById(warehouseId);
        if (warehouse == null || warehouse.getStatus() == null || warehouse.getStatus() != 1) {
            throw new BusinessException(50002, "仓库不存在或已停用");
        }
    }

    private void validateArea(Long areaId, Long warehouseId, Long productCategoryId) {
        WhArea area = whAreaMapper.selectById(areaId);
        if (area == null) {
            throw new BusinessException(50013, "分区不存在");
        }
        if (!Objects.equals(area.getWarehouseId(), warehouseId)) {
            throw new BusinessException(50014, "分区不属于当前仓库");
        }
        if (!Objects.equals(area.getCategoryId(), productCategoryId)) {
            throw new BusinessException(50015, "当前商品分类与所选分区分类不一致，请选择对应分区");
        }
    }

    private ProdProduct validateAndGetProduct(Long productId) {
        ProdProduct product = prodProductMapper.selectById(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException(50003, "绑定商品不存在或已停用");
        }
        return product;
    }

    private void validateLocationType(String locationType) {
        String normalizedType = StringUtils.hasText(locationType) ? locationType.trim().toUpperCase() : "";
        if (!VALID_LOCATION_TYPE.contains(normalizedType)) {
            throw new BusinessException(50004, "库位类型无效");
        }
    }

    private void validateStatus(String status) {
        String normalizedStatus = StringUtils.hasText(status) ? status.trim().toUpperCase() : "";
        if (!VALID_STATUS.contains(normalizedStatus)) {
            throw new BusinessException(50005, "库位状态无效");
        }
    }

    private void validateLocationCodeUnique(Long warehouseId, String locationCode, Long excludedId) {
        if (!StringUtils.hasText(locationCode)) {
            throw new BusinessException(50006, "库位编码不能为空");
        }
        LambdaQueryWrapper<WhLocation> wrapper = Wrappers.<WhLocation>lambdaQuery()
            .eq(WhLocation::getWarehouseId, warehouseId)
            .eq(WhLocation::getLocationCode, locationCode.trim());
        if (excludedId != null) {
            wrapper.ne(WhLocation::getId, excludedId);
        }
        Long duplicateCount = whLocationMapper.selectCount(wrapper);
        if (duplicateCount != null && duplicateCount > 0) {
            throw new BusinessException(50007, "同仓库下库位编码已存在");
        }
    }

    private void validateLocationProductSwitch(WhLocation location, Long nextProductId) {
        if (location.getProductId() == null || Objects.equals(location.getProductId(), nextProductId)) {
            return;
        }
        if (hasAnyStock(location.getId())) {
            throw new BusinessException(50009, "当前库位已有库存，不能直接改绑其他商品");
        }
    }

    private void validateLocationUpdate(WhLocation location, LocationSaveDTO dto, Long nextProductId, BigDecimal currentUsedQty) {
        validateLocationProductSwitch(location, nextProductId);
        if (safe(currentUsedQty).compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        if (!Objects.equals(location.getWarehouseId(), dto.getWarehouseId())) {
            throw new BusinessException(50010, "当前库位已有库存，不能直接变更所属仓库");
        }
        if (!Objects.equals(location.getAreaId(), dto.getAreaId())) {
            throw new BusinessException(50016, "当前库位已有库存，不能直接变更所属分区");
        }
        if ("DISABLED".equalsIgnoreCase(dto.getStatus())) {
            throw new BusinessException(50011, "当前库位已有库存，不能直接停用");
        }
        if (safe(dto.getCapacityQty()).compareTo(currentUsedQty) < 0) {
            throw new BusinessException(
                50012,
                "当前库位容量不能小于已用容量 " + currentUsedQty.stripTrailingZeros().toPlainString()
            );
        }
    }

    private boolean hasAnyStock(Long locationId) {
        Long count = invStockMapper.selectCount(
            Wrappers.<InvStock>lambdaQuery()
                .eq(InvStock::getLocationId, locationId)
                .gt(InvStock::getQtyOnHand, BigDecimal.ZERO)
        );
        return count != null && count > 0;
    }

    private Map<Long, BigDecimal> buildLocationUsedQtyMap(Set<Long> locationIds) {
        if (locationIds == null || locationIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return invStockMapper.selectList(
            Wrappers.<InvStock>lambdaQuery()
                .in(InvStock::getLocationId, locationIds)
        ).stream().collect(Collectors.groupingBy(
            InvStock::getLocationId,
            LinkedHashMap::new,
            Collectors.mapping(
                stock -> safe(stock.getQtyOnHand()),
                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
            )
        ));
    }

    private Map<Long, String> buildWarehouseNameMap(List<WhLocation> locations) {
        Set<Long> warehouseIds = locations.stream()
            .map(WhLocation::getWarehouseId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (warehouseIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return whWarehouseMapper.selectBatchIds(warehouseIds).stream()
            .collect(Collectors.toMap(WhWarehouse::getId, WhWarehouse::getWarehouseName));
    }

    private Map<Long, String> buildAreaCodeMap(List<WhLocation> locations) {
        Set<Long> areaIds = locations.stream()
            .map(WhLocation::getAreaId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (areaIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return whAreaMapper.selectBatchIds(areaIds).stream()
            .collect(Collectors.toMap(WhArea::getId, WhArea::getAreaCode));
    }

    private Map<Long, String> buildProductNameMap(List<WhLocation> locations) {
        Set<Long> productIds = locations.stream()
            .map(WhLocation::getProductId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodProductMapper.selectBatchIds(productIds).stream()
            .collect(Collectors.toMap(ProdProduct::getId, ProdProduct::getProductName));
    }

    private Map<Long, String> buildCategoryNameMap(List<WhLocation> locations) {
        Set<Long> categoryIds = locations.stream()
            .map(WhLocation::getCategoryId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (categoryIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodCategoryMapper.selectBatchIds(categoryIds).stream()
            .collect(Collectors.toMap(ProdCategory::getId, ProdCategory::getCategoryName));
    }

    private Set<Long> resolveAreaIdsByKeyword(Long warehouseId, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Collections.emptySet();
        }
        return whAreaMapper.selectList(
            Wrappers.<WhArea>lambdaQuery()
                .eq(warehouseId != null, WhArea::getWarehouseId, warehouseId)
                .like(WhArea::getAreaCode, keyword)
        ).stream().map(WhArea::getId).collect(Collectors.toSet());
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String translateStatus(String status, BigDecimal usedQty) {
        if ("DISABLED".equalsIgnoreCase(status)) {
            return "已停用";
        }
        if (safe(usedQty).compareTo(BigDecimal.ZERO) > 0) {
            return "已占用";
        }
        return "空闲";
    }

    private String translateLocationType(String locationType) {
        if ("PICK".equalsIgnoreCase(locationType)) {
            return "拣选位";
        }
        if ("STORAGE".equalsIgnoreCase(locationType)) {
            return "存储位";
        }
        if ("TEMP".equalsIgnoreCase(locationType)) {
            return "暂存位";
        }
        return locationType;
    }
}
