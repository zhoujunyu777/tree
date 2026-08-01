package com.ancienttree.platform.common.dto;

import lombok.Data;

/**
 * 文件上传响应DTO
 *
 * @author Smart Teaching Platform Team
 */
@Data
public class FileUploadResponse {
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private String uploadTime;
}