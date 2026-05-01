package com.lightningwms.modules.ai.controller;

import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.ai.service.AiAnalysisService;
import com.lightningwms.modules.ai.vo.AiAnalysisReportVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/analysis")
public class AiAnalysisController {

    private final AiAnalysisService aiAnalysisService;

    public AiAnalysisController(AiAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    @PostMapping("/report")
    @RoleAllowed({"ADMIN", "MANAGER"})
    @PermissionAllowed({"analysis:overview:view"})
    public ApiResponse<AiAnalysisReportVO> generateReport() {
        return ApiResponse.success(aiAnalysisService.generateReport());
    }
}
