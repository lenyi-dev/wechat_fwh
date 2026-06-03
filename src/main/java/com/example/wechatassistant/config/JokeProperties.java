package com.example.wechatassistant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "joke")
public class JokeProperties {

    private String fallbackApiUrl;
    private String fallbackApiKey;
}
