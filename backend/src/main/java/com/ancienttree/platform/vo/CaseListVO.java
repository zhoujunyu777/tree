package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 案例列表视图对象。
 */
@Data
@Schema(description = "案例列表项")
public class CaseListVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "案例ID", example = "1")
    private Long caseId;

    @Schema(description = "案例编号", example = "ATC_2026_001")
    private String caseCode;

    @Schema(description = "案例名称", example = "海淀区某街道路侧银杏复壮案例")
    private String caseName;

    @Schema(description = "树种名称", example = "银杏")
    private String treeSpecies;

    @Schema(description = "所在地区", example = "北京市海淀区")
    private String region;

    @Schema(description = "立地类型", example = "道路")
    private String siteType;

    @Schema(description = "健康状态描述", example = "生长不良")
    private String healthStatus;

    @Schema(description = "效果等级", example = "较好")
    private String effectLevel;

    @Schema(description = "来源名称", example = "《树木医生手册-北方城市主要树木衰弱原因诊断及复壮技术》")
    private String sourceName;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "树木类别")
    private String treeCategory;

    @Schema(description = "数据状态")
    private String dataStatus;

    @Schema(description = "数据状态说明")
    private String dataStatusDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
