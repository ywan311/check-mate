package com.yoowkim.checkmate.adapter.web;

import com.yoowkim.checkmate.application.dto.schedule.ScheduleRequestDto;
import com.yoowkim.checkmate.application.dto.schedule.ScheduleResponseDto;
import com.yoowkim.checkmate.application.service.ScheduleApplicationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.context.annotation.Import;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** ScheduleController 단위 테스트 (WebFlux) */
@WebFluxTest(controllers = ScheduleController.class)
@AutoConfigureWebTestClient
@Import({ScheduleController.class, ApiExceptionHandler.class})
class ScheduleControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ScheduleApplicationService scheduleApplicationService;

    private static final Instant NOW = Instant.parse("2025-03-01T10:00:00Z");

    @Test
    @DisplayName("GET /api/schedules: 목록 조회")
    void list_returnsSchedules() {
        ScheduleResponseDto dto = ScheduleResponseDto.builder()
                .id(1L)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(false)
                .completed(false)
                .repeatType("NONE")
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(scheduleApplicationService.list(any(), any(), eq(0), eq(20)))
                .thenReturn(Flux.just(dto));

        webTestClient.get()
                .uri("/api/schedules?page=0&size=20")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("회의");
    }

    @Test
    @DisplayName("GET /api/schedules/{id}: 단건 조회")
    void getById_returnsSchedule() {
        ScheduleResponseDto dto = ScheduleResponseDto.builder()
                .id(1L)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(false)
                .completed(false)
                .repeatType("NONE")
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(scheduleApplicationService.getById(1L)).thenReturn(Mono.just(dto));

        webTestClient.get()
                .uri("/api/schedules/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.title").isEqualTo("회의");
    }

    @Test
    @DisplayName("POST /api/schedules: 생성 시 201")
    void create_returns201() {
        ScheduleRequestDto request = ScheduleRequestDto.builder()
                .title("새 회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(false)
                .repeatType("NONE")
                .build();
        ScheduleResponseDto saved = ScheduleResponseDto.builder()
                .id(1L)
                .title("새 회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(false)
                .completed(false)
                .repeatType("NONE")
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(scheduleApplicationService.create(any(ScheduleRequestDto.class))).thenReturn(Mono.just(saved));

        webTestClient.post()
                .uri("/api/schedules")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"title\":\"새 회의\",\"startAt\":\"2025-03-01T10:00:00Z\",\"endAt\":\"2025-03-01T11:00:00Z\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.title").isEqualTo("새 회의");
    }

    @Test
    @DisplayName("DELETE /api/schedules/{id}: 삭제 시 204")
    void delete_returns204() {
        when(scheduleApplicationService.delete(1L)).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/schedules/1")
                .exchange()
                .expectStatus().isNoContent();
        verify(scheduleApplicationService).delete(1L);
    }

    @Test
    @DisplayName("GET /api/schedules: 음수 page는 400")
    void list_rejectsNegativePage() {
        webTestClient.get()
                .uri("/api/schedules?page=-1")
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    @DisplayName("POST /api/schedules: 종료가 시작보다 빠르면 400")
    void create_rejectsInvalidPeriod() {
        webTestClient.post()
                .uri("/api/schedules")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"title\":\"회의\",\"startAt\":\"2025-03-01T11:00:00Z\",\"endAt\":\"2025-03-01T10:00:00Z\"}")
                .exchange()
                .expectStatus().isBadRequest();
    }
}
