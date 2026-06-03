package com.example.wechatassistant.dto;

import lombok.Data;

@Data
public class WeatherHourlyForecast {

    private String fxTime;
    private String temp;
    private String text;
}
