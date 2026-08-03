package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.dto.KnowledgeQuestionDTO;
import com.ancienttree.platform.service.GraphService;
import com.ancienttree.platform.service.KnowledgeAssistantService;
import com.ancienttree.platform.vo.CaseKnowledgeSearchVO;
import com.ancienttree.platform.vo.KnowledgeAnswerVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class KnowledgeAssistantServiceImpl implements KnowledgeAssistantService {

    private final GraphService graphService;

    public KnowledgeAssistantServiceImpl(GraphService graphService) {
        this.graphService = graphService;
    }

    @Override
    public KnowledgeAnswerVO ask(KnowledgeQuestionDTO request) {
        int limit = request.getLimit() == null ? 3 : Math.max(1, Math.min(request.getLimit(), 5));
        CaseKnowledgeSearchVO search = graphService.searchCasesByKnowledge(
                request.getQuestion(), request.getTreeSpecies(), null, null,
                null, null, null, limit, 0.0);
        List<CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO> records = search.getRecords() == null
                ? List.of() : search.getRecords();

        KnowledgeAnswerVO result = new KnowledgeAnswerVO();
        result.setQuestion(request.getQuestion());
        result.setAnswerMode("CASE_RAG");
        result.setEvidenceCount(records.size());
        result.setAnsweredAt(LocalDateTime.now());
        result.setDisclaimer("回答基于案例库相似记录自动归纳，仅用于巡查与养护参考；涉及用药、结构安全或濒危古树时应由专业人员现场复核。");

        List<KnowledgeAnswerVO.SourceCaseVO> sources = records.stream()
                .map(record -> new KnowledgeAnswerVO.SourceCaseVO(
                        record.getCaseId(), record.getCaseCode(), record.getCaseName(),
                        record.getTreeSpecies(), record.getScore(), record.getMatchReason()))
                .toList();
        result.setSourceCases(sources);

        Set<String> measures = new LinkedHashSet<>();
        List<String> evidence = new ArrayList<>();
        for (CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO record : records) {
            if (record.getRecommendedMeasures() != null) {
                measures.addAll(record.getRecommendedMeasures());
            }
            if (StringUtils.hasText(record.getMatchReason())) {
                evidence.add(record.getCaseName() + "：" + record.getMatchReason());
            }
        }
        result.setRecommendedMeasures(measures.stream().limit(6).toList());
        result.setEvidence(evidence);
        result.setAnswer(buildAnswer(request, records, result.getRecommendedMeasures()));
        result.setFollowUpQuestions(buildFollowUps(request));
        return result;
    }

    private String buildAnswer(KnowledgeQuestionDTO request,
                               List<CaseKnowledgeSearchVO.CaseKnowledgeSearchItemVO> records,
                               List<String> measures) {
        if (records.isEmpty()) {
            return "当前案例库没有检索到足够相似的已审核记录。建议补充树种、症状部位、发生时间、土壤水分和病虫痕迹后再次提问，并安排现场巡查。";
        }
        String caseNames = records.stream().limit(3)
                .map(record -> "《" + record.getCaseName() + "》")
                .reduce((left, right) -> left + "、" + right)
                .orElse("");
        String measureText = measures.isEmpty()
                ? "先完成树势、土壤和病虫害的分项检查，再制定措施"
                : "可优先参考“" + String.join("、", measures.stream().limit(4).toList()) + "”";
        String speciesText = StringUtils.hasText(request.getTreeSpecies())
                ? "针对" + request.getTreeSpecies().trim() : "针对描述的问题";
        return speciesText + "，案例库检索到 " + records.size() + " 条相关记录，主要参考 " + caseNames
                + "。" + measureText + "。实施后建议记录健康分数、树冠变化、土壤状况和病虫活动，并按周期复查。";
    }

    private List<String> buildFollowUps(KnowledgeQuestionDTO request) {
        String species = StringUtils.hasText(request.getTreeSpecies()) ? request.getTreeSpecies().trim() : "这棵树";
        return List.of(
                species + "的异常主要出现在叶片、枝干还是根际？",
                "近期是否有积水、干旱、施工踩踏或极端天气？",
                "能否补充清晰的整体、叶片正反面和树干近照？"
        );
    }
}
