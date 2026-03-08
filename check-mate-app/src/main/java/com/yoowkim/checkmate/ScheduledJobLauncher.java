package com.yoowkim.checkmate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledJobLauncher {

    private final JobLauncher jobLauncher;
    private final Job completeExpiredSchedulesJob;

    @Scheduled(cron = "${check-mate.batch.complete-expired-schedules.cron:0 0 * * * *}")
    public void runCompleteExpiredSchedules() {
        try {
            jobLauncher.run(completeExpiredSchedulesJob,
                    new JobParametersBuilder().addLong("runAt", System.currentTimeMillis()).toJobParameters());
        } catch (Exception e) {
            log.warn("Complete expired schedules job failed: {}", e.getMessage());
        }
    }
}
