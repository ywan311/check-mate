package com.yoowkim.checkmate.application.service;

import com.yoowkim.checkmate.application.dto.checklist.ChecklistRequestDto;
import com.yoowkim.checkmate.application.dto.checklist.ChecklistResponseDto;
import com.yoowkim.checkmate.application.event.ChecklistEvent;
import com.yoowkim.checkmate.application.exception.ResourceNotFoundException;
import com.yoowkim.checkmate.domain.checklist.Checklist;
import com.yoowkim.checkmate.domain.checklist.ChecklistRepository;
import com.yoowkim.checkmate.domain.event.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

/** 체크리스트 유스케이스: CRUD, 토글, 이벤트 발행. */
@Service
@RequiredArgsConstructor
public class ChecklistApplicationService {

    private final ChecklistRepository checklistRepository;
    private final EventPublisher eventPublisher;

    /** 체크리스트 항목 생성 후 CREATED 이벤트 발행 */
    public Mono<ChecklistResponseDto> create(ChecklistRequestDto dto) {
        Instant now = Instant.now();
        Instant date = dto.getDate() != null ? dto.getDate() : now;
        Checklist checklist = Checklist.builder()
                .id(null)
                .title(dto.getTitle())
                .checked(Boolean.TRUE.equals(dto.getChecked()))
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .date(date)
                .scheduleId(dto.getScheduleId())
                .createdAt(now)
                .updatedAt(now)
                .build();
        return checklistRepository.save(checklist)
                .flatMap(saved -> eventPublisher.publish(ChecklistEvent.builder()
                                .type(ChecklistEvent.TYPE_CREATED)
                                .checklistId(saved.getId())
                                .payload(saved.getTitle())
                                .occurredAt(Instant.now())
                                .build())
                        .thenReturn(ChecklistResponseDto.from(saved)));
    }

    /** id로 체크리스트 단건 조회 */
    public Mono<ChecklistResponseDto> getById(Long id) {
        return checklistRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Checklist", id)))
                .map(ChecklistResponseDto::from);
    }

    /** 기간·일정·페이지 조건으로 체크리스트 목록 조회 */
    public Flux<ChecklistResponseDto> list(Instant from, Instant to, Long scheduleId, int page, int size) {
        return checklistRepository.findAll(from, to, scheduleId, page, size)
                .map(ChecklistResponseDto::from);
    }

    /** 체크리스트 수정 후 UPDATED 이벤트 발행 */
    public Mono<ChecklistResponseDto> update(Long id, ChecklistRequestDto dto) {
        return checklistRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Checklist", id)))
                .flatMap(checklist -> {
                    Checklist updated = Checklist.builder()
                            .id(id)
                            .title(dto.getTitle() != null ? dto.getTitle() : checklist.getTitle())
                            .checked(dto.getChecked() != null ? dto.getChecked() : checklist.isChecked())
                            .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : checklist.getSortOrder())
                            .date(dto.getDate() != null ? dto.getDate() : checklist.getDate())
                            .scheduleId(dto.getScheduleId() != null ? dto.getScheduleId() : checklist.getScheduleId())
                            .createdAt(checklist.getCreatedAt())
                            .updatedAt(Instant.now())
                            .build();
                    return checklistRepository.save(updated)
                            .flatMap(s -> eventPublisher.publish(ChecklistEvent.builder()
                                            .type(ChecklistEvent.TYPE_UPDATED)
                                            .checklistId(s.getId())
                                            .payload(s.getTitle())
                                            .occurredAt(Instant.now())
                                            .build())
                                    .thenReturn(ChecklistResponseDto.from(s)));
                });
    }

    /** 체크 여부 토글 후 TOGGLED 이벤트 발행 */
    public Mono<ChecklistResponseDto> toggle(Long id) {
        return checklistRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Checklist", id)))
                .map(Checklist::toggleChecked)
                .flatMap(checklistRepository::save)
                .flatMap(s -> eventPublisher.publish(ChecklistEvent.builder()
                                .type(ChecklistEvent.TYPE_TOGGLED)
                                .checklistId(s.getId())
                                .payload(String.valueOf(s.isChecked()))
                                .occurredAt(Instant.now())
                                .build())
                        .thenReturn(ChecklistResponseDto.from(s)));
    }

    /** 체크리스트 삭제 후 DELETED 이벤트 발행 */
    public Mono<Void> delete(Long id) {
        return checklistRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Checklist", id)))
                .flatMap(existing -> checklistRepository.deleteById(id))
                .then(eventPublisher.publish(ChecklistEvent.builder()
                    .type(ChecklistEvent.TYPE_DELETED)
                    .checklistId(id)
                    .payload("")
                    .occurredAt(Instant.now())
                    .build()));
    }
}
