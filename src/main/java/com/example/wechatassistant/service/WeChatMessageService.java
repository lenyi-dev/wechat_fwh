package com.example.wechatassistant.service;

import com.example.wechatassistant.dto.WxInboundMessage;

public interface WeChatMessageService {

    String handleMessage(WxInboundMessage message);
}
