package com.ancienttree.platform.service;

import com.ancienttree.platform.vo.BatchGraphSyncResultVO;
import com.ancienttree.platform.vo.CaseGraphSyncVO;

/**
 * 单案例知识图谱同步服务。
 */
public interface CaseGraphSyncService {

    CaseGraphSyncVO syncCaseGraph(Long caseId);

    BatchGraphSyncResultVO syncReviewedCaseGraphs(boolean onlyOutdated);
}
