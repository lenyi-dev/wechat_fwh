package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.config.WeatherProperties;
import com.example.wechatassistant.entity.UserEntity;
import com.example.wechatassistant.exception.BusinessException;
import com.example.wechatassistant.mapper.UserMapper;
import com.example.wechatassistant.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final WeatherProperties weatherProperties;

    @Override
    public UserEntity getOrCreateByOpenid(String openid) {
        return getOrCreateByOpenid(openid, openid);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public UserEntity getOrCreateByOpenid(String openid, String nickname) {
        if (!StringUtils.hasText(openid)) {
            throw new BusinessException("openid不能为空");
        }
        UserEntity user = userMapper.selectByOpenid(openid);
        if (user != null) {
            if (StringUtils.hasText(nickname) && !nickname.equals(user.getNickname())) {
                user.setNickname(nickname);
                userMapper.update(user);
            }
            return userMapper.selectByOpenid(openid);
        }
        UserEntity created = new UserEntity();
        created.setOpenid(openid);
        created.setNickname(StringUtils.hasText(nickname) ? nickname : openid);
        created.setCity(StringUtils.hasText(weatherProperties.getDefaultCity()) ? weatherProperties.getDefaultCity() : "北京");
        created.setCreateTime(LocalDateTime.now());
        userMapper.insert(created);
        return created;
    }

    @Override
    public UserEntity findByOpenid(String openid) {
        if (!StringUtils.hasText(openid)) {
            return null;
        }
        return userMapper.selectByOpenid(openid);
    }

    @Override
    public UserEntity findById(Long id) {
        if (id == null) {
            return null;
        }
        return userMapper.selectById(id);
    }

    @Override
    public List<UserEntity> listAll() {
        return userMapper.selectAll();
    }

    @Override
    public UserEntity updateCity(String openid, String city) {
        if (!StringUtils.hasText(openid)) {
            throw new BusinessException("openid不能为空");
        }
        if (!StringUtils.hasText(city)) {
            throw new BusinessException("城市不能为空");
        }
        UserEntity user = getOrCreateByOpenid(openid);
        user.setCity(city);
        userMapper.update(user);
        return userMapper.selectByOpenid(openid);
    }
}
