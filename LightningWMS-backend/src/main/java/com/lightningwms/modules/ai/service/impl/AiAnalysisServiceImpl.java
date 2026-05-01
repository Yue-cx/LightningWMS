package com.lightningwms.modules.ai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.ai.config.AiProperties;
import com.lightningwms.modules.ai.service.AiAnalysisService;
import com.lightningwms.modules.ai.vo.AiAnalysisReportVO;
import com.lightningwms.modules.ai.vo.AiAnalysisRoleActionVO;
import com.lightningwms.modules.analysis.service.DashboardStatsService;
import com.lightningwms.modules.analysis.vo.AnalysisNameValueVO;
import com.lightningwms.modules.analysis.vo.AnalysisOverviewVO;
import com.lightningwms.modules.analysis.vo.AnalysisRecentRecordVO;
import com.lightningwms.modules.analysis.vo.AnalysisWarningProductVO;
import com.lightningwms.modules.analysis.vo.DashboardStatCardVO;
import com.lightningwms.modules.analysis.vo.DashboardTodoVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiAnalysisServiceImpl implements AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalysisServiceImpl.class);

    private final DashboardStatsService dashboardStatsService;
    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public AiAnalysisServiceImpl(
        DashboardStatsService dashboardStatsService,
        AiProperties aiProperties,
        ObjectMapper objectMapper
    ) {
        this.dashboardStatsService = dashboardStatsService;
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    }

    @Override
    public AiAnalysisReportVO generateReport() {
        validateAiConfig();
        try {
            AnalysisOverviewVO analysisOverview = dashboardStatsService.analysisOverview();
            List<DashboardStatCardVO> dashboardOverview = dashboardStatsService.overview();
            List<DashboardTodoVO> todoList = dashboardStatsService.todoList();

            ObjectNode requestBody = buildChatRequest(
                buildSystemPrompt(),
                buildUserPrompt(analysisOverview, dashboardOverview, todoList)
            );

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(normalizeBaseUrl(aiProperties.getBaseUrl()) + "/chat/completions"))
                .timeout(Duration.ofSeconds(Math.max(aiProperties.getTimeoutSeconds(), 10)))
                .header("Authorization", "Bearer " + aiProperties.getApiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new BusinessException(500, resolveRemoteErrorMessage(response.body(), response.statusCode()));
            }
            return parseReport(response.body());
        } catch (HttpTimeoutException ex) {
            log.error("AI analysis request timed out", ex);
            throw new BusinessException(500, "AI分析请求超时，请稍后重试");
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("AI analysis generation failed", ex);
            throw new BusinessException(500, "AI分析生成失败，请稍后重试");
        }
    }

    private void validateAiConfig() {
        if (!aiProperties.isEnabled()) {
            throw new BusinessException(500, "AI分析功能未启用");
        }
        if (!StringUtils.hasText(aiProperties.getApiKey())) {
            throw new BusinessException(500, "AI_API_KEY 未配置");
        }
        if (!StringUtils.hasText(aiProperties.getBaseUrl()) || !StringUtils.hasText(aiProperties.getModel())) {
            throw new BusinessException(500, "AI模型配置不完整");
        }
    }

    private ObjectNode buildChatRequest(String systemPrompt, String userPrompt) {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", aiProperties.getModel());
        root.put("temperature", 0.1);
        root.put("enable_thinking", false);
        ArrayNode messages = root.putArray("messages");
        ObjectNode systemMessage = messages.addObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);
        ObjectNode userMessage = messages.addObject();
        userMessage.put("role", "user");
        userMessage.put("content", userPrompt);
        return root;
    }

    private String buildSystemPrompt() {
        return """
            你是闪电仓业务管理系统的经营分析助手。
            你的任务是基于系统提供的结构化统计数据，给仓库主管生成一份中文经营分析建议。
            你必须遵守以下规则：
            1. 只能根据输入数据分析，不能编造不存在的业务事实。
            2. 如果数据不足，请明确说明“当前数据不足以判断”。
            3. 建议必须具体、可执行、面向业务角色，不要泛泛而谈。
            4. 输出必须是纯 JSON，不能带 Markdown、解释文字或代码块。
            5. riskLevel 只能是 LOW、MEDIUM、HIGH 三种之一。
            6. 角色建议至少覆盖 仓库主管、采购入库员、拣货出库员。
            7. 输出 JSON 结构固定如下：
            {
              "summary": "一句到两句总体结论",
              "riskLevel": "LOW|MEDIUM|HIGH",
              "coreFindings": ["3到5条核心发现"],
              "inventorySuggestions": ["2到4条库存建议"],
              "orderSuggestions": ["2到4条履约建议"],
              "financeSuggestions": ["2到4条经营收支建议"],
              "roleActions": [
                { "roleName": "仓库主管", "actions": ["1到3条建议"] },
                { "roleName": "采购入库员", "actions": ["1到3条建议"] },
                { "roleName": "拣货出库员", "actions": ["1到3条建议"] }
              ],
              "notes": ["0到3条补充说明"]
            }
            """;
    }

    private String buildUserPrompt(
        AnalysisOverviewVO analysisOverview,
        List<DashboardStatCardVO> dashboardOverview,
        List<DashboardTodoVO> todoList
    ) throws IOException {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("generatedAt", LocalDateTime.now().toString());
        snapshot.put("dashboardOverview", simplifyDashboardCards(dashboardOverview));
        snapshot.put("todoList", simplifyTodoList(todoList));
        snapshot.put("alertSummary", analysisOverview.getAlertSummary());
        snapshot.put("financeSummary", analysisOverview.getFinanceSummary());
        snapshot.put("orderStatusDistribution", simplifyStatusDistribution(analysisOverview.getOrderStatusDistribution()));
        snapshot.put("trendPoints", simplifyTrendPoints(analysisOverview));
        snapshot.put("warningProducts", simplifyWarningProducts(analysisOverview.getWarningProducts()));
        snapshot.put("recentRecords", simplifyRecentRecords(analysisOverview.getRecentRecords()));

        return "请基于以下闪电仓分析数据生成经营建议，必须输出严格 JSON，不要附加解释：\n"
            + objectMapper.writeValueAsString(snapshot)
            + "\n/no_think";
    }

    private Map<String, Object> simplifyDashboardCards(List<DashboardStatCardVO> cards) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (DashboardStatCardVO card : cards) {
            result.put(card.getLabel(), card.getValue());
        }
        return result;
    }

    private List<Map<String, Object>> simplifyWarningProducts(List<AnalysisWarningProductVO> products) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AnalysisWarningProductVO product : products.stream().limit(5).toList()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("productName", product.getProductName());
            item.put("locationCode", product.getLocationCode());
            item.put("qtyAvailable", product.getQtyAvailable());
            item.put("safetyStock", product.getSafetyStock());
            item.put("warningText", product.getWarningText());
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> simplifyTodoList(List<DashboardTodoVO> todoList) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (DashboardTodoVO todo : todoList.stream().limit(6).toList()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", todo.getTitle());
            item.put("time", todo.getTime() == null ? "" : todo.getTime().toString());
            item.put("type", todo.getType() == null ? "" : todo.getType());
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> simplifyRecentRecords(List<AnalysisRecentRecordVO> records) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AnalysisRecentRecordVO record : records.stream().limit(5).toList()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("bizTypeText", record.getBizTypeText());
            item.put("bizNo", record.getBizNo());
            item.put("productName", record.getProductName());
            item.put("locationCode", record.getLocationCode());
            item.put("qtyChange", record.getQtyChange());
            item.put("operateTime", record.getOperateTime() == null ? "" : record.getOperateTime().toString());
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> simplifyStatusDistribution(List<AnalysisNameValueVO> distributions) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AnalysisNameValueVO item : distributions) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", item.getName());
            row.put("value", item.getValue());
            result.add(row);
        }
        return result;
    }

    private List<Map<String, Object>> simplifyTrendPoints(AnalysisOverviewVO overview) {
        List<Map<String, Object>> result = new ArrayList<>();
        overview.getTrendPoints().stream().limit(7).forEach(item -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", item.getDate());
            row.put("inboundQty", safeDecimal(item.getInboundQty()));
            row.put("outboundQty", safeDecimal(item.getOutboundQty()));
            row.put("incomeAmount", safeDecimal(item.getIncomeAmount()));
            row.put("expenseAmount", safeDecimal(item.getExpenseAmount()));
            result.add(row);
        });
        return result;
    }

    private AiAnalysisReportVO parseReport(String responseBody) throws IOException {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode messageNode = root.path("choices").path(0).path("message").path("content");
        if (messageNode.isMissingNode() || !StringUtils.hasText(messageNode.asText())) {
            throw new BusinessException(500, "AI分析返回为空");
        }
        JsonNode reportNode = objectMapper.readTree(extractJsonText(messageNode.asText()));
        return new AiAnalysisReportVO(
            reportNode.path("summary").asText(""),
            reportNode.path("riskLevel").asText("MEDIUM"),
            toStringList(reportNode.path("coreFindings")),
            toStringList(reportNode.path("inventorySuggestions")),
            toStringList(reportNode.path("orderSuggestions")),
            toStringList(reportNode.path("financeSuggestions")),
            toRoleActions(reportNode.path("roleActions")),
            toStringList(reportNode.path("notes")),
            root.path("model").asText(aiProperties.getModel()),
            LocalDateTime.now()
        );
    }

    private String extractJsonText(String content) {
        String cleaned = content.trim();
        if (cleaned.startsWith("```")) {
            int firstLineEnd = cleaned.indexOf('\n');
            if (firstLineEnd > -1) {
                cleaned = cleaned.substring(firstLineEnd + 1);
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
            cleaned = cleaned.trim();
        }
        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return cleaned.substring(start, end + 1);
        }
        return cleaned;
    }

    private List<String> toStringList(JsonNode node) {
        if (!node.isArray()) {
            return Collections.emptyList();
        }
        List<String> list = new ArrayList<>();
        node.forEach(item -> {
            if (StringUtils.hasText(item.asText())) {
                list.add(item.asText());
            }
        });
        return list;
    }

    private List<AiAnalysisRoleActionVO> toRoleActions(JsonNode node) {
        if (!node.isArray()) {
            return Collections.emptyList();
        }
        List<AiAnalysisRoleActionVO> result = new ArrayList<>();
        node.forEach(item -> result.add(new AiAnalysisRoleActionVO(
            item.path("roleName").asText(""),
            toStringList(item.path("actions"))
        )));
        return result;
    }

    private String safeDecimal(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    private String resolveRemoteErrorMessage(String body, int statusCode) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String message = root.path("error").path("message").asText();
            if (StringUtils.hasText(message)) {
                return "AI分析调用失败：" + message;
            }
            message = root.path("message").asText();
            if (StringUtils.hasText(message)) {
                return "AI分析调用失败：" + message;
            }
        } catch (Exception ignored) {
            // ignore
        }
        return "AI分析调用失败，状态码：" + statusCode;
    }

    private String normalizeBaseUrl(String baseUrl) {
        return baseUrl != null && baseUrl.endsWith("/")
            ? baseUrl.substring(0, baseUrl.length() - 1)
            : baseUrl;
    }
}
