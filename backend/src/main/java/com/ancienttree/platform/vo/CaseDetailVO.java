package com.ancienttree.platform.vo;

import com.ancienttree.platform.entity.CaseCause;
import com.ancienttree.platform.entity.CaseEffect;
import com.ancienttree.platform.entity.CaseEnvironment;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.entity.CaseMeasure;
import com.ancienttree.platform.entity.CaseSymptom;
import com.ancienttree.platform.entity.CaseTreeProfile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 案例详情视图对象。
 */
@Data
@Schema(description = "案例详情")
public class CaseDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "案例主表信息")
    private CaseInfo caseInfo;

    @Schema(description = "树木基础信息")
    private CaseTreeProfile treeProfile;

    @Schema(description = "生境信息")
    private CaseEnvironment environment;

    @Schema(description = "症状列表")
    private List<CaseSymptom> symptoms;

    @Schema(description = "原因列表")
    private List<CaseCause> causes;

    @Schema(description = "养护措施列表")
    private List<CaseMeasure> measures;

    @Schema(description = "效果评估列表")
    private List<CaseEffect> effects;

    @Schema(description = "图片列表")
    private List<CaseImage> images;

    @Schema(description = "主要症状，优先取主要症状的规范化名称", example = "叶片焦枯")
    private String primarySymptom;

    @Schema(description = "主要原因，优先取主要原因的规范化名称", example = "树池过小")
    private String primaryCause;

    @Schema(description = "主展示图片，优先取排序最靠前的图片")
    private CaseImage primaryImage;

    @Schema(description = "用于图谱/前端跳转展示的案例编号", example = "ATC_2026_001")
    private String graphCaseCode;

    @Schema(description = "数据状态说明")
    private String dataStatusDesc;
}
