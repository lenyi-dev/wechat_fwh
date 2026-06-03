package com.example.wechatassistant.util;

public final class WeatherTextUtil {

    private static final String[] RAIN_KEYWORDS = new String[]{"雨", "小雨", "中雨", "大雨", "雷阵雨", "暴雨"};

    private WeatherTextUtil() {
    }

    public static boolean isRainy(String text) {
        if (text == null) {
            return false;
        }
        for (String keyword : RAIN_KEYWORDS) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
