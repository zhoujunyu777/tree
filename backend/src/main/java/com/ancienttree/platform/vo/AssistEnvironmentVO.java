package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "辅助抽取-生境信息候选")
public class AssistEnvironmentVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "立地条件")
    private String siteCondition;

    @Schema(description = "土壤条件")
    private String soilCondition;

    @Schema(description = "水分条件")
    private String moistureCondition;

    @Schema(description = "光照条件")
    private String lightCondition;

    @Schema(description = "通风条件")
    private String ventilationCondition;

    @Schema(description = "温度条件")
    private String temperatureCondition;

    @Schema(description = "人为干扰")
    private String humanDisturbance;

    @Schema(description = "生境标签")
    private String environmentTags;

    @Schema(description = "周边环境描述")
    private String surroundingDesc;

    @Schema(description = "生境诊断")
    private String environmentDiagnosis;
}
