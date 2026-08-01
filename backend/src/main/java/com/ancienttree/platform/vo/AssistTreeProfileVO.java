package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "辅助抽取-树木基础信息候选")
public class AssistTreeProfileVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "树龄")
    private String treeAge;

    @Schema(description = "栽植时间")
    private String plantingTime;

    @Schema(description = "树高")
    private String treeHeight;

    @Schema(description = "胸径")
    private String dbh;

    @Schema(description = "地径")
    private String groundDiameter;

    @Schema(description = "冠幅")
    private String crownWidth;

    @Schema(description = "生长势")
    private String growthStatus;

    @Schema(description = "保护等级")
    private String preservationGrade;

    @Schema(description = "生长势依据")
    private String growthStatusBasis;

    @Schema(description = "备注")
    private String remark;
}
