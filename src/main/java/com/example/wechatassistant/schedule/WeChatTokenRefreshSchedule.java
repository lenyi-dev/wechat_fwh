package com.example.wechatassistant.schedule;

import com.example.wechatassistant.service.WeChatPushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WeChatTokenRefreshSchedule {

    private final WeChatPushService weChatPushService;

    @Scheduled(fixedDelayString = "${wechat.token-refresh-interval-ms:6600000}")
    public void refreshAccessToken() {
        try {
            weChatPushService.refreshAccessToken();
            log.info("WeChat access token refreshed");
        } catch (Exception ex) {
            log.warn("WeChat access token refresh failed", ex);
        }
    }
}
