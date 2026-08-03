package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.dto.AiDiagnosisTextRequestDTO;
import com.ancienttree.platform.service.AiTreeDiagnosisService;
import com.ancienttree.platform.vo.AiDiagnosisVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/ai")
@Tag(name = "AI健康诊断", description = "树木图片与现场描述联合分析、养护建议和相似案例推荐")
public class AiTreeDiagnosisController {

    private final AiTreeDiagnosisService diagnosisService;

    public AiTreeDiagnosisController(AiTreeDiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @PostMapping(value = "/diagnosis", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "树木多模态健康初筛")
    public Result<AiDiagnosisVO> diagnose(
            @RequestParam(required = false) MultipartFile image,
            @RequestParam(required = false) String treeSpecies,
            @RequestParam(required = false) String symptoms,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String notes) {
        return Result.success(diagnosisService.diagnose(image, treeSpecies, symptoms, location, notes));
    }

    @PostMapping(value = "/diagnosis/text", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "基于现场文字的健康初筛")
    public Result<AiDiagnosisVO> diagnoseText(@Valid @RequestBody AiDiagnosisTextRequestDTO request) {
        return Result.success(diagnosisService.diagnose(null, request.getTreeSpecies(), request.getSymptoms(),
                request.getLocation(), request.getNotes()));
    }

    @GetMapping("/status")
    @Operation(summary = "查询AI诊断可用模式")
    public Result<Map<String, Object>> status() {
        return Result.success(diagnosisService.status());
    }
}
