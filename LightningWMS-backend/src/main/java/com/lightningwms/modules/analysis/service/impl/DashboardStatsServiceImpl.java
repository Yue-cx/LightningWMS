package com.lightningwms.modules.analysis.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lightningwms.modules.analysis.service.DashboardStatsService;
import com.lightningwms.modules.analysis.vo.AnalysisFinanceSummaryVO;
import com.lightningwms.modules.analysis.vo.AnalysisNameValueVO;
import com.lightningwms.modules.analysis.vo.AnalysisOverviewVO;
import com.lightningwms.modules.analysis.vo.AnalysisRecentRecordVO;
import com.lightningwms.modules.analysis.vo.AnalysisTrendPointVO;
import com.lightningwms.modules.analysis.vo.AnalysisWarningProductVO;
import com.lightningwms.modules.analysis.vo.DashboardRecentLogVO;
import com.lightningwms.modules.analysis.vo.DashboardRecentLogsVO;
import com.lightningwms.modules.analysis.vo.DashboardStatCardVO;
import com.lightningwms.modules.analysis.vo.DashboardTodoVO;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.InvStockRecord;
import com.lightningwms.modules.inventory.entity.WhLocation;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.InvStockRecordMapper;
import com.lightningwms.modules.inventory.mapper.WhLocationMapper;
import com.lightningwms.modules.inventory.vo.InventoryAlertSummaryVO;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.mapper.SoOrderMapper;
import com.lightningwms.modules.outbound.entity.OutOutboundOrder;
import com.lightningwms.modules.outbound.entity.OutOutboundOrderItem;
import com.lightningwms.modules.outbound.entity.OutPickTask;
import com.lightningwms.modules.outbound.mapper.OutOutboundOrderItemMapper;
import com.lightningwms.modules.outbound.mapper.OutOutboundOrderMapper;
import com.lightningwms.modules.outbound.mapper.OutPickTaskMapper;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.purchase.entity.PurInboundOrder;
import com.lightningwms.modules.purchase.entity.PurOrder;
import com.lightningwms.modules.purchase.mapper.PurInboundOrderMapper;
import com.lightningwms.modules.purchase.mapper.PurOrderMapper;
import com.lightningwms.modules.system.entity.SysLoginLog;
import com.lightningwms.modules.system.entity.SysOperLog;
import com.lightningwms.modules.system.mapper.SysLoginLogMapper;
import com.lightningwms.modules.system.mapper.SysOperLogMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DashboardStatsServiceImpl implements DashboardStatsService {

    private final SoOrderMapper soOrderMapper;
    private final InvStockMapper invStockMapper;
    private final InvStockRecordMapper invStockRecordMapper;
    private final WhLocationMapper whLocationMapper;
    private final ProdProductMapper prodProductMapper;
    private final PurOrderMapper purOrderMapper;
    private final PurInboundOrderMapper purInboundOrderMapper;
    private final OutPickTaskMapper outPickTaskMapper;
    private final OutOutboundOrderItemMapper outOutboundOrderItemMapper;
    private final OutOutboundOrderMapper outOutboundOrderMapper;
    private final SysOperLogMapper sysOperLogMapper;
    private final SysLoginLogMapper sysLoginLogMapper;

    public DashboardStatsServiceImpl(
        SoOrderMapper soOrderMapper,
        InvStockMapper invStockMapper,
        InvStockRecordMapper invStockRecordMapper,
        WhLocationMapper whLocationMapper,
        ProdProductMapper prodProductMapper,
        PurOrderMapper purOrderMapper,
        PurInboundOrderMapper purInboundOrderMapper,
        OutPickTaskMapper outPickTaskMapper,
        OutOutboundOrderItemMapper outOutboundOrderItemMapper,
        OutOutboundOrderMapper outOutboundOrderMapper,
        SysOperLogMapper sysOperLogMapper,
        SysLoginLogMapper sysLoginLogMapper
    ) {
        this.soOrderMapper = soOrderMapper;
        this.invStockMapper = invStockMapper;
        this.invStockRecordMapper = invStockRecordMapper;
        this.whLocationMapper = whLocationMapper;
        this.prodProductMapper = prodProductMapper;
        this.purOrderMapper = purOrderMapper;
        this.purInboundOrderMapper = purInboundOrderMapper;
        this.outPickTaskMapper = outPickTaskMapper;
        this.outOutboundOrderItemMapper = outOutboundOrderItemMapper;
        this.outOutboundOrderMapper = outOutboundOrderMapper;
        this.sysOperLogMapper = sysOperLogMapper;
        this.sysLoginLogMapper = sysLoginLogMapper;
    }

    @Override
    public List<DashboardStatCardVO> overview() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        long pendingOrders = soOrderMapper.selectCount(
            Wrappers.<SoOrder>lambdaQuery()
                .notIn(SoOrder::getStatus, "FINISHED", "CANCELLED")
        );
        long warningProducts = countWarningProducts();
        long todayInboundCount = purInboundOrderMapper.selectCount(
            Wrappers.<PurInboundOrder>lambdaQuery()
                .ge(PurInboundOrder::getInboundTime, todayStart)
        );
        long todayOutboundCount = outOutboundOrderMapper.selectCount(
            Wrappers.<OutOutboundOrder>lambdaQuery()
                .ge(OutOutboundOrder::getCreateTime, todayStart)
        );

        return List.of(
            new DashboardStatCardVO("待处理订单", pendingOrders, "已下单、拣货中、配送中的订单总数"),
            new DashboardStatCardVO("库存预警商品", warningProducts, "低库存和缺货商品总数"),
            new DashboardStatCardVO("今日入库单", todayInboundCount, "今日已确认入库的单据数量"),
            new DashboardStatCardVO("今日出库单", todayOutboundCount, "今日生成或处理的出库单数量")
        );
    }

    @Override
    public List<DashboardTodoVO> todoList() {
        List<DashboardTodoVO> todos = new java.util.ArrayList<>();

        purOrderMapper.selectList(
            Wrappers.<PurOrder>lambdaQuery()
                .eq(PurOrder::getStatus, "PENDING_APPROVAL")
                .orderByAsc(PurOrder::getCreateTime)
                .last("LIMIT 3")
        ).forEach(order -> todos.add(new DashboardTodoVO(
            "采购单 " + order.getOrderNo() + " 待审核",
            order.getCreateTime(),
            "primary"
        )));

        outPickTaskMapper.selectList(
            Wrappers.<OutPickTask>lambdaQuery()
                .eq(OutPickTask::getStatus, "WAIT_RECEIVE")
                .orderByAsc(OutPickTask::getCreateTime)
                .last("LIMIT 3")
        ).forEach(task -> todos.add(new DashboardTodoVO(
            "拣货任务 " + task.getTaskNo() + " 待领取",
            task.getCreateTime(),
            "warning"
        )));

        outOutboundOrderMapper.selectList(
            Wrappers.<OutOutboundOrder>lambdaQuery()
                .eq(OutOutboundOrder::getReviewStatus, "WAIT_REVIEW")
                .orderByAsc(OutOutboundOrder::getCreateTime)
                .last("LIMIT 3")
        ).forEach(order -> todos.add(new DashboardTodoVO(
            "出库单 " + order.getOutboundNo() + " 待复核",
            order.getCreateTime(),
            "success"
        )));

        soOrderMapper.selectList(
            Wrappers.<SoOrder>lambdaQuery()
                .eq(SoOrder::getStatus, "PENDING")
                .orderByAsc(SoOrder::getCreateTime)
                .last("LIMIT 2")
        ).forEach(order -> todos.add(new DashboardTodoVO(
            "订单 " + order.getOrderNo() + " 待分配波次",
            order.getCreateTime(),
            "info"
        )));

        return todos.stream()
            .filter(todo -> todo.getTime() != null)
            .sorted((left, right) -> right.getTime().compareTo(left.getTime()))
            .limit(6)
            .toList();
    }

    @Override
    public DashboardRecentLogsVO recentLogs() {
        List<DashboardRecentLogVO> operateLogs = sysOperLogMapper.selectList(
            Wrappers.<SysOperLog>lambdaQuery()
                .orderByDesc(SysOperLog::getOperateTime)
                .orderByDesc(SysOperLog::getId)
                .last("LIMIT 5")
        ).stream().map(log -> new DashboardRecentLogVO(
            (log.getOperatorName() == null ? "未知用户" : log.getOperatorName()) + " 执行了" + translateOperateType(log.getBusinessType()),
            buildOperateDescription(log),
            log.getModuleName(),
            "primary",
            log.getOperateTime()
        )).toList();

        List<DashboardRecentLogVO> loginLogs = sysLoginLogMapper.selectList(
            Wrappers.<SysLoginLog>lambdaQuery()
                .orderByDesc(SysLoginLog::getLoginTime)
                .orderByDesc(SysLoginLog::getId)
                .last("LIMIT 5")
        ).stream().map(log -> new DashboardRecentLogVO(
            log.getUsername() + " 登录" + ("SUCCESS".equals(log.getLoginStatus()) ? "成功" : "失败"),
            (log.getIp() == null ? "-" : log.getIp()) + " · " + (log.getMessage() == null ? "-" : log.getMessage()),
            "SUCCESS".equals(log.getLoginStatus()) ? "成功" : "失败",
            "SUCCESS".equals(log.getLoginStatus()) ? "success" : "danger",
            log.getLoginTime()
        )).toList();

        return new DashboardRecentLogsVO(operateLogs, loginLogs);
    }

    @Override
    public AnalysisOverviewVO analysisOverview() {
        InventoryAlertSummaryVO alertSummary = buildAlertSummary();
        return new AnalysisOverviewVO(
            alertSummary,
            buildFinanceSummary(),
            buildAnalysisCards(alertSummary),
            buildWarningDistribution(alertSummary),
            buildOrderStatusDistribution(),
            buildTrendPoints(),
            listWarningProducts(),
            listRecentRecords()
        );
    }

    private AnalysisFinanceSummaryVO buildFinanceSummary() {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(6);
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = today.plusDays(1).atStartOfDay();

        BigDecimal todayIncomeAmount = sumFinishedOutboundIncome(today.atStartOfDay(), today.plusDays(1).atStartOfDay());
        BigDecimal todayExpenseAmount = sumConfirmedInboundExpense(today.atStartOfDay(), today.plusDays(1).atStartOfDay());
        BigDecimal sevenDayIncomeAmount = sumFinishedOutboundIncome(startTime, endTime);
        BigDecimal sevenDayExpenseAmount = sumConfirmedInboundExpense(startTime, endTime);

        return new AnalysisFinanceSummaryVO(
            todayIncomeAmount,
            todayExpenseAmount,
            sevenDayIncomeAmount,
            sevenDayExpenseAmount
        );
    }

    private InventoryAlertSummaryVO buildAlertSummary() {
        List<AggregatedProductStock> aggregatedStocks = aggregateProductStocks();
        Map<Long, ProdProduct> productMap = buildProductMap(aggregatedStocks.stream()
            .map(AggregatedProductStock::getProductId)
            .collect(Collectors.toSet()));
        long totalSkuCount = aggregatedStocks.size();
        long outOfStockCount = aggregatedStocks.stream()
            .filter(stock -> stock.getQtyAvailable().compareTo(BigDecimal.ZERO) <= 0)
            .count();
        long lowStockCount = aggregatedStocks.stream()
            .filter(stock -> stock.getQtyAvailable().compareTo(BigDecimal.ZERO) > 0)
            .filter(stock -> stock.getQtyAvailable().compareTo(resolveProductSafetyStock(productMap.get(stock.getProductId()))) <= 0)
            .count();
        long warningCount = outOfStockCount + lowStockCount;
        long normalCount = Math.max(totalSkuCount - warningCount, 0);
        Long todayInboundRecordCount = invStockRecordMapper.selectCount(
            Wrappers.<InvStockRecord>lambdaQuery()
                .eq(InvStockRecord::getBizType, "INBOUND")
                .ge(InvStockRecord::getOperateTime, LocalDate.now().atStartOfDay())
        );
        return new InventoryAlertSummaryVO(
            totalSkuCount,
            normalCount,
            lowStockCount,
            outOfStockCount,
            warningCount,
            todayInboundRecordCount == null ? 0 : todayInboundRecordCount
        );
    }

    private List<DashboardStatCardVO> buildAnalysisCards(InventoryAlertSummaryVO alertSummary) {
        long waitReviewOutboundCount = outOutboundOrderMapper.selectCount(
            Wrappers.<OutOutboundOrder>lambdaQuery()
                .eq(OutOutboundOrder::getReviewStatus, "WAIT_REVIEW")
        );
        long waitReceiveTaskCount = outPickTaskMapper.selectCount(
            Wrappers.<OutPickTask>lambdaQuery()
                .eq(OutPickTask::getStatus, "WAIT_RECEIVE")
        );
        long deliveryingOrderCount = soOrderMapper.selectCount(
            Wrappers.<SoOrder>lambdaQuery()
                .eq(SoOrder::getStatus, "WAIT_OUTBOUND")
        );
        long todayOutboundFinishCount = outOutboundOrderMapper.selectCount(
            Wrappers.<OutOutboundOrder>lambdaQuery()
                .eq(OutOutboundOrder::getOutboundStatus, "FINISHED")
                .ge(OutOutboundOrder::getOutboundTime, LocalDate.now().atStartOfDay())
        );

        return List.of(
            new DashboardStatCardVO("库存预警数", alertSummary.getWarningCount(), "低库存与缺货商品总数"),
            new DashboardStatCardVO("待复核出库单", waitReviewOutboundCount, "等待仓库主管复核的出库单"),
            new DashboardStatCardVO("待领取拣货任务", waitReceiveTaskCount, "已下发但尚未领取的拣货任务"),
            new DashboardStatCardVO("配送中订单", deliveryingOrderCount, "已确认出库、骑手配送中的订单"),
            new DashboardStatCardVO("今日入库流水", alertSummary.getTodayInboundRecordCount(), "今日确认入库生成的库存流水"),
            new DashboardStatCardVO("今日已出库", todayOutboundFinishCount, "今日完成确认出库的单据数量")
        );
    }

    private List<AnalysisNameValueVO> buildWarningDistribution(InventoryAlertSummaryVO alertSummary) {
        return List.of(
            new AnalysisNameValueVO("正常", alertSummary.getNormalCount()),
            new AnalysisNameValueVO("低库存", alertSummary.getLowStockCount()),
            new AnalysisNameValueVO("缺货", alertSummary.getOutOfStockCount())
        );
    }

    private List<AnalysisNameValueVO> buildOrderStatusDistribution() {
        List<SoOrder> orders = soOrderMapper.selectList(
            Wrappers.<SoOrder>lambdaQuery()
                .orderByDesc(SoOrder::getCreateTime)
        );
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, Long> statusCountMap = orders.stream()
            .collect(Collectors.groupingBy(SoOrder::getStatus, Collectors.counting()));

        long pickingCount = statusCountMap.getOrDefault("ALLOCATED", 0L)
            + statusCountMap.getOrDefault("PICKING", 0L);

        return List.of(
            new AnalysisNameValueVO("待处理", statusCountMap.getOrDefault("PENDING", 0L)),
            new AnalysisNameValueVO("拣货中", pickingCount),
            new AnalysisNameValueVO("配送中", statusCountMap.getOrDefault("WAIT_OUTBOUND", 0L)),
            new AnalysisNameValueVO("已完成", statusCountMap.getOrDefault("FINISHED", 0L)),
            new AnalysisNameValueVO("已取消", statusCountMap.getOrDefault("CANCELLED", 0L))
        );
    }

    private List<AnalysisTrendPointVO> buildTrendPoints() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);

        Map<LocalDate, TrendAccumulator> accumulatorMap = new LinkedHashMap<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            accumulatorMap.put(date, new TrendAccumulator());
        }

        List<InvStockRecord> records = invStockRecordMapper.selectList(
            Wrappers.<InvStockRecord>lambdaQuery()
                .in(InvStockRecord::getBizType, "INBOUND", "OUTBOUND")
                .ge(InvStockRecord::getOperateTime, startDate.atStartOfDay())
                .lt(InvStockRecord::getOperateTime, endDate.plusDays(1).atStartOfDay())
                .orderByAsc(InvStockRecord::getOperateTime)
        );

        records.forEach(record -> {
            if (record.getOperateTime() == null) {
                return;
            }
            LocalDate date = record.getOperateTime().toLocalDate();
            TrendAccumulator accumulator = accumulatorMap.get(date);
            if (accumulator == null) {
                return;
            }
            BigDecimal qty = record.getQtyChange() == null ? BigDecimal.ZERO : record.getQtyChange().abs();
            if ("INBOUND".equals(record.getBizType())) {
                accumulator.inboundCount++;
                accumulator.inboundQty = accumulator.inboundQty.add(qty);
            } else if ("OUTBOUND".equals(record.getBizType())) {
                accumulator.outboundCount++;
                accumulator.outboundQty = accumulator.outboundQty.add(qty);
            }
        });

        applyFinishedOutboundIncome(accumulatorMap, startDate, endDate);
        applyConfirmedInboundExpense(accumulatorMap, startDate, endDate);

        return accumulatorMap.entrySet().stream()
            .map(entry -> new AnalysisTrendPointVO(
                entry.getKey().toString(),
                entry.getValue().inboundCount,
                entry.getValue().outboundCount,
                entry.getValue().inboundQty,
                entry.getValue().outboundQty,
                entry.getValue().incomeAmount,
                entry.getValue().expenseAmount
            ))
            .toList();
    }

    private BigDecimal sumFinishedOutboundIncome(LocalDateTime startTime, LocalDateTime endTime) {
        Map<LocalDate, Set<Long>> orderIdsByDate = collectFinishedOutboundOrderIdsByDate(startTime, endTime);
        if (orderIdsByDate.isEmpty()) {
            return BigDecimal.ZERO;
        }
        Map<Long, BigDecimal> orderAmountMap = buildSalesOrderAmountMap(orderIdsByDate.values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet()));
        return orderIdsByDate.values().stream()
            .flatMap(Set::stream)
            .distinct()
            .map(orderId -> orderAmountMap.getOrDefault(orderId, BigDecimal.ZERO))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumConfirmedInboundExpense(LocalDateTime startTime, LocalDateTime endTime) {
        Map<LocalDate, Set<Long>> purchaseIdsByDate = collectConfirmedInboundPurchaseIdsByDate(startTime, endTime);
        if (purchaseIdsByDate.isEmpty()) {
            return BigDecimal.ZERO;
        }
        Map<Long, BigDecimal> purchaseAmountMap = buildPurchaseOrderAmountMap(purchaseIdsByDate.values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet()));
        return purchaseIdsByDate.values().stream()
            .flatMap(Set::stream)
            .distinct()
            .map(orderId -> purchaseAmountMap.getOrDefault(orderId, BigDecimal.ZERO))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void applyFinishedOutboundIncome(Map<LocalDate, TrendAccumulator> accumulatorMap, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, Set<Long>> orderIdsByDate = collectFinishedOutboundOrderIdsByDate(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        if (orderIdsByDate.isEmpty()) {
            return;
        }
        Map<Long, BigDecimal> orderAmountMap = buildSalesOrderAmountMap(orderIdsByDate.values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet()));
        orderIdsByDate.forEach((date, orderIds) -> {
            TrendAccumulator accumulator = accumulatorMap.get(date);
            if (accumulator == null) {
                return;
            }
            BigDecimal amount = orderIds.stream()
                .map(orderId -> orderAmountMap.getOrDefault(orderId, BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            accumulator.incomeAmount = accumulator.incomeAmount.add(amount);
        });
    }

    private void applyConfirmedInboundExpense(Map<LocalDate, TrendAccumulator> accumulatorMap, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, Set<Long>> purchaseIdsByDate = collectConfirmedInboundPurchaseIdsByDate(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        if (purchaseIdsByDate.isEmpty()) {
            return;
        }
        Map<Long, BigDecimal> purchaseAmountMap = buildPurchaseOrderAmountMap(purchaseIdsByDate.values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet()));
        purchaseIdsByDate.forEach((date, purchaseIds) -> {
            TrendAccumulator accumulator = accumulatorMap.get(date);
            if (accumulator == null) {
                return;
            }
            BigDecimal amount = purchaseIds.stream()
                .map(orderId -> purchaseAmountMap.getOrDefault(orderId, BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            accumulator.expenseAmount = accumulator.expenseAmount.add(amount);
        });
    }

    private Map<LocalDate, Set<Long>> collectFinishedOutboundOrderIdsByDate(LocalDateTime startTime, LocalDateTime endTime) {
        List<OutOutboundOrder> outboundOrders = outOutboundOrderMapper.selectList(
            Wrappers.<OutOutboundOrder>lambdaQuery()
                .eq(OutOutboundOrder::getOutboundStatus, "FINISHED")
                .ge(OutOutboundOrder::getOutboundTime, startTime)
                .lt(OutOutboundOrder::getOutboundTime, endTime)
                .orderByAsc(OutOutboundOrder::getOutboundTime)
        );
        if (outboundOrders.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, LocalDate> outboundDateMap = outboundOrders.stream()
            .filter(order -> order.getId() != null && order.getOutboundTime() != null)
            .collect(Collectors.toMap(
                OutOutboundOrder::getId,
                order -> order.getOutboundTime().toLocalDate()
            ));
        if (outboundDateMap.isEmpty()) {
            return Collections.emptyMap();
        }

        List<OutOutboundOrderItem> outboundItems = outOutboundOrderItemMapper.selectList(
            Wrappers.<OutOutboundOrderItem>lambdaQuery()
                .in(OutOutboundOrderItem::getOutboundOrderId, outboundDateMap.keySet())
        );
        Map<LocalDate, Set<Long>> result = new LinkedHashMap<>();
        outboundItems.forEach(item -> {
            LocalDate date = outboundDateMap.get(item.getOutboundOrderId());
            if (date == null || item.getOrderId() == null) {
                return;
            }
            result.computeIfAbsent(date, key -> new HashSet<>()).add(item.getOrderId());
        });
        return result;
    }

    private Map<LocalDate, Set<Long>> collectConfirmedInboundPurchaseIdsByDate(LocalDateTime startTime, LocalDateTime endTime) {
        List<PurInboundOrder> inboundOrders = purInboundOrderMapper.selectList(
            Wrappers.<PurInboundOrder>lambdaQuery()
                .eq(PurInboundOrder::getStatus, "FINISHED")
                .ge(PurInboundOrder::getInboundTime, startTime)
                .lt(PurInboundOrder::getInboundTime, endTime)
                .orderByAsc(PurInboundOrder::getInboundTime)
        );
        if (inboundOrders.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<LocalDate, Set<Long>> result = new LinkedHashMap<>();
        inboundOrders.forEach(order -> {
            if (order.getInboundTime() == null || order.getPurOrderId() == null) {
                return;
            }
            result.computeIfAbsent(order.getInboundTime().toLocalDate(), key -> new HashSet<>()).add(order.getPurOrderId());
        });
        return result;
    }

    private Map<Long, BigDecimal> buildSalesOrderAmountMap(Set<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return soOrderMapper.selectBatchIds(orderIds).stream()
            .collect(Collectors.toMap(
                SoOrder::getId,
                order -> order.getTotalAmount() == null ? BigDecimal.ZERO : order.getTotalAmount()
            ));
    }

    private Map<Long, BigDecimal> buildPurchaseOrderAmountMap(Set<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return purOrderMapper.selectBatchIds(orderIds).stream()
            .collect(Collectors.toMap(
                PurOrder::getId,
                order -> order.getTotalAmount() == null ? BigDecimal.ZERO : order.getTotalAmount()
            ));
    }

    private List<AnalysisWarningProductVO> listWarningProducts() {
        List<AggregatedProductStock> aggregatedStocks = aggregateProductStocks();
        if (aggregatedStocks.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, ProdProduct> productMap = buildProductMap(aggregatedStocks.stream()
            .map(AggregatedProductStock::getProductId)
            .collect(Collectors.toSet()));
        Map<Long, String> locationCodeMap = buildLocationCodeMap(aggregatedStocks.stream()
            .map(AggregatedProductStock::getPrimaryLocationId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));

        return aggregatedStocks.stream()
            .map(stock -> {
                ProdProduct product = productMap.get(stock.getProductId());
                BigDecimal safetyStock = resolveProductSafetyStock(product);
                return new AggregatedWarningProduct(
                    stock,
                    product == null ? "" : product.getProductName(),
                    safetyStock,
                    stock.getLocationCount() > 1
                        ? "多库位"
                        : locationCodeMap.getOrDefault(stock.getPrimaryLocationId(), "-")
                );
            })
            .filter(item -> item.aggregatedStock.getQtyAvailable().compareTo(item.safetyStock) <= 0)
            .sorted(Comparator
                .comparing((AggregatedWarningProduct item) -> item.aggregatedStock.getQtyAvailable())
                .thenComparing(item -> item.safetyStock))
            .limit(8)
            .map(item -> new AnalysisWarningProductVO(
                item.aggregatedStock.getProductId(),
                item.productName,
                item.locationCode,
                item.aggregatedStock.getQtyAvailable(),
                item.safetyStock,
                buildWarningText(item.aggregatedStock.getQtyAvailable(), item.safetyStock)
            ))
            .toList();
    }

    private List<AnalysisRecentRecordVO> listRecentRecords() {
        List<InvStockRecord> records = invStockRecordMapper.selectList(
            Wrappers.<InvStockRecord>lambdaQuery()
                .orderByDesc(InvStockRecord::getOperateTime)
                .orderByDesc(InvStockRecord::getId)
                .last("LIMIT 8")
        );
        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> productNameMap = prodProductMapper.selectBatchIds(
            records.stream().map(InvStockRecord::getProductId).filter(Objects::nonNull).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, ProdProduct::getProductName));

        Map<Long, String> locationCodeMap = whLocationMapper.selectBatchIds(
            records.stream().map(InvStockRecord::getLocationId).filter(Objects::nonNull).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(WhLocation::getId, WhLocation::getLocationCode));

        return records.stream()
            .map(record -> new AnalysisRecentRecordVO(
                record.getRecordNo(),
                record.getBizType(),
                translateBizType(record.getBizType()),
                record.getBizNo(),
                productNameMap.getOrDefault(record.getProductId(), ""),
                locationCodeMap.getOrDefault(record.getLocationId(), ""),
                record.getQtyChange(),
                record.getOperateTime()
            ))
            .toList();
    }

    private long countWarningProducts() {
        List<AggregatedProductStock> aggregatedStocks = aggregateProductStocks();
        Map<Long, ProdProduct> productMap = buildProductMap(aggregatedStocks.stream()
            .map(AggregatedProductStock::getProductId)
            .collect(Collectors.toSet()));
        return aggregatedStocks.stream()
            .filter(stock -> stock.getQtyAvailable().compareTo(resolveProductSafetyStock(productMap.get(stock.getProductId()))) <= 0)
            .count();
    }

    private String buildWarningText(BigDecimal qtyAvailable, BigDecimal safetyStock) {
        if (qtyAvailable == null) {
            return "未知";
        }
        if (qtyAvailable.compareTo(BigDecimal.ZERO) <= 0) {
            return "缺货";
        }
        if (safetyStock != null && qtyAvailable.compareTo(safetyStock) <= 0) {
            return "低库存";
        }
        return "正常";
    }

    private List<AggregatedProductStock> aggregateProductStocks() {
        List<InvStock> stocks = invStockMapper.selectList(
            Wrappers.<InvStock>lambdaQuery()
                .orderByDesc(InvStock::getUpdateTime)
                .orderByDesc(InvStock::getId)
        );
        if (stocks.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, AggregatedProductStock> aggregatedMap = new LinkedHashMap<>();
        for (InvStock stock : stocks) {
            if (stock.getProductId() == null) {
                continue;
            }
            aggregatedMap.computeIfAbsent(stock.getProductId(), AggregatedProductStock::new).add(stock);
        }
        return new ArrayList<>(aggregatedMap.values());
    }

    private Map<Long, ProdProduct> buildProductMap(Set<Long> productIds) {
        if (productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodProductMapper.selectBatchIds(productIds).stream()
            .collect(Collectors.toMap(ProdProduct::getId, product -> product));
    }

    private Map<Long, String> buildLocationCodeMap(Set<Long> locationIds) {
        if (locationIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return whLocationMapper.selectBatchIds(locationIds).stream()
            .collect(Collectors.toMap(WhLocation::getId, WhLocation::getLocationCode));
    }

    private BigDecimal resolveProductSafetyStock(ProdProduct product) {
        return product == null || product.getSafetyStock() == null
            ? BigDecimal.ZERO
            : product.getSafetyStock();
    }

    private String translateBizType(String bizType) {
        if ("OUTBOUND".equals(bizType)) {
            return "出库";
        }
        if ("INBOUND".equals(bizType)) {
            return "入库";
        }
        if ("LOCK".equals(bizType)) {
            return "锁库";
        }
        if ("UNLOCK".equals(bizType)) {
            return "解锁";
        }
        return "其他";
    }

    private String translateOperateType(String businessType) {
        if ("CREATE".equals(businessType)) {
            return "新增";
        }
        if ("UPDATE".equals(businessType)) {
            return "更新";
        }
        if ("STATUS".equals(businessType)) {
            return "状态变更";
        }
        if ("INBOUND".equals(businessType)) {
            return "确认入库";
        }
        if ("REVIEW".equals(businessType)) {
            return "复核";
        }
        if ("CONFIRM".equals(businessType)) {
            return "确认";
        }
        if ("RECEIVE".equals(businessType)) {
            return "领取任务";
        }
        if ("START".equals(businessType)) {
            return "开始执行";
        }
        if ("FINISH".equals(businessType)) {
            return "完成执行";
        }
        return businessType == null ? "操作" : businessType;
    }

    private String buildOperateDescription(SysOperLog log) {
        String method = log.getRequestMethod() == null ? "-" : log.getRequestMethod();
        String url = log.getRequestUrl() == null ? "-" : log.getRequestUrl();
        return method + " · " + url;
    }

    private static class TrendAccumulator {
        private Long inboundCount = 0L;
        private Long outboundCount = 0L;
        private BigDecimal inboundQty = BigDecimal.ZERO;
        private BigDecimal outboundQty = BigDecimal.ZERO;
        private BigDecimal incomeAmount = BigDecimal.ZERO;
        private BigDecimal expenseAmount = BigDecimal.ZERO;
    }

    private static class AggregatedProductStock {
        private final Long productId;
        private BigDecimal qtyAvailable = BigDecimal.ZERO;
        private int locationCount;
        private Long primaryLocationId;

        private AggregatedProductStock(Long productId) {
            this.productId = productId;
        }

        private void add(InvStock stock) {
            qtyAvailable = qtyAvailable.add(stock.getQtyAvailable() == null ? BigDecimal.ZERO : stock.getQtyAvailable());
            locationCount += 1;
            if (primaryLocationId == null) {
                primaryLocationId = stock.getLocationId();
            }
        }

        public Long getProductId() {
            return productId;
        }

        public BigDecimal getQtyAvailable() {
            return qtyAvailable;
        }

        public int getLocationCount() {
            return locationCount;
        }

        public Long getPrimaryLocationId() {
            return primaryLocationId;
        }
    }

    private static class AggregatedWarningProduct {
        private final AggregatedProductStock aggregatedStock;
        private final String productName;
        private final BigDecimal safetyStock;
        private final String locationCode;

        private AggregatedWarningProduct(
            AggregatedProductStock aggregatedStock,
            String productName,
            BigDecimal safetyStock,
            String locationCode
        ) {
            this.aggregatedStock = aggregatedStock;
            this.productName = productName;
            this.safetyStock = safetyStock;
            this.locationCode = locationCode;
        }
    }
}
