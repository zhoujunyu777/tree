package com.ancienttree.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 名木古树巡查与养护跟踪记录。
 */
@Data
@TableName("tree_monitoring_record")
public class TreeMonitoringRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    @TableField("case_id")
    private Long caseId;

    @TableField("observed_at")
    private LocalDateTime observedAt;

    @TableField("health_score")
    private Integer healthScore;

    @TableField("growth_status")
    private String growthStatus;

    @TableField("crown_condition")
    private String crownCondition;

    @TableField("soil_condition")
    private String soilCondition;

    @TableField("pest_condition")
    private String pestCondition;

    @TableField("moisture_level")
    private String moistureLevel;

    @TableField("risk_level")
    private String riskLevel;

    @TableField("action_taken")
    private String actionTaken;

    @TableField("next_inspection_at")
    private LocalDateTime nextInspectionAt;

    @TableField("operator_name")
    private String operatorName;

    @TableField("image_paths")
    private String imagePaths;

    @TableField("notes")
    private String notes;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
