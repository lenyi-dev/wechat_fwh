package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.entity.PushLogEntity;
import com.example.wechatassistant.mapper.PushLogMapper;
import com.example.wechatassistant.service.PushLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PushLogServiceImpl implements PushLogService {

    private final PushLogMapper pushLogMapper;

    @Override
    public void record(Long userId, String pushType, String pushContent, String result) {
        PushLogEntity entity = new PushLogEntity();
        entity.setUserId(userId);
        entity.setPushType(pushType);
        entity.setPushContent(pushContent);
        entity.setPushTime(LocalDateTime.now());
        entity.setResult(result);
        pushLogMapper.insert(entity);
    }
}
