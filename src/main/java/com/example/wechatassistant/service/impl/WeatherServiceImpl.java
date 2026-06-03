package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.config.WeatherProperties;
import com.example.wechatassistant.dto.WeatherHourlyForecast;
import com.example.wechatassistant.dto.WeatherSummary;
import com.example.wechatassistant.exception.BusinessException;
import com.example.wechatassistant.service.WeatherService;
import com.example.wechatassistant.util.WeatherTextUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherServiceImpl implements WeatherService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final WeatherProperties weatherProperties;

    @Override
    public WeatherSummary getWeatherSummary(String city) {
        String targetCity = StringUtils.hasText(city) ? city : weatherProperties.getDefaultCity();
        try {
            String locationId = resolveLocationId(targetCity);
            JsonNode currentNode = fetchJson(buildUrl(weatherProperties.getCurrentWeatherPath(), locationId));
            JsonNode hourlyNode = fetchJson(buildUrl(weatherProperties.getHourlyWeatherPath(), locationId));
            JsonNode airNode = fetchJson(buildUrl(weatherProperties.getAirQualityPath(), locationId));
            List<WeatherHourlyForecast> hourlyForecasts = parseHourlyForecasts(hourlyNode);

            WeatherSummary summary = new WeatherSummary();
            summary.setCity(targetCity);
            summary.setCurrentTemp(currentNode.path("now").path("temp").asText("-"));
            summary.setWeatherDesc(currentNode.path("now").path("text").asText("\u672a\u77e5"));
            summary.setAirQuality(parseAirQuality(airNode));
            summary.setHourlyForecasts(hourlyForecasts);

            if (!hourlyForecasts.isEmpty()) {
                WeatherHourlyForecast maxForecast = hourlyForecasts.stream()
                        .max(Comparator.comparingDouble(item -> toDouble(item.getTemp())))
                        .orElse(hourlyForecasts.get(0));
                WeatherHourlyForecast minForecast = hourlyForecasts.stream()
                        .min(Comparator.comparingDouble(item -> toDouble(item.getTemp())))
                        .orElse(hourlyForecasts.get(0));
                summary.setMaxTemp(maxForecast.getTemp());
                summary.setMinTemp(minForecast.getTemp());
            } else {
                summary.setMaxTemp(summary.getCurrentTemp());
                summary.setMinTemp(summary.getCurrentTemp());
            }

            boolean rainy = WeatherTextUtil.isRainy(summary.getWeatherDesc());
            for (WeatherHourlyForecast forecast : hourlyForecasts) {
                if (WeatherTextUtil.isRainy(forecast.getText())) {
                    rainy = true;
                    break;
                }
            }
            summary.setRainy(rainy);
            return summary;
        } catch (Exception ex) {
            log.warn("Failed to load weather for city={}", targetCity, ex);
            return WeatherSummary.empty(targetCity);
        }
    }

    @Override
    public List<WeatherHourlyForecast> getFuture24HoursWeather(String city) {
        String targetCity = StringUtils.hasText(city) ? city : weatherProperties.getDefaultCity();
        try {
            String locationId = resolveLocationId(targetCity);
            JsonNode hourlyNode = fetchJson(buildUrl(weatherProperties.getHourlyWeatherPath(), locationId));
            return parseHourlyForecasts(hourlyNode);
        } catch (Exception ex) {
            log.warn("Failed to load 24h weather for city={}", targetCity, ex);
            return new ArrayList<WeatherHourlyForecast>();
        }
    }

    @Override
    public boolean isRain(String weatherText) {
        return WeatherTextUtil.isRainy(weatherText);
    }

    private String resolveLocationId(String city) {
        if (!StringUtils.hasText(weatherProperties.getApiKey())) {
            throw new BusinessException("Weather service api-key is not configured");
        }
        String url = weatherProperties.getBaseUrl() + weatherProperties.getLocationLookupPath()
                + "?location=" + encode(city)
                + "&key=" + encode(weatherProperties.getApiKey());
        JsonNode root = fetchJson(url);
        if (!"200".equals(root.path("code").asText())) {
            throw new BusinessException("Weather city lookup failed: " + root.path("code").asText());
        }
        JsonNode list = root.path("location");
        if (list.isArray() && list.size() > 0) {
            return list.get(0).path("id").asText();
        }
        throw new BusinessException("City not found: " + city);
    }

    private JsonNode fetchJson(String url) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Void> entity = new HttpEntity<Void>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return objectMapper.readTree(response.getBody());
        } catch (RestClientException ex) {
            throw new BusinessException("Weather API call failed");
        } catch (Exception ex) {
            throw new BusinessException("Weather response parsing failed");
        }
    }

    private String buildUrl(String path, String locationId) {
        return weatherProperties.getBaseUrl() + path
                + "?location=" + encode(locationId)
                + "&key=" + encode(weatherProperties.getApiKey());
    }

    private List<WeatherHourlyForecast> parseHourlyForecasts(JsonNode hourlyNode) {
        List<WeatherHourlyForecast> result = new ArrayList<WeatherHourlyForecast>();
        if (!"200".equals(hourlyNode.path("code").asText())) {
            return result;
        }
        JsonNode array = hourlyNode.path("hourly");
        if (!array.isArray()) {
            return result;
        }
        for (JsonNode item : array) {
            WeatherHourlyForecast forecast = new WeatherHourlyForecast();
            forecast.setFxTime(item.path("fxTime").asText(""));
            forecast.setTemp(item.path("temp").asText(""));
            forecast.setText(item.path("text").asText(""));
            result.add(forecast);
        }
        return result;
    }

    private String parseAirQuality(JsonNode airNode) {
        if (!"200".equals(airNode.path("code").asText())) {
            return "\u672a\u77e5";
        }
        JsonNode now = airNode.path("now");
        String category = now.path("category").asText("");
        String aqi = now.path("aqi").asText("");
        if (StringUtils.hasText(category) && StringUtils.hasText(aqi)) {
            return category + "(" + aqi + ")";
        }
        if (StringUtils.hasText(category)) {
            return category;
        }
        if (StringUtils.hasText(aqi)) {
            return aqi;
        }
        return "\u672a\u77e5";
    }

    private double toDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception ex) {
            return 0D;
        }
    }

    private String encode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (Exception ex) {
            return value;
        }
    }
}
