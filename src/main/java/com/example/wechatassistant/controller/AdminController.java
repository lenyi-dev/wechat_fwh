package com.example.wechatassistant.controller;

import com.example.wechatassistant.common.Result;
import com.example.wechatassistant.service.MorningReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理接口：用于手动触发定时任务（调试/测试用）
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MorningReportService morningReportService;

    /**
     * 手动触发早报推送
     */
    @PostMapping("/trigger-morning-report")
    public Result<String> triggerMorningReport() {
        morningReportService.sendDailyMorningReports();
        return Result.success("早报推送已触发");
    }
}
