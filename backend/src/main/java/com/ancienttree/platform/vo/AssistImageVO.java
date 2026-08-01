package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "辅助抽取-图片信息候选")
public class AssistImageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "图片路径")
    private String imagePath;

    @Schema(description = "图片标题")
    private String imageTitle;

    @Schema(description = "图片描述")
    private String imageDesc;

    @Schema(description = "图片类型：生境图/症状图/措施图/效果图/其他")
    private String imageType;

    @Schema(description = "图片来源类型")
    private String imageSourceType;

    @Schema(description = "关联部位")
    private String relatedPart;

    @Schema(description = "关联阶段：诊断前/实施中/复壮后/治理前/治理中/治理后/其他")
    private String relatedStage;

    @Schema(description = "关联实体类型：Symptom/Cause/Measure/Effect/EnvironmentFactor/TreePart/Case")
    private String relatedEntityType;

    @Schema(description = "关联实体名称")
    private String relatedEntityName;

    @Schema(description = "来源页码")
    private String sourcePage;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "判定依据")
    private String imageBasis;
}
