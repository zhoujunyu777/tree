package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "案例主信息批量导入结果")
public class CaseImportResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "读取到的数据行数", example = "10")
    private Integer totalRows = 0;

    @Schema(description = "导入成功条数", example = "8")
    private Integer successCount = 0;

    @Schema(description = "导入失败条数", example = "2")
    private Integer failCount = 0;

    @Schema(description = "导入模式", example = "skipDuplicate")
    private String mode;

    @Schema(description = "失败明细")
    private List<CaseImportFailItemVO> failItems = new ArrayList<>();

    public void addSuccess() {
        this.successCount++;
    }

    public void addFail(Integer rowNumber, String caseCode, String reason) {
        this.failCount++;
        this.failItems.add(new CaseImportFailItemVO(rowNumber, caseCode, reason));
    }
}
