package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "辅助抽取-衰弱原因候选")
public class AssistCauseVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "原因类型")
    private String causeType;

    @Schema(description = "原因名称")
    private String causeName;

    @Schema(description = "原因描述")
    private String causeDesc;

    @Schema(description = "是否主要原因：1是/0否")
    private Integer isPrimary;

    @Schema(description = "证据描述")
    private String evidenceDesc;

    @Schema(description = "标准化名称")
    private String normalizedName;

    @Schema(description = "判定依据")
    private String causeBasis;
}
