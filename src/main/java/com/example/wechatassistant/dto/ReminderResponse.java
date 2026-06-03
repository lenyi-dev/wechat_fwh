package com.example.wechatassistant.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReminderResponse {

    private Long id;
    private Long userId;
    private String content;
    private LocalDateTime remindTime;
    private Integer status;
    private LocalDateTime createTime;
}
