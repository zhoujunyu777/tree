package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.service.GraphService;
import com.ancienttree.platform.vo.CaseKnowledgeSearchVO;
import com.ancienttree.platform.vo.GraphVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 知识图谱查询接口。
 */
@RestController
@RequestMapping("/graph")
@Tag(name = "案例图谱", description = "基于 Neo4j 的案例知识图谱查询接口")
@ConditionalOnBean(Neo4jClient.class)
public class GraphController {

    private final GraphService graphService;

    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping("/case/{caseCode}")
    @Operation(
            summary = "根据案例编号查询单案例图谱",
            description = "返回指定案例编号对应的知识图谱节点与关系数据，适合前端图谱组件直接消费。",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功"),
                    @ApiResponse(responseCode = "404", description = "案例图谱不存在")
            }
    )
    public Result<GraphVO> getCaseGraph(
            @Parameter(description = "案例编号", required = true, example = "ATC_2026_001")
            @PathVariable String caseCode) {
        return Result.success(graphService.getCaseGraph(caseCode));
    }

    @GetMapping("/global")
    @Operation(
            summary = "全局知识图谱查询",
            description = "返回当前 Neo4j 中多个案例融合后的全局知识网络，支持按规模、关键词和节点类型进行基础过滤。",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功")
            }
    )
    public Result<GraphVO> getGlobalGraph(
            @Parameter(description = "图谱规模控制参数，默认 300，最大 1000", example = "300")
            @RequestParam(required = false, defaultValue = "300") Integer limit,
            @Parameter(description = "关键词，按节点名称或主要属性模糊过滤", example = "长势恢复")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "节点类型，可选 Case、TreeSpecies、Symptom、Cause、Measure、Effect、EnvironmentFactor、TreePart、Image", example = "Effect")
            @RequestParam(required = false) String nodeType) {
        return Result.success(graphService.getGlobalGraph(limit, keyword, nodeType));
    }

    @GetMapping("/search-cases")
    @Operation(
            summary = "案例知识检索",
            description = "基于知识图谱实体匹配返回相关案例，支持树种、症状、原因、环境因素、措施和效果等知识维度。",
            responses = {
                    @ApiResponse(responseCode = "200", description = "查询成功")
            }
    )
    public Result<CaseKnowledgeSearchVO> searchCasesByKnowledge(
            @Parameter(description = "综合关键词，可匹配案例名称、摘要、树种、症状、原因、环境因素、措施、效果等", example = "树池")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "树种关键词", example = "国槐")
            @RequestParam(required = false) String treeSpecies,
            @Parameter(description = "症状关键词", example = "叶片焦枯")
            @RequestParam(required = false) String symptom,
            @Parameter(description = "衰弱原因关键词", example = "树池过小")
            @RequestParam(required = false) String cause,
            @Parameter(description = "环境因素关键词", example = "土壤板结")
            @RequestParam(required = false) String environmentFactor,
            @Parameter(description = "养护措施关键词", example = "土壤改良")
            @RequestParam(required = false) String measure,
            @Parameter(description = "效果关键词", example = "长势恢复")
            @RequestParam(required = false) String effect,
            @Parameter(description = "返回数量限制，默认 20，最大 100", example = "20")
            @RequestParam(required = false, defaultValue = "20") Integer limit,
            @Parameter(description = "最低匹配分数，默认 0", example = "1.0")
            @RequestParam(required = false) Double minScore) {
        return Result.success(graphService.searchCasesByKnowledge(keyword, treeSpecies, symptom, cause,
                environmentFactor, measure, effect, limit, minScore));
    }
}
