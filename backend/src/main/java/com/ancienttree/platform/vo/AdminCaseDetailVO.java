package com.ancienttree.platform.vo;

import com.ancienttree.platform.entity.CaseEnvironment;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.entity.CaseTreeProfile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理端案例详情。
 */
@Data
@Schema(description = "管理端案例详情")
public class AdminCaseDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "案例主表信息")
    private CaseInfo caseInfo;

    @Schema(description = "树木基础信息")
    private CaseTreeProfile treeProfile;

    @Schema(description = "生境信息")
    private CaseEnvironment environment;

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

    @Schema(description = "数据状态说明")
    private String dataStatusDesc;
}
