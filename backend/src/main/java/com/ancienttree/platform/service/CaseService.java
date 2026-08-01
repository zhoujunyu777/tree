package com.ancienttree.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.vo.CaseDetailVO;
import com.ancienttree.platform.vo.CaseListVO;
import com.ancienttree.platform.vo.CaseStatsVO;

import java.util.List;

/**
 * 案例查询服务。
 */
public interface CaseService {

    /**
     * 分页查询案例列表。
     */
    IPage<CaseListVO> pageCases(String keyword,
                                String treeSpecies,
                                String region,
                                String siteType,
                                String healthStatus,
                                String effectLevel,
                                String sourceType,
                                String treeCategory,
                                Long current,
                                Long size);

    /**
     * 查询案例详情。
     */
    CaseDetailVO getCaseDetail(Long caseId);

    /**
     * 查询案例图片列表。
     */
    List<CaseImage> listCaseImages(Long caseId);

    /**
     * 查询案例统计信息。
     */
    CaseStatsVO getCaseStats();
}
