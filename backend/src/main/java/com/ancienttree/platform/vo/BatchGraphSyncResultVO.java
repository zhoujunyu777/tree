package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "批量知识图谱同步结果")
public class BatchGraphSyncResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "本次符合条件的已审核案例总数", example = "67")
    private Integer totalCount = 0;

    @Schema(description = "同步成功数", example = "65")
    private Integer successCount = 0;

    @Schema(description = "同步失败数", example = "2")
    private Integer failCount = 0;

    @Schema(description = "跳过数", example = "0")
    private Integer skippedCount = 0;

    @Schema(description = "逐案例同步结果")
    private List<BatchGraphSyncItemVO> items = new ArrayList<>();

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    public Integer getFailCount() {
        return failCount;
    }

    public void setFailCount(Integer failCount) {
        this.failCount = failCount;
    }

    public Integer getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(Integer skippedCount) {
        this.skippedCount = skippedCount;
    }

    public List<BatchGraphSyncItemVO> getItems() {
        return items;
    }

    public void setItems(List<BatchGraphSyncItemVO> items) {
        this.items = items;
    }
}
