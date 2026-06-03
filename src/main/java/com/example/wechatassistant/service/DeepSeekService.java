package com.example.wechatassistant.service;

/**
 * DeepSeek AI 对话服务
 */
public interface DeepSeekService {

    /**
     * 发送对话消息并获取回复
     * @param userMessage 用户消息
     * @return AI 回复内容
     */
    String chat(String userMessage);
}
