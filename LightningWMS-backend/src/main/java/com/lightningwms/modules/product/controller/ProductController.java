package com.lightningwms.modules.product.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size
    ) {
        List<Map<String, Object>> records = List.of(
            Map.of(
                "skuCode", "SKU10001",
                "productName", "鲜牛奶 250ml",
                "categoryName", "乳制品",
                "unit", "盒",
                "salePrice", "6.50",
                "statusText", "上架"
            ),
            Map.of(
                "skuCode", "SKU10002",
                "productName", "香蕉 500g",
                "categoryName", "水果",
                "unit", "袋",
                "salePrice", "8.90",
                "statusText", "上架"
            )
        );
        return ApiResponse.success(new PageResponse<>(records, records.size(), current, size));
    }
}

