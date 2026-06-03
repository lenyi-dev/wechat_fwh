package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.config.WeatherProperties;
import com.example.wechatassistant.dto.WeatherSummary;
import com.example.wechatassistant.entity.ReminderEntity;
import com.example.wechatassistant.entity.UserEntity;
import com.example.wechatassistant.service.JokeService;
import com.example.wechatassistant.service.MorningReportService;
import com.example.wechatassistant.service.PushLogService;
import com.example.wechatassistant.service.ReminderService;
import com.example.wechatassistant.service.UserService;
import com.example.wechatassistant.service.WeChatPushService;
import com.example.wechatassistant.service.WeatherService;
import com.example.wechatassistant.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MorningReportServiceImpl implements MorningReportService {

    private final UserService userService;
    private final ReminderService reminderService;
    private final WeatherService weatherService;
    private final JokeService jokeService;
    private final WeChatPushService weChatPushService;
    private final PushLogService pushLogService;
    private final WeatherProperties weatherProperties;

    @Override
    public void sendDailyMorningReports() {
        // Send to each user independently so one failure does not affect the batch.
        List<UserEntity> users = userService.listAll();
        if (users == null || users.isEmpty()) {
            log.info("No users available for morning reports");
            return;
        }
        for (UserEntity user : users) {
            try {
                sendOne(user);
            } catch (Exception ex) {
                log.error("Failed to send morning report, openid={}", user.getOpenid(), ex);
                pushLogService.record(user.getId(), "MORNING_REPORT", "", "FAIL:" + ex.getMessage());
            }
        }
    }

    private void sendOne(UserEntity user) {
        String city = StringUtils.hasText(user.getCity())
                ? user.getCity()
                : weatherProperties.getDefaultCity();
        WeatherSummary weatherSummary = weatherService.getWeatherSummary(city);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Shanghai"));
        LocalDateTime start = DateTimeUtil.startOfDay(today);
        LocalDateTime end = DateTimeUtil.endOfDay(today);
        List<ReminderEntity> reminders = reminderService.listTodayPendingByUserId(user.getId(), start, end);
        String joke = jokeService.generateJoke();
        String content = buildMorningReport(today, weatherSummary, reminders, joke);
        boolean success = weChatPushService.sendCustomerServiceMessage(user.getOpenid(), content);
        pushLogService.record(user.getId(), "MORNING_REPORT", content, success ? "SUCCESS" : "FAIL");
    }

    private String buildMorningReport(LocalDate today, WeatherSummary weatherSummary, List<ReminderEntity> reminders, String joke) {
        StringBuilder sb = new StringBuilder();
        sb.append("\u65e9\u5b89 \u2600\n\n");
        sb.append("\u65e5\u671f\uff1a").append(DateTimeUtil.formatDate(today)).append(" ").append(DateTimeUtil.weekdayText(today)).append("\n\n");
        sb.append("\u5929\u6c14\uff1a\n");
        sb.append(weatherSummary.getWeatherDesc()).append("\n");
        sb.append(weatherSummary.getMinTemp()).append("℃ ~ ").append(weatherSummary.getMaxTemp()).append("℃\n");
        sb.append("\u7a7a\u6c14\u8d28\u91cf\uff1a").append(weatherSummary.getAirQuality()).append("\n\n");
        if (weatherSummary.isRainy()) {
            sb.append("\u2614 \u4eca\u65e5\u6709\u964d\u96e8\uff0c\u51fa\u95e8\u8bf7\u8bb0\u5f97\u643a\u5e26\u96e8\u4f1e\u3002\n\n");
        }
        sb.append("\u4eca\u65e5\u5f85\u529e\uff1a\n");
        if (reminders == null || reminders.isEmpty()) {
            sb.append("\u6682\u65e0\n\n");
        } else {
            for (int i = 0; i < reminders.size(); i++) {
                ReminderEntity reminder = reminders.get(i);
                sb.append(i + 1).append(". ")
                        .append(DateTimeUtil.formatDateTime(reminder.getRemindTime()))
                        .append(" ")
                        .append(reminder.getContent())
                        .append("\n");
            }
            sb.append("\n");
        }
        sb.append("\u4eca\u65e5\u7b11\u8bdd\uff1a\n");
        sb.append(StringUtils.hasText(joke) ? joke : "\u4eca\u5929\u4e5f\u8981\u4fdd\u6301\u597d\u5fc3\u60c5\u3002").append("\n\n");
        sb.append("\u795d\u4f60\u4eca\u5929\u5de5\u4f5c\u987a\u5229\uff01");
        return sb.toString();
    }
}
