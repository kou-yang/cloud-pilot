package com.cloudpilot.system.task;

import cn.hutool.core.util.RandomUtil;
import com.cloudpilot.system.mapper.SysLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 日志清理定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogCleanTask {

    private final SysLogMapper sysLogMapper;

    @SneakyThrows
    @Scheduled(cron = "0 0 1 * * ?")
    public void cleanExpiredLog() {
        while (true) {
            LocalDateTime thresholdTime = LocalDateTime.now().minusDays(7);
            int deletedCount = sysLogMapper.deleteByExpiredTime(thresholdTime);
            if (deletedCount == 0) {
                break;
            }
            TimeUnit.SECONDS.sleep(RandomUtil.randomInt(5, 10));
        }
    }
}
