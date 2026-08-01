package com.ancienttree.platform;

import com.ancienttree.platform.config.UploadProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 名木古树养护救治案例库平台 — 后端启动类（当前为最小可运行骨架）。
 */
@MapperScan("com.ancienttree.platform.mapper")
@SpringBootApplication(
    scanBasePackages = "com.ancienttree.platform",
    exclude = {
        // Neo4j 未安装时禁用自动配置，知识图谱功能暂时不可用
        org.springframework.boot.autoconfigure.neo4j.Neo4jAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.neo4j.Neo4jDataAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.neo4j.Neo4jReactiveDataAutoConfiguration.class
    }
)
@EnableConfigurationProperties({UploadProperties.class})
public class SmartTeachingPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartTeachingPlatformApplication.class, args);
    }
}
