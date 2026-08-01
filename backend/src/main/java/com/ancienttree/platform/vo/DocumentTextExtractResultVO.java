package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "文档文本提取结果")
public class DocumentTextExtractResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "提取文本")
    private String text;

    @Schema(description = "提取文本长度")
    private Integer extractedTextLength;

    @Schema(description = "是否使用 OCR")
    private Boolean ocrUsed = false;

    @Schema(description = "解析警告")
    private List<String> warnings = new ArrayList<>();
}
