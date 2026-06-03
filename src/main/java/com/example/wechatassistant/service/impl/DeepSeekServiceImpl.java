package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.config.DeepSeekProperties;
import com.example.wechatassistant.service.DeepSeekService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek AI 对话服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekServiceImpl implements DeepSeekService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final DeepSeekProperties deepSeekProperties;

    private static final String SYSTEM_PROMPT =
            "你是一个微信公众号智能早报助手。你可以帮用户：\n" +
            "1. 设置提醒事项（提醒 日期 时间 内容）\n" +
            "2. 查看未完成提醒（我的提醒）\n" +
            "3. 删除提醒（删除提醒 ID）\n" +
            "4. 查询天气\n" +
            "5. 讲笑话\n" +
            "6. 日常聊天\n\n" +
            "请用简洁友好的语气回复，每次回复控制在300字以内。";

    @Override
    public String chat(String userMessage) {
        if (!deepSeekProperties.isEnabled() || !StringUtils.hasText(deepSeekProperties.getApiKey())) {
            return null;
        }
        try {
            String url = trimSlash(deepSeekProperties.getBaseUrl()) + "/chat/completions";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(deepSeekProperties.getApiKey());

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", deepSeekProperties.getModel());
            body.put("temperature", deepSeekProperties.getTemperature());
            body.put("max_tokens", deepSeekProperties.getMaxTokens());

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMsg = new LinkedHashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);
            messages.add(systemMsg);

            Map<String, String> userMsg = new LinkedHashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);
            body.put("messages", messages);

            String response = restTemplate.postForObject(url, new HttpEntity<>(body, headers), String.class);
            if (!StringUtils.hasText(response)) {
                return null;
            }
            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                String content = choices.get(0).path("message").path("content").asText("");
                return StringUtils.hasText(content) ? content.trim() : null;
            }
        } catch (Exception ex) {
            log.warn("DeepSeek API 调用失败", ex);
        }
        return null;
    }

    private String trimSlash(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
