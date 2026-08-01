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
 * 案例主表实体。
 */
@Data
@TableName("case_info")
public class CaseInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "case_id", type = IdType.AUTO)
    private Long caseId;

    @TableField("case_code")
    private String caseCode;

    @TableField("case_name")
    private String caseName;

    @TableField("tree_species")
    private String treeSpecies;

    @TableField("tree_variety")
    private String treeVariety;

    @TableField("tree_category")
    private String treeCategory;

    @TableField("region")
    private String region;

    @TableField("specific_location")
    private String specificLocation;

    @TableField("site_type")
    private String siteType;

    @TableField("source_type")
    private String sourceType;

    @TableField("source_name")
    private String sourceName;

    @TableField("source_page")
    private String sourcePage;

    @TableField("summary")
    private String summary;

    @TableField("health_status")
    private String healthStatus;

    @TableField("weakness_level")
    private Integer weaknessLevel;

    @TableField("weakness_level_basis")
    private String weaknessLevelBasis;

    @TableField("diagnosis_desc")
    private String diagnosisDesc;

    @TableField("effect_desc")
    private String effectDesc;

    @TableField("effect_level")
    private String effectLevel;

    @TableField("observation_period")
    private String observationPeriod;

    @TableField("raw_text")
    private String rawText;

    @TableField("data_status")
    private String dataStatus;

    @TableField("graph_sync_status")
    private Integer graphSyncStatus;

    @TableField("graph_sync_time")
    private LocalDateTime graphSyncTime;

    @TableField("graph_node_count")
    private Integer graphNodeCount;

    @TableField("graph_relation_count")
    private Integer graphRelationCount;

    @TableField("graph_sync_message")
    private String graphSyncMessage;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
