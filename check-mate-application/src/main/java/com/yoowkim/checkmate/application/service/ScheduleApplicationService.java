package com.yoowkim.checkmate.application.service;

import com.yoowkim.checkmate.application.dto.schedule.ScheduleRequestDto;
import com.yoowkim.checkmate.application.dto.schedule.ScheduleResponseDto;
import com.yoowkim.checkmate.application.event.ScheduleEvent;
import com.yoowkim.checkmate.application.exception.ResourceNotFoundException;
import com.yoowkim.checkmate.domain.event.EventPublisher;
import com.yoowkim.checkmate.domain.schedule.RepeatType;
import com.yoowkim.checkmate.domain.schedule.Schedule;
import com.yoowkim.checkmate.domain.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

/** 일정 유스케이스: CRUD, 완료 처리, 이벤트 발행. */
@Service
@RequiredArgsConstructor
public class ScheduleApplicationService {

    private final ScheduleRepository scheduleRepository;
    private final EventPublisher eventPublisher;

    /** 일정 생성 후 CREATED 이벤트 발행 */
    public Mono<ScheduleResponseDto> create(ScheduleRequestDto dto) {
        RepeatType repeatType = parseRepeatType(dto.getRepeatType());
        Schedule schedule = Schedule.builder()
                .id(null)
                .title(dto.getTitle())
                .startAt(dto.getStartAt() != null ? dto.getStartAt() : Instant.now())
                .endAt(dto.getEndAt())
                .memo(dto.getMemo())
                .allDay(Boolean.TRUE.equals(dto.getAllDay()))
                .completed(false)
                .repeatType(repeatType != null ? repeatType : RepeatType.NONE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return scheduleRepository.save(schedule)
                .flatMap(saved -> eventPublisher.publish(ScheduleEvent.builder()
                                .type(ScheduleEvent.TYPE_CREATED)
                                .scheduleId(saved.getId())
                                .payload(saved.getTitle())
                                .occurredAt(Instant.now())
                                .build())
                        .thenReturn(ScheduleResponseDto.from(saved)));
    }

    /** id로 일정 단건 조회 */
    public Mono<ScheduleResponseDto> getById(Long id) {
        return scheduleRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Schedule", id)))
                .map(ScheduleResponseDto::from);
    }

    /** 기간·페이지 조건으로 일정 목록 조회 */
    public Flux<ScheduleResponseDto> list(Instant from, Instant to, int page, int size) {
        return scheduleRepository.findAll(from, to, page, size)
                .map(ScheduleResponseDto::from);
    }

    /** 일정 수정 후 UPDATED 이벤트 발행 */
    public Mono<ScheduleResponseDto> update(Long id, ScheduleRequestDto dto) {
        return scheduleRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Schedule", id)))
                .flatMap(schedule -> {
                    RepeatType repeatType = parseRepeatType(dto.getRepeatType());
                    Schedule updated = Schedule.builder()
                            .id(id)
                            .title(dto.getTitle() != null ? dto.getTitle() : schedule.getTitle())
                            .startAt(dto.getStartAt() != null ? dto.getStartAt() : schedule.getStartAt())
                            .endAt(dto.getEndAt() != null ? dto.getEndAt() : schedule.getEndAt())
                            .memo(dto.getMemo() != null ? dto.getMemo() : schedule.getMemo())
                            .allDay(dto.getAllDay() != null ? dto.getAllDay() : schedule.isAllDay())
                            .completed(schedule.isCompleted())
                            .repeatType(repeatType != null ? repeatType : schedule.getRepeatType())
                            .createdAt(schedule.getCreatedAt())
                            .updatedAt(Instant.now())
                            .build();
                    return scheduleRepository.save(updated)
                            .flatMap(s -> eventPublisher.publish(ScheduleEvent.builder()
                                            .type(ScheduleEvent.TYPE_UPDATED)
                                            .scheduleId(s.getId())
                                            .payload(s.getTitle())
                                            .occurredAt(Instant.now())
                                            .build())
                                    .thenReturn(ScheduleResponseDto.from(s)));
                });
    }

    /** 완료 여부 변경 후 COMPLETED 이벤트 발행 */
    public Mono<ScheduleResponseDto> complete(Long id, boolean completed) {
        return scheduleRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Schedule", id)))
                .map(s -> s.complete(completed))
                .flatMap(scheduleRepository::save)
                .flatMap(s -> eventPublisher.publish(ScheduleEvent.builder()
                                .type(ScheduleEvent.TYPE_COMPLETED)
                                .scheduleId(s.getId())
                                .payload(String.valueOf(s.isCompleted()))
                                .occurredAt(Instant.now())
                                .build())
                        .thenReturn(ScheduleResponseDto.from(s)));
    }

    /** 일정 삭제 후 DELETED 이벤트 발행 */
    public Mono<Void> delete(Long id) {
        return scheduleRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Schedule", id)))
                .flatMap(existing -> scheduleRepository.deleteById(id))
                .then(eventPublisher.publish(ScheduleEvent.builder()
                        .type(ScheduleEvent.TYPE_DELETED)
                        .scheduleId(id)
                        .payload("")
                        .occurredAt(Instant.now())
                        .build()));
    }

    private static RepeatType parseRepeatType(String value) {
        if (value == null || value.isBlank()) return RepeatType.NONE;
        try {
            return RepeatType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return RepeatType.NONE;
        }
    }
}
