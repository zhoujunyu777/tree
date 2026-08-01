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
 * 症状信息表实体。
 */
@Data
@TableName("case_symptom")
public class CaseSymptom implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("symptom_part")
    private String symptomPart;

    @TableField("symptom_type")
    private String symptomType;

    @TableField("symptom_desc")
    private String symptomDesc;

    @TableField("severity_level")
    private String severityLevel;

    @TableField("symptom_stage")
    private String symptomStage;

    @TableField("is_primary_symptom")
    private Boolean isPrimarySymptom;

    @TableField("normalized_name")
    private String normalizedName;

    @TableField("symptom_basis")
    private String symptomBasis;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
