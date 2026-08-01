package com.ancienttree.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 管理员新增/编辑案例请求。
 */
@Data
@Schema(description = "管理员新增/编辑案例请求")
public class AdminCaseSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "案例主表信息", requiredMode = Schema.RequiredMode.REQUIRED)
    private CaseInfoDTO caseInfo;

    @Schema(description = "树木基础信息")
    private TreeProfileDTO treeProfile;

    @Schema(description = "生境信息")
    private EnvironmentDTO environment;

    @Data
    @Schema(description = "案例主表保存信息")
    public static class CaseInfoDTO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @NotBlank(message = "案例编号不能为空")
        @Schema(description = "案例编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ATC_2026_003")
        private String caseCode;

        @NotBlank(message = "案例名称不能为空")
        @Schema(description = "案例名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "海淀区某街道路侧银杏复壮案例")
        private String caseName;

        @NotBlank(message = "树种名称不能为空")
        @Schema(description = "树种名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "银杏")
        private String treeSpecies;

        @Schema(description = "树木品种", example = "")
        private String treeVariety;

        @Schema(description = "树木类别", example = "落叶乔木")
        private String treeCategory;

        @Schema(description = "所在地区", example = "北京市海淀区")
        private String region;

        @Schema(description = "具体位置", example = "某街道路侧")
        private String specificLocation;

        @Schema(description = "立地类型", example = "道路")
        private String siteType;

        @NotBlank(message = "来源类型不能为空")
        @Schema(description = "来源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "book")
        private String sourceType;

        @NotBlank(message = "来源名称不能为空")
        @Schema(description = "来源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "树木医生手册")
        private String sourceName;

        @Schema(description = "来源页码", example = "P12-P14")
        private String sourcePage;

        @Schema(description = "案例摘要")
        private String summary;

        @Schema(description = "健康状态", example = "生长不良")
        private String healthStatus;

        @Schema(description = "衰弱等级", example = "2")
        private Integer weaknessLevel;

        @Schema(description = "衰弱等级依据")
        private String weaknessLevelBasis;

        @Schema(description = "诊断描述")
        private String diagnosisDesc;

        @Schema(description = "效果描述")
        private String effectDesc;

        @Schema(description = "效果等级", example = "较好")
        private String effectLevel;

        @Schema(description = "观察周期", example = "6个月")
        private String observationPeriod;

        @Schema(description = "原始文本")
        private String rawText;

        @Schema(description = "数据状态：draft/pending/reviewed", example = "draft")
        private String dataStatus;
    }

    @Data
    @Schema(description = "树木基础保存信息")
    public static class TreeProfileDTO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "树龄", example = "约80年")
        private String treeAge;

        @Schema(description = "栽植时间")
        private String plantingTime;

        @Schema(description = "树高", example = "12m")
        private String treeHeight;

        @Schema(description = "胸径", example = "45cm")
        private String dbh;

        @Schema(description = "地径")
        private String groundDiameter;

        @Schema(description = "冠幅")
        private String crownWidth;

        @Schema(description = "生长势", example = "较弱")
        private String growthStatus;

        @Schema(description = "生长势依据")
        private String growthStatusBasis;

        @Schema(description = "保护等级", example = "二级")
        private String preservationGrade;

        @Schema(description = "备注")
        private String remark;
    }

    @Data
    @Schema(description = "生境保存信息")
    public static class EnvironmentDTO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "立地条件")
        private String siteCondition;

        @Schema(description = "土壤条件")
        private String soilCondition;

        @Schema(description = "水分条件")
        private String moistureCondition;

        @Schema(description = "光照条件")
        private String lightCondition;

        @Schema(description = "通风条件")
        private String ventilationCondition;

        @Schema(description = "温度条件")
        private String temperatureCondition;

        @Schema(description = "人为干扰")
        private String humanDisturbance;

        @Schema(description = "周边环境描述")
        private String surroundingDesc;

        @Schema(description = "生境诊断")
        private String environmentDiagnosis;

        @Schema(description = "生境标签，多个可用逗号分隔", example = "土壤板结,树池过小")
        private String environmentTags;
    }
}
