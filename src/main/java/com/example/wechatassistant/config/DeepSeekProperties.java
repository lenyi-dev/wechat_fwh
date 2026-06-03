package com.example.wechatassistant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "deepseek")
public class DeepSeekProperties {

    /** 是否启用 DeepSeek */
    private boolean enabled = false;

    /** API 地址 */
    private String baseUrl = "https://api.deepseek.com/v1";

    /** API Key */
    private String apiKey;

    /** 模型名称 */
    private String model = "deepseek-chat";

    /** 温度 */
    private double temperature = 0.7;

    /** 最大输出 token */
    private int maxTokens = 500;
}
