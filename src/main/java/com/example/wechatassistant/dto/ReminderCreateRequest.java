package com.example.wechatassistant.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ReminderCreateRequest {

    @NotBlank(message = "openid不能为空")
    private String openid;

    @NotBlank(message = "提醒时间不能为空")
    private String remindTime;

    @NotBlank(message = "提醒内容不能为空")
    private String content;
}
