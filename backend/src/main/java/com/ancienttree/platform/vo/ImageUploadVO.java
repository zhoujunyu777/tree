package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 案例图片文件上传响应。
 */
@Data
@Schema(description = "案例图片文件上传响应")
public class ImageUploadVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "保存到 case_image.image_path 的相对路径")
    private String imagePath;

    @Schema(description = "浏览器可访问的图片地址")
    private String imageUrl;

    @Schema(description = "原始文件名")
    private String originalFilename;

    @Schema(description = "文件大小，单位字节")
    private Long fileSize;

    @Schema(description = "文件 Content-Type")
    private String contentType;

    @Schema(description = "图片类型，原样返回便于前端扩展")
    private String imageType;

    @Schema(description = "图片标题，原样返回便于前端扩展")
    private String imageTitle;
}
