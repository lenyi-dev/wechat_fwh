package com.example.wechatassistant.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PushLogEntity {

    private Long id;
    private Long userId;
    private String pushType;
    private String pushContent;
    private LocalDateTime pushTime;
    private String result;
}
