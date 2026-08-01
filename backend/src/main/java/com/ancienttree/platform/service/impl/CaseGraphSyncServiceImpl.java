package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.common.ResultCode;
import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.entity.CaseCause;
import com.ancienttree.platform.entity.CaseEffect;
import com.ancienttree.platform.entity.CaseEntityRelation;
import com.ancienttree.platform.entity.CaseEnvironment;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.entity.CaseMeasure;
import com.ancienttree.platform.entity.CaseSymptom;
import com.ancienttree.platform.entity.CaseTreeProfile;
import com.ancienttree.platform.mapper.CaseCauseMapper;
import com.ancienttree.platform.mapper.CaseEffectMapper;
import com.ancienttree.platform.mapper.CaseEntityRelationMapper;
import com.ancienttree.platform.mapper.CaseEnvironmentMapper;
import com.ancienttree.platform.mapper.CaseImageMapper;
import com.ancienttree.platform.mapper.CaseInfoMapper;
import com.ancienttree.platform.mapper.CaseMeasureMapper;
import com.ancienttree.platform.mapper.CaseSymptomMapper;
import com.ancienttree.platform.mapper.CaseTreeProfileMapper;
import com.ancienttree.platform.service.CaseGraphSyncService;
import com.ancienttree.platform.vo.BatchGraphSyncItemVO;
import com.ancienttree.platform.vo.BatchGraphSyncResultVO;
import com.ancienttree.platform.vo.CaseGraphSyncVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

@Slf4j
@Service
@ConditionalOnBean(Neo4jClient.class)
public class CaseGraphSyncServiceImpl implements CaseGraphSyncService {

    private static final int GRAPH_SYNC_SUCCESS = 1;
    private static final int GRAPH_SYNC_FAILED = 2;
    private static final String DATA_STATUS_REVIEWED = "reviewed";
    private static final Set<String> RELS = Set.of(
            "BELONGS_TO_SPECIES", "HAS_SYMPTOM", "CAUSED_BY", "HAS_ENV_FACTOR",
            "HAS_MEASURE", "HAS_EFFECT", "LEADS_TO", "INDUCES", "TARGETS", "IMPROVES",
            "OCCURS_IN", "ACTS_ON", "DESCRIBES", "BELONGS_TO_CASE");
    private static final Map<String, String> RMAP = Map.ofEntries(
            Map.entry("属于树种", "BELONGS_TO_SPECIES"),
            Map.entry("表现为", "HAS_SYMPTOM"),
            Map.entry("由...导致", "CAUSED_BY"),
            Map.entry("由…导致", "CAUSED_BY"),
            Map.entry("存在环境因素", "HAS_ENV_FACTOR"),
            Map.entry("采用", "HAS_MEASURE"),
            Map.entry("评估为", "HAS_EFFECT"),
            Map.entry("导致", "LEADS_TO"),
            Map.entry("诱发", "INDUCES"),
            Map.entry("针对", "TARGETS"),
            Map.entry("改善", "IMPROVES"),
            Map.entry("发生于", "OCCURS_IN"),
            Map.entry("作用于", "ACTS_ON"),
            Map.entry("描述", "DESCRIBES"),
            Map.entry("属于案例", "BELONGS_TO_CASE"));

    private final CaseInfoMapper info;
    private final CaseTreeProfileMapper profile;
    private final CaseEnvironmentMapper env;
    private final CaseSymptomMapper symptom;
    private final CaseCauseMapper cause;
    private final CaseMeasureMapper measure;
    private final CaseEffectMapper effect;
    private final CaseImageMapper image;
    private final CaseEntityRelationMapper er;
    private final Neo4jClient neo4j;

    public CaseGraphSyncServiceImpl(CaseInfoMapper info,
                                    CaseTreeProfileMapper profile,
                                    CaseEnvironmentMapper env,
                                    CaseSymptomMapper symptom,
                                    CaseCauseMapper cause,
                                    CaseMeasureMapper measure,
                                    CaseEffectMapper effect,
                                    CaseImageMapper image,
                                    CaseEntityRelationMapper er,
                                    Neo4jClient neo4j) {
        this.info = info;
        this.profile = profile;
        this.env = env;
        this.symptom = symptom;
        this.cause = cause;
        this.measure = measure;
        this.effect = effect;
        this.image = image;
        this.er = er;
        this.neo4j = neo4j;
    }

    @Override
    public CaseGraphSyncVO syncCaseGraph(Long caseId) {
        try {
            CaseGraphSyncVO result = doSyncCaseGraph(caseId);
            LocalDateTime syncTime = LocalDateTime.now();
            markGraphSyncSuccess(caseId, result.getNodeCount(), result.getRelationshipCount(), "同步成功", syncTime);
            result.setGraphSyncStatus(GRAPH_SYNC_SUCCESS);
            result.setGraphSyncStatusDesc("已同步");
            result.setGraphSyncTime(syncTime);
            result.setGraphNodeCount(result.getNodeCount());
            result.setGraphRelationCount(result.getRelationshipCount());
            result.setGraphSyncMessage("同步成功");
            return result;
        } catch (RuntimeException ex) {
            markGraphSyncFailed(caseId, summarizeError(ex));
            throw ex;
        }
    }

    @Override
    public BatchGraphSyncResultVO syncReviewedCaseGraphs(boolean onlyOutdated) {
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<CaseInfo>()
                .eq(CaseInfo::getDataStatus, DATA_STATUS_REVIEWED)
                .and(onlyOutdated, query -> query
                        .isNull(CaseInfo::getGraphSyncStatus)
                        .or()
                        .ne(CaseInfo::getGraphSyncStatus, GRAPH_SYNC_SUCCESS))
                .orderByAsc(CaseInfo::getCaseId);
        List<CaseInfo> cases = info.selectList(wrapper);

        BatchGraphSyncResultVO result = new BatchGraphSyncResultVO();
        result.setTotalCount(cases.size());

        int successCount = 0;
        int failCount = 0;
        List<BatchGraphSyncItemVO> items = new ArrayList<>();
        for (CaseInfo caseInfo : cases) {
            BatchGraphSyncItemVO item = baseBatchItem(caseInfo);
            try {
                CaseGraphSyncVO syncResult = syncCaseGraph(caseInfo.getCaseId());
                item.setSuccess(true);
                item.setNodeCount(defaultCount(syncResult.getNodeCount()));
                item.setRelationCount(defaultCount(syncResult.getRelationshipCount()));
                item.setMessage("同步成功");
                successCount++;
            } catch (RuntimeException ex) {
                item.setSuccess(false);
                item.setNodeCount(defaultCount(caseInfo.getGraphNodeCount()));
                item.setRelationCount(defaultCount(caseInfo.getGraphRelationCount()));
                item.setMessage(summarizeError(ex));
                failCount++;
            }
            items.add(item);
        }

        result.setSuccessCount(successCount);
        result.setFailCount(failCount);
        result.setSkippedCount(0);
        result.setItems(items);
        return result;
    }

    private CaseGraphSyncVO doSyncCaseGraph(Long caseId) {
        CaseInfo ci = info.selectById(caseId);
        if (ci == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "案例不存在");
        }
        if (!has(ci.getCaseCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "案例编号不能为空，无法同步图谱");
        }

        String code = clean(ci.getCaseCode());
        log.debug("开始同步案例知识图谱，caseId={}, caseCode={}", caseId, code);
        List<CaseTreeProfile> tps = profile.selectList(new LambdaQueryWrapper<CaseTreeProfile>()
                .eq(CaseTreeProfile::getCaseId, caseId)
                .orderByAsc(CaseTreeProfile::getId));
        List<CaseEnvironment> ces = env.selectList(new LambdaQueryWrapper<CaseEnvironment>()
                .eq(CaseEnvironment::getCaseId, caseId)
                .orderByAsc(CaseEnvironment::getId));
        logDuplicateRows(code, "treeProfile", tps.size(), tps.isEmpty() ? 0 : 1);
        logDuplicateRows(code, "environment", ces.size(), ces.isEmpty() ? 0 : 1);
        CaseTreeProfile tp = tps.isEmpty() ? null : tps.get(0);
        CaseEnvironment ce = ces.isEmpty() ? null : ces.get(0);
        List<CaseSymptom> ss = symptom.selectList(new LambdaQueryWrapper<CaseSymptom>()
                .eq(CaseSymptom::getCaseId, caseId)
                .orderByDesc(CaseSymptom::getIsPrimarySymptom)
                .orderByAsc(CaseSymptom::getId));
        List<CaseCause> cs = cause.selectList(new LambdaQueryWrapper<CaseCause>()
                .eq(CaseCause::getCaseId, caseId)
                .orderByDesc(CaseCause::getIsPrimary)
                .orderByAsc(CaseCause::getId));
        List<CaseMeasure> ms = measure.selectList(new LambdaQueryWrapper<CaseMeasure>()
                .eq(CaseMeasure::getCaseId, caseId)
                .orderByAsc(CaseMeasure::getMeasureOrder)
                .orderByAsc(CaseMeasure::getId));
        List<CaseEffect> es = effect.selectList(new LambdaQueryWrapper<CaseEffect>()
                .eq(CaseEffect::getCaseId, caseId)
                .orderByAsc(CaseEffect::getId));
        List<CaseImage> imgs = image.selectList(new LambdaQueryWrapper<CaseImage>()
                .eq(CaseImage::getCaseId, caseId)
                .orderByAsc(CaseImage::getSortOrder)
                .orderByAsc(CaseImage::getId));
        List<CaseEntityRelation> ers = er.selectList(new LambdaQueryWrapper<CaseEntityRelation>()
                .eq(CaseEntityRelation::getCaseId, caseId));

        ss = uniqueByKey(code, "symptom", ss, x -> first(x.getNormalizedName(), x.getSymptomType(), abbr(x.getSymptomDesc())));
        cs = uniqueByKey(code, "cause", cs, x -> first(x.getNormalizedName(), x.getCauseName(), x.getCauseType()));
        ms = uniqueByKey(code, "measure", ms, x -> first(x.getNormalizedName(), x.getMeasureName(), x.getMeasureType()));
        es = uniqueByKey(code, "effect", es, x -> first(x.getNormalizedName(), abbr(x.getEffectDesc()), x.getEffectType()));
        imgs = uniqueByKey(code, "image", imgs, x -> first(x.getImagePath(), imageFallbackKey(x)));
        ers = uniqueByKey(code, "entityRelation", ers, this::entityRelationKey);

        Cnt c = new Cnt();
        clear(code);
        node("Case", "case_code", code, p(
                "case_code", code,
                "case_name", ci.getCaseName(),
                "region", ci.getRegion(),
                "specific_location", ci.getSpecificLocation(),
                "site_type", ci.getSiteType(),
                "source_type", ci.getSourceType(),
                "source_name", ci.getSourceName(),
                "source_page", ci.getSourcePage(),
                "summary", ci.getSummary(),
                "health_status", ci.getHealthStatus(),
                "weakness_level", ci.getWeaknessLevel(),
                "observation_period", ci.getObservationPeriod(),
                "data_status", ci.getDataStatus(),
                "tree_age", tp == null ? null : tp.getTreeAge(),
                "planting_time", tp == null ? null : tp.getPlantingTime(),
                "tree_height", tp == null ? null : tp.getTreeHeight(),
                "dbh", tp == null ? null : tp.getDbh(),
                "ground_diameter", tp == null ? null : tp.getGroundDiameter(),
                "crown_width", tp == null ? null : tp.getCrownWidth(),
                "growth_status", tp == null ? null : tp.getGrowthStatus(),
                "preservation_grade", tp == null ? null : tp.getPreservationGrade()), c);

        String treeSpeciesName = clean(ci.getTreeSpecies());
        if (has(treeSpeciesName)) {
            node("TreeSpecies", "species_name", treeSpeciesName,
                    p("nameCn", treeSpeciesName, "name", treeSpeciesName, "species_name", treeSpeciesName, "tree_variety", ci.getTreeVariety(), "tree_category", ci.getTreeCategory()), c);
            rel("Case", "case_code", code, "TreeSpecies", "species_name", treeSpeciesName, "BELONGS_TO_SPECIES", Map.of(), c);
        }

        List<String> sn = new ArrayList<>();
        List<String> cn = new ArrayList<>();
        List<String> mn = new ArrayList<>();
        List<String> en = new ArrayList<>();
        List<String> ef = envs(ce);

        for (CaseSymptom x : ss) {
            String n = first(x.getNormalizedName(), x.getSymptomType(), abbr(x.getSymptomDesc()));
            if (!has(n)) {
                continue;
            }
            sn.add(n);
            node("Symptom", "symptom_name", n, p("nameCn", n, "name", n, "symptom_name", n, "normalized_name", x.getNormalizedName(), "symptom_type", x.getSymptomType(), "symptom_part", x.getSymptomPart(), "severity_level", x.getSeverityLevel(), "symptom_stage", x.getSymptomStage(), "symptom_desc", x.getSymptomDesc(), "symptom_basis", x.getSymptomBasis()), c);
            rel("Case", "case_code", code, "Symptom", "symptom_name", n, "HAS_SYMPTOM", Map.of(), c);
            part("Symptom", n, x.getSymptomPart(), "症状部位", "OCCURS_IN", c);
        }

        for (CaseCause x : cs) {
            String n = first(x.getNormalizedName(), x.getCauseName(), x.getCauseType());
            if (!has(n)) {
                continue;
            }
            cn.add(n);
            node("Cause", "cause_name", n, p("nameCn", n, "name", n, "cause_name", n, "normalized_name", x.getNormalizedName(), "cause_type", x.getCauseType(), "cause_desc", x.getCauseDesc(), "evidence_desc", x.getEvidenceDesc(), "cause_basis", x.getCauseBasis()), c);
            rel("Case", "case_code", code, "Cause", "cause_name", n, "CAUSED_BY", Map.of(), c);
        }

        for (CaseMeasure x : ms) {
            String n = first(x.getNormalizedName(), x.getMeasureName(), x.getMeasureType());
            if (!has(n)) {
                continue;
            }
            mn.add(n);
            node("Measure", "measure_name", n, p("nameCn", n, "name", n, "measure_name", n, "normalized_name", x.getNormalizedName(), "measure_type", x.getMeasureType(), "target_part", x.getTargetPart(), "measure_desc", x.getMeasureDesc(), "measure_purpose", x.getMeasurePurpose(), "execution_time", x.getExecutionTime(), "execution_cycle", x.getExecutionCycle(), "measure_order", x.getMeasureOrder(), "measure_basis", x.getMeasureBasis()), c);
            rel("Case", "case_code", code, "Measure", "measure_name", n, "HAS_MEASURE", Map.of(), c);
            part("Measure", n, x.getTargetPart(), "措施作用部位", "ACTS_ON", c);
        }

        for (CaseEffect x : es) {
            String n = first(x.getNormalizedName(), abbr(x.getEffectDesc()), x.getEffectType());
            if (!has(n)) {
                continue;
            }
            en.add(n);
            node("Effect", "effect_name", n, p("nameCn", n, "name", n, "effect_name", n, "normalized_name", x.getNormalizedName(), "effect_type", x.getEffectType(), "effect_desc", x.getEffectDesc(), "effect_level", x.getEffectLevel(), "observation_time", x.getObservationTime(), "evaluation_basis", x.getEvaluationBasis(), "effect_basis", x.getEffectBasis()), c);
            rel("Case", "case_code", code, "Effect", "effect_name", n, "HAS_EFFECT", Map.of(), c);
        }

        for (String n : ef) {
            node("EnvironmentFactor", "env_name", n, p("nameCn", n, "name", n, "env_name", n, "factor_name", n, "site_condition", ce.getSiteCondition(), "soil_condition", ce.getSoilCondition(), "moisture_condition", ce.getMoistureCondition(), "light_condition", ce.getLightCondition(), "ventilation_condition", ce.getVentilationCondition(), "temperature_condition", ce.getTemperatureCondition(), "human_disturbance", ce.getHumanDisturbance(), "surrounding_desc", ce.getSurroundingDesc(), "environment_diagnosis", ce.getEnvironmentDiagnosis()), c);
            rel("Case", "case_code", code, "EnvironmentFactor", "env_name", n, "HAS_ENV_FACTOR", Map.of(), c);
        }

        for (CaseImage x : imgs) {
            String iid = code + "_IMG_" + x.getId();
            node("Image", "image_id", iid, p("image_id", iid, "nameCn", first(x.getImageTitle(), x.getImagePath(), iid), "image_path", x.getImagePath(), "image_title", x.getImageTitle(), "image_desc", x.getImageDesc(), "image_type", x.getImageType(), "image_source_type", x.getImageSourceType(), "related_part", x.getRelatedPart(), "related_stage", x.getRelatedStage(), "related_entity_type", x.getRelatedEntityType(), "related_entity_name", x.getRelatedEntityName(), "source_page", x.getSourcePage(), "sort_order", x.getSortOrder(), "image_basis", x.getImageBasis()), c);
            rel("Image", "image_id", iid, "Case", "case_code", code, "BELONGS_TO_CASE", p("related_stage", x.getRelatedStage()), c);
            desc(iid, x, c);
            part(null, null, x.getRelatedPart(), "图片关联部位", null, c);
        }

        entityRels(ers, c);
        fallback(sn, cn, mn, en, ef, c);
        return new CaseGraphSyncVO(caseId, code, ci.getCaseName(), c.n, c.r, "单案例知识图谱同步成功");
    }

    private void markGraphSyncSuccess(Long caseId, Integer nodeCount, Integer relationCount, String message, LocalDateTime syncTime) {
        int updated = info.update(null, new LambdaUpdateWrapper<CaseInfo>()
                .eq(CaseInfo::getCaseId, caseId)
                .set(CaseInfo::getGraphSyncStatus, GRAPH_SYNC_SUCCESS)
                .set(CaseInfo::getGraphSyncTime, syncTime)
                .set(CaseInfo::getGraphNodeCount, nodeCount == null ? 0 : nodeCount)
                .set(CaseInfo::getGraphRelationCount, relationCount == null ? 0 : relationCount)
                .set(CaseInfo::getGraphSyncMessage, message)
                .set(CaseInfo::getUpdatedAt, LocalDateTime.now()));
        if (updated <= 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "案例不存在，图谱同步状态更新失败");
        }
    }

    private void markGraphSyncFailed(Long caseId, String message) {
        try {
            info.update(null, new LambdaUpdateWrapper<CaseInfo>()
                    .eq(CaseInfo::getCaseId, caseId)
                    .set(CaseInfo::getGraphSyncStatus, GRAPH_SYNC_FAILED)
                    .set(CaseInfo::getGraphSyncTime, LocalDateTime.now())
                    .set(CaseInfo::getGraphSyncMessage, message)
                    .set(CaseInfo::getUpdatedAt, LocalDateTime.now()));
        } catch (RuntimeException updateEx) {
            log.error("图谱同步失败状态写回失败，caseId={}", caseId, updateEx);
        }
    }

    private String summarizeError(Throwable ex) {
        String message = ex.getMessage();
        if (!StringUtils.hasText(message)) {
            message = "同步失败，请查看后端日志";
        }
        if (message.contains("ConstraintValidationFailed") && message.contains("already exists with label")) {
            return "图谱节点已存在，可能是同步去重规则异常：" + summarizeConstraintNode(message);
        }
        return message.length() > 255 ? message.substring(0, 255) : message;
    }

    private String summarizeConstraintNode(String message) {
        String label = between(message, "label `", "`");
        String property = between(message, "property `", "`");
        String value = between(message, " = '", "'");
        StringBuilder builder = new StringBuilder();
        if (has(label)) {
            builder.append(label);
        }
        if (has(property)) {
            if (!builder.isEmpty()) {
                builder.append(".");
            }
            builder.append(property);
        }
        if (has(value)) {
            if (!builder.isEmpty()) {
                builder.append("=");
            }
            builder.append(value);
        }
        String result = builder.toString();
        return result.length() > 200 ? result.substring(0, 200) : result;
    }

    private String between(String text, String start, String end) {
        int from = text.indexOf(start);
        if (from < 0) {
            return null;
        }
        int valueStart = from + start.length();
        int valueEnd = text.indexOf(end, valueStart);
        return valueEnd < 0 ? null : text.substring(valueStart, valueEnd);
    }

    private BatchGraphSyncItemVO baseBatchItem(CaseInfo caseInfo) {
        BatchGraphSyncItemVO item = new BatchGraphSyncItemVO();
        item.setCaseId(caseInfo.getCaseId());
        item.setCaseCode(caseInfo.getCaseCode());
        item.setCaseName(caseInfo.getCaseName());
        item.setDataStatus(caseInfo.getDataStatus());
        item.setDataStatusDesc(dataStatusDesc(caseInfo.getDataStatus()));
        item.setNodeCount(0);
        item.setRelationCount(0);
        return item;
    }

    private String dataStatusDesc(String dataStatus) {
        return DATA_STATUS_REVIEWED.equals(dataStatus) ? "已审核" : "未知";
    }

    private Integer defaultCount(Integer count) {
        return count == null ? 0 : count;
    }

    private <T> List<T> uniqueByKey(String caseCode, String module, List<T> rows, Function<T, String> keyResolver) {
        if (rows == null || rows.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, T> unique = new LinkedHashMap<>();
        for (T row : rows) {
            String key = normalizeKey(keyResolver.apply(row));
            if (has(key)) {
                unique.putIfAbsent(key, row);
            }
        }
        if (unique.size() < rows.size()) {
            log.info("案例知识图谱同步检测到重复{}记录并已合并，caseCode={}, before={}, after={}",
                    module, caseCode, rows.size(), unique.size());
        } else {
            log.debug("案例知识图谱同步{}记录去重完成，caseCode={}, count={}", module, caseCode, rows.size());
        }
        return new ArrayList<>(unique.values());
    }

    private void logDuplicateRows(String caseCode, String module, int before, int after) {
        if (before > after) {
            log.info("案例知识图谱同步检测到多条{}记录，caseCode={}, before={}, using={}", module, caseCode, before, after);
        } else {
            log.debug("案例知识图谱同步{}记录读取完成，caseCode={}, count={}", module, caseCode, before);
        }
    }

    private String imageFallbackKey(CaseImage x) {
        if (x == null) {
            return null;
        }
        return x.getCaseId() + "|" + clean(x.getImageTitle()) + "|" + x.getSortOrder();
    }

    private String entityRelationKey(CaseEntityRelation x) {
        if (x == null) {
            return null;
        }
        return String.join("|",
                defaultText(clean(x.getSourceEntityType())),
                defaultText(clean(x.getSourceEntityName())),
                defaultText(clean(rt(x.getRelationType()))),
                defaultText(clean(x.getTargetEntityType())),
                defaultText(clean(x.getTargetEntityName())));
    }

    private String normalizeKey(String value) {
        String cleanValue = clean(value);
        return cleanValue == null ? null : cleanValue.toLowerCase(Locale.ROOT);
    }

    private String defaultText(String value) {
        return value == null ? "" : value;
    }

    private void clear(String code) {
        run("MATCH (img:Image) WHERE img.image_id STARTS WITH $p DETACH DELETE img", Map.of("p", code + "_IMG_"));
        run("MATCH (c:Case {case_code:$c}) DETACH DELETE c", Map.of("c", code));
    }

    private void node(String label, String key, String value, Map<String, Object> props, Cnt c) {
        String cleanValue = clean(value);
        if (has(cleanValue)) {
            String mergeKey = canonicalKey(label, key);
            Map<String, Object> cleanProps = new LinkedHashMap<>(props == null ? Map.of() : props);
            cleanProps.put(mergeKey, cleanValue);
            cleanProps.putIfAbsent("nameCn", cleanValue);
            if (!"Case".equals(label) && !"Image".equals(label)) {
                cleanProps.putIfAbsent("name", cleanValue);
            }
            run("MERGE (n:" + label + " {" + mergeKey + ": $v}) SET n += $p", Map.of("v", cleanValue, "p", p(cleanProps)));
            c.n++;
        }
    }

    private void rel(String sourceLabel, String sourceKey, String sourceValue,
                     String targetLabel, String targetKey, String targetValue,
                     String relationType, Map<String, Object> props, Cnt c) {
        String cleanSourceValue = clean(sourceValue);
        String cleanTargetValue = clean(targetValue);
        if (has(cleanSourceValue) && has(cleanTargetValue)) {
            String cypher = "MATCH (a:" + sourceLabel + "),(b:" + targetLabel + ") "
                    + "WHERE " + propertyPredicate("a", sourceLabel, sourceKey, "sv")
                    + " AND " + propertyPredicate("b", targetLabel, targetKey, "tv")
                    + " MERGE (a)-[r:" + relationType + "]->(b) SET r += $p";
            run(cypher, Map.of("sv", cleanSourceValue, "tv", cleanTargetValue, "p", p(props == null ? Map.of() : props)));
            c.r++;
        }
    }

    private void part(String label, String name, String part, String category, String relationType, Cnt c) {
        if (!has(part)) {
            return;
        }
        String partName = clean(part);
        node("TreePart", "part_name", partName, p("nameCn", partName, "name", partName, "part_name", partName, "category", category), c);
        if (has(label) && has(relationType)) {
            rel(label, canonicalKey(label, "nameCn"), name, "TreePart", "part_name", partName, relationType, Map.of(), c);
        }
    }

    private void desc(String imageId, CaseImage x, Cnt c) {
        String type = low(x.getRelatedEntityType());
        String name = x.getRelatedEntityName();
        String label = null;
        if (!has(type) || !has(name)) {
            return;
        }
        if (type.contains("症状") || type.contains("symptom")) {
            label = "Symptom";
        } else if (type.contains("原因") || type.contains("cause")) {
            label = "Cause";
        } else if (type.contains("措施") || type.contains("measure")) {
            label = "Measure";
        } else if (type.contains("效果") || type.contains("effect")) {
            label = "Effect";
        } else if (type.contains("环境") || type.contains("environment")) {
            label = "EnvironmentFactor";
        }
        if (label != null) {
            rel("Image", "image_id", imageId, label, canonicalKey(label, "nameCn"), name, "DESCRIBES",
                    p("related_stage", x.getRelatedStage(), "image_basis", x.getImageBasis()), c);
        }
    }

    private void entityRels(List<CaseEntityRelation> relations, Cnt c) {
        for (CaseEntityRelation x : relations) {
            String relationType = rt(x.getRelationType());
            String sourceLabel = label(x.getSourceEntityType());
            String targetLabel = label(x.getTargetEntityType());
            if (has(relationType) && has(sourceLabel) && has(targetLabel) && has(x.getSourceEntityName()) && has(x.getTargetEntityName())) {
                rel(sourceLabel, canonicalKey(sourceLabel, "nameCn"), x.getSourceEntityName(), targetLabel, canonicalKey(targetLabel, "nameCn"), x.getTargetEntityName(), relationType,
                        p("source_text", x.getSourceText(), "relation_basis", x.getRelationBasis(), "is_verified", x.getIsVerified(), "confidence_level", x.getConfidenceLevel()), c);
            }
        }
    }

    private void fallback(List<String> symptoms, List<String> causes, List<String> measures, List<String> effects, List<String> envFactors, Cnt c) {
        String symptomName = symptoms.isEmpty() ? null : symptoms.get(0);
        String causeName = causes.isEmpty() ? null : causes.get(0);
        String effectName = effects.isEmpty() ? null : effects.get(0);
        for (String x : causes) {
            rel("Cause", "cause_name", x, "Symptom", "symptom_name", symptomName, "LEADS_TO", Map.of(), c);
        }
        for (String x : envFactors) {
            rel("EnvironmentFactor", "env_name", x, "Cause", "cause_name", causeName, "INDUCES", Map.of(), c);
        }
        for (String x : measures) {
            rel("Measure", "measure_name", x, "Cause", "cause_name", causeName, "TARGETS", Map.of(), c);
            rel("Measure", "measure_name", x, "Effect", "effect_name", effectName, "IMPROVES", Map.of(), c);
        }
    }

    private List<String> envs(CaseEnvironment environment) {
        Set<String> values = new LinkedHashSet<>();
        if (environment != null && has(environment.getEnvironmentTags())) {
            for (String x : environment.getEnvironmentTags().split("[,，、;；\\s]+")) {
                if (has(x)) {
                    values.add(x.trim());
                }
            }
        }
        return new ArrayList<>(values);
    }

    private String rt(String value) {
        if (!has(value)) {
            return null;
        }
        String upper = value.trim().toUpperCase(Locale.ROOT);
        return RELS.contains(upper) ? upper : RMAP.get(value.trim());
    }

    private String label(String value) {
        String s = low(value);
        if (s.contains("case") || s.contains("案例")) {
            return "Case";
        }
        if (s.contains("symptom") || s.contains("症状")) {
            return "Symptom";
        }
        if (s.contains("cause") || s.contains("原因")) {
            return "Cause";
        }
        if (s.contains("measure") || s.contains("措施")) {
            return "Measure";
        }
        if (s.contains("effect") || s.contains("效果")) {
            return "Effect";
        }
        if (s.contains("environment") || s.contains("环境")) {
            return "EnvironmentFactor";
        }
        if (s.contains("part") || s.contains("部位")) {
            return "TreePart";
        }
        if (s.contains("image") || s.contains("图")) {
            return "Image";
        }
        return null;
    }

    private Map<String, Object> p(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            Object value = cleanValue(kv[i + 1]);
            if (value != null) {
                m.put(String.valueOf(kv[i]), value);
            }
        }
        return m;
    }

    private Map<String, Object> p(Map<String, Object> props) {
        Map<String, Object> m = new LinkedHashMap<>();
        if (props == null) {
            return m;
        }
        for (Map.Entry<String, Object> entry : props.entrySet()) {
            Object value = cleanValue(entry.getValue());
            if (value != null) {
                m.put(entry.getKey(), value);
            }
        }
        return m;
    }

    private Object cleanValue(Object value) {
        if (value instanceof String text) {
            return clean(text);
        }
        return value;
    }

    private String propertyPredicate(String alias, String label, String key, String paramName) {
        Set<String> keys = new LinkedHashSet<>();
        keys.add(canonicalKey(label, key));
        keys.add(key);
        keys.add("nameCn");
        keys.add("name");
        return keys.stream()
                .filter(this::has)
                .map(prop -> alias + "." + prop + " = $" + paramName)
                .reduce((left, right) -> left + " OR " + right)
                .map(value -> "(" + value + ")")
                .orElse(alias + "." + key + " = $" + paramName);
    }

    private String canonicalKey(String label, String fallback) {
        return switch (label) {
            case "Case" -> "case_code";
            case "TreeSpecies" -> "species_name";
            case "Symptom" -> "symptom_name";
            case "Cause" -> "cause_name";
            case "EnvironmentFactor" -> "env_name";
            case "Measure" -> "measure_name";
            case "Effect" -> "effect_name";
            case "TreePart" -> "part_name";
            case "Image" -> "image_id";
            default -> fallback;
        };
    }

    private void run(String cypher, Map<String, Object> params) {
        neo4j.query(cypher).bindAll(params).run();
    }

    private boolean has(String s) {
        return StringUtils.hasText(s);
    }

    private String clean(String s) {
        return StringUtils.hasText(s) ? s.trim() : null;
    }

    private String first(String... values) {
        for (String x : values) {
            if (has(x)) {
                return x.trim();
            }
        }
        return null;
    }

    private String abbr(String value) {
        return has(value) ? value.trim().substring(0, Math.min(30, value.trim().length())) : null;
    }

    private String low(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private static class Cnt {
        private int n;
        private int r;
    }
}
