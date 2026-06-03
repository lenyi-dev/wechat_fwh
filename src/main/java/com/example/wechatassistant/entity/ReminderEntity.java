package com.example.wechatassistant.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReminderEntity {

    private Long id;
    private Long userId;
    private String content;
    private LocalDateTime remindTime;
    private Integer status;
    private LocalDateTime createTime;
}
