package com.ancienttree.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class KnowledgeQuestionDTO {

    @NotBlank(message = "问题不能为空")
    @Size(max = 500, message = "问题不能超过500字")
    private String question;

    @Size(max = 100, message = "树种不能超过100字")
    private String treeSpecies;

    @Min(value = 1, message = "返回案例数不能小于1")
    @Max(value = 5, message = "返回案例数不能大于5")
    private Integer limit = 3;
}
