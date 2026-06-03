package com.example.wechatassistant.schedule;

import com.example.wechatassistant.service.MorningReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyReportSchedule {

    private final MorningReportService morningReportService;

    @Scheduled(cron = "0 0 7 * * ?", zone = "Asia/Shanghai")
    public void sendMorningReport() {
        log.info("Starting daily morning report job");
        morningReportService.sendDailyMorningReports();
    }
}
