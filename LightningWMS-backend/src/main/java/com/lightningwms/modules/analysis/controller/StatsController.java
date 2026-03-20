package com.lightningwms.modules.analysis.controller;

import com.lightningwms.common.result.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @GetMapping("/dashboard/overview")
    public ApiResponse<List<Map<String, Object>>> dashboardOverview() {
        List<Map<String, Object>> cards = List.of(
            Map.of("label", "待处理订单", "value", 36, "desc", "待分配、待拣货的订单总数"),
            Map.of("label", "低库存商品", "value", 8, "desc", "低于安全库存的商品数"),
            Map.of("label", "今日入库单", "value", 12, "desc", "今日待处理入库单"),
            Map.of("label", "今日出库单", "value", 19, "desc", "今日待复核出库单")
        );
        return ApiResponse.success(cards);
    }
}

