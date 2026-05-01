package com.lightningwms.modules.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAnalysisReportVO {

    private String summary;
    private String riskLevel;
    private List<String> coreFindings;
    private List<String> inventorySuggestions;
    private List<String> orderSuggestions;
    private List<String> financeSuggestions;
    private List<AiAnalysisRoleActionVO> roleActions;
    private List<String> notes;
    private String model;
    private LocalDateTime generatedAt;
}
