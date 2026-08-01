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
 * 图谱映射表实体。
 */
@Data
@TableName("case_entity_relation")
public class CaseEntityRelation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("source_entity_type")
    private String sourceEntityType;

    @TableField("source_entity_name")
    private String sourceEntityName;

    @TableField("relation_type")
    private String relationType;

    @TableField("target_entity_type")
    private String targetEntityType;

    @TableField("target_entity_name")
    private String targetEntityName;

    @TableField("source_text")
    private String sourceText;

    @TableField("relation_basis")
    private String relationBasis;

    @TableField("is_verified")
    private Boolean isVerified;

    @TableField("confidence_level")
    private String confidenceLevel;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
