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
 * 生境信息表实体。
 */
@Data
@TableName("case_environment")
public class CaseEnvironment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("site_condition")
    private String siteCondition;

    @TableField("soil_condition")
    private String soilCondition;

    @TableField("moisture_condition")
    private String moistureCondition;

    @TableField("light_condition")
    private String lightCondition;

    @TableField("ventilation_condition")
    private String ventilationCondition;

    @TableField("temperature_condition")
    private String temperatureCondition;

    @TableField("human_disturbance")
    private String humanDisturbance;

    @TableField("surrounding_desc")
    private String surroundingDesc;

    @TableField("environment_diagnosis")
    private String environmentDiagnosis;

    @TableField("environment_tags")
    private String environmentTags;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
