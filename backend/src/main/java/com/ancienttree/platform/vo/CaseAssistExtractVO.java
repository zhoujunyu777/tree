package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "案例文本辅助抽取结果")
public class CaseAssistExtractVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "抽取方法")
    private String extractMethod;

    @Schema(description = "上传文件名")
    private String fileName;

    @Schema(description = "上传文件类型")
    private String fileType;

    @Schema(description = "提取文本长度")
    private Integer extractedTextLength;

    @Schema(description = "是否使用 OCR")
    private Boolean ocrUsed;

    @Schema(description = "案例基础信息候选")
    private AssistMainInfoVO mainInfo;

    @Schema(description = "树木基础信息候选")
    private AssistTreeProfileVO treeProfile;

    @Schema(description = "生境信息候选")
    private AssistEnvironmentVO environment;

    @Schema(description = "症状信息候选列表")
    private List<AssistSymptomVO> symptoms;

    @Schema(description = "衰弱原因候选列表")
    private List<AssistCauseVO> causes;

    @Schema(description = "养护措施候选列表")
    private List<AssistMeasureVO> measures;

    @Schema(description = "效果评估候选列表")
    private List<AssistEffectVO> effects;

    @Schema(description = "图片信息候选列表")
    private List<AssistImageVO> images;

    @Schema(description = "警告信息")
    private List<String> warnings;
}
