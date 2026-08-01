package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.config.SiliconFlowProperties;
import com.ancienttree.platform.dto.AssistExtractRequestDTO;
import com.ancienttree.platform.service.CaseAssistExtractService;
import com.ancienttree.platform.vo.CaseAssistExtractVO;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CaseAssistExtractServiceImpl implements CaseAssistExtractService {

    private static final Logger log = LoggerFactory.getLogger(CaseAssistExtractServiceImpl.class);
    private static final int MAX_TEXT_LENGTH = 12000;
    private static final Duration DEEPSEEK_CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration DEEPSEEK_READ_TIMEOUT = Duration.ofSeconds(180);

    private final SiliconFlowProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public CaseAssistExtractServiceImpl(SiliconFlowProperties properties) {
        this.properties = properties;
        this.restTemplate = new RestTemplate(createDeepSeekRequestFactory());
        this.objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private SimpleClientHttpRequestFactory createDeepSeekRequestFactory() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(DEEPSEEK_CONNECT_TIMEOUT);
        requestFactory.setReadTimeout(DEEPSEEK_READ_TIMEOUT);
        return requestFactory;
    }

    @Override
    public CaseAssistExtractVO extractFromText(AssistExtractRequestDTO request) {
        validateRequest(request);
        checkApiKeyConfigured();

        String sourceType = (request.getSourceType() == null || request.getSourceType().isBlank())
                ? "书籍" : request.getSourceType();

        String userPrompt = buildUserPrompt(request.getText(),
                request.getSourceName(), request.getSourcePage(), sourceType);

        String content = callDeepSeek(userPrompt);
        CaseAssistExtractVO result = parseResponse(content);

        result.setExtractMethod(properties.getModel());
        if (result.getWarnings() == null) {
            result.setWarnings(new ArrayList<>());
        }
        result.getWarnings().add("抽取结果由模型生成，请人工校核后入库");

        if (result.getMainInfo() != null) {
            result.getMainInfo().setRawText(request.getText());
            if (request.getSourceName() != null && !request.getSourceName().isBlank()) {
                result.getMainInfo().setSourceName(request.getSourceName());
            }
            if (request.getSourcePage() != null && !request.getSourcePage().isBlank()) {
                result.getMainInfo().setSourcePage(request.getSourcePage());
            }
            result.getMainInfo().setSourceType(sourceType);
        }

        return result;
    }

    @Override
    public CaseAssistExtractVO extractFromText(String text, String sourceName, String sourcePage, String sourceType) {
        AssistExtractRequestDTO request = new AssistExtractRequestDTO();
        request.setText(text);
        request.setSourceName(sourceName);
        request.setSourcePage(sourcePage);
        request.setSourceType(sourceType);
        return extractFromText(request);
    }

    private void validateRequest(AssistExtractRequestDTO request) {
        if (request.getText() == null || request.getText().isBlank()) {
            throw new BusinessException(400, "请输入案例文本");
        }
        if (request.getText().length() > MAX_TEXT_LENGTH) {
            throw new BusinessException(400, "文本过长，请分段抽取（当前限制" + MAX_TEXT_LENGTH + "字符）");
        }
    }

    private void checkApiKeyConfigured() {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new BusinessException(500, "DeepSeek API Key 未配置");
        }
    }

    private String callDeepSeek(String userPrompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());

        Map<String, Object> body = new HashMap<>();
        body.put("model", properties.getModel());
        body.put("temperature", 0.1);
        body.put("top_p", 0.7);
        body.put("max_tokens", 4096);
        body.put("enable_thinking", false);
        body.put("response_format", Map.of("type", "json_object"));

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", SYSTEM_PROMPT));
        messages.add(Map.of("role", "user", "content", userPrompt));
        body.put("messages", messages);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    properties.getApiUrl(), entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new BusinessException(500, "DeepSeek 服务返回异常，状态码：" + response.getStatusCode().value());
            }

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode choices = root.path("choices");
            if (choices.isEmpty() || choices.get(0).path("message").path("content").isMissingNode()) {
                throw new BusinessException(500, "DeepSeek 返回内容为空，请重试");
            }
            return choices.get(0).path("message").path("content").asText();

        } catch (ResourceAccessException e) {
            log.error("DeepSeek API 请求超时或网络异常", e);
            throw new BusinessException(500, "DeepSeek 请求超时或网络异常，请稍后重试");
        } catch (RestClientResponseException e) {
            log.error("DeepSeek API 返回错误，状态码：{}", e.getStatusCode().value());
            throw new BusinessException(500, "DeepSeek 服务返回错误（" + e.getStatusCode().value() + "），请稍后重试");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用 DeepSeek API 异常", e);
            throw new BusinessException(500, "调用 DeepSeek 服务异常，请稍后重试");
        }
    }

    private CaseAssistExtractVO parseResponse(String content) {
        try {
            String json = cleanJsonContent(content);
            return objectMapper.readValue(json, CaseAssistExtractVO.class);
        } catch (Exception e) {
            log.error("DeepSeek 返回 JSON 解析失败，原始内容长度：{}", content.length());
            throw new BusinessException(500, "模型返回格式解析失败，请重试或缩短文本");
        }
    }

    private String cleanJsonContent(String content) {
        if (content == null) return "{}";
        String trimmed = content.trim();
        if (trimmed.startsWith("```json")) {
            trimmed = trimmed.substring(7);
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.substring(3);
        }
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length() - 3);
        }
        return trimmed.trim();
    }

    private String buildUserPrompt(String text, String sourceName, String sourcePage, String sourceType) {
        return """
请从以下案例原文中抽取结构化候选字段，输出严格 JSON。

来源信息：
- 来源类型：%s
- 来源名称：%s
- 来源页码：%s

输出 JSON 结构要求（字段名必须与以下完全一致）：
{
  "mainInfo": {
    "caseCode": "案例编号（原文无则空字符串）",
    "caseName": "案例名称（根据原文概括）",
    "treeSpecies": "树种名称",
    "treeVariety": "树木品种",
    "treeCategory": "树木类别（如落叶乔木、常绿乔木等）",
    "region": "所在地区",
    "specificLocation": "具体位置",
    "siteType": "立地类型（如道路、公园、庭院等）",
    "sourceType": "来源类型",
    "sourceName": "来源名称",
    "sourcePage": "来源页码",
    "healthStatus": "健康状态",
    "weaknessLevel": "衰弱等级（0正常/1轻度/2中度/3重度/4濒危，不确定填null）",
    "weaknessLevelBasis": "衰弱等级依据",
    "effectLevel": "效果等级",
    "observationPeriod": "观察周期",
    "dataStatus": "",
    "summary": "案例摘要",
    "diagnosisDesc": "诊断描述",
    "effectDesc": "效果描述",
    "rawText": ""
  },
  "treeProfile": {
    "treeAge": "树龄",
    "plantingTime": "栽植时间",
    "treeHeight": "树高",
    "dbh": "胸径",
    "groundDiameter": "地径",
    "crownWidth": "冠幅",
    "growthStatus": "生长势",
    "preservationGrade": "保护等级",
    "growthStatusBasis": "生长势依据",
    "remark": "备注"
  },
  "environment": {
    "siteCondition": "立地条件",
    "soilCondition": "土壤条件",
    "moistureCondition": "水分条件",
    "lightCondition": "光照条件",
    "ventilationCondition": "通风条件",
    "temperatureCondition": "温度条件",
    "humanDisturbance": "人为干扰",
    "environmentTags": "生境标签（逗号分隔）",
    "surroundingDesc": "周边环境描述",
    "environmentDiagnosis": "生境诊断"
  },
  "symptoms": [
    {
      "symptomPart": "症状部位",
      "symptomType": "症状类型",
      "symptomDesc": "症状描述",
      "severityLevel": "严重程度",
      "symptomStage": "症状阶段",
      "isPrimarySymptom": "是否主要症状（1是/0否/null不确定）",
      "normalizedName": "标准化名称",
      "symptomBasis": "判定依据（原文短句）"
    }
  ],
  "causes": [
    {
      "causeType": "原因类型",
      "causeName": "原因名称",
      "causeDesc": "原因描述",
      "isPrimary": "是否主要原因（1是/0否/null不确定）",
      "evidenceDesc": "证据描述",
      "normalizedName": "标准化名称",
      "causeBasis": "判定依据（原文短句）"
    }
  ],
  "measures": [
    {
      "measureType": "措施类型",
      "measureName": "措施名称",
      "targetPart": "目标部位",
      "measureDesc": "措施描述",
      "measurePurpose": "措施目的",
      "executionTime": "执行时间",
      "executionCycle": "执行周期",
      "measureOrder": "措施顺序（数字或null）",
      "normalizedName": "标准化名称",
      "measureBasis": "判定依据（原文短句）"
    }
  ],
  "effects": [
    {
      "effectType": "效果类型",
      "effectDesc": "效果描述",
      "effectLevel": "效果等级",
      "observationTime": "观察时间",
      "evaluationBasis": "评估依据",
      "normalizedName": "标准化名称",
      "effectBasis": "判定依据（原文短句）"
    }
  ],
  "images": [
    {
      "imagePath": "",
      "imageTitle": "图片标题",
      "imageDesc": "图片描述",
      "imageType": "图片类型（生境图/症状图/措施图/效果图/其他）",
      "imageSourceType": "图片来源类型",
      "relatedPart": "关联部位",
      "relatedStage": "关联阶段（诊断前/实施中/复壮后/治理前/治理中/治理后/其他）",
      "relatedEntityType": "关联实体类型（Symptom/Cause/Measure/Effect/EnvironmentFactor/TreePart/Case）",
      "relatedEntityName": "关联实体名称",
      "sourcePage": "来源页码",
      "sortOrder": "排序序号（数字或null）",
      "imageBasis": "判定依据（原文短句）"
    }
  ],
  "warnings": ["不确定或推断的信息说明"]
}

字段规则：
- weaknessLevel 只能为 0、1、2、3、4 或 null
- imageType 可填：生境图、症状图、措施图、效果图、其他
- relatedStage 可填：诊断前、实施中、复壮后、治理前、治理中、治理后、其他
- relatedEntityType 可填：Symptom、Cause、Measure、Effect、EnvironmentFactor、TreePart、Case
- isPrimarySymptom、isPrimary 可填 1、0 或 null
- imagePath 必须为空字符串
- rawText 留空（系统自动填充）
- 每类子表候选项最多 5 条

案例原文：
%s""".formatted(sourceType,
                sourceName != null ? sourceName : "",
                sourcePage != null ? sourcePage : "",
                text);
    }

    private static final String SYSTEM_PROMPT = """
你是一名名木古树养护救治案例信息整理助手，任务是从案例原文中抽取可供人工校核的结构化候选字段。
请严格遵守以下规则：
1. 只能依据原文抽取，不得根据常识补全原文未出现的信息。
2. 不确定的字段填写空字符串或空数组，不要编造。
3. 输出必须是严格 JSON，不要输出 Markdown，不要使用代码块。
4. 抽取结果仅作为候选信息，不直接入库，后续需要管理员人工校核。
5. 保留原文中的专业表述，避免过度改写。
6. 每类候选项最多提取 5 条，优先选择原文中表达明确、适合入库的内容。
7. 如字段存在推断或不确定性，请写入 warnings，不要写入正式字段。""";
}
