package com.lightningwms.modules.warehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.WhArea;
import com.lightningwms.modules.inventory.entity.WhLocation;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.WhAreaMapper;
import com.lightningwms.modules.inventory.mapper.WhLocationMapper;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import com.lightningwms.modules.purchase.entity.PurInboundOrder;
import com.lightningwms.modules.purchase.entity.PurOrder;
import com.lightningwms.modules.purchase.mapper.PurInboundOrderMapper;
import com.lightningwms.modules.purchase.mapper.PurOrderMapper;
import com.lightningwms.modules.system.entity.SysRole;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.entity.SysUserRole;
import com.lightningwms.modules.system.mapper.SysRoleMapper;
import com.lightningwms.modules.system.mapper.SysUserMapper;
import com.lightningwms.modules.system.mapper.SysUserRoleMapper;
import com.lightningwms.modules.wave.entity.WaveBatch;
import com.lightningwms.modules.wave.mapper.WaveBatchMapper;
import com.lightningwms.modules.warehouse.dto.WarehouseSaveDTO;
import com.lightningwms.modules.warehouse.entity.WhWarehouse;
import com.lightningwms.modules.warehouse.mapper.WhWarehouseMapper;
import com.lightningwms.modules.warehouse.service.WarehouseService;
import com.lightningwms.modules.warehouse.vo.WarehouseDetailVO;
import com.lightningwms.modules.warehouse.vo.WarehouseListVO;
import com.lightningwms.modules.warehouse.vo.WarehouseManagerOptionVO;
import com.lightningwms.modules.warehouse.vo.WarehouseOptionVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WarehouseServiceImpl implements WarehouseService {

    private static final String MANAGER_ROLE_CODE = "MANAGER";

    private final WhWarehouseMapper whWarehouseMapper;
    private final WhAreaMapper whAreaMapper;
    private final WhLocationMapper whLocationMapper;
    private final InvStockMapper invStockMapper;
    private final PurOrderMapper purOrderMapper;
    private final PurInboundOrderMapper purInboundOrderMapper;
    private final SoOrderMapper soOrderMapper;
    private final WaveBatchMapper waveBatchMapper;
    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;

    public WarehouseServiceImpl(
        WhWarehouseMapper whWarehouseMapper,
        WhAreaMapper whAreaMapper,
        WhLocationMapper whLocationMapper,
        InvStockMapper invStockMapper,
        PurOrderMapper purOrderMapper,
        PurInboundOrderMapper purInboundOrderMapper,
        SoOrderMapper soOrderMapper,
        WaveBatchMapper waveBatchMapper,
        SysUserMapper sysUserMapper,
        SysUserRoleMapper sysUserRoleMapper,
        SysRoleMapper sysRoleMapper
    ) {
        this.whWarehouseMapper = whWarehouseMapper;
        this.whAreaMapper = whAreaMapper;
        this.whLocationMapper = whLocationMapper;
        this.invStockMapper = invStockMapper;
        this.purOrderMapper = purOrderMapper;
        this.purInboundOrderMapper = purInboundOrderMapper;
        this.soOrderMapper = soOrderMapper;
        this.waveBatchMapper = waveBatchMapper;
        this.sysUserMapper = sysUserMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
    }

    @Override
    public PageResponse<WarehouseListVO> pageWarehouses(
        long current,
        long size,
        String warehouseCode,
        String warehouseName,
        String managerName,
        Integer status,
        String address
    ) {
        Page<WhWarehouse> page = whWarehouseMapper.selectPage(
            new Page<>(current, size),
            buildWarehouseQueryWrapper(warehouseCode, warehouseName, managerName, status, address)
        );
        Map<Long, SysUser> managerUserMap = buildManagerUserMap(page.getRecords().stream()
            .map(WhWarehouse::getManagerUserId)
            .filter(id -> id != null && id > 0)
            .collect(Collectors.toSet()));
        return new PageResponse<>(
            page.getRecords().stream()
                .map(item -> toWarehouseListVO(item, managerUserMap.get(item.getManagerUserId())))
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public List<WarehouseListVO> listWarehousesForExport(
        String warehouseCode,
        String warehouseName,
        String managerName,
        Integer status,
        String address
    ) {
        List<WhWarehouse> warehouses = whWarehouseMapper.selectList(
            buildWarehouseQueryWrapper(warehouseCode, warehouseName, managerName, status, address)
        );
        Map<Long, SysUser> managerUserMap = buildManagerUserMap(warehouses.stream()
            .map(WhWarehouse::getManagerUserId)
            .filter(id -> id != null && id > 0)
            .collect(Collectors.toSet()));
        return warehouses.stream()
            .map(item -> toWarehouseListVO(item, managerUserMap.get(item.getManagerUserId())))
            .toList();
    }

    @Override
    public WarehouseDetailVO getWarehouseDetail(Long warehouseId) {
        WhWarehouse warehouse = whWarehouseMapper.selectById(warehouseId);
        if (warehouse == null) {
            throw new BusinessException(70001, "仓库不存在");
        }
        SysUser managerUser = warehouse.getManagerUserId() == null
            ? null
            : sysUserMapper.selectById(warehouse.getManagerUserId());
        return new WarehouseDetailVO(
            warehouse.getId(),
            warehouse.getWarehouseCode(),
            warehouse.getWarehouseName(),
            warehouse.getManagerUserId(),
            resolveManagerName(warehouse, managerUser),
            resolveManagerPhone(warehouse, managerUser),
            warehouse.getAddress(),
            warehouse.getLongitude(),
            warehouse.getLatitude(),
            warehouse.getStatus(),
            warehouse.getRemark()
        );
    }

    @Override
    public void createWarehouse(WarehouseSaveDTO dto) {
        validateWarehouseNameUnique(dto.getWarehouseName(), null);

        WhWarehouse warehouse = new WhWarehouse();
        applyWarehouseChanges(warehouse, dto, true);
        whWarehouseMapper.insert(warehouse);
    }

    @Override
    public void updateWarehouse(Long warehouseId, WarehouseSaveDTO dto) {
        WhWarehouse warehouse = whWarehouseMapper.selectById(warehouseId);
        if (warehouse == null) {
            throw new BusinessException(70001, "仓库不存在");
        }
        validateWarehouseNameUnique(dto.getWarehouseName(), warehouseId);
        applyWarehouseChanges(warehouse, dto, false);
        whWarehouseMapper.updateById(warehouse);
    }

    @Override
    public void updateWarehouseStatus(Long warehouseId, Integer status) {
        WhWarehouse warehouse = whWarehouseMapper.selectById(warehouseId);
        if (warehouse == null) {
            throw new BusinessException(70001, "仓库不存在");
        }
        if (status != null && status == 0) {
            validateWarehouseDisableAllowed(warehouseId);
        }
        warehouse.setStatus(status);
        whWarehouseMapper.updateById(warehouse);
    }

    @Override
    public List<WarehouseManagerOptionVO> listWarehouseManagerOptions() {
        Long managerRoleId = findManagerRoleId();
        if (managerRoleId == null) {
            return Collections.emptyList();
        }
        Set<Long> userIds = sysUserRoleMapper.selectList(
            Wrappers.<SysUserRole>lambdaQuery()
                .eq(SysUserRole::getRoleId, managerRoleId)
        ).stream().map(SysUserRole::getUserId).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }
        return sysUserMapper.selectBatchIds(userIds).stream()
            .filter(user -> user.getStatus() != null && user.getStatus() == 1)
            .sorted(Comparator.comparing(SysUser::getRealName, Comparator.nullsLast(String::compareTo))
                .thenComparing(SysUser::getId))
            .map(user -> new WarehouseManagerOptionVO(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getPhone()
            ))
            .toList();
    }

    @Override
    public List<WarehouseOptionVO> listWarehouseOptions() {
        return whWarehouseMapper.selectList(
            Wrappers.<WhWarehouse>lambdaQuery()
                .eq(WhWarehouse::getStatus, 1)
                .orderByAsc(WhWarehouse::getWarehouseCode)
                .orderByAsc(WhWarehouse::getId)
        ).stream().map(item -> new WarehouseOptionVO(
            item.getId(),
            item.getWarehouseCode(),
            item.getWarehouseName()
        )).toList();
    }

    private void applyWarehouseChanges(WhWarehouse warehouse, WarehouseSaveDTO dto, boolean creating) {
        SysUser managerUser = validateAndGetManagerUser(dto.getManagerUserId());
        warehouse.setWarehouseCode(creating ? generateWarehouseCode() : warehouse.getWarehouseCode());
        warehouse.setWarehouseName(dto.getWarehouseName().trim());
        warehouse.setManagerUserId(managerUser.getId());
        warehouse.setManagerName(normalizeText(managerUser.getRealName()));
        warehouse.setContactPhone(normalizeText(managerUser.getPhone()));
        warehouse.setAddress(normalizeText(dto.getAddress()));
        warehouse.setLongitude(dto.getLongitude());
        warehouse.setLatitude(dto.getLatitude());
        warehouse.setStatus(dto.getStatus() == null ? (creating ? 1 : warehouse.getStatus()) : dto.getStatus());
        warehouse.setRemark(normalizeText(dto.getRemark()));
    }

    private String generateWarehouseCode() {
        List<WhWarehouse> warehouses = whWarehouseMapper.selectList(
            Wrappers.<WhWarehouse>lambdaQuery().select(WhWarehouse::getWarehouseCode)
        );
        int nextNumber = warehouses.stream()
            .map(WhWarehouse::getWarehouseCode)
            .filter(StringUtils::hasText)
            .map(code -> code.replace("WH", ""))
            .filter(code -> code.matches("\\d+"))
            .map(Integer::parseInt)
            .max(Comparator.naturalOrder())
            .orElse(0) + 1;
        return String.format("WH%03d", nextNumber);
    }

    private SysUser validateAndGetManagerUser(Long managerUserId) {
        if (managerUserId == null || managerUserId <= 0) {
            throw new BusinessException(70002, "请选择仓库负责人");
        }
        SysUser user = sysUserMapper.selectById(managerUserId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(70003, "所选负责人不存在或已停用");
        }
        Long managerRoleId = findManagerRoleId();
        if (managerRoleId == null) {
            throw new BusinessException(70003, "系统中未配置仓库主管角色");
        }
        Long relationCount = sysUserRoleMapper.selectCount(
            Wrappers.<SysUserRole>lambdaQuery()
                .eq(SysUserRole::getUserId, managerUserId)
                .eq(SysUserRole::getRoleId, managerRoleId)
        );
        if (relationCount == null || relationCount == 0) {
            throw new BusinessException(70004, "负责人只能选择角色为仓库主管的用户");
        }
        return user;
    }

    private void validateWarehouseNameUnique(String warehouseName, Long excludedId) {
        if (!StringUtils.hasText(warehouseName)) {
            throw new BusinessException(70005, "仓库名称不能为空");
        }
        LambdaQueryWrapper<WhWarehouse> wrapper = Wrappers.<WhWarehouse>lambdaQuery()
            .eq(WhWarehouse::getWarehouseName, warehouseName.trim());
        if (excludedId != null) {
            wrapper.ne(WhWarehouse::getId, excludedId);
        }
        Long count = whWarehouseMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(70006, "仓库名称已存在");
        }
    }

    private void validateWarehouseDisableAllowed(Long warehouseId) {
        Long areaCount = whAreaMapper.selectCount(Wrappers.<WhArea>lambdaQuery().eq(WhArea::getWarehouseId, warehouseId));
        if (areaCount != null && areaCount > 0) {
            throw new BusinessException(70007, "当前仓库已配置分区，不能直接停用");
        }
        Long locationCount = whLocationMapper.selectCount(Wrappers.<WhLocation>lambdaQuery().eq(WhLocation::getWarehouseId, warehouseId));
        if (locationCount != null && locationCount > 0) {
            throw new BusinessException(70008, "当前仓库已配置货架，不能直接停用");
        }
        Long stockCount = invStockMapper.selectCount(Wrappers.<InvStock>lambdaQuery().eq(InvStock::getWarehouseId, warehouseId));
        if (stockCount != null && stockCount > 0) {
            throw new BusinessException(70009, "当前仓库已有库存，不能直接停用");
        }
        Long purchaseCount = purOrderMapper.selectCount(Wrappers.<PurOrder>lambdaQuery().eq(PurOrder::getWarehouseId, warehouseId));
        if (purchaseCount != null && purchaseCount > 0) {
            throw new BusinessException(70010, "当前仓库已有关联采购单，不能直接停用");
        }
        Long inboundCount = purInboundOrderMapper.selectCount(Wrappers.<PurInboundOrder>lambdaQuery().eq(PurInboundOrder::getWarehouseId, warehouseId));
        if (inboundCount != null && inboundCount > 0) {
            throw new BusinessException(70011, "当前仓库已有关联入库单，不能直接停用");
        }
        Long orderCount = soOrderMapper.selectCount(Wrappers.<SoOrder>lambdaQuery().eq(SoOrder::getWarehouseId, warehouseId));
        if (orderCount != null && orderCount > 0) {
            throw new BusinessException(70012, "当前仓库已有关联订单，不能直接停用");
        }
        Long waveCount = waveBatchMapper.selectCount(Wrappers.<WaveBatch>lambdaQuery().eq(WaveBatch::getWarehouseId, warehouseId));
        if (waveCount != null && waveCount > 0) {
            throw new BusinessException(70013, "当前仓库已有关联波次，不能直接停用");
        }
    }

    private Long findManagerRoleId() {
        SysRole managerRole = sysRoleMapper.selectOne(
            Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getRoleCode, MANAGER_ROLE_CODE)
                .eq(SysRole::getStatus, 1)
                .last("LIMIT 1")
        );
        return managerRole == null ? null : managerRole.getId();
    }

    private LambdaQueryWrapper<WhWarehouse> buildWarehouseQueryWrapper(
        String warehouseCode,
        String warehouseName,
        String managerName,
        Integer status,
        String address
    ) {
        LambdaQueryWrapper<WhWarehouse> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(warehouseCode), WhWarehouse::getWarehouseCode, normalizeText(warehouseCode));
        wrapper.like(StringUtils.hasText(warehouseName), WhWarehouse::getWarehouseName, normalizeText(warehouseName));
        wrapper.like(StringUtils.hasText(managerName), WhWarehouse::getManagerName, normalizeText(managerName));
        wrapper.eq(status != null, WhWarehouse::getStatus, status);
        wrapper.like(StringUtils.hasText(address), WhWarehouse::getAddress, normalizeText(address));
        wrapper.orderByAsc(WhWarehouse::getWarehouseCode).orderByAsc(WhWarehouse::getId);
        return wrapper;
    }

    private Map<Long, SysUser> buildManagerUserMap(Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return sysUserMapper.selectBatchIds(userIds).stream()
            .collect(Collectors.toMap(SysUser::getId, user -> user));
    }

    private WarehouseListVO toWarehouseListVO(WhWarehouse warehouse, SysUser managerUser) {
        return new WarehouseListVO(
            warehouse.getId(),
            warehouse.getWarehouseCode(),
            warehouse.getWarehouseName(),
            resolveManagerName(warehouse, managerUser),
            resolveManagerPhone(warehouse, managerUser),
            warehouse.getAddress(),
            warehouse.getLongitude(),
            warehouse.getLatitude(),
            warehouse.getStatus(),
            warehouse.getStatus() != null && warehouse.getStatus() == 1 ? "启用" : "停用",
            warehouse.getRemark()
        );
    }

    private String resolveManagerName(WhWarehouse warehouse, SysUser managerUser) {
        if (managerUser != null && StringUtils.hasText(managerUser.getRealName())) {
            return managerUser.getRealName();
        }
        return warehouse.getManagerName();
    }

    private String resolveManagerPhone(WhWarehouse warehouse, SysUser managerUser) {
        if (managerUser != null && StringUtils.hasText(managerUser.getPhone())) {
            return managerUser.getPhone();
        }
        return warehouse.getContactPhone();
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
