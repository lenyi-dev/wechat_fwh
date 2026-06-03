package com.example.wechatassistant.controller;

import com.example.wechatassistant.config.WechatProperties;
import com.example.wechatassistant.dto.WxInboundMessage;
import com.example.wechatassistant.service.WeChatMessageService;
import com.example.wechatassistant.util.SignUtil;
import com.example.wechatassistant.util.XmlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/wechat/callback")
@RequiredArgsConstructor
public class WeChatCallbackController {

    private final WechatProperties wechatProperties;
    private final WeChatMessageService weChatMessageService;

    @GetMapping
    public String verify(@RequestParam(value = "signature", required = false) String signature,
                         @RequestParam(value = "timestamp", required = false) String timestamp,
                         @RequestParam(value = "nonce", required = false) String nonce,
                         @RequestParam(value = "echostr", required = false) String echostr) {
        return SignUtil.verify(wechatProperties.getToken(), signature, timestamp, nonce) ? echostr : "invalid";
    }

    @PostMapping
    public String receive(HttpServletRequest request,
                          @RequestParam(value = "signature", required = false) String signature,
                          @RequestParam(value = "timestamp", required = false) String timestamp,
                          @RequestParam(value = "nonce", required = false) String nonce) throws Exception {
        try {
            if (signature != null && timestamp != null && nonce != null
                    && !SignUtil.verify(wechatProperties.getToken(), signature, timestamp, nonce)) {
                return "invalid";
            }
            StringBuilder xml = new StringBuilder();
            BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                xml.append(line);
            }
            WxInboundMessage message = XmlUtil.parseInboundMessage(xml.toString());
            String replyText = weChatMessageService.handleMessage(message);
            return XmlUtil.buildTextResponse(message.getFromUserName(), message.getToUserName(), replyText);
        } catch (Exception ex) {
            return XmlUtil.buildTextResponse("unknown", "wechat", "\u7cfb\u7edf\u7e41\u5fd9\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5\u3002");
        }
    }
}
