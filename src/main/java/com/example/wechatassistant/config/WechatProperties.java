package com.example.wechatassistant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "wechat")
public class WechatProperties {

    private String appId;
    private String appSecret;
    private String token;
    private String apiBaseUrl = "https://api.weixin.qq.com";
    private long tokenRefreshIntervalMs = 6600000;
}
