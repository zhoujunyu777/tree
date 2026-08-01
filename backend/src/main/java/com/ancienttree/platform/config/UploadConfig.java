package com.ancienttree.platform.config;

import com.ancienttree.platform.util.FileUploadUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 上传配置类
 *
 * @author Smart Teaching Platform Team
 */
@Slf4j
@Component
public class UploadConfig {

    @Autowired
    private UploadProperties uploadProperties;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String configuredPath = uploadProperties.getUploadDir();
        log.info("从配置文件读取的上传路径: {}", configuredPath);
        
        // 如果配置路径是相对路径（包含./或../），则使用项目根路径
        String uploadPath;
        if (configuredPath != null && (configuredPath.startsWith("./") || configuredPath.startsWith("../"))) {
            uploadPath = System.getProperty("user.dir") + "/" + configuredPath.substring(2);
            log.warn("检测到相对路径，转换为绝对路径: {}", uploadPath);
        } else {
            uploadPath = configuredPath;
        }
        
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            throw new RuntimeException("无法创建上传目录：" + uploadPath);
        }
        FileUploadUtil.setUploadDir(uploadPath);
        log.info("文件上传路径设置为: {}", uploadPath);
    }


}