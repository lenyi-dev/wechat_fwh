package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.dto.ReminderCreateRequest;
import com.example.wechatassistant.dto.ReminderResponse;
import com.example.wechatassistant.dto.WxInboundMessage;
import com.example.wechatassistant.service.DeepSeekService;
import com.example.wechatassistant.service.ReminderService;
import com.example.wechatassistant.service.UserService;
import com.example.wechatassistant.service.WeChatMessageService;
import com.example.wechatassistant.util.DateTimeUtil;
import com.example.wechatassistant.util.WechatCommandUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeChatMessageServiceImpl implements WeChatMessageService {

    private final UserService userService;
    private final ReminderService reminderService;
    private final DeepSeekService deepSeekService;

    @Override
    public String handleMessage(WxInboundMessage message) {
        if (message == null) {
            return "\u6d88\u606f\u89e3\u6790\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5\u3002";
        }
        userService.getOrCreateByOpenid(message.getFromUserName(), message.getFromUserName());
        if ("text".equalsIgnoreCase(message.getMsgType())) {
            return handleText(message);
        }
        if ("event".equalsIgnoreCase(message.getMsgType())) {
            return handleEvent(message);
        }
        return helpText();
    }

    private String handleText(WxInboundMessage message) {
        String content = message.getContent();
        if (!StringUtils.hasText(content)) {
            return helpText();
        }
        String trimmed = content.trim();
        if ("\u6211\u7684\u63d0\u9192".equals(trimmed) || "\u67e5\u770b\u63d0\u9192".equals(trimmed)) {
            return buildReminderList(message.getFromUserName());
        }
        Long deleteId = WechatCommandUtil.parseDeleteReminderId(trimmed);
        if (deleteId != null) {
            try {
                boolean deleted = reminderService.deleteReminder(deleteId, message.getFromUserName());
                return deleted ? "\u5df2\u5220\u9664\u63d0\u9192 " + deleteId : "\u672a\u627e\u5230\u5bf9\u5e94\u63d0\u9192\uff0c\u5220\u9664\u5931\u8d25\u3002";
            } catch (Exception ex) {
                return ex.getMessage();
            }
        }
        WechatCommandUtil.AddReminderCommand addCommand = WechatCommandUtil.parseAddReminder(trimmed);
        if (addCommand != null) {
            try {
                ReminderCreateRequest request = new ReminderCreateRequest();
                request.setOpenid(message.getFromUserName());
                request.setRemindTime(addCommand.getRemindTime());
                request.setContent(addCommand.getContent());
                reminderService.addReminder(request);
                return "\u63d0\u9192\u5df2\u4fdd\u5b58\u3002\n\n\u4e8b\u9879\uff1a" + addCommand.getContent() + "\n\u65f6\u95f4\uff1a" + addCommand.getRemindTime();
            } catch (Exception ex) {
                return ex.getMessage();
            }
        }
        if ("\u5e2e\u52a9".equals(trimmed) || "help".equalsIgnoreCase(trimmed)) {
            return helpText();
        }
        // \u672a\u5339\u914d\u5230\u5df2\u77e5\u6307\u4ee4\uff0c\u4ea4\u7ed9 DeepSeek AI \u5904\u7406
        String aiReply = deepSeekService.chat(trimmed);
        if (aiReply != null) {
            return aiReply;
        }
        return helpText();
    }

    private String handleEvent(WxInboundMessage message) {
        String event = message.getEvent();
        if ("subscribe".equalsIgnoreCase(event)) {
            return "\u6b22\u8fce\u5173\u6ce8\u5fae\u4fe1\u516c\u4f17\u53f7\u667a\u80fd\u65e9\u62a5\u52a9\u624b\uff01\n\n" + helpText();
        }
        if ("unsubscribe".equalsIgnoreCase(event)) {
            return "\u611f\u8c22\u5173\u6ce8\uff0c\u671f\u5f85\u518d\u6b21\u89c1\u9762\u3002";
        }
        return helpText();
    }

    private String buildReminderList(String openid) {
        List<ReminderResponse> reminders = reminderService.listPendingByOpenid(openid);
        if (reminders == null || reminders.isEmpty()) {
            return "\u4f60\u5f53\u524d\u6ca1\u6709\u672a\u5b8c\u6210\u63d0\u9192\u3002";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\u4f60\u5f53\u524d\u672a\u5b8c\u6210\u63d0\u9192\uff1a\n\n");
        for (int i = 0; i < reminders.size(); i++) {
            ReminderResponse reminder = reminders.get(i);
            sb.append(i + 1).append(". [").append(reminder.getId()).append("] ")
                    .append(DateTimeUtil.formatDateTime(reminder.getRemindTime()))
                    .append(" ")
                    .append(reminder.getContent())
                    .append("\n");
        }
        sb.append("\n\u5220\u9664\u63d0\u9192\u8bf7\u53d1\u9001\uff1a\u5220\u9664\u63d0\u9192 123");
        return sb.toString();
    }

    private String helpText() {
        return "\u53ef\u7528\u6307\u4ee4\uff1a\n"
                + "1. \u63d0\u9192 2026-06-04 15:00 \u5f00\u9879\u76ee\u8bc4\u5ba1\u4f1a\n"
                + "2. \u6211\u7684\u63d0\u9192\n"
                + "3. \u5220\u9664\u63d0\u9192 123";
    }
}
