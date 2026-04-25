package com.library.scheduler;

import com.library.service.OverdueFineSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每日执行超期罚款计算（cron 可配置）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OverdueFineScheduler {

    private final OverdueFineSchedulerService overdueFineSchedulerService;

    @Scheduled(cron = "${app.scheduler.overdue-cron:0 0 2 * * ?}")
    public void runDailyOverdueFine() {
        log.debug("开始执行超期罚款定时任务");
        overdueFineSchedulerService.processOverdueBorrows();
    }
}
