package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "辅助抽取-症状信息候选")
public class AssistSymptomVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "症状部位")
    private String symptomPart;

    @Schema(description = "症状类型")
    private String symptomType;

    @Schema(description = "症状描述")
    private String symptomDesc;

    @Schema(description = "严重程度")
    private String severityLevel;

    @Schema(description = "症状阶段")
    private String symptomStage;

    @Schema(description = "是否主要症状：1是/0否")
    private Integer isPrimarySymptom;

    @Schema(description = "标准化名称")
    private String normalizedName;

    @Schema(description = "判定依据")
    private String symptomBasis;
}
