package com.yoowkim.checkmate.batch.job;

import com.yoowkim.checkmate.application.service.ScheduleBatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.Instant;

/** 만료된 일정을 완료 처리하는 배치 Job 정의. */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class CompleteExpiredSchedulesJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final ScheduleBatchService scheduleBatchService;

    @Bean
    public Job completeExpiredSchedulesJob() {
        return new JobBuilder("completeExpiredSchedulesJob", jobRepository)
                .start(completeExpiredSchedulesStep())
                .build();
    }

    @Bean
    public Step completeExpiredSchedulesStep() {
        return new StepBuilder("completeExpiredSchedulesStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    return scheduleBatchService.completeExpiredSchedules(Instant.now())
                            .doOnNext(count -> log.info("Completed {} expired schedule(s)", count))
                            .map(count -> RepeatStatus.FINISHED)
                            .defaultIfEmpty(RepeatStatus.FINISHED)
                            .block();
                }, transactionManager)
                .build();
    }
}
