package com.yoowkim.checkmate.adapter.web;

import com.yoowkim.checkmate.application.dto.checklist.ChecklistResponseDto;
import com.yoowkim.checkmate.application.service.ChecklistApplicationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.context.annotation.Import;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** ChecklistController 단위 테스트 (WebFlux) */
@WebFluxTest(controllers = ChecklistController.class)
@AutoConfigureWebTestClient
@Import({ChecklistController.class, ApiExceptionHandler.class})
class ChecklistControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ChecklistApplicationService checklistApplicationService;

    private static final Instant NOW = Instant.parse("2025-03-01T10:00:00Z");

    @Test
    @DisplayName("GET /api/checklists/{id}: 단건 조회")
    void getById_returnsChecklist() {
        ChecklistResponseDto dto = ChecklistResponseDto.builder()
                .id(1L)
                .title("준비물")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(10L)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(checklistApplicationService.getById(1L)).thenReturn(Mono.just(dto));

        webTestClient.get()
                .uri("/api/checklists/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.title").isEqualTo("준비물")
                .jsonPath("$.checked").isEqualTo(false);
    }

    @Test
    @DisplayName("POST /api/checklists: 생성 시 201")
    void create_returns201() {
        ChecklistResponseDto saved = ChecklistResponseDto.builder()
                .id(5L)
                .title("새 항목")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(null)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(checklistApplicationService.create(any())).thenReturn(Mono.just(saved));

        webTestClient.post()
                .uri("/api/checklists")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"title\":\"새 항목\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(5)
                .jsonPath("$.title").isEqualTo("새 항목");
    }

    @Test
    @DisplayName("PATCH /api/checklists/{id}/toggle: 토글 후 200")
    void toggle_returns200() {
        ChecklistResponseDto toggled = ChecklistResponseDto.builder()
                .id(3L)
                .title("항목")
                .checked(true)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(null)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
        when(checklistApplicationService.toggle(3L)).thenReturn(Mono.just(toggled));

        webTestClient.patch()
                .uri("/api/checklists/3/toggle")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.checked").isEqualTo(true);
        verify(checklistApplicationService).toggle(3L);
    }

    @Test
    @DisplayName("DELETE /api/checklists/{id}: 삭제 시 204")
    void delete_returns204() {
        when(checklistApplicationService.delete(2L)).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/checklists/2")
                .exchange()
                .expectStatus().isNoContent();
        verify(checklistApplicationService).delete(2L);
    }

    @Test
    @DisplayName("POST /api/checklists: 공백 제목은 400")
    void create_rejectsBlankTitle() {
        webTestClient.post()
                .uri("/api/checklists")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"title\":\"   \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }
}
