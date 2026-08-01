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
 * 效果评估表实体。
 */
@Data
@TableName("case_effect")
public class CaseEffect implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("effect_type")
    private String effectType;

    @TableField("effect_desc")
    private String effectDesc;

    @TableField("effect_level")
    private String effectLevel;

    @TableField("observation_time")
    private String observationTime;

    @TableField("evaluation_basis")
    private String evaluationBasis;

    @TableField("normalized_name")
    private String normalizedName;

    @TableField("effect_basis")
    private String effectBasis;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
