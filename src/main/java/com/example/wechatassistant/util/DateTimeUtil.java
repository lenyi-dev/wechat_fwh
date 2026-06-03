package com.example.wechatassistant.util;

import com.example.wechatassistant.exception.BusinessException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public final class DateTimeUtil {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Map<DayOfWeek, String> WEEKDAY_MAP = new HashMap<DayOfWeek, String>();

    static {
        WEEKDAY_MAP.put(DayOfWeek.MONDAY, "星期一");
        WEEKDAY_MAP.put(DayOfWeek.TUESDAY, "星期二");
        WEEKDAY_MAP.put(DayOfWeek.WEDNESDAY, "星期三");
        WEEKDAY_MAP.put(DayOfWeek.THURSDAY, "星期四");
        WEEKDAY_MAP.put(DayOfWeek.FRIDAY, "星期五");
        WEEKDAY_MAP.put(DayOfWeek.SATURDAY, "星期六");
        WEEKDAY_MAP.put(DayOfWeek.SUNDAY, "星期日");
    }

    private DateTimeUtil() {
    }

    public static LocalDateTime parseDateTime(String text) {
        try {
            return LocalDateTime.parse(text, DATE_TIME_FORMATTER);
        } catch (Exception ex) {
            throw new BusinessException("\u65f6\u95f4\u683c\u5f0f\u9519\u8bef\uff0c\u8bf7\u4f7f\u7528 yyyy-MM-dd HH:mm");
        }
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return DATE_TIME_FORMATTER.format(dateTime);
    }

    public static String formatDate(LocalDate date) {
        return DATE_FORMATTER.format(date);
    }

    public static String weekdayText(LocalDate date) {
        return WEEKDAY_MAP.get(date.getDayOfWeek());
    }

    public static LocalDateTime startOfDay(LocalDate date) {
        return LocalDateTime.of(date, LocalTime.MIN);
    }

    public static LocalDateTime endOfDay(LocalDate date) {
        return LocalDateTime.of(date, LocalTime.MAX);
    }
}
