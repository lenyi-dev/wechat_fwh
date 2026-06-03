package com.example.wechatassistant.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WechatCommandUtil {

    private static final Pattern ADD_REMINDER_PATTERN = Pattern.compile("^提醒\\s+(\\d{4}-\\d{2}-\\d{2})\\s+(\\d{2}:\\d{2})\\s+(.+)$");
    private static final Pattern DELETE_REMINDER_PATTERN = Pattern.compile("^删除提醒\\s+(\\d+)$");

    private WechatCommandUtil() {
    }

    public static AddReminderCommand parseAddReminder(String text) {
        Matcher matcher = ADD_REMINDER_PATTERN.matcher(text == null ? "" : text.trim());
        if (!matcher.matches()) {
            return null;
        }
        return new AddReminderCommand(matcher.group(1) + " " + matcher.group(2), matcher.group(3));
    }

    public static Long parseDeleteReminderId(String text) {
        Matcher matcher = DELETE_REMINDER_PATTERN.matcher(text == null ? "" : text.trim());
        if (!matcher.matches()) {
            return null;
        }
        return Long.valueOf(matcher.group(1));
    }

    public static final class AddReminderCommand {
        private final String remindTime;
        private final String content;

        public AddReminderCommand(String remindTime, String content) {
            this.remindTime = remindTime;
            this.content = content;
        }

        public String getRemindTime() {
            return remindTime;
        }

        public String getContent() {
            return content;
        }
    }
}
