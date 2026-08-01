package com.ancienttree.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.dto.AdminCaseSaveDTO;
import com.ancienttree.platform.dto.AdminCaseStatusDTO;
import com.ancienttree.platform.service.AdminCaseService;
import com.ancienttree.platform.service.CaseGraphSyncService;
import com.ancienttree.platform.vo.AdminCaseDetailVO;
import com.ancienttree.platform.vo.AdminCaseListVO;
import com.ancienttree.platform.vo.BatchGraphSyncResultVO;
import com.ancienttree.platform.vo.CaseImportResultVO;
import com.ancienttree.platform.vo.CaseGraphSyncVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

/**
 * 管理端案例维护接口。
 */
@RestController
@RequestMapping("/admin/cases")
@Tag(name = "管理员案例管理", description = "管理端案例基础信息、树木基础信息、生境信息的最小闭环维护接口")
public class AdminCaseController {

    private final AdminCaseService adminCaseService;
    private final CaseGraphSyncService caseGraphSyncService;

    public AdminCaseController(AdminCaseService adminCaseService,
                               ObjectProvider<CaseGraphSyncService> graphSyncProvider) {
        this.adminCaseService = adminCaseService;
        this.caseGraphSyncService = graphSyncProvider.getIfAvailable();
    }

    @GetMapping
    @Operation(summary = "管理端案例分页列表", description = "支持按关键词、树种、地区、立地类型、数据状态筛选。")
    public Result<IPage<AdminCaseListVO>> pageCases(
            @Parameter(description = "关键词，匹配案例名称/编号/摘要", example = "银杏")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "树种名称", example = "银杏")
            @RequestParam(required = false) String treeSpecies,
            @Parameter(description = "所在地区", example = "北京市海淀区")
            @RequestParam(required = false) String region,
            @Parameter(description = "立地类型", example = "道路")
            @RequestParam(required = false) String siteType,
            @Parameter(description = "数据状态：draft/pending/reviewed", example = "draft")
            @RequestParam(required = false) String dataStatus,
            @Parameter(description = "当前页", example = "1")
            @RequestParam(required = false, defaultValue = "1") Long current,
            @Parameter(description = "每页条数", example = "10")
            @RequestParam(required = false, defaultValue = "10") Long size) {
        return Result.success(adminCaseService.pageCases(keyword, treeSpecies, region, siteType, dataStatus, current, size));
    }

    @GetMapping("/import-template")
    @Operation(summary = "下载案例主信息导入模板", description = "下载 Excel 模板，仅包含 case_info 案例主表字段。")
    public ResponseEntity<byte[]> downloadImportTemplate() {
        byte[] content = adminCaseService.buildImportTemplate();
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("case_import_template.xlsx", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(content.length)
                .body(content);
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入案例主信息", description = "上传 Excel 文件批量导入 case_info，不导入症状、原因、措施、效果、图片等子表。")
    public Result<CaseImportResultVO> importCases(
            @Parameter(description = "Excel 文件", required = true) @RequestParam("file") MultipartFile file,
            @Parameter(description = "导入模式：skipDuplicate/updateDuplicate", example = "skipDuplicate")
            @RequestParam(required = false, defaultValue = "skipDuplicate") String mode) {
        return Result.success(adminCaseService.importCases(file, mode));
    }

    @GetMapping("/{id}")
    @Operation(summary = "管理端案例详情", description = "返回 caseInfo、treeProfile、environment 三部分数据。")
    public Result<AdminCaseDetailVO> getCaseDetail(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable("id") Long id) {
        return Result.success(adminCaseService.getCaseDetail(id));
    }

    @PostMapping
    @Operation(summary = "新增案例", description = "一次提交保存 case_info、case_tree_profile、case_environment。")
    public Result<AdminCaseDetailVO> createCase(@Valid @RequestBody AdminCaseSaveDTO saveDTO) {
        return Result.success(adminCaseService.createCase(saveDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "编辑案例", description = "一次提交更新 case_info、case_tree_profile、case_environment；子表不存在时自动新增。")
    public Result<AdminCaseDetailVO> updateCase(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody AdminCaseSaveDTO saveDTO) {
        return Result.success(adminCaseService.updateCase(id, saveDTO));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "修改案例状态", description = "状态值仅支持 draft、pending、reviewed。")
    public Result<Void> updateStatus(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody AdminCaseStatusDTO statusDTO) {
        adminCaseService.updateStatus(id, statusDTO.getDataStatus());
        return Result.success();
    }

    @PostMapping("/{id}/sync-graph")
    @Operation(summary = "同步单案例知识图谱", description = "根据 MySQL 当前案例结构化数据，重建该案例在 Neo4j 中的单案例知识图谱。Neo4j 未安装时返回错误。")
    public Result<CaseGraphSyncVO> syncGraph(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable("id") Long id) {
        if (caseGraphSyncService == null) {
            return Result.error(503, "知识图谱服务未启用（Neo4j 未安装）");
        }
        return Result.success(caseGraphSyncService.syncCaseGraph(id));
    }

    @PostMapping("/sync-graph/batch-reviewed")
    @Operation(summary = "批量同步已审核案例知识图谱", description = "仅同步 data_status=reviewed 的案例，可选择只同步未成功同步的已审核案例。Neo4j 未安装时返回错误。")
    public Result<BatchGraphSyncResultVO> syncReviewedGraphs(
            @Parameter(description = "true 表示只同步 graph_sync_status != 1 的已审核案例", example = "false")
            @RequestParam(required = false, defaultValue = "false") boolean onlyOutdated) {
        if (caseGraphSyncService == null) {
            return Result.error(503, "知识图谱服务未启用（Neo4j 未安装）");
        }
        return Result.success(caseGraphSyncService.syncReviewedCaseGraphs(onlyOutdated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除案例", description = "当前阶段先显式删除树木基础信息和生境信息，再删除案例主表；不维护症状/原因/措施/效果后台数据。")
    public Result<Void> deleteCase(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable("id") Long id) {
        adminCaseService.deleteCase(id);
        return Result.success();
    }
}
