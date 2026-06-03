package com.example.wechatassistant.service;

import com.example.wechatassistant.dto.ReminderCreateRequest;
import com.example.wechatassistant.dto.ReminderResponse;
import com.example.wechatassistant.entity.ReminderEntity;

import java.time.LocalDateTime;
import java.util.List;

public interface ReminderService {

    ReminderEntity addReminder(String openid, String content, LocalDateTime remindTime);

    ReminderEntity addReminder(ReminderCreateRequest request);

    List<ReminderResponse> listPendingByOpenid(String openid);

    List<ReminderEntity> listPendingByUserId(Long userId);

    List<ReminderEntity> listTodayPendingByUserId(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    List<ReminderEntity> listDueReminders(LocalDateTime now);

    boolean deleteReminder(Long reminderId, String openid);

    boolean markAsSent(Long reminderId);
}
