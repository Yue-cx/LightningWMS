package com.lightningwms.modules.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAnalysisRoleActionVO {

    private String roleName;
    private List<String> actions;
}
