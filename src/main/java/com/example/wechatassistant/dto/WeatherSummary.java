package com.example.wechatassistant.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WeatherSummary {

    private String city;
    private String currentTemp;
    private String weatherDesc;
    private String maxTemp;
    private String minTemp;
    private String airQuality;
    private boolean rainy;
    private List<WeatherHourlyForecast> hourlyForecasts = new ArrayList<WeatherHourlyForecast>();

    public static WeatherSummary empty(String city) {
        WeatherSummary summary = new WeatherSummary();
        summary.setCity(city);
        summary.setWeatherDesc("天气获取失败");
        summary.setAirQuality("未知");
        summary.setCurrentTemp("-");
        summary.setMaxTemp("-");
        summary.setMinTemp("-");
        summary.setRainy(false);
        return summary;
    }
}
