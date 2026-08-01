package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serial;
import java.io.Serializable;

@Schema(description = "批量知识图谱同步单案例结果")
public class BatchGraphSyncItemVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "案例ID", example = "1")
    private Long caseId;

    @Schema(description = "案例编号", example = "ATC_2026_001")
    private String caseCode;

    @Schema(description = "案例名称", example = "银杏复壮案例")
    private String caseName;

    @Schema(description = "数据状态", example = "reviewed")
    private String dataStatus;

    @Schema(description = "数据状态说明", example = "已审核")
    private String dataStatusDesc;

    @Schema(description = "是否同步成功", example = "true")
    private Boolean success;

    @Schema(description = "节点数", example = "18")
    private Integer nodeCount;

    @Schema(description = "关系数", example = "24")
    private Integer relationCount;

    @Schema(description = "同步结果说明", example = "同步成功")
    private String message;

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getCaseCode() {
        return caseCode;
    }

    public void setCaseCode(String caseCode) {
        this.caseCode = caseCode;
    }

    public String getCaseName() {
        return caseName;
    }

    public void setCaseName(String caseName) {
        this.caseName = caseName;
    }

    public String getDataStatus() {
        return dataStatus;
    }

    public void setDataStatus(String dataStatus) {
        this.dataStatus = dataStatus;
    }

    public String getDataStatusDesc() {
        return dataStatusDesc;
    }

    public void setDataStatusDesc(String dataStatusDesc) {
        this.dataStatusDesc = dataStatusDesc;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Integer getNodeCount() {
        return nodeCount;
    }

    public void setNodeCount(Integer nodeCount) {
        this.nodeCount = nodeCount;
    }

    public Integer getRelationCount() {
        return relationCount;
    }

    public void setRelationCount(Integer relationCount) {
        this.relationCount = relationCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
