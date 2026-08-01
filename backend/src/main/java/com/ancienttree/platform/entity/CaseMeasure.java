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
 * 养护措施表实体。
 */
@Data
@TableName("case_measure")
public class CaseMeasure implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("measure_type")
    private String measureType;

    @TableField("measure_name")
    private String measureName;

    @TableField("target_part")
    private String targetPart;

    @TableField("measure_desc")
    private String measureDesc;

    @TableField("measure_purpose")
    private String measurePurpose;

    @TableField("execution_time")
    private String executionTime;

    @TableField("execution_cycle")
    private String executionCycle;

    @TableField("measure_order")
    private Integer measureOrder;

    @TableField("normalized_name")
    private String normalizedName;

    @TableField("measure_basis")
    private String measureBasis;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
