package com.example.wechatassistant.controller;

import com.example.wechatassistant.common.Result;
import com.example.wechatassistant.dto.ReminderCreateRequest;
import com.example.wechatassistant.dto.ReminderResponse;
import com.example.wechatassistant.entity.ReminderEntity;
import com.example.wechatassistant.service.ReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping
    public Result<ReminderEntity> add(@Validated @RequestBody ReminderCreateRequest request) {
        return Result.success(reminderService.addReminder(request));
    }

    @GetMapping("/{openid}")
    public Result<List<ReminderResponse>> list(@PathVariable("openid") String openid) {
        return Result.success(reminderService.listPendingByOpenid(openid));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable("id") Long id, @RequestParam("openid") String openid) {
        return Result.success(reminderService.deleteReminder(id, openid));
    }
}
