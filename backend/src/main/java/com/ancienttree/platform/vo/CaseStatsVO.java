package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案例首页统计信息")
public class CaseStatsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "案例总数")
    private Long totalCases;

    @Schema(description = "树种总数")
    private Long totalSpecies;

    @Schema(description = "图片总数")
    private Long totalImages;

    @Schema(description = "已审核案例数")
    private Long reviewedCaseCount;

    @Schema(description = "树种数")
    private Long speciesCount;

    @Schema(description = "图片资源数")
    private Long imageCount;

    @Schema(description = "图谱节点数")
    private Long graphNodeCount;

    @Schema(description = "图谱关系数")
    private Long graphRelationCount;

    @Schema(description = "图谱节点数和关系数统计口径说明")
    private String graphStatDesc;

    @Schema(description = "树种 Top5")
    private List<NameValueVO> topSpecies;

    @Schema(description = "地区分布")
    private List<NameValueVO> regionDistribution;

    @Schema(description = "效果等级分布")
    private List<NameValueVO> effectLevelDistribution;

    public CaseStatsVO(Long totalCases, Long totalSpecies, Long totalImages) {
        this.totalCases = totalCases;
        this.totalSpecies = totalSpecies;
        this.totalImages = totalImages;
        this.reviewedCaseCount = totalCases;
        this.speciesCount = totalSpecies;
        this.imageCount = totalImages;
        this.graphStatDesc = "图谱节点数和关系数为已审核案例单案例图谱同步结果的累计值。";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "名称-数量统计项")
    public static class NameValueVO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "名称")
        private String name;

        @Schema(description = "数量")
        private Long value;
    }
}
