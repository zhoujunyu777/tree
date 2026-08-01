package com.ancienttree.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.service.CaseService;
import com.ancienttree.platform.vo.CaseDetailVO;
import com.ancienttree.platform.vo.CaseListVO;
import com.ancienttree.platform.vo.CaseStatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 游客案例浏览接口。
 */
@RestController
@RequestMapping("/cases")
@Tag(name = "案例浏览", description = "游客端案例查询、详情浏览、图片查看与首页统计接口")
public class CaseController {

    private final CaseService caseService;

    public CaseController(CaseService caseService) {
        this.caseService = caseService;
    }

    @GetMapping
    @Operation(
            summary = "分页查询案例列表",
            description = "用于案例列表页检索与分页展示，支持按关键词、树种、地区、立地类型筛选。",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功"),
                    @ApiResponse(responseCode = "500", description = "系统异常")
            }
    )
    public Result<IPage<CaseListVO>> pageCases(
            @Parameter(description = "关键词，匹配案例名称/编号/摘要", example = "银杏")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "树种名称", example = "银杏")
            @RequestParam(required = false) String treeSpecies,
            @Parameter(description = "所在地区", example = "北京市海淀区")
            @RequestParam(required = false) String region,
            @Parameter(description = "立地类型", example = "道路")
            @RequestParam(required = false) String siteType,
            @Parameter(description = "健康状态")
            @RequestParam(required = false) String healthStatus,
            @Parameter(description = "效果等级")
            @RequestParam(required = false) String effectLevel,
            @Parameter(description = "来源类型")
            @RequestParam(required = false) String sourceType,
            @Parameter(description = "树木类别")
            @RequestParam(required = false) String treeCategory,
            @Parameter(description = "当前页", example = "1")
            @RequestParam(required = false, defaultValue = "1") Long current,
            @Parameter(description = "每页条数", example = "10")
            @RequestParam(required = false, defaultValue = "10") Long size) {
        return Result.success(caseService.pageCases(keyword, treeSpecies, region, siteType,
                healthStatus, effectLevel, sourceType, treeCategory, current, size));
    }

    @GetMapping("/stats")
    @Operation(
            summary = "查询案例统计信息",
            description = "用于首页概览卡片展示，返回案例总数、树种总数、图片总数。",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功",
                            content = @Content(schema = @Schema(implementation = CaseStatsVO.class),
                                    examples = @ExampleObject(value = "{\"code\":200,\"msg\":\"操作成功\",\"data\":{\"totalCases\":1,\"totalSpecies\":1,\"totalImages\":3}}")))
            }
    )
    public Result<CaseStatsVO> getCaseStats() {
        return Result.success(caseService.getCaseStats());
    }

    @GetMapping("/public-stats")
    @Operation(summary = "查询公开案例统计信息")
    public Result<CaseStatsVO> getPublicCaseStats() {
        return Result.success(caseService.getCaseStats());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "根据案例ID查询案例详情",
            description = "返回案例主表信息及树木基础信息、生境、症状、原因、措施、效果、图片等聚合数据，并补充主症状、主原因、主图等前端友好字段。",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功"),
                    @ApiResponse(responseCode = "404", description = "案例不存在")
            }
    )
    public Result<CaseDetailVO> getCaseDetail(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable("id") Long id) {
        return Result.success(caseService.getCaseDetail(id));
    }

    @GetMapping("/{id}/images")
    @Operation(
            summary = "根据案例ID查询案例图片列表",
            description = "返回指定案例下的全部图片，按排序号和图片ID升序排列，适合前端轮播图或图库展示。",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功"),
                    @ApiResponse(responseCode = "404", description = "案例不存在")
            }
    )
    public Result<List<CaseImage>> listCaseImages(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable("id") Long id) {
        return Result.success(caseService.listCaseImages(id));
    }
}
