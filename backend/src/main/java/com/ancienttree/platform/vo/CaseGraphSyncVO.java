package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 单案例知识图谱同步结果。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "单案例知识图谱同步结果")
public class CaseGraphSyncVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "案例ID", example = "1")
    private Long caseId;

    @Schema(description = "案例编号", example = "ATC_2026_001")
    private String caseCode;

    @Schema(description = "案例名称", example = "海淀区某街道路侧银杏复壮案例")
    private String caseName;

    @Schema(description = "本次同步预估节点数", example = "16")
    private Integer nodeCount;

    @Schema(description = "本次同步预估关系数", example = "24")
    private Integer relationshipCount;

    @Schema(description = "同步结果说明", example = "单案例知识图谱同步成功")
    private String message;

    @Schema(description = "图谱同步状态：0-未同步，1-已同步，2-同步失败", example = "1")
    private Integer graphSyncStatus;

    @Schema(description = "图谱同步状态说明", example = "已同步")
    private String graphSyncStatusDesc;

    @Schema(description = "最近图谱同步时间")
    private LocalDateTime graphSyncTime;

    @Schema(description = "最近同步节点数", example = "16")
    private Integer graphNodeCount;

    @Schema(description = "最近同步关系数", example = "24")
    private Integer graphRelationCount;

    @Schema(description = "图谱同步结果说明", example = "同步成功")
    private String graphSyncMessage;

    public CaseGraphSyncVO(Long caseId,
                           String caseCode,
                           String caseName,
                           Integer nodeCount,
                           Integer relationshipCount,
                           String message) {
        this.caseId = caseId;
        this.caseCode = caseCode;
        this.caseName = caseName;
        this.nodeCount = nodeCount;
        this.relationshipCount = relationshipCount;
        this.message = message;
    }
}
