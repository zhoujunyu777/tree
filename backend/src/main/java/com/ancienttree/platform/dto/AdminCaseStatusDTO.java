package com.ancienttree.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 管理员修改案例状态请求。
 */
@Data
@Schema(description = "管理员修改案例状态请求")
public class AdminCaseStatusDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "数据状态不能为空")
    @Schema(description = "数据状态：draft/pending/reviewed", requiredMode = Schema.RequiredMode.REQUIRED, example = "reviewed")
    private String dataStatus;
}
