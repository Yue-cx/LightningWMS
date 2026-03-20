package com.lightningwms.modules.inventory.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventories")
public class InventoryController {

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size
    ) {
        List<Map<String, Object>> records = List.of(
            Map.of(
                "productName", "鲜牛奶 250ml",
                "locationCode", "A-01-01",
                "qtyOnHand", 120,
                "qtyLocked", 10,
                "qtyAvailable", 110,
                "safetyStock", 30,
                "warningText", "正常"
            ),
            Map.of(
                "productName", "香蕉 500g",
                "locationCode", "B-02-03",
                "qtyOnHand", 18,
                "qtyLocked", 4,
                "qtyAvailable", 14,
                "safetyStock", 20,
                "warningText", "低库存"
            )
        );
        return ApiResponse.success(new PageResponse<>(records, records.size(), current, size));
    }

    @GetMapping("/product/{productId}")
    public ApiResponse<List<Map<String, Object>>> getProductStock(@PathVariable Long productId) {
        List<Map<String, Object>> records = List.of(
            Map.of("productId", productId, "locationCode", "A-01-01", "qtyAvailable", 110),
            Map.of("productId", productId, "locationCode", "B-02-03", "qtyAvailable", 14)
        );
        return ApiResponse.success(records);
    }
}

