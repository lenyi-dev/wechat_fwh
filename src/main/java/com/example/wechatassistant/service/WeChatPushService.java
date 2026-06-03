package com.example.wechatassistant.service;

public interface WeChatPushService {

    String getAccessToken();

    void refreshAccessToken();

    boolean sendCustomerServiceMessage(String openid, String content);
}
