package com.example.wechatassistant.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UpdateCityRequest {

    @NotBlank(message = "openid不能为空")
    private String openid;

    @NotBlank(message = "城市不能为空")
    private String city;
}
