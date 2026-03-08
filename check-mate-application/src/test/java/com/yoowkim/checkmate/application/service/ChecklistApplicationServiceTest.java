package com.yoowkim.checkmate.application.service;

import com.yoowkim.checkmate.application.dto.checklist.ChecklistRequestDto;
import com.yoowkim.checkmate.application.dto.checklist.ChecklistResponseDto;
import com.yoowkim.checkmate.domain.checklist.Checklist;
import com.yoowkim.checkmate.domain.checklist.ChecklistRepository;
import com.yoowkim.checkmate.domain.event.EventPublisher;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** ChecklistApplicationService 단위 테스트 */
@ExtendWith(MockitoExtension.class)
class ChecklistApplicationServiceTest {

    @Mock
    private ChecklistRepository checklistRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private ChecklistApplicationService checklistApplicationService;

    private static final Instant NOW = Instant.parse("2025-03-01T10:00:00Z");

    @Test
    @DisplayName("create: 체크리스트 저장 후 CREATED 이벤트 발행")
    void create_savesAndPublishesEvent() {
        ChecklistRequestDto dto = ChecklistRequestDto.builder()
                .title("준비물 확인")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(1L)
                .build();
        Checklist saved = Checklist.builder()
                .id(10L)
                .title("준비물 확인")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(1L)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(checklistRepository.save(any(Checklist.class))).thenReturn(Mono.just(saved));
        when(eventPublisher.publish(any())).thenReturn(Mono.empty());

        StepVerifier.create(checklistApplicationService.create(dto))
                .assertNext(res -> {
                    assertThat(res.getId()).isEqualTo(10L);
                    assertThat(res.getTitle()).isEqualTo("준비물 확인");
                    assertThat(res.getScheduleId()).isEqualTo(1L);
                })
                .verifyComplete();
        verify(eventPublisher).publish(any());
    }

    @Test
    @DisplayName("getById: id로 조회하여 DTO 반환")
    void getById_returnsDto() {
        Checklist checklist = Checklist.builder()
                .id(5L)
                .title("항목")
                .checked(true)
                .sortOrder(1)
                .date(NOW)
                .scheduleId(null)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(checklistRepository.findById(5L)).thenReturn(Mono.just(checklist));

        StepVerifier.create(checklistApplicationService.getById(5L))
                .assertNext(res -> {
                    assertThat(res.getId()).isEqualTo(5L);
                    assertThat(res.isChecked()).isTrue();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("toggle: 체크 반전 후 TOGGLED 이벤트 발행")
    void toggle_invertsCheckedAndPublishes() {
        Checklist before = Checklist.builder()
                .id(3L)
                .title("항목")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(null)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        Checklist after = before.toggleChecked();
        when(checklistRepository.findById(3L)).thenReturn(Mono.just(before));
        when(checklistRepository.save(any(Checklist.class))).thenReturn(Mono.just(after));
        when(eventPublisher.publish(any())).thenReturn(Mono.empty());

        StepVerifier.create(checklistApplicationService.toggle(3L))
                .assertNext(res -> assertThat(res.isChecked()).isTrue())
                .verifyComplete();
        verify(eventPublisher).publish(any());
    }

    @Test
    @DisplayName("list: 기간·scheduleId 조건으로 목록 조회")
    void list_returnsFluxFromRepository() {
        Checklist one = Checklist.builder()
                .id(1L)
                .title("a")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(10L)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(checklistRepository.findAll(any(Instant.class), any(Instant.class), any(Long.class), anyInt(), anyInt()))
                .thenReturn(Flux.just(one));

        StepVerifier.create(checklistApplicationService.list(NOW, NOW.plusSeconds(86400), 10L, 0, 20))
                .assertNext(res -> assertThat(res.getTitle()).isEqualTo("a"))
                .verifyComplete();
    }
}
