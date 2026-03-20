package com.lightningwms.modules.outbound.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/picks/tasks")
public class OutboundController {

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size
    ) {
        List<Map<String, Object>> records = List.of(
            Map.of(
                "taskNo", "PT20260320001",
                "waveNo", "WB20260320001",
                "assigneeName", "李四",
                "totalQty", 18,
                "statusText", "待领取"
            )
        );
        return ApiResponse.success(new PageResponse<>(records, records.size(), current, size));
    }
}
