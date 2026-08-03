package com.ancienttree.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MonitoringRecordSaveDTO {

    @NotNull(message = "巡查时间不能为空")
    private LocalDateTime observedAt;

    @Min(value = 0, message = "健康分数不能小于0")
    @Max(value = 100, message = "健康分数不能大于100")
    private Integer healthScore;

    @Size(max = 100, message = "生长状态不能超过100字")
    private String growthStatus;

    @Size(max = 500, message = "树冠情况不能超过500字")
    private String crownCondition;

    @Size(max = 500, message = "土壤情况不能超过500字")
    private String soilCondition;

    @Size(max = 500, message = "病虫害情况不能超过500字")
    private String pestCondition;

    @Size(max = 100, message = "水分状况不能超过100字")
    private String moistureLevel;

    @Size(max = 50, message = "风险等级不能超过50字")
    private String riskLevel;

    private String actionTaken;

    private LocalDateTime nextInspectionAt;

    @Size(max = 100, message = "巡查人员不能超过100字")
    private String operatorName;

    private String imagePaths;

    private String notes;
}
