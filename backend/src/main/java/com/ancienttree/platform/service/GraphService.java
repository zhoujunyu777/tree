package com.ancienttree.platform.service;

import com.ancienttree.platform.vo.CaseKnowledgeSearchVO;
import com.ancienttree.platform.vo.GraphVO;

/**
 * 图谱服务。
 */
public interface GraphService {

    /**
     * 根据案例编号查询单案例图谱。
     */
    GraphVO getCaseGraph(String caseCode);

    /**
     * 查询全局知识图谱。
     */
    GraphVO getGlobalGraph(Integer limit, String keyword, String nodeType);

    /**
     * 基于知识图谱实体匹配检索相关案例。
     */
    CaseKnowledgeSearchVO searchCasesByKnowledge(String keyword,
                                                 String treeSpecies,
                                                 String symptom,
                                                 String cause,
                                                 String environmentFactor,
                                                 String measure,
                                                 String effect,
                                                 Integer limit,
                                                 Double minScore);
}
