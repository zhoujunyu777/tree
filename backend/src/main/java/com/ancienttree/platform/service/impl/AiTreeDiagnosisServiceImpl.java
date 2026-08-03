package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.config.SiliconFlowProperties;
import com.ancienttree.platform.service.AiTreeDiagnosisService;
import com.ancienttree.platform.service.GraphService;
import com.ancienttree.platform.vo.AiDiagnosisVO;
import com.ancienttree.platform.vo.CaseKnowledgeSearchVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class AiTreeDiagnosisServiceImpl implements AiTreeDiagnosisService {

    private static final Logger log = LoggerFactory.getLogger(AiTreeDiagnosisServiceImpl.class);
    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;

    private final SiliconFlowProperties properties;
    private final GraphService graphService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AiTreeDiagnosisServiceImpl(SiliconFlowProperties properties,
                                      GraphService graphService,
                                      RestTemplate restTemplate,
                                      ObjectMapper objectMapper) {
        this.properties = properties;
        this.graphService = graphService;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiDiagnosisVO diagnose(MultipartFile image,
                                  String treeSpecies,
                                  String symptoms,
                                  String location,
                                  String notes) {
        validateInput(image, symptoms, notes);
        AiDiagnosisVO result;
        if (isAiAvailable() && image != null && !image.isEmpty()) {
            try {
                result = callVisionModel(image, treeSpecies, symptoms, location, notes);
                result.setAnalysisMode("AI_VISION");
                result.setModel(properties.getVisionModel());
            } catch (RuntimeException | IOException exception) {
                if (!properties.isDiagnosisFallbackEnabled()) {
                    throw new BusinessException(502, "多模态模型调用失败：" + summarize(exception));
                }
                log.warn("多模态模型调用失败，切换为案例规则分析: {}", summarize(exception));
                result = buildRuleDiagnosis(treeSpecies, symptoms, location, notes);
                result.getWarnings().add("外部多模态模型暂不可用，本次已自动切换为案例规则分析");
            }
        } else {
            result = buildRuleDiagnosis(treeSpecies, symptoms, location, notes);
            if (image != null && !image.isEmpty() && !isAiAvailable()) {
                result.getWarnings().add("未配置 SILICONFLOW_API_KEY，图片内容未被模型解析；当前结论依据文字症状和案例规则生成");
            }
        }

        result.setAnalysisId(UUID.randomUUID().toString());
        result.setImageName(image == null ? null : image.getOriginalFilename());
        result.setTreeSpecies(first(treeSpecies, result.getTreeSpecies(), "未知树种"));
        result.setReferenceCases(findReferenceCases(treeSpecies, symptoms, notes));
        result.setDisclaimer("AI 结果为辅助筛查，不替代林业、植保或结构安全专业鉴定；用药和重大修复措施须经现场复核。");
        result.setAnalyzedAt(LocalDateTime.now());
        return result;
    }

    @Override
    public Map<String, Object> status() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("aiConfigured", isAiAvailable());
        status.put("visionModel", properties.getVisionModel());
        status.put("fallbackEnabled", properties.isDiagnosisFallbackEnabled());
        status.put("availableMode", isAiAvailable() ? "AI_VISION" : "RULE_FALLBACK");
        return status;
    }

    private AiDiagnosisVO callVisionModel(MultipartFile image,
                                          String treeSpecies,
                                          String symptoms,
                                          String location,
                                          String notes) throws IOException {
        String contentType = StringUtils.hasText(image.getContentType())
                ? image.getContentType() : MediaType.IMAGE_JPEG_VALUE;
        String dataUrl = "data:" + contentType + ";base64," +
                Base64.getEncoder().encodeToString(image.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());

        List<Map<String, Object>> userContent = List.of(
                Map.of("type", "text", "text", buildVisionPrompt(treeSpecies, symptoms, location, notes)),
                Map.of("type", "image_url", "image_url", Map.of("url", dataUrl))
        );
        List<Map<String, Object>> messages = List.of(
                Map.of("role", "system", "content", "你是名木古树健康巡查助手。只输出严格JSON，不要输出Markdown；不能确定时降低置信度并提示现场复核。"),
                Map.of("role", "user", "content", userContent)
        );
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.getVisionModel());
        body.put("temperature", 0.1);
        body.put("max_tokens", 1800);
        body.put("messages", messages);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    properties.getApiUrl(), new HttpEntity<>(body, headers), String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            String content = root.path("choices").path(0).path("message").path("content").asText();
            if (!StringUtils.hasText(content)) {
                throw new BusinessException(502, "模型未返回诊断内容");
            }
            return parseModelResult(stripCodeFence(content));
        } catch (RestClientResponseException exception) {
            throw new BusinessException(502, "模型接口返回 " + exception.getStatusCode().value());
        }
    }

    private AiDiagnosisVO parseModelResult(String content) throws IOException {
        JsonNode root = objectMapper.readTree(content);
        AiDiagnosisVO result = new AiDiagnosisVO();
        result.setTreeSpecies(text(root, "treeSpecies", "未知树种"));
        result.setHealthScore(clamp(root.path("healthScore").asInt(60), 0, 100));
        result.setHealthLevel(text(root, "healthLevel", healthLevel(result.getHealthScore())));
        result.setRiskLevel(text(root, "riskLevel", riskLevel(result.getHealthScore())));
        result.setSummary(text(root, "summary", "模型已完成图像与文本联合分析，请结合现场巡查复核。"));

        List<AiDiagnosisVO.ProblemCandidateVO> problems = new ArrayList<>();
        for (JsonNode item : root.path("likelyProblems")) {
            problems.add(new AiDiagnosisVO.ProblemCandidateVO(
                    text(item, "name", "待进一步鉴定"),
                    clamp(item.path("confidence").asInt(50), 0, 100),
                    text(item, "evidence", "依据图像可见特征初步判断")));
        }
        result.setLikelyProblems(problems.isEmpty()
                ? List.of(new AiDiagnosisVO.ProblemCandidateVO("待现场鉴定", 40, "图像特征不足")) : problems);

        List<AiDiagnosisVO.MaintenanceActionVO> actions = new ArrayList<>();
        for (JsonNode item : root.path("maintenancePlan")) {
            actions.add(new AiDiagnosisVO.MaintenanceActionVO(
                    text(item, "priority", "中"), text(item, "action", "补充现场检查"),
                    text(item, "purpose", "确认风险来源"), text(item, "timing", "尽快")));
        }
        result.setMaintenancePlan(actions.isEmpty() ? defaultActions() : actions);
        result.setInspectionChecklist(readTextList(root.path("inspectionChecklist"),
                List.of("拍摄树冠、枝干和根际多角度照片", "记录土壤水分与病虫痕迹", "建立本次健康分数基线")));
        result.setWarnings(readTextList(root.path("warnings"), new ArrayList<>()));
        return result;
    }

    private AiDiagnosisVO buildRuleDiagnosis(String treeSpecies,
                                             String symptoms,
                                             String location,
                                             String notes) {
        String input = String.join(" ", safe(treeSpecies), safe(symptoms), safe(location), safe(notes))
                .toLowerCase(Locale.ROOT);
        List<AiDiagnosisVO.ProblemCandidateVO> problems = new ArrayList<>();
        List<AiDiagnosisVO.MaintenanceActionVO> actions = new ArrayList<>();
        int score = 88;

        if (hasAny(input, "虫", "蛀", "孔", "白蚁", "介壳", "巢螟", "虫粪")) {
            problems.add(new AiDiagnosisVO.ProblemCandidateVO("病虫害风险", 78, "症状描述包含虫害或蛀食特征"));
            actions.add(new AiDiagnosisVO.MaintenanceActionVO("高", "开展虫体、虫孔和虫粪采样鉴定", "明确虫种后精准防治", "24小时内"));
            score -= 18;
        }
        if (hasAny(input, "黄叶", "叶黄", "枯叶", "落叶", "枝叶稀疏", "枯梢", "萎蔫")) {
            problems.add(new AiDiagnosisVO.ProblemCandidateVO("树势衰弱或根系胁迫", 74, "存在叶色、叶量或枝梢异常描述"));
            actions.add(new AiDiagnosisVO.MaintenanceActionVO("高", "检查根际含水量、根系活力和土壤通气性", "区分水分、根系和营养胁迫", "3日内"));
            score -= 16;
        }
        if (hasAny(input, "板结", "硬化", "积水", "干旱", "土壤", "踩踏", "树池")) {
            problems.add(new AiDiagnosisVO.ProblemCandidateVO("生境与土壤胁迫", 82, "描述中出现土壤或根际环境异常"));
            actions.add(new AiDiagnosisVO.MaintenanceActionVO("中", "检测土壤容重、含水量与排水状况", "制定松土、覆盖或排水方案", "1周内"));
            score -= 14;
        }
        if (hasAny(input, "开裂", "劈裂", "空洞", "腐朽", "倾斜", "断枝")) {
            problems.add(new AiDiagnosisVO.ProblemCandidateVO("树体结构安全风险", 86, "描述中出现开裂、腐朽或力学损伤特征"));
            actions.add(new AiDiagnosisVO.MaintenanceActionVO("紧急", "设置安全隔离并进行树体结构评估", "防止枝干失稳造成次生风险", "立即"));
            score -= 24;
        }
        if (problems.isEmpty()) {
            problems.add(new AiDiagnosisVO.ProblemCandidateVO("需补充现场信息", 45, "当前文字症状不足以形成明确判断"));
            actions.addAll(defaultActions());
            score = 72;
        }

        score = clamp(score, 20, 95);
        AiDiagnosisVO result = new AiDiagnosisVO();
        result.setAnalysisMode("RULE_FALLBACK");
        result.setModel("案例规则引擎");
        result.setTreeSpecies(first(treeSpecies, "未知树种"));
        result.setHealthScore(score);
        result.setHealthLevel(healthLevel(score));
        result.setRiskLevel(riskLevel(score));
        result.setSummary("根据已填写的树种、症状和环境信息完成初筛，当前健康评分为 " + score
                + " 分，风险等级为“" + result.getRiskLevel() + "”。建议按优先级完成现场复核并建立巡查记录。");
        result.setLikelyProblems(problems);
        result.setMaintenancePlan(actions.stream().limit(6).toList());
        result.setInspectionChecklist(List.of(
                "拍摄树木全景、树冠、主干、叶片正反面与根际照片",
                "记录近期降雨、灌溉、施工踩踏和极端天气",
                "检查虫孔、虫粪、菌丝、腐朽和异常气味",
                "测量土壤含水量并记录0—100健康分数",
                "高风险情况安排林业或植保人员现场复核"
        ));
        result.setWarnings(new ArrayList<>());
        return result;
    }

    private List<AiDiagnosisVO.ReferenceCaseVO> findReferenceCases(String treeSpecies,
                                                                   String symptoms,
                                                                   String notes) {
        CaseKnowledgeSearchVO search = graphService.searchCasesByKnowledge(
                String.join(" ", safe(symptoms), safe(notes)), treeSpecies, symptoms,
                null, null, null, null, 3, 0.0);
        if (search.getRecords() == null) {
            return List.of();
        }
        return search.getRecords().stream()
                .map(item -> new AiDiagnosisVO.ReferenceCaseVO(
                        item.getCaseId(), item.getCaseCode(), item.getCaseName(), item.getTreeSpecies(),
                        item.getScore(), item.getMatchReason()))
                .toList();
    }

    private void validateInput(MultipartFile image, String symptoms, String notes) {
        boolean hasImage = image != null && !image.isEmpty();
        if (!hasImage && !StringUtils.hasText(symptoms) && !StringUtils.hasText(notes)) {
            throw new BusinessException(400, "请上传树木图片或填写症状描述");
        }
        if (!hasImage) {
            return;
        }
        if (image.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(400, "图片不能超过10MB");
        }
        String contentType = image.getContentType();
        if (StringUtils.hasText(contentType) && !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BusinessException(400, "仅支持图片文件");
        }
    }

    private String buildVisionPrompt(String treeSpecies, String symptoms, String location, String notes) {
        return """
                请分析上传的树木图片，并结合现场文字生成名木古树健康初筛结果。
                树种：%s
                症状：%s
                地点/生境：%s
                补充说明：%s

                只返回以下JSON结构：
                {"treeSpecies":"识别或输入的树种","healthScore":0到100整数,"healthLevel":"健康/亚健康/衰弱/濒危",
                "riskLevel":"低/中/高/紧急","summary":"结论摘要",
                "likelyProblems":[{"name":"候选问题","confidence":0到100整数,"evidence":"可见依据"}],
                "maintenancePlan":[{"priority":"紧急/高/中/低","action":"措施","purpose":"目的","timing":"时限"}],
                "inspectionChecklist":["现场复核项"],"warnings":["不确定性"]}
                不要仅凭图片给出确定病名或具体药量。
                """.formatted(safe(treeSpecies), safe(symptoms), safe(location), safe(notes));
    }

    private List<AiDiagnosisVO.MaintenanceActionVO> defaultActions() {
        return List.of(
                new AiDiagnosisVO.MaintenanceActionVO("高", "补充多角度清晰照片和现场症状记录", "提高诊断依据完整性", "尽快"),
                new AiDiagnosisVO.MaintenanceActionVO("中", "检查土壤水分、排水与根际通气", "排除常见生境胁迫", "3日内"),
                new AiDiagnosisVO.MaintenanceActionVO("中", "建立健康评分并安排复查", "形成可追踪养护闭环", "1周内")
        );
    }

    private List<String> readTextList(JsonNode node, List<String> defaults) {
        if (!node.isArray()) {
            return defaults;
        }
        List<String> values = new ArrayList<>();
        node.forEach(item -> {
            if (StringUtils.hasText(item.asText())) {
                values.add(item.asText());
            }
        });
        return values.isEmpty() ? defaults : values;
    }

    private String text(JsonNode node, String field, String defaultValue) {
        String value = node.path(field).asText();
        return StringUtils.hasText(value) ? value : defaultValue;
    }

    private String stripCodeFence(String value) {
        String cleaned = value.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "");
            cleaned = cleaned.replaceFirst("\\s*```$", "");
        }
        return cleaned;
    }

    private boolean isAiAvailable() {
        return StringUtils.hasText(properties.getApiKey())
                && StringUtils.hasText(properties.getApiUrl())
                && StringUtils.hasText(properties.getVisionModel());
    }

    private boolean hasAny(String value, String... keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String healthLevel(int score) {
        if (score >= 85) return "健康";
        if (score >= 70) return "亚健康";
        if (score >= 45) return "衰弱";
        return "濒危";
    }

    private String riskLevel(int score) {
        if (score >= 85) return "低";
        if (score >= 65) return "中";
        if (score >= 40) return "高";
        return "紧急";
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private String first(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return "";
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String summarize(Exception exception) {
        String message = exception.getMessage();
        return StringUtils.hasText(message) ? message : exception.getClass().getSimpleName();
    }
}
