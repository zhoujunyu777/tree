package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.dto.KnowledgeQuestionDTO;
import com.ancienttree.platform.service.KnowledgeAssistantService;
import com.ancienttree.platform.vo.KnowledgeAnswerVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/assistant")
@Tag(name = "智能问答", description = "基于已审核案例及知识实体的检索增强问答")
public class KnowledgeAssistantController {

    private final KnowledgeAssistantService assistantService;

    public KnowledgeAssistantController(KnowledgeAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/ask")
    @Operation(summary = "案例库智能问答")
    public Result<KnowledgeAnswerVO> ask(@Valid @RequestBody KnowledgeQuestionDTO request) {
        return Result.success(assistantService.ask(request));
    }

    @GetMapping("/suggestions")
    @Operation(summary = "获取演示问题")
    public Result<List<String>> suggestions() {
        return Result.success(List.of(
                "古柏出现枝叶稀疏和顶梢枯萎，应该如何检查和养护？",
                "土壤板结会怎样影响古树根系，有哪些改良措施？",
                "台风后古樟主枝劈裂并发现虫害，处理顺序是什么？"
        ));
    }
}
