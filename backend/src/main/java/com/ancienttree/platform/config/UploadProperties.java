package com.ancienttree.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 文件上传/下载配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "file.upload")
public class UploadProperties {
    private String dir = "./uploads";

    // 为了Spring Boot配置绑定，提供标准的getter/setter
    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }
    
    // 为了向后兼容，提供uploadDir的getter
    public String getUploadDir() {
        return dir;
    }
    
    // 为了向后兼容，提供uploadDir的setter
    public void setUploadDir(String uploadDir) {
        this.dir = uploadDir;
    }
}
