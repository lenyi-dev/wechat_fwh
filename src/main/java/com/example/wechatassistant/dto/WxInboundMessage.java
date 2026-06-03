package com.example.wechatassistant.dto;

import lombok.Data;

@Data
public class WxInboundMessage {

    private String toUserName;
    private String fromUserName;
    private Long createTime;
    private String msgType;
    private String content;
    private String msgId;
    private String event;
    private String eventKey;
}
