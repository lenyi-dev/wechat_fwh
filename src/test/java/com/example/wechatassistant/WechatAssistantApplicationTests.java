package com.example.wechatassistant;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 基础冒烟测试：验证 Spring 上下文可正常加载（使用 H2 内存数据库）。
 */
@SpringBootTest
@ActiveProfiles("test")
class WechatAssistantApplicationTests {

    @Test
    void contextLoads() {
    }
}
