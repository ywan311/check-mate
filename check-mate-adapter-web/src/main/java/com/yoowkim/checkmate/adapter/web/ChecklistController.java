package com.yoowkim.checkmate.adapter.web;

import com.yoowkim.checkmate.application.dto.checklist.ChecklistRequestDto;
import com.yoowkim.checkmate.application.dto.checklist.ChecklistResponseDto;
import com.yoowkim.checkmate.application.service.ChecklistApplicationService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

/** 체크리스트 REST API: 목록/상세/생성/수정/토글/삭제 */
@RestController
@RequestMapping("/api/checklists")
@RequiredArgsConstructor
@Validated
public class ChecklistController {

    private final ChecklistApplicationService checklistApplicationService;

    /** 체크리스트 목록 조회 (from, to, scheduleId, page, size) */
    @GetMapping
    public Flux<ChecklistResponseDto> list(
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(required = false) Long scheduleId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(200) int size) {
        return checklistApplicationService.list(from, to, scheduleId, page, size);
    }

    /** 체크리스트 단건 조회 */
    @GetMapping("/{id}")
    public Mono<ChecklistResponseDto> getById(@PathVariable Long id) {
        return checklistApplicationService.getById(id);
    }

    /** 체크리스트 항목 생성 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ChecklistResponseDto> create(@Valid @RequestBody ChecklistRequestDto request) {
        return checklistApplicationService.create(request);
    }

    /** 체크리스트 수정 */
    @PutMapping("/{id}")
    public Mono<ChecklistResponseDto> update(@PathVariable Long id, @Valid @RequestBody ChecklistRequestDto request) {
        return checklistApplicationService.update(id, request);
    }

    /** 체크 여부 토글 */
    @PatchMapping("/{id}/toggle")
    public Mono<ChecklistResponseDto> toggle(@PathVariable Long id) {
        return checklistApplicationService.toggle(id);
    }

    /** 체크리스트 삭제 */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable Long id) {
        return checklistApplicationService.delete(id);
    }
}
