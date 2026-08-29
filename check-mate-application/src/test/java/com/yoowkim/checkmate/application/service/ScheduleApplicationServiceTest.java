package com.yoowkim.checkmate.application.service;

import com.yoowkim.checkmate.application.dto.schedule.ScheduleRequestDto;
import com.yoowkim.checkmate.application.dto.schedule.ScheduleResponseDto;
import com.yoowkim.checkmate.domain.event.EventPublisher;
import com.yoowkim.checkmate.domain.schedule.Schedule;
import com.yoowkim.checkmate.domain.schedule.ScheduleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** ScheduleApplicationService 단위 테스트 */
@ExtendWith(MockitoExtension.class)
class ScheduleApplicationServiceTest {

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private ScheduleApplicationService scheduleApplicationService;

    private static final Instant NOW = Instant.parse("2025-03-01T10:00:00Z");

    @Test
    @DisplayName("create: 일정 저장 후 CREATED 이벤트 발행하고 응답 DTO 반환")
    void create_savesAndPublishesEvent() {
        ScheduleRequestDto dto = ScheduleRequestDto.builder()
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo("주간 회의")
                .allDay(false)
                .repeatType("NONE")
                .build();
        Schedule saved = Schedule.builder()
                .id(1L)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo("주간 회의")
                .allDay(false)
                .completed(false)
                .repeatType(com.yoowkim.checkmate.domain.schedule.RepeatType.NONE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(scheduleRepository.save(any(Schedule.class))).thenReturn(Mono.just(saved));
        when(eventPublisher.publish(any())).thenReturn(Mono.empty());

        Mono<ScheduleResponseDto> result = scheduleApplicationService.create(dto);

        StepVerifier.create(result)
                .assertNext(res -> {
                    assertThat(res.getId()).isEqualTo(1L);
                    assertThat(res.getTitle()).isEqualTo("회의");
                    assertThat(res.isCompleted()).isFalse();
                })
                .verifyComplete();
        verify(eventPublisher).publish(any());
    }

    @Test
    @DisplayName("getById: id로 조회하여 DTO 반환")
    void getById_returnsDto() {
        Schedule schedule = Schedule.builder()
                .id(1L)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(false)
                .completed(true)
                .repeatType(com.yoowkim.checkmate.domain.schedule.RepeatType.NONE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(scheduleRepository.findById(1L)).thenReturn(Mono.just(schedule));

        StepVerifier.create(scheduleApplicationService.getById(1L))
                .assertNext(res -> {
                    assertThat(res.getId()).isEqualTo(1L);
                    assertThat(res.getTitle()).isEqualTo("회의");
                    assertThat(res.isCompleted()).isTrue();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("complete: 완료 여부 변경 후 COMPLETED 이벤트 발행")
    void complete_updatesAndPublishes() {
        Schedule before = Schedule.builder()
                .id(1L)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(false)
                .completed(false)
                .repeatType(com.yoowkim.checkmate.domain.schedule.RepeatType.NONE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        Schedule after = before.complete(true);
        when(scheduleRepository.findById(1L)).thenReturn(Mono.just(before));
        when(scheduleRepository.save(any(Schedule.class))).thenReturn(Mono.just(after));
        when(eventPublisher.publish(any())).thenReturn(Mono.empty());

        StepVerifier.create(scheduleApplicationService.complete(1L, true))
                .assertNext(res -> assertThat(res.isCompleted()).isTrue())
                .verifyComplete();
        verify(eventPublisher).publish(any());
    }

    @Test
    @DisplayName("delete: 삭제 후 DELETED 이벤트 발행")
    void delete_deletesAndPublishes() {
        Schedule existing = Schedule.builder().id(1L).title("회의").startAt(NOW).completed(false)
                .repeatType(com.yoowkim.checkmate.domain.schedule.RepeatType.NONE)
                .createdAt(NOW).updatedAt(NOW).build();
        when(scheduleRepository.findById(1L)).thenReturn(Mono.just(existing));
        when(scheduleRepository.deleteById(1L)).thenReturn(Mono.empty());
        when(eventPublisher.publish(any())).thenReturn(Mono.empty());

        StepVerifier.create(scheduleApplicationService.delete(1L))
                .verifyComplete();
        verify(scheduleRepository).deleteById(1L);
        verify(eventPublisher).publish(any());
    }
}
