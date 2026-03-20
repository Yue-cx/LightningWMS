package com.lightningwms.modules.order.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size
    ) {
        List<Map<String, Object>> records = List.of(
            Map.of(
                "orderNo", "SO20260320001",
                "receiverName", "张三",
                "deliveryTimeSlot", "今日 18:00-19:00",
                "totalQty", 6,
                "statusText", "待分配"
            )
        );
        return ApiResponse.success(new PageResponse<>(records, records.size(), current, size));
    }
}

