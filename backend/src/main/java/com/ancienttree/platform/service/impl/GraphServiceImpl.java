package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.common.ResultCode;
import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.mapper.CaseInfoMapper;
import com.ancienttree.platform.service.GraphService;
import com.ancienttree.platform.vo.CaseKnowledgeSearchVO;
import com.ancienttree.platform.vo.GraphVO;
import com.ancienttree.platform.vo.ScoreDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.types.Node;
import org.neo4j.driver.types.Relationship;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 单案例图谱服务实现。
 */
@Slf4j
@Service
@ConditionalOnBean(Neo4jClient.class)
public class GraphServiceImpl implements GraphService {

    private static final String CASE_NODE_CYPHER = """
            MATCH (c:Case {case_code: $caseCode})
            RETURN c
            """;

    private static final String DIRECT_RELATED_CYPHER = """
            MATCH (c:Case {case_code: $caseCode})-[r]-(n)
            WHERE any(label IN labels(n) WHERE label IN ['TreeSpecies', 'Symptom', 'Cause', 'Measure', 'Effect', 'EnvironmentFactor'])
            RETURN r, n
            """;

    private static final String CASE_IMAGES_CYPHER = """
            MATCH (img:Image)-[r:BELONGS_TO_CASE]->(c:Case {case_code: $caseCode})
            RETURN img, r
            """;

    private static final String TREE_PART_REL_CYPHER = """
            MATCH (x)-[r:OCCURS_IN|ACTS_ON]->(p:TreePart)
            WHERE id(x) IN $scopeNodeIds
            RETURN x, r, p
            """;

    private static final String INTERNAL_SEMANTIC_REL_CYPHER = """
            MATCH (a)-[r:LEADS_TO|INDUCES|TARGETS|IMPROVES|DESCRIBES]-(b)
            WHERE id(a) IN $scopeNodeIds AND id(b) IN $scopeNodeIds
            RETURN a, r, b
            """;

    private static final Map<String, String> NODE_TYPE_NAME_MAP = Map.ofEntries(
            Map.entry("Case", "案例"),
            Map.entry("TreeSpecies", "树种"),
            Map.entry("Symptom", "症状"),
            Map.entry("Cause", "原因"),
            Map.entry("Measure", "措施"),
            Map.entry("Effect", "效果"),
            Map.entry("EnvironmentFactor", "环境因素"),
            Map.entry("TreePart", "作用部位"),
            Map.entry("Image", "图片")
    );

    private static final Map<String, String> RELATION_TYPE_NAME_MAP = Map.ofEntries(
            Map.entry("BELONGS_TO_SPECIES", "属于树种"),
            Map.entry("HAS_SYMPTOM", "表现为"),
            Map.entry("CAUSED_BY", "由…导致"),
            Map.entry("HAS_ENV_FACTOR", "存在环境因素"),
            Map.entry("HAS_MEASURE", "采用"),
            Map.entry("HAS_EFFECT", "评估为"),
            Map.entry("LEADS_TO", "导致"),
            Map.entry("INDUCES", "诱发"),
            Map.entry("TARGETS", "针对"),
            Map.entry("IMPROVES", "改善"),
            Map.entry("OCCURS_IN", "发生于"),
            Map.entry("ACTS_ON", "作用于"),
            Map.entry("DESCRIBES", "描述"),
            Map.entry("BELONGS_TO_CASE", "属于案例")
    );

    private static final Set<String> SUPPORTED_NODE_LABELS = NODE_TYPE_NAME_MAP.keySet();

    private static final Set<String> SUPPORTED_RELATION_TYPES = RELATION_TYPE_NAME_MAP.keySet();

    private static final String GLOBAL_GRAPH_CYPHER = """
            MATCH (n)-[r]-(m)
            WHERE any(label IN labels(n) WHERE label IN $supportedLabels)
              AND any(label IN labels(m) WHERE label IN $supportedLabels)
              AND type(r) IN $supportedRelations
              AND ($nodeType = '' OR $nodeType IN labels(n))
              AND ($keyword = '' OR (
                    toLower(toString(coalesce(n.nameCn, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.case_name, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.case_code, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.image_title, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.image_path, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.summary, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.name, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.species_name, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.symptom_name, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.cause_name, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.measure_name, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.effect_name, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.env_name, ''))) CONTAINS $keyword OR
                    toLower(toString(coalesce(n.part_name, ''))) CONTAINS $keyword
              ))
            RETURN n, r, m
            LIMIT $limit
            """;

    private static final String KNOWLEDGE_SEARCH_CYPHER = """
            MATCH (c:Case)
            OPTIONAL MATCH (c)-[:BELONGS_TO_SPECIES]->(species:TreeSpecies)
            OPTIONAL MATCH (c)-[:HAS_SYMPTOM]->(symptom:Symptom)
            OPTIONAL MATCH (c)-[:CAUSED_BY]->(cause:Cause)
            OPTIONAL MATCH (c)-[:HAS_ENV_FACTOR]->(env:EnvironmentFactor)
            OPTIONAL MATCH (c)-[:HAS_MEASURE]->(measure:Measure)
            OPTIONAL MATCH (c)-[:HAS_EFFECT]->(effect:Effect)
            RETURN c,
                   collect(DISTINCT species) AS speciesList,
                   collect(DISTINCT symptom) AS symptomList,
                   collect(DISTINCT cause) AS causeList,
                   collect(DISTINCT env) AS envList,
                   collect(DISTINCT measure) AS measureList,
                   collect(DISTINCT effect) AS effectList
            """;

    // 启发式规则评分：按领域检索重要性给各类条件加权，用于原型系统中的排序和可解释展示。
    // Heuristic rule weights based on domain search importance, not a trained ranking model.
    private static final double TREE_SPECIES_WEIGHT = 3.0;

    private static final double SYMPTOM_WEIGHT = 3.0;

    private static final double CAUSE_WEIGHT = 2.5;

    private static final double ENVIRONMENT_FACTOR_WEIGHT = 2.0;

    private static final double MEASURE_WEIGHT = 2.0;

    private static final double EFFECT_WEIGHT = 1.5;

    private static final double KEYWORD_WEIGHT = 1.0;

    private static final String PUBLIC_DATA_STATUS = "reviewed";

    private final Neo4jClient neo4jClient;

    private final CaseInfoMapper caseInfoMapper;

    public GraphServiceImpl(Neo4jClient neo4jClient, CaseInfoMapper caseInfoMapper) {
        this.neo4jClient = neo4jClient;
        this.caseInfoMapper = caseInfoMapper;
    }

    @Override
    public GraphVO getCaseGraph(String caseCode) {
        String resolvedCaseCode = resolvePublicCaseCode(caseCode);
        if (resolvedCaseCode == null) {
            return new GraphVO(new ArrayList<>(), new ArrayList<>());
        }
        Node caseNode = neo4jClient.query(CASE_NODE_CYPHER)
                .bind(resolvedCaseCode).to("caseCode")
                .fetchAs(Node.class)
                .mappedBy((typeSystem, value) -> value.get("c").asNode())
                .one()
                .orElse(null);
        if (caseNode == null) {
            log.warn("案例 {} 暂未同步图谱", resolvedCaseCode);
            return new GraphVO(new ArrayList<>(), new ArrayList<>());
        }

        Map<String, GraphVO.GraphNodeVO> nodeMap = new LinkedHashMap<>();
        List<Relationship> relationships = new ArrayList<>();
        Set<String> currentCaseImageNodeIds = new LinkedHashSet<>();

        addNode(nodeMap, caseNode);
        fetchDirectRelated(resolvedCaseCode, nodeMap, relationships);
        fetchCaseImages(resolvedCaseCode, nodeMap, relationships, currentCaseImageNodeIds);
        fetchTreeParts(nodeMap, relationships, resolvedCaseCode, currentCaseImageNodeIds);
        fetchInternalSemanticRelations(nodeMap, relationships, resolvedCaseCode, currentCaseImageNodeIds);

        List<GraphVO.GraphLinkVO> links = buildLinks(relationships, nodeMap);
        if (links.isEmpty()) {
            log.warn("案例 {} 查询到节点但未命中关系数据", caseCode);
        }
        return new GraphVO(new ArrayList<>(nodeMap.values()), links);
    }

    @Override
    public GraphVO getGlobalGraph(Integer limit, String keyword, String nodeType) {
        int safeLimit = normalizeLimit(limit);
        String normalizedKeyword = normalizeKeyword(keyword);
        String normalizedNodeType = normalizeNodeType(nodeType);
        if (normalizedNodeType != null && !SUPPORTED_NODE_LABELS.contains(normalizedNodeType)) {
            return new GraphVO(new ArrayList<>(), new ArrayList<>());
        }

        Map<String, GraphVO.GraphNodeVO> nodeMap = new LinkedHashMap<>();
        List<Relationship> relationships = new ArrayList<>();
        neo4jClient.query(GLOBAL_GRAPH_CYPHER)
                .bind(new ArrayList<>(SUPPORTED_NODE_LABELS)).to("supportedLabels")
                .bind(new ArrayList<>(SUPPORTED_RELATION_TYPES)).to("supportedRelations")
                .bind(normalizedNodeType == null ? "" : normalizedNodeType).to("nodeType")
                .bind(normalizedKeyword == null ? "" : normalizedKeyword).to("keyword")
                .bind(safeLimit).to("limit")
                .fetchAs(TripleRecord.class)
                .mappedBy((typeSystem, value) -> new TripleRecord(value.get("n").asNode(), value.get("r").asRelationship(), value.get("m").asNode()))
                .all()
                .forEach(record -> {
                    if (isSupportedNode(record.source()) && isSupportedNode(record.target())) {
                        addNode(nodeMap, record.source());
                        addNode(nodeMap, record.target());
                        relationships.add(record.relationship());
                    }
                });

        return new GraphVO(new ArrayList<>(nodeMap.values()), buildLinks(relationships, nodeMap));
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
        KnowledgeSearchCriteria criteria = new KnowledgeSearchCriteria(
                normalizeKeyword(keyword), normalizeKeyword(treeSpecies), normalizeKeyword(symptom),
                normalizeKeyword(cause), normalizeKeyword(environmentFactor), normalizeKeyword(measure),
                normalizeKeyword(effect), normalizeSearchLimit(limit), normalizeMinScore(minScore)
        );
        if (!criteria.hasAnyCondition()) {
            return new CaseKnowledgeSearchVO(0, new ArrayList<>());
        }

        List<CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO> records = neo4jClient.query(KNOWLEDGE_SEARCH_CYPHER)
                .fetchAs(CaseKnowledgeRecord.class)
                .mappedBy((typeSystem, value) -> new CaseKnowledgeRecord(
                        value.get("c").asNode(),
                        value.get("speciesList").asList(item -> item.asNode()),
                        value.get("symptomList").asList(item -> item.asNode()),
                        value.get("causeList").asList(item -> item.asNode()),
                        value.get("envList").asList(item -> item.asNode()),
                        value.get("measureList").asList(item -> item.asNode()),
                        value.get("effectList").asList(item -> item.asNode())
                ))
                .all()
                .stream()
                .map(record -> buildSearchItem(record, criteria))
                .filter(Objects::nonNull)
                .filter(item -> item.getScore() >= criteria.minScore())
                .sorted(this::compareSearchItem)
                .limit(criteria.limit())
                .toList();
        return new CaseKnowledgeSearchVO(records.size(), records);
    }

    private CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO buildSearchItem(CaseKnowledgeRecord record, KnowledgeSearchCriteria criteria) {
        Map<String, Object> caseProperties = new LinkedHashMap<>(record.caseNode().asMap());
        List<CaseKnowledgeSearchVO.MatchedKnowledgeItemVO> matchedItems = new ArrayList<>();
        List<ScoreDetailVO> scoreDetail = new ArrayList<>();
        addScoreDetail(scoreDetail, "treeSpecies", "树种", matchKnowledgeEntities(matchedItems, criteria.treeSpecies(), record.speciesList(), "TreeSpecies", TREE_SPECIES_WEIGHT, "BELONGS_TO_SPECIES", List.of("nameCn", "species_name", "name")), TREE_SPECIES_WEIGHT, "树种匹配");
        addScoreDetail(scoreDetail, "symptom", "症状", matchKnowledgeEntities(matchedItems, criteria.symptom(), record.symptomList(), "Symptom", SYMPTOM_WEIGHT, "HAS_SYMPTOM", List.of("nameCn", "symptom_type", "symptom_name", "normalized_name", "name")), SYMPTOM_WEIGHT, "症状匹配");
        addScoreDetail(scoreDetail, "cause", "衰弱原因", matchKnowledgeEntities(matchedItems, criteria.cause(), record.causeList(), "Cause", CAUSE_WEIGHT, "CAUSED_BY", List.of("nameCn", "cause_name", "cause_type", "normalized_name", "name")), CAUSE_WEIGHT, "衰弱原因匹配");
        addScoreDetail(scoreDetail, "environmentFactor", "环境因素", matchKnowledgeEntities(matchedItems, criteria.environmentFactor(), record.envList(), "EnvironmentFactor", ENVIRONMENT_FACTOR_WEIGHT, "HAS_ENV_FACTOR", List.of("nameCn", "env_name", "factor_name", "name")), ENVIRONMENT_FACTOR_WEIGHT, "环境因素匹配");
        addScoreDetail(scoreDetail, "measure", "养护措施", matchKnowledgeEntities(matchedItems, criteria.measure(), record.measureList(), "Measure", MEASURE_WEIGHT, "HAS_MEASURE", List.of("nameCn", "measure_name", "measure_type", "name")), MEASURE_WEIGHT, "养护措施匹配");
        addScoreDetail(scoreDetail, "effect", "治理效果", matchKnowledgeEntities(matchedItems, criteria.effect(), record.effectList(), "Effect", EFFECT_WEIGHT, "HAS_EFFECT", List.of("nameCn", "effect_name", "effect_desc", "effect_level", "name")), EFFECT_WEIGHT, "治理效果匹配");
        addScoreDetail(scoreDetail, "keyword", "综合关键词", matchKeywordForScore(matchedItems, criteria.keyword(), caseProperties, record), KEYWORD_WEIGHT, "综合关键词匹配");

        double score = scoreDetail.stream().mapToDouble(ScoreDetailVO::getWeight).sum();
        if (score <= 0) {
            return null;
        }
        CaseInfo caseInfo = findCaseInfo(caseProperties);
        if (caseInfo == null || !PUBLIC_DATA_STATUS.equals(caseInfo.getDataStatus())) {
            return null;
        }
        CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO item = new CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO();
        item.setCaseId(resolveCaseId(caseProperties, caseInfo));
        item.setCaseCode(firstNonBlank(propertyText(caseProperties, "case_code"), propertyText(caseProperties, "caseCode"), caseInfo == null ? null : caseInfo.getCaseCode()));
        item.setCaseName(firstNonBlank(propertyText(caseProperties, "case_name"), propertyText(caseProperties, "caseName"), caseInfo == null ? null : caseInfo.getCaseName(), "未命名案例"));
        item.setTreeSpecies(firstNonBlank(propertyText(caseProperties, "tree_species"), firstNodeName(record.speciesList()), caseInfo == null ? null : caseInfo.getTreeSpecies()));
        item.setRegion(firstNonBlank(propertyText(caseProperties, "region"), caseInfo == null ? null : caseInfo.getRegion()));
        item.setSiteType(firstNonBlank(propertyText(caseProperties, "site_type"), caseInfo == null ? null : caseInfo.getSiteType()));
        item.setHealthStatus(firstNonBlank(propertyText(caseProperties, "health_status"), caseInfo == null ? null : caseInfo.getHealthStatus()));
        item.setEffectLevel(firstNonBlank(propertyText(caseProperties, "effect_level"), caseInfo == null ? null : caseInfo.getEffectLevel()));
        item.setSummary(firstNonBlank(propertyText(caseProperties, "summary"), caseInfo == null ? null : caseInfo.getSummary()));
        item.setScore(Math.round(score * 100.0) / 100.0);
        item.setMatchedCount(matchedItems.size());
        item.setMatchedItems(matchedItems);
        item.setScoreDetail(scoreDetail);
        item.setMatchReason(buildMatchReason(scoreDetail));
        item.setRecommendedMeasures(distinctNodeNames(record.measureList(), List.of("nameCn", "measure_name", "measure_type", "name"), 5));
        item.setRelatedEffects(distinctNodeNames(record.effectList(), List.of("nameCn", "effect_name", "effect_desc", "effect_level", "name"), 5));
        return item;
    }

    private String matchKnowledgeEntities(List<CaseKnowledgeSearchVO.MatchedKnowledgeItemVO> matchedItems,
                                        String query,
                                        List<Node> nodes,
                                        String rawType,
                                        double weight,
                                        String relationTypeCode,
                                        List<String> nameKeys) {
        if (query == null || nodes == null || nodes.isEmpty()) {
            return null;
        }
        Set<String> matchedEntityKeys = new LinkedHashSet<>();
        String firstMatchedName = null;
        for (Node node : nodes) {
            Map<String, Object> properties = node.asMap();
            String name = firstNodeProperty(properties, nameKeys);
            if (name == null) {
                continue;
            }
            String matchText = joinPropertyTexts(properties, nameKeys);
            if (containsIgnoreCase(matchText, query) && matchedEntityKeys.add(rawType + "|" + name)) {
                matchedItems.add(new CaseKnowledgeSearchVO.MatchedKnowledgeItemVO(
                        NODE_TYPE_NAME_MAP.getOrDefault(rawType, rawType), rawType, defaultText(name, "未命名节点"), weight,
                        RELATION_TYPE_NAME_MAP.getOrDefault(relationTypeCode, relationTypeCode), relationTypeCode
                ));
                if (firstMatchedName == null) {
                    firstMatchedName = name;
                }
            }
        }
        return firstMatchedName;
    }

    private void matchKeyword(List<CaseKnowledgeSearchVO.MatchedKnowledgeItemVO> matchedItems, String keyword, Map<String, Object> caseProperties, CaseKnowledgeRecord record) {
        if (keyword == null) {
            return;
        }
        String caseText = joinPropertyTexts(caseProperties, List.of(
                "case_name", "case_code", "summary", "tree_species", "region", "health_status",
                "caseName", "caseCode", "site_type", "effect_level"
        ));
        if (containsIgnoreCase(caseText, keyword)) {
            matchedItems.add(new CaseKnowledgeSearchVO.MatchedKnowledgeItemVO("关键词", "Case", keyword, KEYWORD_WEIGHT, "综合匹配", "KEYWORD_MATCH"));
        }
        matchKnowledgeEntities(matchedItems, keyword, record.speciesList(), "TreeSpecies", KEYWORD_WEIGHT, "BELONGS_TO_SPECIES", List.of("nameCn", "species_name", "name"));
        matchKnowledgeEntities(matchedItems, keyword, record.symptomList(), "Symptom", KEYWORD_WEIGHT, "HAS_SYMPTOM", List.of("nameCn", "symptom_type", "symptom_name", "normalized_name", "name"));
        matchKnowledgeEntities(matchedItems, keyword, record.causeList(), "Cause", KEYWORD_WEIGHT, "CAUSED_BY", List.of("nameCn", "cause_name", "cause_type", "normalized_name", "name"));
        matchKnowledgeEntities(matchedItems, keyword, record.envList(), "EnvironmentFactor", KEYWORD_WEIGHT, "HAS_ENV_FACTOR", List.of("nameCn", "env_name", "factor_name", "name"));
        matchKnowledgeEntities(matchedItems, keyword, record.measureList(), "Measure", KEYWORD_WEIGHT, "HAS_MEASURE", List.of("nameCn", "measure_name", "measure_type", "name"));
        matchKnowledgeEntities(matchedItems, keyword, record.effectList(), "Effect", KEYWORD_WEIGHT, "HAS_EFFECT", List.of("nameCn", "effect_name", "effect_desc", "effect_level", "name"));
    }

    private String matchKeywordForScore(List<CaseKnowledgeSearchVO.MatchedKnowledgeItemVO> matchedItems, String keyword, Map<String, Object> caseProperties, CaseKnowledgeRecord record) {
        if (keyword == null) {
            return null;
        }
        String firstMatched = null;
        String caseText = joinPropertyTexts(caseProperties, List.of(
                "case_name", "case_code", "summary", "tree_species", "region", "health_status",
                "diagnosis_desc", "effect_desc", "caseName", "caseCode", "site_type", "effect_level"
        ));
        if (containsIgnoreCase(caseText, keyword)) {
            matchedItems.add(new CaseKnowledgeSearchVO.MatchedKnowledgeItemVO("综合关键词", "Case", keyword, KEYWORD_WEIGHT, "综合匹配", "KEYWORD_MATCH"));
            firstMatched = keyword;
        }
        firstMatched = firstNonBlank(firstMatched, matchKnowledgeEntities(matchedItems, keyword, record.speciesList(), "TreeSpecies", KEYWORD_WEIGHT, "BELONGS_TO_SPECIES", List.of("nameCn", "species_name", "name")));
        firstMatched = firstNonBlank(firstMatched, matchKnowledgeEntities(matchedItems, keyword, record.symptomList(), "Symptom", KEYWORD_WEIGHT, "HAS_SYMPTOM", List.of("nameCn", "symptom_type", "symptom_name", "normalized_name", "name")));
        firstMatched = firstNonBlank(firstMatched, matchKnowledgeEntities(matchedItems, keyword, record.causeList(), "Cause", KEYWORD_WEIGHT, "CAUSED_BY", List.of("nameCn", "cause_name", "cause_type", "normalized_name", "name")));
        firstMatched = firstNonBlank(firstMatched, matchKnowledgeEntities(matchedItems, keyword, record.envList(), "EnvironmentFactor", KEYWORD_WEIGHT, "HAS_ENV_FACTOR", List.of("nameCn", "env_name", "factor_name", "name")));
        firstMatched = firstNonBlank(firstMatched, matchKnowledgeEntities(matchedItems, keyword, record.measureList(), "Measure", KEYWORD_WEIGHT, "HAS_MEASURE", List.of("nameCn", "measure_name", "measure_type", "name")));
        firstMatched = firstNonBlank(firstMatched, matchKnowledgeEntities(matchedItems, keyword, record.effectList(), "Effect", KEYWORD_WEIGHT, "HAS_EFFECT", List.of("nameCn", "effect_name", "effect_desc", "effect_level", "name")));
        return firstMatched;
    }

    private void addScoreDetail(List<ScoreDetailVO> scoreDetail,
                                String fieldCode,
                                String fieldName,
                                String matchedValue,
                                double weight,
                                String reason) {
        if (matchedValue != null) {
            scoreDetail.add(new ScoreDetailVO(fieldCode, fieldName, matchedValue, weight, reason));
        }
    }

    private String buildMatchReason(List<ScoreDetailVO> scoreDetail) {
        if (scoreDetail == null || scoreDetail.isEmpty()) {
            return "该案例与当前条件存在弱相关匹配。";
        }
        if (scoreDetail.size() == 1 && "keyword".equals(scoreDetail.getFirst().getFieldCode())) {
            return "该案例在综合关键词检索中命中相关文本内容，可作为补充参考。";
        }
        List<ScoreDetailVO> displayDetails = scoreDetail.stream().limit(4).toList();
        StringBuilder builder = new StringBuilder("该案例命中");
        for (int i = 0; i < displayDetails.size(); i++) {
            ScoreDetailVO detail = displayDetails.get(i);
            if (i > 0) {
                builder.append("、");
            }
            builder.append(detail.getFieldName()).append("“").append(detail.getMatchedValue()).append("”");
        }
        if (scoreDetail.size() > displayDetails.size()) {
            builder.append("等知识要素");
        }
        builder.append("，与当前检索条件相关。");
        return builder.toString();
    }

    private CaseInfo findCaseInfo(Map<String, Object> caseProperties) {
        Long caseId = resolveCaseId(caseProperties, null);
        if (caseId != null) {
            CaseInfo caseInfo = caseInfoMapper.selectById(caseId);
            if (caseInfo != null) {
                return caseInfo;
            }
        }
        String caseCode = firstNonBlank(propertyText(caseProperties, "case_code"), propertyText(caseProperties, "caseCode"));
        if (caseCode == null) {
            return null;
        }
        return caseInfoMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseInfo>()
                        .eq(CaseInfo::getCaseCode, caseCode)
                        .last("LIMIT 1"))
                .stream()
                .findFirst()
                .orElse(null);
    }

    private String resolvePublicCaseCode(String caseCodeOrId) {
        if (!StringUtils.hasText(caseCodeOrId)) {
            return null;
        }
        CaseInfo caseInfo = null;
        Long caseId = parseLong(caseCodeOrId);
        if (caseId != null) {
            caseInfo = caseInfoMapper.selectById(caseId);
        }
        if (caseInfo == null) {
            caseInfo = caseInfoMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CaseInfo>()
                            .eq(CaseInfo::getCaseCode, caseCodeOrId)
                            .last("LIMIT 1"))
                    .stream()
                    .findFirst()
                    .orElse(null);
        }
        if (caseInfo == null || !PUBLIC_DATA_STATUS.equals(caseInfo.getDataStatus())) {
            return null;
        }
        return caseInfo.getCaseCode();
    }

    private Long resolveCaseId(Map<String, Object> caseProperties, CaseInfo caseInfo) {
        Long caseId = parseLong(caseProperties.get("case_id"));
        if (caseId == null) {
            caseId = parseLong(caseProperties.get("caseId"));
        }
        if (caseId == null) {
            caseId = parseLong(caseProperties.get("id"));
        }
        return caseId == null && caseInfo != null ? caseInfo.getCaseId() : caseId;
    }

    private int compareSearchItem(CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO left, CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO right) {
        int scoreCompare = Double.compare(right.getScore(), left.getScore());
        if (scoreCompare != 0) {
            return scoreCompare;
        }
        int countCompare = Integer.compare(right.getMatchedCount(), left.getMatchedCount());
        if (countCompare != 0) {
            return countCompare;
        }
        return defaultText(left.getCaseCode(), "").compareTo(defaultText(right.getCaseCode(), ""));
    }

    private List<String> distinctNodeNames(List<Node> nodes, List<String> nameKeys, int limit) {
        if (nodes == null || nodes.isEmpty()) {
            return new ArrayList<>();
        }
        return nodes.stream().map(Node::asMap)
                .map(properties -> firstNodeProperty(properties, nameKeys))
                .filter(Objects::nonNull)
                .filter(text -> !text.isBlank())
                .distinct()
                .limit(limit)
                .toList();
    }

    private String firstNodeName(List<Node> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return null;
        }
        return firstNodeProperty(nodes.getFirst().asMap(), List.of("nameCn", "name", "species_name"));
    }

    private String firstNodeProperty(Map<String, Object> properties, List<String> keys) {
        for (String key : keys) {
            String text = propertyText(properties, key);
            if (text != null) {
                return text;
            }
        }
        return null;
    }

    private String joinPropertyTexts(Map<String, Object> properties, List<String> keys) {
        if (properties == null || keys == null || keys.isEmpty()) {
            return "";
        }
        List<String> texts = new ArrayList<>();
        for (String key : keys) {
            String text = propertyText(properties, key);
            if (text != null) {
                texts.add(text);
            }
        }
        return String.join(" ", texts);
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return source != null && keyword != null && source.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private int normalizeSearchLimit(Integer limit) {
        if (limit == null || limit < 1) {
            return 20;
        }
        return Math.min(limit, 100);
    }

    private double normalizeMinScore(Double minScore) {
        return minScore == null || minScore < 0 ? 0 : minScore;
    }

    private Long parseLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return Long.parseLong(text.trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private String propertyText(Map<String, Object> properties, String key) {
        if (properties == null || key == null) {
            return null;
        }
        Object value = properties.get(key);
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return text.isBlank() ? null : text;
    }

    private String defaultText(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private void fetchDirectRelated(String caseCode, Map<String, GraphVO.GraphNodeVO> nodeMap, List<Relationship> relationships) {
        neo4jClient.query(DIRECT_RELATED_CYPHER)
                .bind(caseCode).to("caseCode")
                .fetchAs(RelationNodeRecord.class)
                .mappedBy((typeSystem, value) -> new RelationNodeRecord(value.get("r").asRelationship(), value.get("n").asNode()))
                .all()
                .forEach(record -> {
                    if (isAllowedNode(record.node(), caseCode, Set.of())) {
                        addNode(nodeMap, record.node());
                        relationships.add(record.relationship());
                    }
                });
    }

    private void fetchCaseImages(String caseCode, Map<String, GraphVO.GraphNodeVO> nodeMap, List<Relationship> relationships, Set<String> currentCaseImageNodeIds) {
        neo4jClient.query(CASE_IMAGES_CYPHER)
                .bind(caseCode).to("caseCode")
                .fetchAs(ImageRecord.class)
                .mappedBy((typeSystem, value) -> new ImageRecord(value.get("img").asNode(), value.get("r").asRelationship()))
                .all()
                .forEach(record -> {
                    currentCaseImageNodeIds.add(nodeId(record.image()));
                    if (isAllowedNode(record.image(), caseCode, currentCaseImageNodeIds)) {
                        addNode(nodeMap, record.image());
                        relationships.add(record.relationship());
                    }
                });
    }

    private void fetchTreeParts(Map<String, GraphVO.GraphNodeVO> nodeMap, List<Relationship> relationships, String caseCode, Set<String> currentCaseImageNodeIds) {
        List<Long> scopeNodeIds = scopeNodeIds(nodeMap);
        if (scopeNodeIds.isEmpty()) {
            return;
        }
        neo4jClient.query(TREE_PART_REL_CYPHER)
                .bind(scopeNodeIds).to("scopeNodeIds")
                .fetchAs(TripleRecord.class)
                .mappedBy((typeSystem, value) -> new TripleRecord(value.get("x").asNode(), value.get("r").asRelationship(), value.get("p").asNode()))
                .all()
                .forEach(record -> {
                    if (nodeMap.containsKey(nodeId(record.source())) && isAllowedNode(record.target(), caseCode, currentCaseImageNodeIds)) {
                        addNode(nodeMap, record.target());
                        relationships.add(record.relationship());
                    }
                });
    }

    private void fetchInternalSemanticRelations(Map<String, GraphVO.GraphNodeVO> nodeMap, List<Relationship> relationships, String caseCode, Set<String> currentCaseImageNodeIds) {
        List<Long> scopeNodeIds = scopeNodeIds(nodeMap);
        if (scopeNodeIds.isEmpty()) {
            return;
        }
        neo4jClient.query(INTERNAL_SEMANTIC_REL_CYPHER)
                .bind(scopeNodeIds).to("scopeNodeIds")
                .fetchAs(TripleRecord.class)
                .mappedBy((typeSystem, value) -> new TripleRecord(value.get("a").asNode(), value.get("r").asRelationship(), value.get("b").asNode()))
                .all()
                .forEach(record -> {
                    if (isAllowedNode(record.source(), caseCode, currentCaseImageNodeIds)
                            && isAllowedNode(record.target(), caseCode, currentCaseImageNodeIds)
                            && nodeMap.containsKey(nodeId(record.source()))
                            && nodeMap.containsKey(nodeId(record.target()))) {
                        relationships.add(record.relationship());
                    }
                });
    }

    private List<GraphVO.GraphLinkVO> buildLinks(List<Relationship> relationships, Map<String, GraphVO.GraphNodeVO> nodeMap) {
        List<GraphVO.GraphLinkVO> links = new ArrayList<>();
        Set<String> linkKeys = new LinkedHashSet<>();
        for (Relationship relationship : relationships) {
            if (relationship == null || !isAllowedRelationship(relationship, nodeMap)) {
                continue;
            }
            String sourceId = String.valueOf(relationship.startNodeId());
            String targetId = String.valueOf(relationship.endNodeId());
            String typeCode = relationship.type();
            String linkKey = sourceId + "|" + targetId + "|" + typeCode;
            if (linkKeys.add(linkKey)) {
                GraphVO.GraphNodeVO source = nodeMap.get(sourceId);
                GraphVO.GraphNodeVO target = nodeMap.get(targetId);
                String relationName = RELATION_TYPE_NAME_MAP.getOrDefault(typeCode, typeCode);
                GraphVO.GraphLinkVO link = new GraphVO.GraphLinkVO(sourceId, targetId, relationName, typeCode);
                link.setSourceName(source.getName());
                link.setTargetName(target.getName());
                link.setTooltipText(defaultText(source.getName(), sourceId) + " --" + relationName + "--> " + defaultText(target.getName(), targetId));
                links.add(link);
            }
        }
        return links;
    }

    private List<Long> scopeNodeIds(Map<String, GraphVO.GraphNodeVO> nodeMap) {
        return nodeMap.keySet().stream().map(Long::valueOf).toList();
    }

    private boolean isAllowedNode(Node node, String caseCode, Set<String> currentCaseImageNodeIds) {
        String rawType = getPrimaryLabel(node.labels());
        Map<String, Object> properties = node.asMap();
        if ("Case".equals(rawType)) {
            Object value = properties.get("case_code");
            return value instanceof String text && caseCode.equals(text);
        }
        if ("Image".equals(rawType)) {
            Object value = properties.get("image_id");
            return currentCaseImageNodeIds.contains(nodeId(node))
                    || value instanceof String text && text.startsWith(caseCode + "_IMG_");
        }
        return NODE_TYPE_NAME_MAP.containsKey(rawType);
    }

    private boolean isSupportedNode(Node node) {
        return SUPPORTED_NODE_LABELS.contains(getPrimaryLabel(node.labels()));
    }

    private int normalizeLimit(Integer limit) {
        if (limit == null || limit < 1) {
            return 300;
        }
        return Math.min(limit, 1000);
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }
        String text = keyword.trim();
        return text.isEmpty() ? null : text.toLowerCase(Locale.ROOT);
    }

    private String normalizeNodeType(String nodeType) {
        if (nodeType == null) {
            return null;
        }
        String text = nodeType.trim();
        return text.isEmpty() ? null : text;
    }

    private boolean isAllowedRelationship(Relationship relationship, Map<String, GraphVO.GraphNodeVO> nodeMap) {
        GraphVO.GraphNodeVO source = nodeMap.get(String.valueOf(relationship.startNodeId()));
        GraphVO.GraphNodeVO target = nodeMap.get(String.valueOf(relationship.endNodeId()));
        return source != null && target != null && !("Case".equals(source.getRawType()) && "Case".equals(target.getRawType()));
    }

    private void addNode(Map<String, GraphVO.GraphNodeVO> nodeMap, Node node) {
        String nodeId = nodeId(node);
        if (nodeMap.containsKey(nodeId)) {
            return;
        }
        String rawType = getPrimaryLabel(node.labels());
        Map<String, Object> properties = new LinkedHashMap<>(node.asMap());
        String name = resolveNodeName(properties);
        nodeMap.put(nodeId, new GraphVO.GraphNodeVO(nodeId, name, name, NODE_TYPE_NAME_MAP.getOrDefault(rawType, rawType), rawType, properties));
    }

    private String nodeId(Node node) {
        return String.valueOf(node.id());
    }

    private String getPrimaryLabel(Iterable<String> labels) {
        for (String label : labels) {
            if (NODE_TYPE_NAME_MAP.containsKey(label)) {
                return label;
            }
        }
        for (String label : labels) {
            return label;
        }
        return "Unknown";
    }

    private String resolveNodeName(Map<String, Object> properties) {
        List<String> candidateKeys = List.of(
                "case_name", "nameCn", "name", "species_name", "symptom_name", "cause_name",
                "measure_name", "effect_name", "env_name", "part_name", "image_title", "image_path", "case_code",
                "cnName", "nameZh", "chineseName", "displayName",



                "cnName", "nameZh", "chineseName", "displayName",
                "title", "caseName", "speciesName", "symptomName", "causeName",
                "measureName", "effectName", "imageName", "fileName", "url", "caseCode"
        );
        for (String key : candidateKeys) {
            Object value = properties.get(key);
            if (value instanceof String text && !text.isBlank()) {
                return text;
            }
        }
        for (Object value : properties.values()) {
            if (value instanceof String text && !text.isBlank()) {
                return text;
            }
        }
        return "未命名节点";
    }

    private record RelationNodeRecord(Relationship relationship, Node node) {
    }

    private record ImageRecord(Node image, Relationship relationship) {
    }

    private record CaseKnowledgeRecord(Node caseNode,
                                       List<Node> speciesList,
                                       List<Node> symptomList,
                                       List<Node> causeList,
                                       List<Node> envList,
                                       List<Node> measureList,
                                       List<Node> effectList) {
    }

    private record KnowledgeSearchCriteria(String keyword,
                                           String treeSpecies,
                                           String symptom,
                                           String cause,
                                           String environmentFactor,
                                           String measure,
                                           String effect,
                                           int limit,
                                           double minScore) {

        private boolean hasAnyCondition() {
            return keyword != null || treeSpecies != null || symptom != null || cause != null
                    || environmentFactor != null || measure != null || effect != null;
        }
    }

    private record TripleRecord(Node source, Relationship relationship, Node target) {
    }
}
