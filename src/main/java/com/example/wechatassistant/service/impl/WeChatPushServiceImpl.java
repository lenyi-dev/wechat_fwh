package com.example.wechatassistant.service.impl;

import com.example.wechatassistant.config.WechatProperties;
import com.example.wechatassistant.exception.BusinessException;
import com.example.wechatassistant.service.WeChatPushService;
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

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatPushServiceImpl implements WeChatPushService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final WechatProperties wechatProperties;

    private volatile String accessToken;
    private volatile long accessTokenExpireAt;

    @Override
    public synchronized String getAccessToken() {
        // Cache access_token locally to avoid calling WeChat on every push.
        long now = System.currentTimeMillis();
        if (StringUtils.hasText(accessToken) && now < accessTokenExpireAt) {
            return accessToken;
        }
        refreshAccessToken();
        return accessToken;
    }

    @Override
    public synchronized void refreshAccessToken() {
        if (!StringUtils.hasText(wechatProperties.getAppId()) || !StringUtils.hasText(wechatProperties.getAppSecret())) {
            throw new BusinessException("WeChat appId/appSecret are not configured");
        }
        String url = trimSlash(wechatProperties.getApiBaseUrl())
                + "/cgi-bin/token?grant_type=client_credential"
                + "&appid=" + wechatProperties.getAppId()
                + "&secret=" + wechatProperties.getAppSecret();
        try {
            String response = restTemplate.getForObject(url, String.class);
            if (!StringUtils.hasText(response)) {
                throw new BusinessException("Failed to obtain access_token");
            }
            JsonNode root = objectMapper.readTree(response);
            if (root.has("access_token")) {
                accessToken = root.path("access_token").asText();
                long expiresIn = root.path("expires_in").asLong(7200);
                accessTokenExpireAt = System.currentTimeMillis() + Math.max(60, expiresIn - 120) * 1000L;
                return;
            }
            throw new BusinessException(root.path("errmsg").asText("Failed to obtain access_token"));
        } catch (RestClientException ex) {
            throw new BusinessException("Failed to obtain access_token");
        } catch (Exception ex) {
            throw new BusinessException("Failed to parse access_token response");
        }
    }

    @Override
    public boolean sendCustomerServiceMessage(String openid, String content) {
        if (!StringUtils.hasText(openid)) {
            return false;
        }
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("touser", openid);
        body.put("msgtype", "text");
        Map<String, Object> text = new HashMap<String, Object>();
        text.put("content", content);
        body.put("text", text);
        return postWeChatJson("/cgi-bin/message/custom/send", body);
    }

    private boolean postWeChatJson(String path, Map<String, Object> body) {
        try {
            String response = doPost(path, body, false);
            JsonNode root = objectMapper.readTree(response);
            int errcode = root.path("errcode").asInt(0);
            if (errcode == 0) {
                return true;
            }
            if (errcode == 40001 || errcode == 42001) {
                refreshAccessToken();
                response = doPost(path, body, true);
                root = objectMapper.readTree(response);
                errcode = root.path("errcode").asInt(0);
                return errcode == 0;
            }
            log.warn("WeChat push failed, errcode={} errmsg={}", errcode, root.path("errmsg").asText(""));
            return false;
        } catch (Exception ex) {
            log.warn("WeChat push exception", ex);
            return false;
        }
    }

    private String doPost(String path, Map<String, Object> body, boolean refreshed) {
        String accessToken = getAccessToken();
        String url = trimSlash(wechatProperties.getApiBaseUrl()) + path + "?access_token=" + accessToken;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            String response = restTemplate.postForObject(url, new HttpEntity<Object>(body, headers), String.class);
            if (!StringUtils.hasText(response)) {
                throw new BusinessException("WeChat API returned empty response");
            }
            return response;
        } catch (RestClientException ex) {
            if (!refreshed) {
                refreshAccessToken();
                return doPost(path, body, true);
            }
            throw ex;
        }
    }

    private String trimSlash(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
