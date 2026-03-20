package com.lightningwms.modules.purchase.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size
    ) {
        List<Map<String, Object>> records = List.of(
            Map.of(
                "orderNo", "PO20260320001",
                "supplierName", "优鲜供应链",
                "expectedArrivalDate", "2026-03-21",
                "totalAmount", "580.00",
                "statusText", "待审核"
            )
        );
        return ApiResponse.success(new PageResponse<>(records, records.size(), current, size));
    }
}

