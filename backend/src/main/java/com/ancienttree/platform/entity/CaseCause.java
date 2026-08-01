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
 * 衰弱原因表实体。
 */
@Data
@TableName("case_cause")
public class CaseCause implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("cause_type")
    private String causeType;

    @TableField("cause_name")
    private String causeName;

    @TableField("cause_desc")
    private String causeDesc;

    @TableField("is_primary")
    private Boolean isPrimary;

    @TableField("evidence_desc")
    private String evidenceDesc;

    @TableField("normalized_name")
    private String normalizedName;

    @TableField("cause_basis")
    private String causeBasis;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
