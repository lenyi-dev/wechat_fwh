package com.example.wechatassistant.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserEntity {

    private Long id;
    private String openid;
    private String nickname;
    private String city;
    private LocalDateTime createTime;
}
