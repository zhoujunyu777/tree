package com.ancienttree.platform.common.dto;

import lombok.Data;

/**
 * 附件响应DTO
 *
 * @author Smart Teaching Platform Team
 */
@Data
public class AttachmentResponse {
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件路径（相对路径，用于下载）
     */
    private String filePath;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 上传时间
     */
    private String uploadTime;
    
    /**
     * 文件类型
     */
    private String fileType;
}