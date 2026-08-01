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
@Schema(description = "案例主信息导入失败明细")
public class CaseImportFailItemVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "Excel 行号", example = "3")
    private Integer rowNumber;

    @Schema(description = "案例编号", example = "ATC_2026_001")
    private String caseCode;

    @Schema(description = "失败原因", example = "案例编号已存在")
    private String reason;
}
