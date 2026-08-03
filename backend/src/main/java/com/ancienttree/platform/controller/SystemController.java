package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.mapper.CaseInfoMapper;
import com.ancienttree.platform.service.AiTreeDiagnosisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/system")
@Tag(name = "系统状态", description = "部署健康检查与演示能力概览")
public class SystemController {

    private final CaseInfoMapper caseInfoMapper;
    private final AiTreeDiagnosisService diagnosisService;

    public SystemController(CaseInfoMapper caseInfoMapper,
                            AiTreeDiagnosisService diagnosisService) {
        this.caseInfoMapper = caseInfoMapper;
        this.diagnosisService = diagnosisService;
    }

    @GetMapping("/health")
    @Operation(summary = "服务健康检查")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("application", "名木古树养护救治案例库平台");
        data.put("database", "UP");
        data.put("caseCount", caseInfoMapper.selectCount(null));
        data.put("aiMode", diagnosisService.status().get("availableMode"));
        data.put("features", new String[]{"案例知识图谱", "案例循证问答", "多模态健康初筛", "巡查趋势闭环"});
        data.put("checkedAt", LocalDateTime.now());
        return Result.success(data);
    }
}
