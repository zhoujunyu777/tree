package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.common.ResultCode;
import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.entity.CaseCause;
import com.ancienttree.platform.entity.CaseEffect;
import com.ancienttree.platform.entity.CaseEnvironment;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.entity.CaseMeasure;
import com.ancienttree.platform.entity.CaseSymptom;
import com.ancienttree.platform.entity.CaseTreeProfile;
import com.ancienttree.platform.mapper.CaseCauseMapper;
import com.ancienttree.platform.mapper.CaseEffectMapper;
import com.ancienttree.platform.mapper.CaseEnvironmentMapper;
import com.ancienttree.platform.mapper.CaseImageMapper;
import com.ancienttree.platform.mapper.CaseInfoMapper;
import com.ancienttree.platform.mapper.CaseMeasureMapper;
import com.ancienttree.platform.mapper.CaseSymptomMapper;
import com.ancienttree.platform.mapper.CaseTreeProfileMapper;
import com.ancienttree.platform.service.CaseService;
import com.ancienttree.platform.vo.CaseDetailVO;
import com.ancienttree.platform.vo.CaseListVO;
import com.ancienttree.platform.vo.CaseStatsVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CaseServiceImpl implements CaseService {

    private static final String PUBLIC_DATA_STATUS = "reviewed";

    private final CaseInfoMapper caseInfoMapper;
    private final CaseTreeProfileMapper caseTreeProfileMapper;
    private final CaseEnvironmentMapper caseEnvironmentMapper;
    private final CaseSymptomMapper caseSymptomMapper;
    private final CaseCauseMapper caseCauseMapper;
    private final CaseMeasureMapper caseMeasureMapper;
    private final CaseEffectMapper caseEffectMapper;
    private final CaseImageMapper caseImageMapper;

    public CaseServiceImpl(CaseInfoMapper caseInfoMapper,
                           CaseTreeProfileMapper caseTreeProfileMapper,
                           CaseEnvironmentMapper caseEnvironmentMapper,
                           CaseSymptomMapper caseSymptomMapper,
                           CaseCauseMapper caseCauseMapper,
                           CaseMeasureMapper caseMeasureMapper,
                           CaseEffectMapper caseEffectMapper,
                           CaseImageMapper caseImageMapper) {
        this.caseInfoMapper = caseInfoMapper;
        this.caseTreeProfileMapper = caseTreeProfileMapper;
        this.caseEnvironmentMapper = caseEnvironmentMapper;
        this.caseSymptomMapper = caseSymptomMapper;
        this.caseCauseMapper = caseCauseMapper;
        this.caseMeasureMapper = caseMeasureMapper;
        this.caseEffectMapper = caseEffectMapper;
        this.caseImageMapper = caseImageMapper;
    }

    @Override
    public IPage<CaseListVO> pageCases(String keyword,
                                       String treeSpecies,
                                       String region,
                                       String siteType,
                                       String healthStatus,
                                       String effectLevel,
                                       String sourceType,
                                       String treeCategory,
                                       Long current,
                                       Long size) {
        long pageCurrent = current == null || current < 1 ? 1L : current;
        long pageSize = size == null || size < 1 ? 10L : size;

        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<CaseInfo>()
                .eq(CaseInfo::getDataStatus, PUBLIC_DATA_STATUS)
                .eq(StringUtils.hasText(treeSpecies), CaseInfo::getTreeSpecies, treeSpecies)
                .eq(StringUtils.hasText(region), CaseInfo::getRegion, region)
                .eq(StringUtils.hasText(siteType), CaseInfo::getSiteType, siteType)
                .eq(StringUtils.hasText(healthStatus), CaseInfo::getHealthStatus, healthStatus)
                .eq(StringUtils.hasText(effectLevel), CaseInfo::getEffectLevel, effectLevel)
                .eq(StringUtils.hasText(sourceType), CaseInfo::getSourceType, sourceType)
                .eq(StringUtils.hasText(treeCategory), CaseInfo::getTreeCategory, treeCategory)
                .orderByDesc(CaseInfo::getCreatedAt)
                .orderByDesc(CaseInfo::getUpdatedAt)
                .orderByDesc(CaseInfo::getCaseId);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query.like(CaseInfo::getCaseName, keyword)
                    .or()
                    .like(CaseInfo::getCaseCode, keyword)
                    .or()
                    .like(CaseInfo::getSummary, keyword)
                    .or()
                    .like(CaseInfo::getDiagnosisDesc, keyword)
                    .or()
                    .like(CaseInfo::getEffectDesc, keyword)
                    .or()
                    .like(CaseInfo::getRegion, keyword)
                    .or()
                    .like(CaseInfo::getTreeSpecies, keyword));
        }

        Page<CaseInfo> page = caseInfoMapper.selectPage(new Page<>(pageCurrent, pageSize), wrapper);
        Page<CaseListVO> resultPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        resultPage.setRecords(page.getRecords().stream().map(this::toCaseListVO).toList());
        return resultPage;
    }

    @Override
    public CaseDetailVO getCaseDetail(Long caseId) {
        CaseInfo caseInfo = requirePublicCase(caseId);
        List<CaseSymptom> symptoms = fetchSymptoms(caseId);
        List<CaseCause> causes = fetchCauses(caseId);
        List<CaseImage> images = fetchCaseImages(caseId);

        CaseDetailVO detailVO = new CaseDetailVO();
        detailVO.setCaseInfo(caseInfo);
        detailVO.setTreeProfile(caseTreeProfileMapper.selectOne(new LambdaQueryWrapper<CaseTreeProfile>()
                .eq(CaseTreeProfile::getCaseId, caseId)));
        detailVO.setEnvironment(caseEnvironmentMapper.selectOne(new LambdaQueryWrapper<CaseEnvironment>()
                .eq(CaseEnvironment::getCaseId, caseId)));
        detailVO.setSymptoms(symptoms);
        detailVO.setCauses(causes);
        detailVO.setMeasures(fetchMeasures(caseId));
        detailVO.setEffects(fetchEffects(caseId));
        detailVO.setImages(images);
        detailVO.setPrimarySymptom(resolvePrimarySymptom(symptoms));
        detailVO.setPrimaryCause(resolvePrimaryCause(causes));
        detailVO.setPrimaryImage(images.isEmpty() ? null : images.getFirst());
        detailVO.setGraphCaseCode(defaultText(caseInfo.getCaseCode(), ""));
        detailVO.setDataStatusDesc(dataStatusDesc(caseInfo.getDataStatus()));
        return detailVO;
    }

    @Override
    public List<CaseImage> listCaseImages(Long caseId) {
        requirePublicCase(caseId);
        return fetchCaseImages(caseId);
    }

    @Override
    public CaseStatsVO getCaseStats() {
        List<CaseInfo> reviewedCases = caseInfoMapper.selectList(new LambdaQueryWrapper<CaseInfo>()
                .eq(CaseInfo::getDataStatus, PUBLIC_DATA_STATUS));
        long totalCases = reviewedCases.size();
        List<Long> reviewedCaseIds = reviewedCases.stream().map(CaseInfo::getCaseId).toList();
        long totalImages = reviewedCaseIds.isEmpty() ? 0L : caseImageMapper.selectCount(new LambdaQueryWrapper<CaseImage>()
                .in(CaseImage::getCaseId, reviewedCaseIds));
        long totalSpecies = reviewedCases.stream()
                .map(CaseInfo::getTreeSpecies)
                .filter(StringUtils::hasText)
                .distinct()
                .count();
        CaseStatsVO stats = new CaseStatsVO(totalCases, totalSpecies, totalImages);
        stats.setGraphNodeCount(reviewedCases.stream().map(CaseInfo::getGraphNodeCount).filter(Objects::nonNull).mapToLong(Integer::longValue).sum());
        stats.setGraphRelationCount(reviewedCases.stream().map(CaseInfo::getGraphRelationCount).filter(Objects::nonNull).mapToLong(Integer::longValue).sum());
        stats.setTopSpecies(groupTop(reviewedCases, CaseInfo::getTreeSpecies, 5));
        stats.setRegionDistribution(groupTop(reviewedCases, CaseInfo::getRegion, Integer.MAX_VALUE));
        stats.setEffectLevelDistribution(groupTop(reviewedCases, CaseInfo::getEffectLevel, Integer.MAX_VALUE));
        return stats;
    }

    private CaseInfo requirePublicCase(Long caseId) {
        CaseInfo caseInfo = caseInfoMapper.selectById(caseId);
        if (caseInfo == null || !PUBLIC_DATA_STATUS.equals(caseInfo.getDataStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "案例不存在或未公开");
        }
        return caseInfo;
    }

    private List<CaseSymptom> fetchSymptoms(Long caseId) {
        return defaultList(caseSymptomMapper.selectList(new LambdaQueryWrapper<CaseSymptom>()
                .eq(CaseSymptom::getCaseId, caseId)
                .orderByDesc(CaseSymptom::getIsPrimarySymptom)
                .orderByAsc(CaseSymptom::getId)));
    }

    private List<CaseCause> fetchCauses(Long caseId) {
        return defaultList(caseCauseMapper.selectList(new LambdaQueryWrapper<CaseCause>()
                .eq(CaseCause::getCaseId, caseId)
                .orderByDesc(CaseCause::getIsPrimary)
                .orderByAsc(CaseCause::getId)));
    }

    private List<CaseMeasure> fetchMeasures(Long caseId) {
        return defaultList(caseMeasureMapper.selectList(new LambdaQueryWrapper<CaseMeasure>()
                .eq(CaseMeasure::getCaseId, caseId)
                .orderByAsc(CaseMeasure::getMeasureOrder)
                .orderByAsc(CaseMeasure::getId)));
    }

    private List<CaseEffect> fetchEffects(Long caseId) {
        return defaultList(caseEffectMapper.selectList(new LambdaQueryWrapper<CaseEffect>()
                .eq(CaseEffect::getCaseId, caseId)
                .orderByAsc(CaseEffect::getId)));
    }

    private List<CaseImage> fetchCaseImages(Long caseId) {
        return defaultList(caseImageMapper.selectList(new LambdaQueryWrapper<CaseImage>()
                .eq(CaseImage::getCaseId, caseId)
                .orderByAsc(CaseImage::getSortOrder)
                .orderByAsc(CaseImage::getId)));
    }

    private String resolvePrimarySymptom(List<CaseSymptom> symptoms) {
        if (symptoms.isEmpty()) {
            return "";
        }
        CaseSymptom symptom = symptoms.getFirst();
        return firstNonBlank(symptom.getNormalizedName(), symptom.getSymptomType(), symptom.getSymptomDesc());
    }

    private String resolvePrimaryCause(List<CaseCause> causes) {
        if (causes.isEmpty()) {
            return "";
        }
        CaseCause cause = causes.getFirst();
        return firstNonBlank(cause.getNormalizedName(), cause.getCauseName(), cause.getCauseType());
    }

    private CaseListVO toCaseListVO(CaseInfo caseInfo) {
        CaseListVO vo = new CaseListVO();
        BeanUtils.copyProperties(caseInfo, vo);
        vo.setCaseCode(defaultText(caseInfo.getCaseCode(), ""));
        vo.setCaseName(defaultText(caseInfo.getCaseName(), "未命名案例"));
        vo.setTreeSpecies(defaultText(caseInfo.getTreeSpecies(), "未标注树种"));
        vo.setRegion(defaultText(caseInfo.getRegion(), ""));
        vo.setSiteType(defaultText(caseInfo.getSiteType(), ""));
        vo.setHealthStatus(defaultText(caseInfo.getHealthStatus(), ""));
        vo.setEffectLevel(defaultText(caseInfo.getEffectLevel(), ""));
        vo.setSourceName(defaultText(caseInfo.getSourceName(), ""));
        vo.setSourceType(defaultText(caseInfo.getSourceType(), ""));
        vo.setTreeCategory(defaultText(caseInfo.getTreeCategory(), ""));
        vo.setDataStatus(defaultText(caseInfo.getDataStatus(), ""));
        vo.setDataStatusDesc(dataStatusDesc(caseInfo.getDataStatus()));
        return vo;
    }

    private List<CaseStatsVO.NameValueVO> groupTop(List<CaseInfo> cases, Function<CaseInfo, String> getter, int limit) {
        return cases.stream()
                .map(getter)
                .filter(StringUtils::hasText)
                .collect(Collectors.groupingBy(value -> value, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted((left, right) -> Long.compare(right.getValue(), left.getValue()))
                .limit(limit)
                .map(entry -> new CaseStatsVO.NameValueVO(entry.getKey(), entry.getValue()))
                .toList();
    }

    private String dataStatusDesc(String dataStatus) {
        return switch (dataStatus == null ? "" : dataStatus) {
            case "draft" -> "草稿";
            case "pending" -> "待审核";
            case "reviewed" -> "已审核";
            default -> "未知";
        };
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return "";
    }

    private String defaultText(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value : defaultValue;
    }

    private <T> List<T> defaultList(List<T> values) {
        return Objects.requireNonNullElse(values, Collections.emptyList());
    }
}
