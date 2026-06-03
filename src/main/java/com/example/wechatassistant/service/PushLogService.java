package com.example.wechatassistant.service;

public interface PushLogService {

    void record(Long userId, String pushType, String pushContent, String result);
}
