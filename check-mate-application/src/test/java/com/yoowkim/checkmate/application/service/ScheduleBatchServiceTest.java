package com.yoowkim.checkmate.application.service;

import com.yoowkim.checkmate.domain.schedule.Schedule;
import com.yoowkim.checkmate.domain.schedule.ScheduleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** ScheduleBatchService 단위 테스트 */
@ExtendWith(MockitoExtension.class)
class ScheduleBatchServiceTest {

    @Mock
    private ScheduleRepository scheduleRepository;

    @InjectMocks
    private ScheduleBatchService scheduleBatchService;

    private static final Instant NOW = Instant.parse("2025-03-01T12:00:00Z");

    @Test
    @DisplayName("completeExpiredSchedules: 종료된 미완료 일정만 완료 처리하고 건수 반환")
    void completeExpiredSchedules_completesOnlyExpiredAndUncompleted() {
        Schedule expired = Schedule.builder()
                .id(1L)
                .title("과거 회의")
                .startAt(NOW.minusSeconds(7200))
                .endAt(NOW.minusSeconds(3600))
                .memo(null)
                .allDay(false)
                .completed(false)
                .repeatType(Schedule.RepeatType.NONE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        Schedule completed = expired.complete(true);
        when(scheduleRepository.findAll(null, NOW, 0, 10_000)).thenReturn(Flux.just(expired));
        when(scheduleRepository.save(any(Schedule.class))).thenReturn(Mono.just(completed));

        StepVerifier.create(scheduleBatchService.completeExpiredSchedules(NOW))
                .assertNext(count -> assertThat(count).isEqualTo(1L))
                .verifyComplete();

        verify(scheduleRepository).findAll(null, NOW, 0, 10_000);
        verify(scheduleRepository).save(any(Schedule.class));
    }

    @Test
    @DisplayName("completeExpiredSchedules: 이미 완료된 일정은 제외된다")
    void completeExpiredSchedules_skipsAlreadyCompleted() {
        Schedule alreadyCompleted = Schedule.builder()
                .id(2L)
                .title("완료된 일정")
                .startAt(NOW.minusSeconds(3600))
                .endAt(NOW.minusSeconds(1800))
                .memo(null)
                .allDay(false)
                .completed(true)
                .repeatType(Schedule.RepeatType.NONE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(scheduleRepository.findAll(null, NOW, 0, 10_000)).thenReturn(Flux.just(alreadyCompleted));

        StepVerifier.create(scheduleBatchService.completeExpiredSchedules(NOW))
                .assertNext(count -> assertThat(count).isEqualTo(0L))
                .verifyComplete();

        verify(scheduleRepository).findAll(null, NOW, 0, 10_000);
        verify(scheduleRepository, never()).save(any(Schedule.class));
    }
}
