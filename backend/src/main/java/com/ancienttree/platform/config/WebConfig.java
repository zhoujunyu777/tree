package com.ancienttree.platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web 配置类。
 * 用于处理静态资源映射与基础 MVC 行为。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final UploadProperties uploadProperties;

    public WebConfig(UploadProperties uploadProperties) {
        this.uploadProperties = uploadProperties;
    }

    /**
     * 配置静态资源映射。
     * <p>
     * 数据库中的图片路径保持为 /images/**，并映射到本地 uploads/images/** 目录。
     * 由于项目设置了 context-path=/api，浏览器最终访问路径为 /api/images/**。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadRoot = Paths.get(uploadProperties.getUploadDir()).toAbsolutePath().normalize();
        String imageLocation = uploadRoot.resolve("images").toUri().toString();

        registry.addResourceHandler("/images/**")
                .addResourceLocations(imageLocation);

        registry.addResourceHandler("/static/**", "/public/**", "/resources/**", "/webjars/**")
                .addResourceLocations(
                        "classpath:/static/",
                        "classpath:/public/",
                        "classpath:/resources/",
                        "classpath:/META-INF/resources/webjars/");
    }

    /**
     * 配置内容协商，避免通过路径扩展名参与路由判断。
     */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.favorPathExtension(false);
    }
}
