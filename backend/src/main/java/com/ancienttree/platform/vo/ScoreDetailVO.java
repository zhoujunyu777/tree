package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案例知识检索规则评分明细")
public class ScoreDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "字段编码", example = "treeSpecies")
    private String fieldCode;

    @Schema(description = "字段名称", example = "树种")
    private String fieldName;

    @Schema(description = "命中的具体值", example = "银杏")
    private String matchedValue;

    @Schema(description = "计入分数的权重", example = "3.0")
    private Double weight;

    @Schema(description = "评分原因", example = "树种匹配")
    private String reason;
}
