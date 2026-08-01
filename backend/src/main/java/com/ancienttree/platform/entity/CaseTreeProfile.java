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
 * 树木基础信息表实体。
 */
@Data
@TableName("case_tree_profile")
public class CaseTreeProfile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("tree_age")
    private String treeAge;

    @TableField("planting_time")
    private String plantingTime;

    @TableField("tree_height")
    private String treeHeight;

    @TableField("dbh")
    private String dbh;

    @TableField("ground_diameter")
    private String groundDiameter;

    @TableField("crown_width")
    private String crownWidth;

    @TableField("growth_status")
    private String growthStatus;

    @TableField("growth_status_basis")
    private String growthStatusBasis;

    @TableField("preservation_grade")
    private String preservationGrade;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
