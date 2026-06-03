package com.example.wechatassistant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "weather")
public class WeatherProperties {

    private String baseUrl = "https://devapi.qweather.com";
    private String apiKey;
    private String locationLookupPath = "/geo/v2/city/lookup";
    private String currentWeatherPath = "/v7/weather/now";
    private String hourlyWeatherPath = "/v7/weather/24h";
    private String airQualityPath = "/v7/air/now";
    private String defaultCity = "北京";
}
