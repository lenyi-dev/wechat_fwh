package com.example.wechatassistant.service;

import com.example.wechatassistant.dto.WeatherHourlyForecast;
import com.example.wechatassistant.dto.WeatherSummary;

import java.util.List;

public interface WeatherService {

    WeatherSummary getWeatherSummary(String city);

    List<WeatherHourlyForecast> getFuture24HoursWeather(String city);

    boolean isRain(String weatherText);
}
