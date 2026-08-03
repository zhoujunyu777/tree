package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "基于案例库检索增强的问答结果")
public class KnowledgeAnswerVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String question;
    private String answer;
    private String answerMode;
    private Integer evidenceCount;
    private List<SourceCaseVO> sourceCases;
    private List<String> recommendedMeasures;
    private List<String> evidence;
    private List<String> followUpQuestions;
    private String disclaimer;
    private LocalDateTime answeredAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SourceCaseVO implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private Long caseId;
        private String caseCode;
        private String caseName;
        private String treeSpecies;
        private Double score;
        private String matchReason;
    }
}
