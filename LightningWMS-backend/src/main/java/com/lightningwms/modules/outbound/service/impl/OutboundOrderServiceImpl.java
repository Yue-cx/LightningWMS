package com.lightningwms.modules.outbound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.context.LoginUserContextHolder;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.InvStockRecord;
import com.lightningwms.modules.inventory.entity.WhLocation;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.InvStockRecordMapper;
import com.lightningwms.modules.inventory.mapper.WhLocationMapper;
import com.lightningwms.modules.inventory.vo.InventoryRecordListVO;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.entity.SoOrderItem;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import com.lightningwms.modules.order.mapper.SoOrderItemMapper;
import com.lightningwms.modules.order.service.OrderProgressService;
import com.lightningwms.modules.outbound.dto.OutboundReviewDTO;
import com.lightningwms.modules.outbound.dto.OutboundSaveDTO;
import com.lightningwms.modules.outbound.entity.OutOutboundOrder;
import com.lightningwms.modules.outbound.entity.OutOutboundOrderItem;
import com.lightningwms.modules.outbound.entity.OutPickTask;
import com.lightningwms.modules.outbound.entity.OutPickTaskItem;
import com.lightningwms.modules.outbound.mapper.OutOutboundOrderMapper;
import com.lightningwms.modules.outbound.mapper.OutOutboundOrderItemMapper;
import com.lightningwms.modules.outbound.mapper.OutPickTaskMapper;
import com.lightningwms.modules.outbound.mapper.OutPickTaskItemMapper;
import com.lightningwms.modules.outbound.service.OutboundOrderService;
import com.lightningwms.modules.outbound.vo.OutboundOrderDetailVO;
import com.lightningwms.modules.outbound.vo.OutboundOrderItemVO;
import com.lightningwms.modules.outbound.vo.OutboundOrderListVO;
import com.lightningwms.modules.outbound.vo.OutboundTraceEventVO;
import com.lightningwms.modules.outbound.vo.OutboundTraceOrderVO;
import com.lightningwms.modules.outbound.vo.OutboundTraceTaskVO;
import com.lightningwms.modules.outbound.vo.OutboundTraceVO;
import com.lightningwms.modules.outbound.vo.OutboundTraceWaveVO;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.system.entity.SysUser;
import com.lightningwms.modules.system.mapper.SysUserMapper;
import com.lightningwms.modules.wave.entity.WaveBatch;
import com.lightningwms.modules.wave.mapper.WaveBatchMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class OutboundOrderServiceImpl extends ServiceImpl<OutOutboundOrderMapper, OutOutboundOrder> implements OutboundOrderService {

    private static final DateTimeFormatter OUTBOUND_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final WaveBatchMapper waveBatchMapper;
    private final SysUserMapper sysUserMapper;
    private final OutPickTaskMapper outPickTaskMapper;
    private final SoOrderMapper soOrderMapper;
    private final InvStockMapper invStockMapper;
    private final InvStockRecordMapper invStockRecordMapper;
    private final WhLocationMapper whLocationMapper;
    private final OutPickTaskItemMapper outPickTaskItemMapper;
    private final OutOutboundOrderItemMapper outOutboundOrderItemMapper;
    private final SoOrderItemMapper soOrderItemMapper;
    private final ProdProductMapper prodProductMapper;
    private final OrderProgressService orderProgressService;

    public OutboundOrderServiceImpl(
        WaveBatchMapper waveBatchMapper,
        SysUserMapper sysUserMapper,
        OutPickTaskMapper outPickTaskMapper,
        SoOrderMapper soOrderMapper,
        InvStockMapper invStockMapper,
        InvStockRecordMapper invStockRecordMapper,
        WhLocationMapper whLocationMapper,
        OutPickTaskItemMapper outPickTaskItemMapper,
        OutOutboundOrderItemMapper outOutboundOrderItemMapper,
        SoOrderItemMapper soOrderItemMapper,
        ProdProductMapper prodProductMapper,
        OrderProgressService orderProgressService
    ) {
        this.waveBatchMapper = waveBatchMapper;
        this.sysUserMapper = sysUserMapper;
        this.outPickTaskMapper = outPickTaskMapper;
        this.soOrderMapper = soOrderMapper;
        this.invStockMapper = invStockMapper;
        this.invStockRecordMapper = invStockRecordMapper;
        this.whLocationMapper = whLocationMapper;
        this.outPickTaskItemMapper = outPickTaskItemMapper;
        this.outOutboundOrderItemMapper = outOutboundOrderItemMapper;
        this.soOrderItemMapper = soOrderItemMapper;
        this.prodProductMapper = prodProductMapper;
        this.orderProgressService = orderProgressService;
    }

    @Override
    public PageResponse<OutboundOrderListVO> pageOrders(
        long current,
        long size,
        String outboundNo,
        String waveNo,
        String reviewStatus,
        String outboundStatus,
        String reviewerName
    ) {
        Page<OutOutboundOrder> page = page(new Page<>(current, size), buildOutboundOrderQueryWrapper(outboundNo, waveNo, reviewStatus, outboundStatus, reviewerName));
        Map<Long, String> waveMap = buildWaveMap(page.getRecords());
        Map<Long, String> userMap = buildUserMap(page.getRecords());

        return new PageResponse<>(
            page.getRecords().stream()
                .map(order -> toOutboundOrderListVO(order, waveMap, userMap))
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public java.util.List<OutboundOrderListVO> listOrdersForExport(
        String outboundNo,
        String waveNo,
        String reviewStatus,
        String outboundStatus,
        String reviewerName
    ) {
        java.util.List<OutOutboundOrder> orders = list(buildOutboundOrderQueryWrapper(outboundNo, waveNo, reviewStatus, outboundStatus, reviewerName));
        Map<Long, String> waveMap = buildWaveMap(orders);
        Map<Long, String> userMap = buildUserMap(orders);
        return orders.stream()
            .map(order -> toOutboundOrderListVO(order, waveMap, userMap))
            .toList();
    }

    @Override
    public OutboundOrderDetailVO getOrderDetail(Long id) {
        OutOutboundOrder order = getOrderById(id);
        ensureOutboundItems(order);
        String waveNo = order.getWaveId() == null ? "" : buildWaveMap(java.util.List.of(order)).getOrDefault(order.getWaveId(), "");
        String reviewerName = order.getReviewerId() == null ? "" : buildUserMap(java.util.List.of(order)).getOrDefault(order.getReviewerId(), "");
        java.util.List<OutboundOrderItemVO> itemList = buildOutboundItems(order.getId());
        return new OutboundOrderDetailVO(
            order.getId(),
            order.getOutboundNo(),
            order.getWaveId(),
            waveNo,
            order.getReviewStatus(),
            translateReviewStatus(order.getReviewStatus()),
            order.getOutboundStatus(),
            translateOutboundStatus(order.getOutboundStatus()),
            order.getReviewerId(),
            reviewerName,
            order.getReviewTime(),
            order.getOutboundTime(),
            itemList,
            order.getRemark()
        );
    }

    @Override
    public OutboundTraceVO getTrace(Long id) {
        OutOutboundOrder order = getOrderById(id);
        ensureOutboundItems(order);

        WaveBatch wave = order.getWaveId() == null ? null : waveBatchMapper.selectById(order.getWaveId());
        List<SoOrder> relatedOrders = loadOrdersByWave(order.getWaveId());
        List<OutPickTask> relatedTasks = order.getWaveId() == null
            ? Collections.emptyList()
            : outPickTaskMapper.selectList(
                Wrappers.<OutPickTask>lambdaQuery()
                    .eq(OutPickTask::getWaveId, order.getWaveId())
                    .orderByAsc(OutPickTask::getCreateTime)
            );

        List<OutboundOrderItemVO> itemList = buildOutboundItems(order.getId());
        List<InventoryRecordListVO> inventoryRecordList = buildInventoryRecords(order.getOutboundNo());
        Map<Long, String> taskUserMap = buildTaskUserMap(relatedTasks);
        String reviewerName = order.getReviewerId() == null ? "" : buildUserMap(List.of(order)).getOrDefault(order.getReviewerId(), "");

        return new OutboundTraceVO(
            order.getId(),
            order.getOutboundNo(),
            order.getReviewStatus(),
            translateReviewStatus(order.getReviewStatus()),
            order.getOutboundStatus(),
            translateOutboundStatus(order.getOutboundStatus()),
            reviewerName,
            order.getCreateTime(),
            order.getReviewTime(),
            order.getOutboundTime(),
            order.getRemark(),
            wave == null ? null : new OutboundTraceWaveVO(
                wave.getId(),
                wave.getWaveNo(),
                wave.getWaveRule(),
                wave.getStatus(),
                translateWaveStatus(wave.getStatus()),
                wave.getReleaseTime()
            ),
            relatedOrders.stream()
                .map(relatedOrder -> new OutboundTraceOrderVO(
                    relatedOrder.getId(),
                    relatedOrder.getOrderNo(),
                    relatedOrder.getReceiverName(),
                    relatedOrder.getDeliveryTimeSlot(),
                    relatedOrder.getTotalQty(),
                    relatedOrder.getStatus(),
                    translateOrderStatus(relatedOrder.getStatus())
                ))
                .toList(),
            relatedTasks.stream()
                .map(task -> new OutboundTraceTaskVO(
                    task.getId(),
                    task.getTaskNo(),
                    taskUserMap.getOrDefault(task.getAssigneeId(), ""),
                    task.getStatus(),
                    translateTaskStatus(task.getStatus()),
                    task.getTotalQty(),
                    task.getStartTime(),
                    task.getFinishTime()
                ))
                .toList(),
            itemList,
            inventoryRecordList,
            buildTraceTimeline(order, wave, relatedOrders, relatedTasks, inventoryRecordList)
        );
    }

    @Override
    public void createOrder(OutboundSaveDTO dto) {
        validateOutboundNo(dto.getOutboundNo(), null);
        validateWave(dto.getWaveId());
        validateRelatedTasks(dto.getWaveId());
        validateRelatedOrders(dto.getWaveId());
        validateActiveOutbound(dto.getWaveId(), null);

        OutOutboundOrder order = new OutOutboundOrder();
        order.setOutboundNo(dto.getOutboundNo().trim());
        order.setWaveId(dto.getWaveId());
        order.setReviewStatus(StringUtils.hasText(dto.getReviewStatus()) ? dto.getReviewStatus() : "WAIT_REVIEW");
        order.setOutboundStatus(StringUtils.hasText(dto.getOutboundStatus()) ? dto.getOutboundStatus() : "WAIT_CONFIRM");
        validateReviewStatus(order.getReviewStatus());
        validateOutboundStatus(order.getOutboundStatus());
        order.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null);
        save(order);
        ensureOutboundItems(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoCreateOrderForWave(Long waveId) {
        if (waveId == null) {
            return;
        }
        WaveBatch wave = waveBatchMapper.selectById(waveId);
        if (wave == null || !isWaveReadyForOutbound(waveId)) {
            return;
        }
        if (hasActiveOutbound(waveId, null)) {
            return;
        }
        validateRelatedTasks(waveId);
        validateRelatedOrders(waveId);

        OutOutboundOrder order = new OutOutboundOrder();
        order.setOutboundNo(generateOutboundNo());
        order.setWaveId(waveId);
        order.setReviewStatus("WAIT_REVIEW");
        order.setOutboundStatus("WAIT_CONFIRM");
        order.setRemark("拣货完成后自动生成待复核出库单");
        save(order);
        ensureOutboundItems(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewOrder(Long id, OutboundReviewDTO dto) {
        OutOutboundOrder order = getOrderById(id);
        if (!"WAIT_REVIEW".equals(order.getReviewStatus())) {
            throw new BusinessException(80002, "当前出库单不是待复核状态");
        }
        validateReviewStatus(dto.getReviewStatus());
        String reviewRemark = StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null;
        if ("REJECTED".equals(dto.getReviewStatus()) && reviewRemark == null) {
            throw new BusinessException(80018, "驳回原因不能为空");
        }
        order.setReviewStatus(dto.getReviewStatus());
        order.setReviewerId(LoginUserContextHolder.requireUserId());
        order.setReviewTime(LocalDateTime.now());
        order.setRemark(reviewRemark != null ? reviewRemark : order.getRemark());
        if ("REJECTED".equals(dto.getReviewStatus())) {
            order.setOutboundStatus("CANCELLED");
            rollbackPickTasksForWave(order.getWaveId());
            updateWaveStatus(order.getWaveId(), "RELEASED");
            orderProgressService.refreshOrdersByWave(order.getWaveId());
        } else if ("PASSED".equals(dto.getReviewStatus())) {
            order.setOutboundStatus("WAIT_CONFIRM");
            updatePickTaskStatuses(order.getWaveId(), Set.of("WAIT_REVIEW"), "FINISHED");
        }
        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long id) {
        OutOutboundOrder order = getOrderById(id);
        ensureOutboundItems(order);
        if (!"PASSED".equals(order.getReviewStatus())) {
            throw new BusinessException(80003, "当前出库单尚未复核通过");
        }
        if (!"WAIT_CONFIRM".equals(order.getOutboundStatus())) {
            throw new BusinessException(80004, "当前出库单不是待确认状态");
        }
        LocalDateTime deliveryStartTime = LocalDateTime.now();
        order.setOutboundStatus("FINISHED");
        order.setOutboundTime(deliveryStartTime);
        updateById(order);
        syncOutboundItemsOnConfirm(order.getId());
        executeOutboundInventory(order);
        updateWaveStatus(order.getWaveId(), "FINISHED");
        updatePickTaskStatuses(order.getWaveId(), Set.of("WAIT_REVIEW", "PROCESSING", "WAIT_RECEIVE"), "FINISHED");
        syncOrderItemsOnOutbound(order.getId());
        orderProgressService.refreshOrdersByWave(order.getWaveId());
        markRelatedOrdersDeliverying(order.getWaveId(), deliveryStartTime);
    }

    private OutOutboundOrder getOrderById(Long id) {
        OutOutboundOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(80001, "出库单不存在");
        }
        return order;
    }

    private LambdaQueryWrapper<OutOutboundOrder> buildOutboundOrderQueryWrapper(
        String outboundNo,
        String waveNo,
        String reviewStatus,
        String outboundStatus,
        String reviewerName
    ) {
        LambdaQueryWrapper<OutOutboundOrder> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(outboundNo), OutOutboundOrder::getOutboundNo, normalizeText(outboundNo));
        if (StringUtils.hasText(reviewStatus)) {
            wrapper.eq(OutOutboundOrder::getReviewStatus, reviewStatus.trim());
        }
        if (StringUtils.hasText(outboundStatus)) {
            wrapper.eq(OutOutboundOrder::getOutboundStatus, outboundStatus.trim());
        }
        appendOutboundWaveNoCondition(wrapper, waveNo);
        appendReviewerCondition(wrapper, reviewerName);
        wrapper.orderByDesc(OutOutboundOrder::getCreateTime);
        return wrapper;
    }

    private OutboundOrderListVO toOutboundOrderListVO(OutOutboundOrder order, Map<Long, String> waveMap, Map<Long, String> userMap) {
        return new OutboundOrderListVO(
            order.getId(),
            order.getOutboundNo(),
            waveMap.getOrDefault(order.getWaveId(), ""),
            order.getReviewStatus(),
            translateReviewStatus(order.getReviewStatus()),
            order.getOutboundStatus(),
            translateOutboundStatus(order.getOutboundStatus()),
            userMap.getOrDefault(order.getReviewerId(), ""),
            order.getReviewTime(),
            order.getOutboundTime()
        );
    }

    private void validateOutboundNo(String outboundNo, Long excludedId) {
        if (!StringUtils.hasText(outboundNo)) {
            throw new BusinessException(80005, "出库单号不能为空");
        }
        LambdaQueryWrapper<OutOutboundOrder> wrapper = Wrappers.<OutOutboundOrder>lambdaQuery()
            .eq(OutOutboundOrder::getOutboundNo, outboundNo.trim());
        if (excludedId != null) {
            wrapper.ne(OutOutboundOrder::getId, excludedId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException(80006, "出库单号已存在");
        }
    }

    private void validateWave(Long waveId) {
        WaveBatch wave = waveBatchMapper.selectById(waveId);
        if (wave == null) {
            throw new BusinessException(80007, "关联波次不存在");
        }
    }

    private void validateRelatedTasks(Long waveId) {
        List<OutPickTask> tasks = outPickTaskMapper.selectList(
            Wrappers.<OutPickTask>lambdaQuery()
                .eq(OutPickTask::getWaveId, waveId)
                .orderByAsc(OutPickTask::getId)
        );
        if (tasks.isEmpty()) {
            throw new BusinessException(80010, "当前波次还没有可用于出库的拣货任务");
        }
        boolean allReady = tasks.stream()
            .allMatch(task -> Set.of("WAIT_REVIEW", "FINISHED").contains(task.getStatus()));
        if (!allReady) {
            throw new BusinessException(80017, "当前波次仍有拣货任务未完成，无法生成出库单");
        }
    }

    private void validateRelatedOrders(Long waveId) {
        Long orderItemCount = soOrderItemMapper.selectCount(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
        );
        if (orderItemCount == null || orderItemCount == 0) {
            throw new BusinessException(80011, "当前波次没有关联订单，无法生成出库单");
        }
    }

    private void validateActiveOutbound(Long waveId, Long excludedId) {
        if (hasActiveOutbound(waveId, excludedId)) {
            throw new BusinessException(80012, "当前波次已存在有效出库单");
        }
    }

    private void validateReviewStatus(String reviewStatus) {
        if (!Set.of("WAIT_REVIEW", "PASSED", "REJECTED").contains(reviewStatus)) {
            throw new BusinessException(80008, "复核状态无效");
        }
    }

    private void validateOutboundStatus(String outboundStatus) {
        if (!Set.of("WAIT_CONFIRM", "FINISHED", "CANCELLED").contains(outboundStatus)) {
            throw new BusinessException(80009, "出库状态无效");
        }
    }

    private void executeOutboundInventory(OutOutboundOrder order) {
        WaveBatch wave = waveBatchMapper.selectById(order.getWaveId());
        if (wave == null) {
            throw new BusinessException(80013, "出库单关联波次不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        java.util.List<OutPickTaskItem> taskItems = loadTaskItemsByWave(order.getWaveId());
        if (taskItems.isEmpty()) {
            throw new BusinessException(80014, "当前波次没有可出库的拣货明细");
        }

        for (OutPickTaskItem item : taskItems) {
            BigDecimal deductQty = safe(item.getActualPickQty()).compareTo(BigDecimal.ZERO) > 0
                ? safe(item.getActualPickQty())
                : safe(item.getShouldPickQty()).subtract(safe(item.getShortageQty()));
            if (deductQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            InvStock stock = invStockMapper.selectOne(
                Wrappers.<InvStock>lambdaQuery()
                    .eq(InvStock::getWarehouseId, wave.getWarehouseId())
                    .eq(InvStock::getLocationId, item.getLocationId())
                    .eq(InvStock::getProductId, item.getProductId())
                    .last("LIMIT 1")
            );
            if (stock == null) {
                throw new BusinessException(80015, "拣货明细对应库存不存在");
            }

            BigDecimal beforeOnHand = safe(stock.getQtyOnHand());
            BigDecimal beforeLocked = safe(stock.getQtyLocked());
            BigDecimal beforeAvailable = safe(stock.getQtyAvailable());

            BigDecimal lockDeduct = min(deductQty, beforeLocked);
            BigDecimal availableDeduct = deductQty.subtract(lockDeduct);
            if (beforeAvailable.compareTo(availableDeduct) < 0) {
                throw new BusinessException(80016, "库存不足，无法完成出库确认");
            }

            stock.setQtyOnHand(beforeOnHand.subtract(deductQty));
            stock.setQtyLocked(beforeLocked.subtract(lockDeduct));
            stock.setQtyAvailable(beforeAvailable.subtract(availableDeduct));
            stock.setLastOutTime(now);
            invStockMapper.updateById(stock);

            InvStockRecord record = new InvStockRecord();
            record.setRecordNo(buildRecordNo(stock.getId()));
            record.setWarehouseId(stock.getWarehouseId());
            record.setLocationId(stock.getLocationId());
            record.setProductId(stock.getProductId());
            record.setBizType("OUTBOUND");
            record.setBizNo(order.getOutboundNo());
            record.setChangeType("OUT");
            record.setQtyBefore(beforeOnHand);
            record.setQtyChange(deductQty.negate());
            record.setQtyAfter(stock.getQtyOnHand());
            record.setOperatorId(order.getReviewerId());
            record.setOperateTime(now);
            record.setRemark("按拣货明细执行出库扣减");
            invStockRecordMapper.insert(record);
        }
    }

    private Map<Long, String> buildWaveMap(java.util.List<OutOutboundOrder> orders) {
        if (orders.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> waveIds = orders.stream()
            .map(OutOutboundOrder::getWaveId)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toSet());
        if (waveIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return waveBatchMapper.selectBatchIds(waveIds).stream()
            .collect(Collectors.toMap(WaveBatch::getId, WaveBatch::getWaveNo));
    }

    private Map<Long, String> buildUserMap(java.util.List<OutOutboundOrder> orders) {
        Set<Long> userIds = orders.stream()
            .map(OutOutboundOrder::getReviewerId)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return sysUserMapper.selectBatchIds(userIds).stream()
            .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
    }

    private void appendOutboundWaveNoCondition(LambdaQueryWrapper<OutOutboundOrder> wrapper, String waveNo) {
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
        wrapper.in(OutOutboundOrder::getWaveId, waveIds);
    }

    private void appendReviewerCondition(LambdaQueryWrapper<OutOutboundOrder> wrapper, String reviewerName) {
        if (!StringUtils.hasText(reviewerName)) {
            return;
        }
        String keyword = reviewerName.trim();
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
        wrapper.in(OutOutboundOrder::getReviewerId, userIds);
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private Map<Long, String> buildTaskUserMap(List<OutPickTask> tasks) {
        Set<Long> userIds = tasks.stream()
            .map(OutPickTask::getAssigneeId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return sysUserMapper.selectBatchIds(userIds).stream()
            .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
    }

    private List<InventoryRecordListVO> buildInventoryRecords(String outboundNo) {
        List<InvStockRecord> records = invStockRecordMapper.selectList(
            Wrappers.<InvStockRecord>lambdaQuery()
                .eq(InvStockRecord::getBizNo, outboundNo)
                .orderByDesc(InvStockRecord::getOperateTime)
                .orderByDesc(InvStockRecord::getId)
        );
        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> productNameMap = buildProductNameMapByIds(records.stream()
            .map(InvStockRecord::getProductId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));
        Map<Long, String> locationCodeMap = buildLocationCodeMapByIds(records.stream()
            .map(InvStockRecord::getLocationId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));

        return records.stream()
            .map(record -> new InventoryRecordListVO(
                record.getId(),
                record.getRecordNo(),
                productNameMap.getOrDefault(record.getProductId(), ""),
                locationCodeMap.getOrDefault(record.getLocationId(), ""),
                record.getBizType(),
                translateBizType(record.getBizType()),
                record.getBizNo(),
                record.getChangeType(),
                translateChangeType(record.getChangeType()),
                record.getQtyBefore(),
                record.getQtyChange(),
                record.getQtyAfter(),
                record.getOperateTime()
            ))
            .toList();
    }

    private Map<Long, String> buildProductNameMapByIds(Set<Long> productIds) {
        if (productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodProductMapper.selectBatchIds(productIds).stream()
            .collect(Collectors.toMap(ProdProduct::getId, ProdProduct::getProductName));
    }

    private Map<Long, String> buildLocationCodeMapByIds(Set<Long> locationIds) {
        if (locationIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return whLocationMapper.selectBatchIds(locationIds).stream()
            .collect(Collectors.toMap(WhLocation::getId, WhLocation::getLocationCode));
    }

    private String translateReviewStatus(String reviewStatus) {
        if ("PASSED".equals(reviewStatus)) {
            return "复核通过";
        }
        if ("REJECTED".equals(reviewStatus)) {
            return "复核驳回";
        }
        return "待复核";
    }

    private String translateOutboundStatus(String outboundStatus) {
        if ("FINISHED".equals(outboundStatus)) {
            return "已出库";
        }
        if ("CANCELLED".equals(outboundStatus)) {
            return "已取消";
        }
        return "待确认";
    }

    private List<OutboundTraceEventVO> buildTraceTimeline(
        OutOutboundOrder order,
        WaveBatch wave,
        List<SoOrder> relatedOrders,
        List<OutPickTask> relatedTasks,
        List<InventoryRecordListVO> inventoryRecords
    ) {
        List<OutboundTraceEventVO> timeline = new ArrayList<>();
        if (wave != null && wave.getReleaseTime() != null) {
            timeline.add(new OutboundTraceEventVO(
                wave.getReleaseTime(),
                "波次下发",
                "波次 " + wave.getWaveNo() + " 已下发，准备生成拣货任务"
            ));
        }
        if (order.getCreateTime() != null) {
            timeline.add(new OutboundTraceEventVO(
                order.getCreateTime(),
                "生成出库单",
                "出库单 " + order.getOutboundNo() + " 已生成，关联订单 " + relatedOrders.size() + " 笔"
            ));
        }
        relatedTasks.stream()
            .filter(task -> task.getStartTime() != null)
            .forEach(task -> timeline.add(new OutboundTraceEventVO(
                task.getStartTime(),
                "开始拣货",
                "拣货任务 " + task.getTaskNo() + " 开始执行"
            )));
        relatedTasks.stream()
            .filter(task -> task.getFinishTime() != null)
            .forEach(task -> timeline.add(new OutboundTraceEventVO(
                task.getFinishTime(),
                "完成拣货",
                "拣货任务 " + task.getTaskNo() + " 已完成，等待出库复核"
            )));
        if (order.getReviewTime() != null) {
            timeline.add(new OutboundTraceEventVO(
                order.getReviewTime(),
                "出库复核",
                "出库单复核结果：" + translateReviewStatus(order.getReviewStatus())
            ));
        }
        if (order.getOutboundTime() != null) {
            timeline.add(new OutboundTraceEventVO(
                order.getOutboundTime(),
                "确认出库",
                "出库单已确认，关联订单进入配送中"
            ));
        }
        if (!inventoryRecords.isEmpty()) {
            InventoryRecordListVO latestRecord = inventoryRecords.stream()
                .filter(record -> record.getOperateTime() != null)
                .max(Comparator.comparing(InventoryRecordListVO::getOperateTime))
                .orElse(null);
            if (latestRecord != null) {
                timeline.add(new OutboundTraceEventVO(
                    latestRecord.getOperateTime(),
                    "库存流水",
                    "本次出库共生成 " + inventoryRecords.size() + " 条库存流水记录"
                ));
            }
        }
        return timeline.stream()
            .filter(event -> event.getEventTime() != null)
            .sorted(Comparator.comparing(OutboundTraceEventVO::getEventTime))
            .toList();
    }

    private String translateWaveStatus(String status) {
        if ("GENERATED".equals(status)) {
            return "已生成";
        }
        if ("RELEASED".equals(status)) {
            return "已下发";
        }
        if ("PICKING".equals(status)) {
            return "拣货中";
        }
        if ("FINISHED".equals(status)) {
            return "已完成";
        }
        if ("CANCELLED".equals(status)) {
            return "已取消";
        }
        return "待处理";
    }

    private String translateOrderStatus(String status) {
        if ("PENDING".equals(status)) {
            return "待处理";
        }
        if ("ALLOCATED".equals(status)) {
            return "拣货中";
        }
        if ("PICKING".equals(status)) {
            return "拣货中";
        }
        if ("WAIT_OUTBOUND".equals(status)) {
            return "配送中";
        }
        if ("FINISHED".equals(status)) {
            return "已完成";
        }
        if ("CANCELLED".equals(status)) {
            return "已取消";
        }
        return "未知";
    }

    private String translateTaskStatus(String status) {
        if ("WAIT_RECEIVE".equals(status)) {
            return "待领取";
        }
        if ("PROCESSING".equals(status)) {
            return "进行中";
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
        return "未知";
    }

    private String translateBizType(String bizType) {
        if ("OUTBOUND".equals(bizType)) {
            return "出库";
        }
        if ("LOCK".equals(bizType)) {
            return "锁库";
        }
        if ("UNLOCK".equals(bizType)) {
            return "解锁";
        }
        if ("INBOUND".equals(bizType)) {
            return "入库";
        }
        return "其他";
    }

    private String translateChangeType(String changeType) {
        if ("OUT".equals(changeType)) {
            return "扣减";
        }
        if ("LOCK".equals(changeType)) {
            return "锁定";
        }
        if ("UNLOCK".equals(changeType)) {
            return "释放";
        }
        if ("IN".equals(changeType)) {
            return "增加";
        }
        return "调整";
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

    private void updatePickTaskStatuses(Long waveId, Set<String> currentStatuses, String targetStatus) {
        outPickTaskMapper.selectList(
            Wrappers.<OutPickTask>lambdaQuery()
                .eq(OutPickTask::getWaveId, waveId)
                .in(OutPickTask::getStatus, currentStatuses)
        ).forEach(task -> {
            task.setStatus(targetStatus);
            if ("FINISHED".equals(targetStatus) && task.getFinishTime() == null) {
                task.setFinishTime(LocalDateTime.now());
            }
            outPickTaskMapper.updateById(task);
        });
    }

    private void rollbackPickTasksForWave(Long waveId) {
        List<OutPickTask> tasks = outPickTaskMapper.selectList(
            Wrappers.<OutPickTask>lambdaQuery()
                .eq(OutPickTask::getWaveId, waveId)
                .in(OutPickTask::getStatus, Set.of("WAIT_REVIEW", "FINISHED"))
                .orderByAsc(OutPickTask::getId)
        );
        if (tasks.isEmpty()) {
            return;
        }

        List<Long> taskIds = tasks.stream().map(OutPickTask::getId).toList();
        tasks.forEach(task -> {
            outPickTaskMapper.update(
                null,
                Wrappers.<OutPickTask>lambdaUpdate()
                    .eq(OutPickTask::getId, task.getId())
                    .set(OutPickTask::getStatus, task.getAssigneeId() == null ? "WAIT_RECEIVE" : "WAIT_START")
                    .set(OutPickTask::getStartTime, null)
                    .set(OutPickTask::getFinishTime, null)
            );
        });

        outPickTaskItemMapper.selectList(
            Wrappers.<OutPickTaskItem>lambdaQuery()
                .in(OutPickTaskItem::getTaskId, taskIds)
                .orderByAsc(OutPickTaskItem::getId)
        ).forEach(item -> {
            item.setActualPickQty(BigDecimal.ZERO);
            item.setShortageQty(BigDecimal.ZERO);
            item.setStatus("WAIT_PICK");
            outPickTaskItemMapper.updateById(item);
        });

        syncOrderItemsOnTaskRollback(waveId);
    }

    private java.util.List<OutboundOrderItemVO> buildOutboundItems(Long outboundOrderId) {
        java.util.List<OutOutboundOrderItem> items = outOutboundOrderItemMapper.selectList(
            Wrappers.<OutOutboundOrderItem>lambdaQuery()
                .eq(OutOutboundOrderItem::getOutboundOrderId, outboundOrderId)
                .orderByAsc(OutOutboundOrderItem::getId)
        );
        if (items.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        Map<Long, String> productNameMap = prodProductMapper.selectBatchIds(
            items.stream().map(OutOutboundOrderItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, ProdProduct::getProductName));
        Map<Long, String> orderNoMap = soOrderMapper.selectBatchIds(
            items.stream().map(OutOutboundOrderItem::getOrderId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(SoOrder::getId, SoOrder::getOrderNo));
        return items.stream().map(item -> new OutboundOrderItemVO(
            item.getId(),
            orderNoMap.getOrDefault(item.getOrderId(), ""),
            item.getProductId(),
            productNameMap.getOrDefault(item.getProductId(), ""),
            item.getShouldOutQty(),
            item.getActualOutQty()
        )).toList();
    }

    private void ensureOutboundItems(OutOutboundOrder order) {
        Long itemCount = outOutboundOrderItemMapper.selectCount(
            Wrappers.<OutOutboundOrderItem>lambdaQuery()
                .eq(OutOutboundOrderItem::getOutboundOrderId, order.getId())
        );
        if (itemCount != null && itemCount > 0) {
            return;
        }
        java.util.List<OutPickTaskItem> taskItems = loadTaskItemsByWave(order.getWaveId());
        for (OutPickTaskItem taskItem : taskItems) {
            BigDecimal shouldOutQty = safe(taskItem.getActualPickQty()).compareTo(BigDecimal.ZERO) > 0
                ? safe(taskItem.getActualPickQty())
                : safe(taskItem.getShouldPickQty()).subtract(safe(taskItem.getShortageQty()));
            if (shouldOutQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            OutOutboundOrderItem item = new OutOutboundOrderItem();
            item.setOutboundOrderId(order.getId());
            item.setOrderId(taskItem.getOrderId());
            item.setProductId(taskItem.getProductId());
            item.setShouldOutQty(shouldOutQty);
            item.setActualOutQty("FINISHED".equals(order.getOutboundStatus()) ? shouldOutQty : BigDecimal.ZERO);
            outOutboundOrderItemMapper.insert(item);
        }
    }

    private java.util.List<OutPickTaskItem> loadTaskItemsByWave(Long waveId) {
        java.util.List<Long> taskIds = outPickTaskMapper.selectList(
            Wrappers.<OutPickTask>lambdaQuery()
                .eq(OutPickTask::getWaveId, waveId)
        ).stream().map(OutPickTask::getId).toList();
        if (taskIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return outPickTaskItemMapper.selectList(
            Wrappers.<OutPickTaskItem>lambdaQuery()
                .in(OutPickTaskItem::getTaskId, taskIds)
                .orderByAsc(OutPickTaskItem::getId)
        );
    }

    private List<SoOrder> loadOrdersByWave(Long waveId) {
        if (waveId == null) {
            return Collections.emptyList();
        }
        List<Long> orderIds = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
                .select(SoOrderItem::getSoOrderId)
        ).stream().map(SoOrderItem::getSoOrderId).distinct().toList();
        if (orderIds.isEmpty()) {
            return Collections.emptyList();
        }
        return soOrderMapper.selectBatchIds(orderIds).stream()
            .sorted(Comparator.comparing(SoOrder::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(SoOrder::getId))
            .toList();
    }

    private void syncOutboundItemsOnConfirm(Long outboundOrderId) {
        outOutboundOrderItemMapper.selectList(
            Wrappers.<OutOutboundOrderItem>lambdaQuery()
                .eq(OutOutboundOrderItem::getOutboundOrderId, outboundOrderId)
        ).forEach(item -> {
            item.setActualOutQty(item.getShouldOutQty());
            outOutboundOrderItemMapper.updateById(item);
        });
    }

    private void syncOrderItemsOnOutbound(Long outboundOrderId) {
        Map<String, BigDecimal> shippedQtyMap = outOutboundOrderItemMapper.selectList(
            Wrappers.<OutOutboundOrderItem>lambdaQuery()
                .eq(OutOutboundOrderItem::getOutboundOrderId, outboundOrderId)
        ).stream().collect(Collectors.groupingBy(
            outboundItem -> buildOrderProductKey(outboundItem.getOrderId(), outboundItem.getProductId()),
            Collectors.reducing(BigDecimal.ZERO, item -> safe(item.getActualOutQty()), BigDecimal::add)
        ));
        shippedQtyMap.forEach((key, shippedQty) -> {
            OrderProductKey orderProductKey = parseOrderProductKey(key);
            SoOrderItem orderItem = soOrderItemMapper.selectOne(
                Wrappers.<SoOrderItem>lambdaQuery()
                    .eq(SoOrderItem::getSoOrderId, orderProductKey.orderId())
                    .eq(SoOrderItem::getProductId, orderProductKey.productId())
                    .last("LIMIT 1")
            );
            if (orderItem != null) {
                orderItem.setShippedQty(shippedQty);
                soOrderItemMapper.updateById(orderItem);
            }
        });
    }

    private void markRelatedOrdersDeliverying(Long waveId, LocalDateTime deliveryStartTime) {
        if (waveId == null) {
            return;
        }
        List<Long> orderIds = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
                .select(SoOrderItem::getSoOrderId)
        ).stream().map(SoOrderItem::getSoOrderId).distinct().toList();
        if (orderIds.isEmpty()) {
            return;
        }
        Map<Long, List<SoOrderItem>> orderItemMap = soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .in(SoOrderItem::getSoOrderId, orderIds)
                .orderByAsc(SoOrderItem::getId)
        ).stream().collect(Collectors.groupingBy(SoOrderItem::getSoOrderId));
        soOrderMapper.selectBatchIds(orderIds).stream()
            .filter(order -> !"CANCELLED".equals(order.getStatus()))
            .filter(order -> isOrderFullyOutbound(orderItemMap.getOrDefault(order.getId(), Collections.emptyList())))
            .forEach(order -> {
                order.setStatus("WAIT_OUTBOUND");
                order.setLockStatus(0);
                order.setDeliveryStartTime(deliveryStartTime);
                order.setUpdateTime(deliveryStartTime);
                soOrderMapper.updateById(order);
            });
    }

    private boolean isOrderFullyOutbound(List<SoOrderItem> orderItems) {
        return !orderItems.isEmpty()
            && orderItems.stream().allMatch(item -> safe(item.getShippedQty()).compareTo(safe(item.getOrderQty())) >= 0);
    }

    private void syncOrderItemsOnTaskRollback(Long waveId) {
        List<OutPickTaskItem> taskItems = loadTaskItemsByWave(waveId);
        Map<String, BigDecimal> pickedQtyMap = taskItems.stream().collect(Collectors.groupingBy(
            item -> buildOrderProductKey(item.getOrderId(), item.getProductId()),
            Collectors.reducing(BigDecimal.ZERO, item -> safe(item.getActualPickQty()), BigDecimal::add)
        ));

        soOrderItemMapper.selectList(
            Wrappers.<SoOrderItem>lambdaQuery()
                .eq(SoOrderItem::getWaveId, waveId)
                .orderByAsc(SoOrderItem::getId)
        ).forEach(orderItem -> {
            orderItem.setPickedQty(pickedQtyMap.getOrDefault(
                buildOrderProductKey(orderItem.getSoOrderId(), orderItem.getProductId()),
                BigDecimal.ZERO
            ));
            soOrderItemMapper.updateById(orderItem);
        });
    }

    private boolean isWaveReadyForOutbound(Long waveId) {
        List<OutPickTask> tasks = outPickTaskMapper.selectList(
            Wrappers.<OutPickTask>lambdaQuery()
                .eq(OutPickTask::getWaveId, waveId)
                .orderByAsc(OutPickTask::getId)
        );
        if (tasks.isEmpty()) {
            return false;
        }
        boolean hasPendingReviewTask = tasks.stream().anyMatch(task -> "WAIT_REVIEW".equals(task.getStatus()));
        boolean allReady = tasks.stream().allMatch(task -> Set.of("WAIT_REVIEW", "FINISHED").contains(task.getStatus()));
        return hasPendingReviewTask && allReady;
    }

    private boolean hasActiveOutbound(Long waveId, Long excludedId) {
        LambdaQueryWrapper<OutOutboundOrder> wrapper = Wrappers.<OutOutboundOrder>lambdaQuery()
            .eq(OutOutboundOrder::getWaveId, waveId)
            .ne(OutOutboundOrder::getOutboundStatus, "CANCELLED");
        if (excludedId != null) {
            wrapper.ne(OutOutboundOrder::getId, excludedId);
        }
        return count(wrapper) > 0;
    }

    private String generateOutboundNo() {
        return "OB"
            + LocalDateTime.now().format(OUTBOUND_NO_FORMATTER)
            + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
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

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal min(BigDecimal left, BigDecimal right) {
        return left.compareTo(right) <= 0 ? left : right;
    }

    private String buildRecordNo(Long stockId) {
        return "IR" + System.currentTimeMillis() + String.format("%03d", stockId == null ? 0L : stockId % 1000);
    }
}
