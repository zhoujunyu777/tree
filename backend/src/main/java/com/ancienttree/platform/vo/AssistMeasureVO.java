package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "辅助抽取-养护措施候选")
public class AssistMeasureVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "措施类型")
    private String measureType;

    @Schema(description = "措施名称")
    private String measureName;

    @Schema(description = "目标部位")
    private String targetPart;

    @Schema(description = "措施描述")
    private String measureDesc;

    @Schema(description = "措施目的")
    private String measurePurpose;

    @Schema(description = "执行时间")
    private String executionTime;

    @Schema(description = "执行周期")
    private String executionCycle;

    @Schema(description = "措施顺序")
    private Integer measureOrder;

    @Schema(description = "标准化名称")
    private String normalizedName;

    @Schema(description = "判定依据")
    private String measureBasis;
}
