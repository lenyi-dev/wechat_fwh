package com.example.wechatassistant.schedule;

import com.example.wechatassistant.entity.ReminderEntity;
import com.example.wechatassistant.entity.UserEntity;
import com.example.wechatassistant.service.PushLogService;
import com.example.wechatassistant.service.ReminderService;
import com.example.wechatassistant.service.UserService;
import com.example.wechatassistant.service.WeChatPushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderSchedule {

    private final ReminderService reminderService;
    private final UserService userService;
    private final WeChatPushService weChatPushService;
    private final PushLogService pushLogService;

    @Scheduled(cron = "0 * * * * ?", zone = "Asia/Shanghai")
    public void scanDueReminders() {
        // 每分钟扫描一次到期提醒，发送成功后立刻置为已发送。
        List<ReminderEntity> reminders = reminderService.listDueReminders(LocalDateTime.now(ZoneId.of("Asia/Shanghai")));
        if (reminders == null || reminders.isEmpty()) {
            return;
        }
        for (ReminderEntity reminder : reminders) {
            try {
                Long userId = reminder.getUserId();
                UserEntity user = userId == null ? null : userService.findById(userId);
                String openid = user == null ? null : user.getOpenid();
                if (openid == null) {
                    log.warn("提醒用户不存在 reminderId={} userId={}", reminder.getId(), userId);
                    continue;
                }
                String content = buildReminderMessage(reminder);
                boolean success = weChatPushService.sendCustomerServiceMessage(openid, content);
                if (success) {
                    reminderService.markAsSent(reminder.getId());
                }
                pushLogService.record(userId, "REMINDER", content, success ? "SUCCESS" : "FAIL");
            } catch (Exception ex) {
                log.error("处理提醒失败 reminderId={}", reminder.getId(), ex);
                pushLogService.record(reminder.getUserId(), "REMINDER", reminder.getContent(), "FAIL:" + ex.getMessage());
            }
        }
    }

    private String buildReminderMessage(ReminderEntity reminder) {
        StringBuilder sb = new StringBuilder();
        sb.append("\u63d0\u9192\u901a\u77e5\n\n");
        sb.append("\u4e8b\u9879\uff1a\n").append(reminder.getContent()).append("\n\n");
        sb.append("\u65f6\u95f4\uff1a\n").append(reminder.getRemindTime()).append("\n\n");
        sb.append("\u8bf7\u53ca\u65f6\u5904\u7406\u3002");
        return sb.toString();
    }
}
