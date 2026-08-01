package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "辅助抽取-效果评估候选")
public class AssistEffectVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "效果类型")
    private String effectType;

    @Schema(description = "效果描述")
    private String effectDesc;

    @Schema(description = "效果等级")
    private String effectLevel;

    @Schema(description = "观察时间")
    private String observationTime;

    @Schema(description = "评估依据")
    private String evaluationBasis;

    @Schema(description = "标准化名称")
    private String normalizedName;

    @Schema(description = "判定依据")
    private String effectBasis;
}
