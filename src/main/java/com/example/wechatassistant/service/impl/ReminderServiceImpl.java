package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.dto.ReminderCreateRequest;
import com.example.wechatassistant.dto.ReminderResponse;
import com.example.wechatassistant.entity.ReminderEntity;
import com.example.wechatassistant.entity.UserEntity;
import com.example.wechatassistant.exception.BusinessException;
import com.example.wechatassistant.mapper.ReminderMapper;
import com.example.wechatassistant.service.ReminderService;
import com.example.wechatassistant.service.UserService;
import com.example.wechatassistant.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderServiceImpl implements ReminderService {

    private final ReminderMapper reminderMapper;
    private final UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReminderEntity addReminder(String openid, String content, LocalDateTime remindTime) {
        if (!StringUtils.hasText(content)) {
            throw new BusinessException("\u63d0\u9192\u5185\u5bb9\u4e0d\u80fd\u4e3a\u7a7a");
        }
        if (remindTime == null) {
            throw new BusinessException("\u63d0\u9192\u65f6\u95f4\u4e0d\u80fd\u4e3a\u7a7a");
        }
        UserEntity user = userService.getOrCreateByOpenid(openid);
        ReminderEntity reminder = new ReminderEntity();
        reminder.setUserId(user.getId());
        reminder.setContent(content);
        reminder.setRemindTime(remindTime);
        reminder.setStatus(0);
        reminder.setCreateTime(LocalDateTime.now());
        reminderMapper.insert(reminder);
        return reminder;
    }

    @Override
    public ReminderEntity addReminder(ReminderCreateRequest request) {
        LocalDateTime remindTime = DateTimeUtil.parseDateTime(request.getRemindTime());
        return addReminder(request.getOpenid(), request.getContent(), remindTime);
    }

    @Override
    public List<ReminderResponse> listPendingByOpenid(String openid) {
        UserEntity user = userService.findByOpenid(openid);
        if (user == null) {
            return new ArrayList<ReminderResponse>();
        }
        List<ReminderEntity> list = reminderMapper.selectPendingByUserId(user.getId());
        List<ReminderResponse> responses = new ArrayList<ReminderResponse>();
        for (ReminderEntity entity : list) {
            responses.add(toResponse(entity));
        }
        return responses;
    }

    @Override
    public List<ReminderEntity> listPendingByUserId(Long userId) {
        if (userId == null) {
            return new ArrayList<ReminderEntity>();
        }
        return reminderMapper.selectPendingByUserId(userId);
    }

    @Override
    public List<ReminderEntity> listTodayPendingByUserId(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        if (userId == null) {
            return new ArrayList<ReminderEntity>();
        }
        return reminderMapper.selectTodayPendingByUserId(userId, startTime, endTime);
    }

    @Override
    public List<ReminderEntity> listDueReminders(LocalDateTime now) {
        return reminderMapper.selectDueReminders(now == null ? LocalDateTime.now() : now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteReminder(Long reminderId, String openid) {
        if (reminderId == null) {
            throw new BusinessException("\u63d0\u9192ID\u4e0d\u80fd\u4e3a\u7a7a");
        }
        UserEntity user = userService.findByOpenid(openid);
        if (user == null) {
            throw new BusinessException("\u7528\u6237\u4e0d\u5b58\u5728");
        }
        return reminderMapper.deleteByIdAndUserId(reminderId, user.getId()) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsSent(Long reminderId) {
        if (reminderId == null) {
            return false;
        }
        return reminderMapper.markAsSent(reminderId) > 0;
    }

    private ReminderResponse toResponse(ReminderEntity entity) {
        ReminderResponse response = new ReminderResponse();
        BeanUtils.copyProperties(entity, response);
        return response;
    }
}
