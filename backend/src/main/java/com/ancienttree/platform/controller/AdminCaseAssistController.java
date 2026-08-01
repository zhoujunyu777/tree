package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.dto.AssistExtractRequestDTO;
import com.ancienttree.platform.service.CaseAssistExtractService;
import com.ancienttree.platform.service.DocumentTextExtractService;
import com.ancienttree.platform.vo.CaseAssistExtractVO;
import com.ancienttree.platform.vo.DocumentTextExtractResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;

@RestController
@RequestMapping("/admin/cases")
@Tag(name = "管理员案例辅助抽取", description = "调用 DeepSeek 从案例原文抽取结构化候选字段，供人工校核")
public class AdminCaseAssistController {

    private final CaseAssistExtractService caseAssistExtractService;
    private final DocumentTextExtractService documentTextExtractService;

    public AdminCaseAssistController(CaseAssistExtractService caseAssistExtractService,
                                     DocumentTextExtractService documentTextExtractService) {
        this.caseAssistExtractService = caseAssistExtractService;
        this.documentTextExtractService = documentTextExtractService;
    }

    @PostMapping("/assist-extract")
    @Operation(summary = "案例文本辅助抽取",
            description = "将 OCR 后的案例文本粘贴到系统，由 DeepSeek 生成结构化候选字段。" +
                    "返回结果仅供人工校核，不直接写入数据库。")
    public Result<CaseAssistExtractVO> assistExtract(@Valid @RequestBody AssistExtractRequestDTO request) {
        return Result.success(caseAssistExtractService.extractFromText(request));
    }

    @PostMapping(value = "/assist-extract-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "案例文件辅助抽取",
            description = "上传 txt、docx 或可复制文本 PDF，先提取文本，再复用 DeepSeek 文本抽取能力生成结构化候选字段。")
    public Result<CaseAssistExtractVO> assistExtractFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String sourceName,
            @RequestParam(required = false) String sourcePage,
            @RequestParam(required = false, defaultValue = "书籍") String sourceType) {
        DocumentTextExtractResultVO document = documentTextExtractService.extractText(file);
        if (!StringUtils.hasText(document.getText())) {
            throw new BusinessException(400, "未能从文件中提取有效文本");
        }
        if (document.getText().length() > 12000) {
            throw new BusinessException(400, "文件文本过长，请分段抽取");
        }

        CaseAssistExtractVO result = caseAssistExtractService.extractFromText(
                document.getText(), sourceName, sourcePage, sourceType);
        result.setFileName(document.getFileName());
        result.setFileType(document.getFileType());
        result.setExtractedTextLength(document.getExtractedTextLength());
        result.setOcrUsed(Boolean.TRUE.equals(document.getOcrUsed()));
        if (result.getWarnings() == null) {
            result.setWarnings(new ArrayList<>());
        }
        if (document.getWarnings() != null && !document.getWarnings().isEmpty()) {
            result.getWarnings().addAll(document.getWarnings());
        }
        return Result.success(result);
    }
}
