package com.example.wechatassistant.controller;

import com.example.wechatassistant.common.Result;
import com.example.wechatassistant.dto.UpdateCityRequest;
import com.example.wechatassistant.entity.UserEntity;
import com.example.wechatassistant.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{openid}")
    public Result<UserEntity> getByOpenid(@PathVariable("openid") String openid) {
        return Result.success(userService.findByOpenid(openid));
    }

    @PutMapping("/city")
    public Result<UserEntity> updateCity(@Validated @RequestBody UpdateCityRequest request) {
        return Result.success(userService.updateCity(request.getOpenid(), request.getCity()));
    }
}
