package com.ancienttree.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "siliconflow")
public class SiliconFlowProperties {

    private String apiKey;
    private String apiUrl = "https://api.siliconflow.cn/v1/chat/completions";
    private String model = "deepseek-ai/DeepSeek-V3.2";
    private String visionModel = "Qwen/Qwen2.5-VL-72B-Instruct";
    private boolean diagnosisFallbackEnabled = true;
}
