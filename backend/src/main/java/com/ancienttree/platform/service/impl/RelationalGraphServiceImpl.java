package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.entity.CaseCause;
import com.ancienttree.platform.entity.CaseEffect;
import com.ancienttree.platform.entity.CaseEnvironment;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.entity.CaseMeasure;
import com.ancienttree.platform.entity.CaseSymptom;
import com.ancienttree.platform.mapper.CaseCauseMapper;
import com.ancienttree.platform.mapper.CaseEffectMapper;
import com.ancienttree.platform.mapper.CaseEnvironmentMapper;
import com.ancienttree.platform.mapper.CaseInfoMapper;
import com.ancienttree.platform.mapper.CaseMeasureMapper;
import com.ancienttree.platform.mapper.CaseSymptomMapper;
import com.ancienttree.platform.service.GraphService;
import com.ancienttree.platform.vo.CaseKnowledgeSearchVO;
import com.ancienttree.platform.vo.GraphVO;
import com.ancienttree.platform.vo.ScoreDetailVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * 基于案例主库的知识图谱降级实现。
 *
 * <p>答辩和本地演示无需安装 Neo4j 也能使用图谱与知识检索；部署 Neo4j 后，
 * 数据同步能力仍可继续使用。</p>
 */
@Service
@Primary
public class RelationalGraphServiceImpl implements GraphService {

    private static final String PUBLIC_STATUS = "reviewed";
    private static final Map<String, String> TYPE_NAMES = Map.of(
            "Case", "案例",
            "TreeSpecies", "树种",
            "Symptom", "症状",
            "Cause", "原因",
            "Measure", "措施",
            "Effect", "效果",
            "EnvironmentFactor", "环境因素"
    );
    private static final Map<String, String> RELATION_NAMES = Map.of(
            "BELONGS_TO_SPECIES", "属于树种",
            "HAS_SYMPTOM", "表现为",
            "CAUSED_BY", "由…导致",
            "HAS_MEASURE", "采用",
            "HAS_EFFECT", "评估为",
            "HAS_ENV_FACTOR", "存在环境因素"
    );

    private final CaseInfoMapper caseInfoMapper;
    private final CaseSymptomMapper symptomMapper;
    private final CaseCauseMapper causeMapper;
    private final CaseMeasureMapper measureMapper;
    private final CaseEffectMapper effectMapper;
    private final CaseEnvironmentMapper environmentMapper;

    public RelationalGraphServiceImpl(CaseInfoMapper caseInfoMapper,
                                      CaseSymptomMapper symptomMapper,
                                      CaseCauseMapper causeMapper,
                                      CaseMeasureMapper measureMapper,
                                      CaseEffectMapper effectMapper,
                                      CaseEnvironmentMapper environmentMapper) {
        this.caseInfoMapper = caseInfoMapper;
        this.symptomMapper = symptomMapper;
        this.causeMapper = causeMapper;
        this.measureMapper = measureMapper;
        this.effectMapper = effectMapper;
        this.environmentMapper = environmentMapper;
    }

    @Override
    public GraphVO getCaseGraph(String caseCode) {
        CaseInfo caseInfo = resolvePublicCase(caseCode);
        if (caseInfo == null) {
            return emptyGraph();
        }
        return buildGraph(List.of(loadBundle(caseInfo)), 1000, null, null);
    }

    @Override
    public GraphVO getGlobalGraph(Integer limit, String keyword, String nodeType) {
        int safeLimit = limit == null ? 300 : Math.max(1, Math.min(limit, 1000));
        List<CaseBundle> bundles = listPublicCases().stream().map(this::loadBundle).toList();
        return buildGraph(bundles, safeLimit, clean(keyword), clean(nodeType));
    }

    @Override
    public CaseKnowledgeSearchVO searchCasesByKnowledge(String keyword,
                                                        String treeSpecies,
                                                        String symptom,
                                                        String cause,
                                                        String environmentFactor,
                                                        String measure,
                                                        String effect,
                                                        Integer limit,
                                                        Double minScore) {
        int safeLimit = limit == null ? 20 : Math.max(1, Math.min(limit, 100));
        double safeMinScore = minScore == null ? 0 : Math.max(0, minScore);
        List<CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO> records = listPublicCases().stream()
                .map(this::loadBundle)
                .map(bundle -> scoreBundle(bundle, keyword, treeSpecies, symptom, cause,
                        environmentFactor, measure, effect))
                .filter(item -> item.getScore() > 0 && item.getScore() >= safeMinScore)
                .sorted(Comparator.comparing(CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO::getScore)
                        .reversed()
                        .thenComparing(CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO::getCaseId))
                .limit(safeLimit)
                .toList();
        return new CaseKnowledgeSearchVO(records.size(), records);
    }

    private GraphVO buildGraph(List<CaseBundle> bundles,
                               int relationLimit,
                               String keyword,
                               String nodeType) {
        Map<String, GraphVO.GraphNodeVO> nodes = new LinkedHashMap<>();
        List<GraphVO.GraphLinkVO> links = new ArrayList<>();
        for (CaseBundle bundle : bundles) {
            if (links.size() >= relationLimit) {
                break;
            }
            String caseId = "Case:" + bundle.info().getCaseId();
            GraphVO.GraphNodeVO caseNode = graphNode(caseId, bundle.info().getCaseName(), "Case",
                    caseProperties(bundle.info()));
            nodes.putIfAbsent(caseId, caseNode);

            addEntity(nodes, links, caseNode, bundle.info().getTreeSpecies(), "TreeSpecies",
                    "BELONGS_TO_SPECIES", relationLimit, Map.of("speciesName", safe(bundle.info().getTreeSpecies())));
            for (CaseSymptom value : bundle.symptoms()) {
                addEntity(nodes, links, caseNode,
                        first(value.getNormalizedName(), value.getSymptomType(), value.getSymptomDesc()),
                        "Symptom", "HAS_SYMPTOM", relationLimit,
                        properties("part", value.getSymptomPart(), "severity", value.getSeverityLevel(),
                                "description", value.getSymptomDesc()));
            }
            for (CaseCause value : bundle.causes()) {
                addEntity(nodes, links, caseNode,
                        first(value.getNormalizedName(), value.getCauseName(), value.getCauseType()),
                        "Cause", "CAUSED_BY", relationLimit,
                        properties("type", value.getCauseType(), "description", value.getCauseDesc()));
            }
            for (CaseMeasure value : bundle.measures()) {
                addEntity(nodes, links, caseNode,
                        first(value.getNormalizedName(), value.getMeasureName(), value.getMeasureType()),
                        "Measure", "HAS_MEASURE", relationLimit,
                        properties("type", value.getMeasureType(), "description", value.getMeasureDesc(),
                                "cycle", value.getExecutionCycle()));
            }
            for (CaseEffect value : bundle.effects()) {
                addEntity(nodes, links, caseNode,
                        first(value.getNormalizedName(), value.getEffectDesc(), value.getEffectType()),
                        "Effect", "HAS_EFFECT", relationLimit,
                        properties("level", value.getEffectLevel(), "description", value.getEffectDesc()));
            }
            for (String factor : environmentFactors(bundle.environment())) {
                addEntity(nodes, links, caseNode, factor, "EnvironmentFactor", "HAS_ENV_FACTOR",
                        relationLimit, Map.of("name", factor));
            }
        }

        if (!StringUtils.hasText(keyword) && !StringUtils.hasText(nodeType)) {
            return new GraphVO(new ArrayList<>(nodes.values()), links);
        }

        Set<String> retained = new LinkedHashSet<>();
        for (GraphVO.GraphNodeVO node : nodes.values()) {
            boolean typeMatch = !StringUtils.hasText(nodeType)
                    || node.getRawType().equalsIgnoreCase(nodeType)
                    || node.getType().equals(nodeType);
            boolean keywordMatch = !StringUtils.hasText(keyword)
                    || contains(node.getName(), keyword)
                    || contains(String.valueOf(node.getProperties()), keyword);
            if (typeMatch && keywordMatch) {
                retained.add(node.getId());
            }
        }
        for (GraphVO.GraphLinkVO link : links) {
            if (retained.contains(link.getSource()) || retained.contains(link.getTarget())) {
                retained.add(link.getSource());
                retained.add(link.getTarget());
            }
        }
        List<GraphVO.GraphNodeVO> filteredNodes = nodes.values().stream()
                .filter(node -> retained.contains(node.getId())).toList();
        List<GraphVO.GraphLinkVO> filteredLinks = links.stream()
                .filter(link -> retained.contains(link.getSource()) && retained.contains(link.getTarget()))
                .toList();
        return new GraphVO(filteredNodes, filteredLinks);
    }

    private CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO scoreBundle(CaseBundle bundle,
                                                                        String keyword,
                                                                        String treeSpecies,
                                                                        String symptom,
                                                                        String cause,
                                                                        String environmentFactor,
                                                                        String measure,
                                                                        String effect) {
        List<CaseKnowledgeSearchVO.MatchedKnowledgeItemVO> matches = new ArrayList<>();
        List<ScoreDetailVO> details = new ArrayList<>();
        double score = 0;

        List<String> speciesCandidates = StringUtils.hasText(bundle.info().getTreeSpecies())
                ? List.of(bundle.info().getTreeSpecies()) : List.of();
        score += matchField(matches, details, treeSpecies, speciesCandidates,
                "treeSpecies", "树种", "TreeSpecies", "BELONGS_TO_SPECIES", 3.0);
        score += matchField(matches, details, symptom, names(bundle.symptoms(),
                        value -> first(value.getNormalizedName(), value.getSymptomType(), value.getSymptomDesc())),
                "symptom", "症状", "Symptom", "HAS_SYMPTOM", 3.0);
        score += matchField(matches, details, cause, names(bundle.causes(),
                        value -> first(value.getNormalizedName(), value.getCauseName(), value.getCauseType())),
                "cause", "衰弱原因", "Cause", "CAUSED_BY", 2.5);
        score += matchField(matches, details, environmentFactor, environmentFactors(bundle.environment()),
                "environmentFactor", "环境因素", "EnvironmentFactor", "HAS_ENV_FACTOR", 2.0);
        score += matchField(matches, details, measure, names(bundle.measures(),
                        value -> first(value.getNormalizedName(), value.getMeasureName(), value.getMeasureType())),
                "measure", "养护措施", "Measure", "HAS_MEASURE", 2.0);
        score += matchField(matches, details, effect, names(bundle.effects(),
                        value -> first(value.getNormalizedName(), value.getEffectDesc(), value.getEffectType())),
                "effect", "治理效果", "Effect", "HAS_EFFECT", 1.5);

        String keywordMatch = findKeywordMatch(keyword, bundle);
        if (keywordMatch != null) {
            score += 1.0;
            matches.add(new CaseKnowledgeSearchVO.MatchedKnowledgeItemVO(
                    "综合关键词", "Case", keywordMatch, 1.0, "综合匹配", "KEYWORD_MATCH"));
            details.add(new ScoreDetailVO("keyword", "综合关键词", keywordMatch, 1.0, "案例及关联知识文本命中"));
        }

        CaseInfo info = bundle.info();
        CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO item = new CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO();
        item.setCaseId(info.getCaseId());
        item.setCaseCode(info.getCaseCode());
        item.setCaseName(info.getCaseName());
        item.setTreeSpecies(info.getTreeSpecies());
        item.setRegion(info.getRegion());
        item.setSiteType(info.getSiteType());
        item.setHealthStatus(info.getHealthStatus());
        item.setEffectLevel(info.getEffectLevel());
        item.setSummary(info.getSummary());
        item.setScore(Math.round(score * 100.0) / 100.0);
        item.setMatchedCount(matches.size());
        item.setMatchedItems(matches);
        item.setScoreDetail(details);
        item.setMatchReason(buildMatchReason(details));
        item.setRecommendedMeasures(names(bundle.measures(),
                value -> first(value.getMeasureName(), value.getNormalizedName(), value.getMeasureType()))
                .stream().distinct().limit(5).toList());
        item.setRelatedEffects(names(bundle.effects(),
                value -> first(value.getEffectDesc(), value.getNormalizedName(), value.getEffectType()))
                .stream().distinct().limit(5).toList());
        return item;
    }

    private double matchField(List<CaseKnowledgeSearchVO.MatchedKnowledgeItemVO> matches,
                              List<ScoreDetailVO> details,
                              String query,
                              List<String> candidates,
                              String fieldCode,
                              String fieldName,
                              String rawType,
                              String relationCode,
                              double weight) {
        if (!StringUtils.hasText(query)) {
            return 0;
        }
        String matched = candidates.stream().filter(value -> queryMatches(query, value)).findFirst().orElse(null);
        if (matched == null) {
            return 0;
        }
        matches.add(new CaseKnowledgeSearchVO.MatchedKnowledgeItemVO(
                TYPE_NAMES.getOrDefault(rawType, rawType), rawType, matched, weight,
                RELATION_NAMES.getOrDefault(relationCode, relationCode), relationCode));
        details.add(new ScoreDetailVO(fieldCode, fieldName, matched, weight, fieldName + "匹配"));
        return weight;
    }

    private void addEntity(Map<String, GraphVO.GraphNodeVO> nodes,
                           List<GraphVO.GraphLinkVO> links,
                           GraphVO.GraphNodeVO caseNode,
                           String name,
                           String rawType,
                           String relationCode,
                           int relationLimit,
                           Map<String, Object> properties) {
        if (!StringUtils.hasText(name) || links.size() >= relationLimit) {
            return;
        }
        String cleanName = name.trim();
        String id = rawType + ":" + cleanName;
        GraphVO.GraphNodeVO entity = nodes.computeIfAbsent(id,
                key -> graphNode(key, cleanName, rawType, properties));
        String relationName = RELATION_NAMES.getOrDefault(relationCode, relationCode);
        GraphVO.GraphLinkVO link = new GraphVO.GraphLinkVO(caseNode.getId(), entity.getId(), relationName, relationCode);
        link.setSourceName(caseNode.getName());
        link.setTargetName(entity.getName());
        link.setTooltipText(caseNode.getName() + " " + relationName + " " + entity.getName());
        links.add(link);
    }

    private GraphVO.GraphNodeVO graphNode(String id, String name, String rawType, Map<String, Object> properties) {
        return new GraphVO.GraphNodeVO(id, name, name,
                TYPE_NAMES.getOrDefault(rawType, rawType), rawType, properties);
    }

    private Map<String, Object> caseProperties(CaseInfo info) {
        return properties(
                "caseId", info.getCaseId(),
                "caseCode", info.getCaseCode(),
                "treeSpecies", info.getTreeSpecies(),
                "region", info.getRegion(),
                "healthStatus", info.getHealthStatus(),
                "summary", info.getSummary());
    }

    private Map<String, Object> properties(Object... values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int index = 0; index + 1 < values.length; index += 2) {
            Object value = values[index + 1];
            if (value != null && (!(value instanceof String text) || StringUtils.hasText(text))) {
                result.put(String.valueOf(values[index]), value);
            }
        }
        return result;
    }

    private CaseBundle loadBundle(CaseInfo info) {
        Long caseId = info.getCaseId();
        return new CaseBundle(
                info,
                symptomMapper.selectList(new LambdaQueryWrapper<CaseSymptom>()
                        .eq(CaseSymptom::getCaseId, caseId).orderByAsc(CaseSymptom::getId)),
                causeMapper.selectList(new LambdaQueryWrapper<CaseCause>()
                        .eq(CaseCause::getCaseId, caseId).orderByAsc(CaseCause::getId)),
                measureMapper.selectList(new LambdaQueryWrapper<CaseMeasure>()
                        .eq(CaseMeasure::getCaseId, caseId).orderByAsc(CaseMeasure::getMeasureOrder)
                        .orderByAsc(CaseMeasure::getId)),
                effectMapper.selectList(new LambdaQueryWrapper<CaseEffect>()
                        .eq(CaseEffect::getCaseId, caseId).orderByAsc(CaseEffect::getId)),
                environmentMapper.selectOne(new LambdaQueryWrapper<CaseEnvironment>()
                        .eq(CaseEnvironment::getCaseId, caseId).last("LIMIT 1"))
        );
    }

    private List<CaseInfo> listPublicCases() {
        return caseInfoMapper.selectList(new LambdaQueryWrapper<CaseInfo>()
                .eq(CaseInfo::getDataStatus, PUBLIC_STATUS)
                .orderByAsc(CaseInfo::getCaseId));
    }

    private CaseInfo resolvePublicCase(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String cleaned = value.trim();
        CaseInfo result = null;
        try {
            result = caseInfoMapper.selectById(Long.parseLong(cleaned));
        } catch (NumberFormatException ignored) {
            // 案例编号不是数字时按 case_code 查询。
        }
        if (result == null) {
            result = caseInfoMapper.selectOne(new LambdaQueryWrapper<CaseInfo>()
                    .eq(CaseInfo::getCaseCode, cleaned).last("LIMIT 1"));
        }
        return result != null && PUBLIC_STATUS.equals(result.getDataStatus()) ? result : null;
    }

    private List<String> environmentFactors(CaseEnvironment environment) {
        if (environment == null) {
            return List.of();
        }
        Set<String> values = new LinkedHashSet<>();
        add(values, environment.getEnvironmentTags());
        add(values, environment.getSoilCondition());
        add(values, environment.getMoistureCondition());
        add(values, environment.getLightCondition());
        add(values, environment.getVentilationCondition());
        add(values, environment.getHumanDisturbance());
        return new ArrayList<>(values);
    }

    private void add(Set<String> values, String value) {
        if (!StringUtils.hasText(value)) {
            return;
        }
        for (String part : value.split("[,，;；、]")) {
            if (StringUtils.hasText(part)) {
                values.add(part.trim());
            }
        }
    }

    private String findKeywordMatch(String query, CaseBundle bundle) {
        if (!StringUtils.hasText(query)) {
            return null;
        }
        List<String> candidates = new ArrayList<>();
        CaseInfo info = bundle.info();
        candidates.add(info.getCaseName());
        candidates.add(info.getCaseCode());
        candidates.add(info.getTreeSpecies());
        candidates.add(info.getSummary());
        candidates.add(info.getDiagnosisDesc());
        candidates.add(info.getRegion());
        candidates.addAll(names(bundle.symptoms(), value -> first(value.getNormalizedName(), value.getSymptomType(), value.getSymptomDesc())));
        candidates.addAll(names(bundle.causes(), value -> first(value.getNormalizedName(), value.getCauseName(), value.getCauseDesc())));
        candidates.addAll(names(bundle.measures(), value -> first(value.getMeasureName(), value.getNormalizedName(), value.getMeasureDesc())));
        candidates.addAll(names(bundle.effects(), value -> first(value.getEffectDesc(), value.getNormalizedName(), value.getEffectType())));
        candidates.addAll(environmentFactors(bundle.environment()));
        return candidates.stream()
                .filter(StringUtils::hasText)
                .filter(candidate -> queryMatches(query, candidate))
                .findFirst()
                .map(candidate -> candidate.length() > 30 ? candidate.substring(0, 30) + "…" : candidate)
                .orElse(null);
    }

    private boolean queryMatches(String query, String text) {
        if (!StringUtils.hasText(query) || !StringUtils.hasText(text)) {
            return false;
        }
        String normalizedQuery = query.toLowerCase(Locale.ROOT).trim();
        String normalizedText = text.toLowerCase(Locale.ROOT).trim();
        if (normalizedText.contains(normalizedQuery) || normalizedQuery.contains(normalizedText)) {
            return true;
        }
        for (String term : normalizedQuery.split("[\\s,，。；;、？！?：:]+")) {
            if (term.length() >= 2 && normalizedText.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private String buildMatchReason(List<ScoreDetailVO> details) {
        if (details.isEmpty()) {
            return "未命中明确知识要素";
        }
        String joined = details.stream().limit(4)
                .map(detail -> detail.getFieldName() + "“" + detail.getMatchedValue() + "”")
                .reduce((left, right) -> left + "、" + right).orElse("");
        return "案例命中" + joined + "，可作为诊断与养护参考。";
    }

    private <T> List<String> names(List<T> values, Function<T, String> mapper) {
        return values.stream().map(mapper).filter(StringUtils::hasText).toList();
    }

    private boolean contains(String value, String keyword) {
        return value != null && keyword != null
                && value.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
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

    private GraphVO emptyGraph() {
        return new GraphVO(new ArrayList<>(), new ArrayList<>());
    }

    private record CaseBundle(CaseInfo info,
                              List<CaseSymptom> symptoms,
                              List<CaseCause> causes,
                              List<CaseMeasure> measures,
                              List<CaseEffect> effects,
                              CaseEnvironment environment) {
    }
}
