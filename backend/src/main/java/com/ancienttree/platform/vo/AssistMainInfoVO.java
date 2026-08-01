package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "辅助抽取-案例基础信息候选")
public class AssistMainInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "案例编号")
    private String caseCode;

    @Schema(description = "案例名称")
    private String caseName;

    @Schema(description = "树种名称")
    private String treeSpecies;

    @Schema(description = "树木品种")
    private String treeVariety;

    @Schema(description = "树木类别")
    private String treeCategory;

    @Schema(description = "所在地区")
    private String region;

    @Schema(description = "具体位置")
    private String specificLocation;

    @Schema(description = "立地类型")
    private String siteType;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "来源名称")
    private String sourceName;

    @Schema(description = "来源页码")
    private String sourcePage;

    @Schema(description = "健康状态")
    private String healthStatus;

    @Schema(description = "衰弱等级：0正常/1轻度/2中度/3重度/4濒危")
    private Integer weaknessLevel;

    @Schema(description = "衰弱等级依据")
    private String weaknessLevelBasis;

    @Schema(description = "效果等级")
    private String effectLevel;

    @Schema(description = "观察周期")
    private String observationPeriod;

    @Schema(description = "数据状态")
    private String dataStatus;

    @Schema(description = "案例摘要")
    private String summary;

    @Schema(description = "诊断描述")
    private String diagnosisDesc;

    @Schema(description = "效果描述")
    private String effectDesc;

    @Schema(description = "原始文本")
    private String rawText;
}
