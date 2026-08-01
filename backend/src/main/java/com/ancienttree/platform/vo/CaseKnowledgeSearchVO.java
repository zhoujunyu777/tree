package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 案例知识检索结果。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案例知识检索结果")
public class CaseKnowledgeSearchVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "命中案例总数", example = "2")
    private Integer total;

    @Schema(description = "案例检索结果列表")
    private List<CaseKnowledgeSearchItemVO> records;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "案例知识检索结果项")
    public static class CaseKnowledgeSearchItemVO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "案例ID", example = "2")
        private Long caseId;

        @Schema(description = "案例编号", example = "ATC_2026_002")
        private String caseCode;

        @Schema(description = "案例名称", example = "工体北路国槐复壮案例")
        private String caseName;

        @Schema(description = "树种", example = "国槐")
        private String treeSpecies;

        @Schema(description = "所在地区", example = "北京市朝阳区")
        private String region;

        @Schema(description = "立地类型", example = "道路")
        private String siteType;

        @Schema(description = "健康状态", example = "长势衰弱")
        private String healthStatus;

        @Schema(description = "效果等级", example = "较好")
        private String effectLevel;

        @Schema(description = "案例摘要")
        private String summary;

        @Schema(description = "匹配分数", example = "5.5")
        private Double score;

        @Schema(description = "命中知识点数量", example = "3")
        private Integer matchedCount;

        @Schema(description = "命中知识点列表")
        private List<MatchedKnowledgeItemVO> matchedItems;

        @Schema(description = "规则加权评分明细")
        private List<ScoreDetailVO> scoreDetail;

        @Schema(description = "匹配解释")
        private String matchReason;

        @Schema(description = "推荐参考措施")
        private List<String> recommendedMeasures;

        @Schema(description = "相关效果")
        private List<String> relatedEffects;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "命中的知识点")
    public static class MatchedKnowledgeItemVO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "中文类型", example = "树种")
        private String type;

        @Schema(description = "原始类型", example = "TreeSpecies")
        private String rawType;

        @Schema(description = "命中的知识实体名称", example = "国槐")
        private String name;

        @Schema(description = "命中权重", example = "1.5")
        private Double weight;

        @Schema(description = "关系中文名", example = "属于树种")
        private String relationType;

        @Schema(description = "关系英文编码", example = "BELONGS_TO_SPECIES")
        private String relationTypeCode;
    }
}
