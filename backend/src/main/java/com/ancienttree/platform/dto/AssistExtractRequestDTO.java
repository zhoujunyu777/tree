package com.ancienttree.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "案例文本辅助抽取请求")
public class AssistExtractRequestDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请输入案例文本")
    @Schema(description = "案例原文", requiredMode = Schema.RequiredMode.REQUIRED)
    private String text;

    @Schema(description = "来源名称", example = "《树木医生手册》")
    private String sourceName;

    @Schema(description = "来源页码", example = "149-166")
    private String sourcePage;

    @Schema(description = "来源类型，默认书籍", example = "书籍")
    private String sourceType;
}
