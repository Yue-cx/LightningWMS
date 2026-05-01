package com.lightningwms.modules.outbound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.context.LoginUserContextHolder;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.WhLocationMapper;
import com.lightningwms.modules.order.entity.SoOrderItem;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.mapper.SoOrderItemMapper;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import com.lightningwms.modules.order.service.OrderProgressService;
import com.lightningwms.modules.outbound.entity.OutPickTask;
import com.lightningwms.modules.outbound.entity.OutPickTaskItem;
import com.lightningwms.modules.outbound.mapper.OutPickTaskMapper;
import com.lightningwms.modules.outbound.mapper.OutPickTaskItemMapper;
import com.lightningwms.modules.outbound.service.OutboundOrderService;
import com.lightningwms.modules.outbound.service.PickTaskService;
import com.lightningwms.modules.outbound.vo.PickTaskDetailVO;
import com.lightningwms.modules.outbound.vo.PickTaskItemVO;
import com.lightningwms.modules.outbound.vo.PickTaskListVO;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.mapper.SysUserMapper;
import com.lightningwms.modules.wave.entity.WaveBatch;
import com.lightningwms.modules.wave.mapper.WaveBatchMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PickTaskServiceImpl extends ServiceImpl<OutPickTaskMapper, OutPickTask> implements PickTaskService {

    private final WaveBatchMapper waveBatchMapper;
    private final SysUserMapper sysUserMapper;
    private final SoOrderMapper soOrderMapper;
    private final SoOrderItemMapper soOrderItemMapper;
    private final OutPickTaskItemMapper outPickTaskItemMapper;
    private final ProdProductMapper prodProductMapper;
    private final WhLocationMapper whLocationMapper;
    private final InvStockMapper invStockMapper;
    private final OutboundOrderService outboundOrderService;
    private final OrderProgressService orderProgressService;

    public PickTaskServiceImpl(
        WaveBatchMapper waveBatchMapper,
        SysUserMapper sysUserMapper,
        SoOrderMapper soOrderMapper,
        SoOrderItemMapper soOrderItemMapper,
        OutPickTaskItemMapper outPickTaskItemMapper,
        ProdProductMapper prodProductMapper,
        WhLocationMapper whLocationMapper,
        InvStockMapper invStockMapper,
        OutboundOrderService outboundOrderService,
        OrderProgressService orderProgressService
    ) {
        this.waveBatchMapper = waveBatchMapper;
        this.sysUserMapper = sysUserMapper;
        this.soOrderMapper = soOrderMapper;
        this.soOrderItemMapper = soOrderItemMapper;
        this.outPickTaskItemMapper = outPickTaskItemMapper;
        this.prodProductMapper = prodProductMapper;
        this.whLocationMapper = whLocationMapper;
        this.invStockMapper = invStockMapper;
        this.outboundOrderService = outboundOrderService;
        this.orderProgressService = orderProgressService;
    }

    @Override
    public PageResponse<PickTaskListVO> pageTasks(long current, long size, String taskNo, String waveNo, String assigneeName, String status) {
        Page<OutPickTask> page = page(new Page<>(current, size), buildTaskQueryWrapper(taskNo, waveNo, assigneeName, status));
        Map<Long, String> waveMap = buildWaveMap(page.getRecords());
        Map<Long, String> userMap = buildUserMap(page.getRecords());

        return new PageResponse<>(
            page.getRecords().stream()
                .map(task -> toPickTaskListVO(task, waveMap, userMap))
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public java.util.List<PickTaskListVO> listTasksForExport(String taskNo, String waveNo, String assigneeName, String status) {
        java.util.List<OutPickTask> tasks = list(buildTaskQueryWrapper(taskNo, waveNo, assigneeName, status));
        Map<Long, String> waveMap = buildWaveMap(tasks);
        Map<Long, String> userMap = buildUserMap(tasks);
        return tasks.stream()
            .map(task -> toPickTaskListVO(task, waveMap, userMap))
            .toList();
    }

    @Override
    public PickTaskDetailVO getTaskDetail(Long id) {
        OutPickTask task = getTaskById(id);
        ensureTaskItems(task);
        String waveNo = task.getWaveId() == null ? "" : buildWaveMap(java.util.List.of(task)).getOrDefault(task.getWaveId(), "");
        String assigneeName = task.getAssigneeId() == null ? "" : buildUserMap(java.util.List.of(task)).getOrDefault(task.getAssigneeId(), "");
        java.util.List<PickTaskItemVO> itemList = buildTaskItems(task.getId());
        return new PickTaskDetailVO(
            task.getId(),
            task.getTaskNo(),
            waveNo,
            task.getAssigneeId(),
            assigneeName,
            task.getStatus(),
            translateStatus(task.getStatus()),
            task.getTotalQty(),
            task.getStartTime(),
            task.getFinishTime(),
            itemList,
            task.getRemark()
        );
    }

    @Override
    public void receiveTask(Long id) {
        OutPickTask task = getTaskById(id);
        if (!"WAIT_RECEIVE".equals(task.getStatus())) {
            throw new BusinessException(60002, "当前任务不是待领取状态");
        }
        Long currentUserId = LoginUserContextHolder.requireUserId();
        if (currentUserId == null) {
            throw new BusinessException(60003, "无法识别当前登录用户");
        }
        task.setAssigneeId(currentUserId);
        task.setStatus("WAIT_START");
        updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startTask(Long id) {
        OutPickTask task = getTaskById(id);
        if (!"WAIT_START".equals(task.getStatus())) {
            throw new BusinessException(60004, "当前任务不能开始拣货");
        }
        ensureTaskItems(task);
        Long currentUserId = LoginUserContextHolder.requireUserId();
        if (currentUserId == null) {
            throw new BusinessException(60003, "无法识别当前登录用户");
        }
        if (task.getAssigneeId() == null) {
            task.setAssigneeId(currentUserId);
        } else if (!task.getAssigneeId().equals(currentUserId)) {
            throw new BusinessException(60006, "该任务已被其他人员领取，无法开始拣货");
        }
        task.setStatus("PROCESSING");
        task.setStartTime(LocalDateTime.now());
        updateById(task);
        updateWaveStatus(task.getWaveId(), "PICKING");
        orderProgressService.refreshOrdersByWave(task.getWaveId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishTask(Long id) {
        OutPickTask task = getTaskById(id);
        if (!"PROCESSING".equals(task.getStatus())) {
            throw new BusinessException(60005, "当前任务不是执行中状态");
        }
        ensureTaskItems(task);
        syncTaskItemsOnFinish(task.getId());
        task.setStatus("WAIT_REVIEW");
        task.setFinishTime(LocalDateTime.now());
        updateById(task);
        orderProgressService.refreshOrdersByWave(task.getWaveId());
        outboundOrderService.autoCreateOrderForWave(task.getWaveId());
    }

    private OutPickTask getTaskById(Long id) {
        OutPickTask task = getById(id);
        if (task == null) {
            throw new BusinessException(60001, "拣货任务不存在");
        }
        return task;
    }

    private Map<Long, String> buildWaveMap(java.util.List<OutPickTask> tasks) {
        if (tasks.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> waveIds = tasks.stream()
            .map(OutPickTask::getWaveId)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toSet());
        if (waveIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return waveBatchMapper.selectBatchIds(waveIds).stream()
            .collect(Collectors.toMap(WaveBatch::getId, WaveBatch::getWaveNo));
    }

    private Map<Long, String> buildUserMap(java.util.List<OutPickTask> tasks) {
        Set<Long> userIds = tasks.stream()
            .map(OutPickTask::getAssigneeId)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return sysUserMapper.selectBatchIds(userIds).stream()
            .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
    }

    private LambdaQueryWrapper<OutPickTask> buildTaskQueryWrapper(String taskNo, String waveNo, String assigneeName, String status) {
        LambdaQueryWrapper<OutPickTask> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(taskNo), OutPickTask::getTaskNo, normalizeText(taskNo));
        wrapper.eq(StringUtils.hasText(status), OutPickTask::getStatus, normalizeText(status));
        appendWaveNoCondition(wrapper, waveNo);
        appendAssigneeCondition(wrapper, assigneeName);
        wrapper.orderByDesc(OutPickTask::getCreateTime);
        return wrapper;
    }

    private PickTaskListVO toPickTaskListVO(OutPickTask task, Map<Long, String> waveMap, Map<Long, String> userMap) {
        return new PickTaskListVO(
            task.getId(),
            task.getTaskNo(),
            waveMap.getOrDefault(task.getWaveId(), ""),
            userMap.getOrDefault(task.getAssigneeId(), ""),
            task.getTotalQty(),
            task.getStatus(),
            translateStatus(task.getStatus())
        );
    }

    private void appendWaveNoCondition(LambdaQueryWrapper<OutPickTask> wrapper, String waveNo) {
        if (!StringUtils.hasText(waveNo)) {
            return;
        }
        List<Long> waveIds = waveBatchMapper.selectList(
            Wrappers.<WaveBatch>lambdaQuery()
                .select(WaveBatch::getId)
                .like(WaveBatch::getWaveNo, waveNo.trim())
        ).stream().map(WaveBatch::getId).toList();
        if (waveIds.isEmpty()) {
            wrapper.apply("1 = 0");
            return;
        }
        wrapper.in(OutPickTask::getWaveId, waveIds);
    }

    private void appendAssigneeCondition(LambdaQueryWrapper<OutPickTask> wrapper, String assigneeName) {
        if (!StringUtils.hasText(assigneeName)) {
            return;
        }
        String keyword = assigneeName.trim();
        List<Long> userIds = sysUserMapper.selectList(
            Wrappers.<SysUser>lambdaQuery()
                .select(SysUser::getId)
                .and(query -> query.like(SysUser::getRealName, keyword)
                    .or()
                    .like(SysUser::getUsername, keyword))
        ).stream().map(SysUser::getId).toList();
        if (userIds.isEmpty()) {
            wrapper.apply("1 = 0");
            return;
        }
        wrapper.in(OutPickTask::getAssigneeId, userIds);
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private java.util.List<PickTaskItemVO> buildTaskItems(Long taskId) {
        java.util.List<OutPickTaskItem> items = outPickTaskItemMapper.selectList(
            Wrappers.<OutPickTaskItem>lambdaQuery()
                .eq(OutPickTaskItem::getTaskId, taskId)
                .orderByAsc(OutPickTaskItem::getId)
        );
        if (items.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        Map<Long, String> productNameMap = prodProductMapper.selectBatchIds(
            items.stream().map(OutPickTaskItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, ProdProduct::getProductName));
        Map<Long, String> locationCodeMap = whLocationMapper.selectBatchIds(
            items.stream().map(OutPickTaskItem::getLocationId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(com.lightningwms.modules.inventory.entity.WhLocation::getId, com.lightningwms.modules.inventory.entity.WhLocation::getLocationCode));
        Map<Long, String> orderNoMap = soOrderMapper.selectBatchIds(
            items.stream().map(OutPickTaskItem::getOrderId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(SoOrder::getId, SoOrder::getOrderNo));

        return items.stream().map(item -> new PickTaskItemVO(
            item.getId(),
            orderNoMap.getOrDefault(item.getOrderId(), ""),
            item.getProductId(),
            productNameMap.getOrDefault(item.getProductId(), ""),
            locationCodeMap.getOrDefault(item.getLocationId(), ""),
            item.getShouldPickQty(),
            item.getActualPickQty(),
            item.getShortageQty(),
            item.getStatus(),
            translateItemStatus(item.getStatus())
        )).toList();
    }

    private void ensureTaskItems(OutPickTask task) {
        Long itemCount = outPickTaskItemMapper.selectCount(
            Wrappers.<OutPickTaskItem>lambdaQuery()
                .eq(OutPickTaskItem::getTaskId, task.getId())
        );
        if (itemCount != null && itemCount > 0) {
            return;
        }
        WaveBatch wave = waveBatchMapper.selectById(task.getWaveId());
        Long warehouseId = wave == null ? null : wave.getWarehouseId();
        java.util.List<SoOrderItem> orderItems = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, task.getWaveId())
                .orderByAsc(SoOrderItem::getId)
        );
        if (orderItems.isEmpty()) {
            return;
        }

        for (SoOrderItem orderItem : orderItems) {
            InvStock matchedStock = findMatchedStock(warehouseId, orderItem.getProductId());
            if (matchedStock == null) {
                continue;
            }
            OutPickTaskItem taskItem = new OutPickTaskItem();
            taskItem.setTaskId(task.getId());
            taskItem.setOrderId(orderItem.getSoOrderId());
            taskItem.setProductId(orderItem.getProductId());
            taskItem.setLocationId(matchedStock.getLocationId());
            taskItem.setShouldPickQty(orderItem.getOrderQty());
            taskItem.setActualPickQty(BigDecimal.ZERO);
            taskItem.setShortageQty(BigDecimal.ZERO);
            taskItem.setStatus("WAIT_PICK");
            outPickTaskItemMapper.insert(taskItem);
        }
    }

    private InvStock findMatchedStock(Long warehouseId, Long productId) {
        return invStockMapper.selectList(
            Wrappers.<InvStock>lambdaQuery()
                .eq(InvStock::getWarehouseId, warehouseId)
                .eq(InvStock::getProductId, productId)
                .orderByDesc(InvStock::getQtyAvailable)
                .orderByAsc(InvStock::getId)
        ).stream().findFirst().orElse(null);
    }

    private void syncTaskItemsOnFinish(Long taskId) {
        java.util.List<OutPickTaskItem> items = outPickTaskItemMapper.selectList(
            Wrappers.<OutPickTaskItem>lambdaQuery()
                .eq(OutPickTaskItem::getTaskId, taskId)
        );
        Map<String, BigDecimal> pickedQtyMap = new java.util.LinkedHashMap<>();
        for (OutPickTaskItem item : items) {
            BigDecimal actualQty = item.getActualPickQty() == null || item.getActualPickQty().compareTo(BigDecimal.ZERO) <= 0
                ? safe(item.getShouldPickQty()).subtract(safe(item.getShortageQty()))
                : item.getActualPickQty();
            item.setActualPickQty(actualQty);
            item.setStatus("PICKED");
            outPickTaskItemMapper.updateById(item);
            String key = buildOrderProductKey(item.getOrderId(), item.getProductId());
            pickedQtyMap.merge(key, actualQty, BigDecimal::add);
        }
        pickedQtyMap.forEach((key, pickedQty) -> {
            OrderProductKey orderProductKey = parseOrderProductKey(key);
            SoOrderItem orderItem = soOrderItemMapper.selectOne(
                Wrappers.<SoOrderItem>lambdaQuery()
                    .eq(SoOrderItem::getSoOrderId, orderProductKey.orderId())
                    .eq(SoOrderItem::getProductId, orderProductKey.productId())
                    .last("LIMIT 1")
            );
            if (orderItem != null) {
                orderItem.setPickedQty(pickedQty);
                soOrderItemMapper.updateById(orderItem);
            }
        });
    }

    private String buildOrderProductKey(Long orderId, Long productId) {
        return orderId + "_" + productId;
    }

    private OrderProductKey parseOrderProductKey(String key) {
        String[] parts = key.split("_", 2);
        return new OrderProductKey(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
    }

    private record OrderProductKey(Long orderId, Long productId) {
    }

    private String translateStatus(String status) {
        if ("PROCESSING".equals(status)) {
            return "执行中";
        }
        if ("WAIT_START".equals(status)) {
            return "待开始";
        }
        if ("WAIT_REVIEW".equals(status)) {
            return "待复核";
        }
        if ("FINISHED".equals(status)) {
            return "已完成";
        }
        if ("EXCEPTION".equals(status)) {
            return "异常";
        }
        return "待领取";
    }

    private String translateItemStatus(String status) {
        if ("PICKED".equals(status)) {
            return "已拣货";
        }
        if ("SHORTAGE".equals(status)) {
            return "缺货";
        }
        return "待拣货";
    }

    private void updateWaveStatus(Long waveId, String status) {
        if (waveId == null) {
            return;
        }
        WaveBatch wave = waveBatchMapper.selectById(waveId);
        if (wave == null) {
            return;
        }
        wave.setStatus(status);
        if ("RELEASED".equals(status) && wave.getReleaseTime() == null) {
            wave.setReleaseTime(LocalDateTime.now());
        }
        waveBatchMapper.updateById(wave);
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
