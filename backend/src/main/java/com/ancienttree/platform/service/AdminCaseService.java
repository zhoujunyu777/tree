package com.ancienttree.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ancienttree.platform.dto.AdminCaseSaveDTO;
import com.ancienttree.platform.vo.AdminCaseDetailVO;
import com.ancienttree.platform.vo.AdminCaseListVO;
import com.ancienttree.platform.vo.CaseImportResultVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 管理端案例维护服务。
 */
public interface AdminCaseService {

    IPage<AdminCaseListVO> pageCases(String keyword,
                                     String treeSpecies,
                                     String region,
                                     String siteType,
                                     String dataStatus,
                                     Long current,
                                     Long size);

    AdminCaseDetailVO getCaseDetail(Long caseId);

    AdminCaseDetailVO createCase(AdminCaseSaveDTO saveDTO);

    AdminCaseDetailVO updateCase(Long caseId, AdminCaseSaveDTO saveDTO);

    byte[] buildImportTemplate();

    CaseImportResultVO importCases(MultipartFile file, String mode);

    void updateStatus(Long caseId, String dataStatus);

    void deleteCase(Long caseId);
}
