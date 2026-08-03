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
@Schema(description = "树木多模态健康诊断结果")
public class AiDiagnosisVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String analysisId;
    private String analysisMode;
    private String model;
    private String imageName;
    private String treeSpecies;
    private Integer healthScore;
    private String healthLevel;
    private String riskLevel;
    private String summary;
    private List<ProblemCandidateVO> likelyProblems;
    private List<MaintenanceActionVO> maintenancePlan;
    private List<ReferenceCaseVO> referenceCases;
    private List<String> inspectionChecklist;
    private List<String> warnings;
    private String disclaimer;
    private LocalDateTime analyzedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProblemCandidateVO implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private String name;
        private Integer confidence;
        private String evidence;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaintenanceActionVO implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private String priority;
        private String action;
        private String purpose;
        private String timing;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReferenceCaseVO implements Serializable {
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
