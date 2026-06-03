package com.example.wechatassistant.service;

import com.example.wechatassistant.entity.UserEntity;

import java.util.List;

public interface UserService {

    UserEntity getOrCreateByOpenid(String openid);

    UserEntity getOrCreateByOpenid(String openid, String nickname);

    UserEntity findByOpenid(String openid);

    UserEntity findById(Long id);

    List<UserEntity> listAll();

    UserEntity updateCity(String openid, String city);
}
