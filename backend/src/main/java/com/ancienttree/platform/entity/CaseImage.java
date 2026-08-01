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
 * 图片信息表实体。
 */
@Data
@TableName("case_image")
public class CaseImage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("image_path")
    private String imagePath;

    @TableField("image_title")
    private String imageTitle;

    @TableField("image_desc")
    private String imageDesc;

    @TableField("image_type")
    private String imageType;

    @TableField("image_source_type")
    private String imageSourceType;

    @TableField("related_part")
    private String relatedPart;

    @TableField("related_stage")
    private String relatedStage;

    @TableField("related_entity_type")
    private String relatedEntityType;

    @TableField("related_entity_name")
    private String relatedEntityName;

    @TableField("source_page")
    private String sourcePage;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("image_basis")
    private String imageBasis;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
