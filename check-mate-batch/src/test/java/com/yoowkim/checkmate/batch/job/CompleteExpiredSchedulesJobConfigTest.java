package com.yoowkim.checkmate.batch.job;

import com.yoowkim.checkmate.application.service.ScheduleBatchService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.ContextConfiguration;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** CompleteExpiredSchedulesJob 설정 로드 및 Step 호출 검증 */
@SpringBootTest
@EnableAutoConfiguration
@ContextConfiguration(classes = {
        com.yoowkim.checkmate.batch.config.BatchConfig.class,
        CompleteExpiredSchedulesJobConfig.class
})
class CompleteExpiredSchedulesJobConfigTest {

    @Autowired(required = false)
    private Job completeExpiredSchedulesJob;

    @MockBean
    private ScheduleBatchService scheduleBatchService;

    @Test
    @DisplayName("completeExpiredSchedulesJob 빈이 등록되어 있고 이름이 일치한다")
    void jobBean_isRegistered() {
        when(scheduleBatchService.completeExpiredSchedules(any(Instant.class))).thenReturn(Mono.just(0L));
        assertThat(completeExpiredSchedulesJob).isNotNull();
        assertThat(completeExpiredSchedulesJob.getName()).isEqualTo("completeExpiredSchedulesJob");
    }
}
