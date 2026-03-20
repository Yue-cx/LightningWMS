package com.lightningwms.modules.system.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size
    ) {
        List<Map<String, Object>> records = List.of(
            Map.of(
                "id", 1,
                "username", "admin",
                "realName", "系统管理员",
                "roleName", "系统管理员",
                "statusText", "启用",
                "phone", "13800000000"
            ),
            Map.of(
                "id", 2,
                "username", "manager",
                "realName", "仓库主管",
                "roleName", "仓库主管",
                "statusText", "启用",
                "phone", "13800000001"
            )
        );
        return ApiResponse.success(new PageResponse<>(records, records.size(), current, size));
    }
}

