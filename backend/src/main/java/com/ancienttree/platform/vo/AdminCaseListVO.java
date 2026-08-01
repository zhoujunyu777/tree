package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理端案例列表项。
 */
@Data
@Schema(description = "管理端案例列表项")
public class AdminCaseListVO implements Serializable {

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

    @Schema(description = "健康状态", example = "生长不良")
    private String healthStatus;

    @Schema(description = "效果等级", example = "较好")
    private String effectLevel;

    @Schema(description = "数据状态：draft/pending/reviewed", example = "draft")
    private String dataStatus;

    @Schema(description = "数据状态说明")
    private String dataStatusDesc;

    @Schema(description = "图谱同步状态：0-未同步，1-已同步，2-同步失败", example = "0")
    private Integer graphSyncStatus;

    @Schema(description = "图谱同步状态说明", example = "未同步")
    private String graphSyncStatusDesc;

    @Schema(description = "最近图谱同步时间")
    private LocalDateTime graphSyncTime;

    @Schema(description = "最近同步节点数", example = "16")
    private Integer graphNodeCount;

    @Schema(description = "最近同步关系数", example = "24")
    private Integer graphRelationCount;

    @Schema(description = "图谱同步结果说明", example = "同步成功")
    private String graphSyncMessage;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
