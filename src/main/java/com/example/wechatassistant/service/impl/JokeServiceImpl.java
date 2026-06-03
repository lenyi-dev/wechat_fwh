package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.config.JokeProperties;
import com.example.wechatassistant.config.OpenAiProperties;
import com.example.wechatassistant.service.JokeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JokeServiceImpl implements JokeService {

    private static final String DEFAULT_JOKE = "\u7a0b\u5e8f\u5458\u6700\u5927\u7684\u8c23\u8a00\uff1a\u8fd9\u4e2a Bug \u6211\u5df2\u7ecf\u4fee\u597d\u4e86\u3002";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final OpenAiProperties openAiProperties;
    private final JokeProperties jokeProperties;

    @Override
    public String generateJoke() {
        // Prefer OpenAI, then fallback to a third-party API, then local default text.
        String joke = callOpenAi();
        if (StringUtils.hasText(joke)) {
            return joke;
        }
        joke = callThirdPartyJokeApi();
        if (StringUtils.hasText(joke)) {
            return joke;
        }
        return DEFAULT_JOKE;
    }

    private String callOpenAi() {
        if (!openAiProperties.isEnabled() || !StringUtils.hasText(openAiProperties.getApiKey())) {
            return null;
        }
        try {
            String url = trimSlash(openAiProperties.getBaseUrl()) + "/chat/completions";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openAiProperties.getApiKey());

            Map<String, Object> body = new LinkedHashMap<String, Object>();
            body.put("model", openAiProperties.getModel());
            body.put("temperature", openAiProperties.getTemperature());
            body.put("max_tokens", openAiProperties.getMaxTokens());

            List<Map<String, String>> messages = new ArrayList<Map<String, String>>();
            Map<String, String> system = new HashMap<String, String>();
            system.put("role", "system");
            system.put("content", "\u8bf7\u751f\u6210\u4e00\u6761\u9002\u5408\u6210\u4eba\u9605\u8bfb\u3001\u957f\u5ea6\u4e0d\u8d85\u8fc750\u5b57\u7684\u4e2d\u6587\u7b11\u8bdd\u3002");
            Map<String, String> user = new HashMap<String, String>();
            user.put("role", "user");
            user.put("content", "\u8bf7\u751f\u6210\u4e00\u6761\u9002\u5408\u6210\u4eba\u9605\u8bfb\u3001\u957f\u5ea6\u4e0d\u8d85\u8fc750\u5b57\u7684\u4e2d\u6587\u7b11\u8bdd\u3002");
            messages.add(system);
            messages.add(user);
            body.put("messages", messages);

            String response = restTemplate.postForObject(url, new HttpEntity<Object>(body, headers), String.class);
            if (!StringUtils.hasText(response)) {
                return null;
            }
            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                String content = choices.get(0).path("message").path("content").asText("");
                return normalize(content);
            }
        } catch (RestClientException ex) {
            log.warn("OpenAI joke generation failed", ex);
        } catch (Exception ex) {
            log.warn("OpenAI joke response parsing failed", ex);
        }
        return null;
    }

    private String callThirdPartyJokeApi() {
        if (!StringUtils.hasText(jokeProperties.getFallbackApiUrl())) {
            return null;
        }
        try {
            String response = restTemplate.getForObject(jokeProperties.getFallbackApiUrl(), String.class);
            if (!StringUtils.hasText(response)) {
                return null;
            }
            JsonNode root = objectMapper.readTree(response);
            String[] candidates = new String[]{
                    root.path("content").asText(""),
                    root.path("joke").asText(""),
                    root.path("result").asText("")
            };
            for (String candidate : candidates) {
                if (StringUtils.hasText(candidate)) {
                    return normalize(candidate);
                }
            }
            JsonNode data = root.path("data");
            if (data.isArray() && data.size() > 0) {
                JsonNode first = data.get(0);
                String content = first.path("content").asText("");
                if (StringUtils.hasText(content)) {
                    return normalize(content);
                }
            }
        } catch (Exception ex) {
            log.warn("Third-party joke API call failed", ex);
        }
        return null;
    }

    private String normalize(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        return text.replace("\r", "").trim();
    }

    private String trimSlash(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
