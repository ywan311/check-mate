package com.yoowkim.checkmate.adapter.web;

import com.yoowkim.checkmate.application.dto.schedule.ScheduleRequestDto;
import com.yoowkim.checkmate.application.dto.schedule.ScheduleResponseDto;
import com.yoowkim.checkmate.application.service.ScheduleApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

/** 일정 REST API: 목록/상세/생성/수정/완료/삭제 */
@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleApplicationService scheduleApplicationService;

    /** 일정 목록 조회 (from, to, page, size) */
    @GetMapping
    public Flux<ScheduleResponseDto> list(
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return scheduleApplicationService.list(from, to, page, size);
    }

    /** 일정 단건 조회 */
    @GetMapping("/{id}")
    public Mono<ScheduleResponseDto> getById(@PathVariable Long id) {
        return scheduleApplicationService.getById(id);
    }

    /** 일정 생성 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ScheduleResponseDto> create(@RequestBody ScheduleRequestDto request) {
        return scheduleApplicationService.create(request);
    }

    /** 일정 수정 */
    @PutMapping("/{id}")
    public Mono<ScheduleResponseDto> update(@PathVariable Long id, @RequestBody ScheduleRequestDto request) {
        return scheduleApplicationService.update(id, request);
    }

    /** 일정 완료 여부 변경 */
    @PatchMapping("/{id}/complete")
    public Mono<ScheduleResponseDto> complete(@PathVariable Long id, @RequestParam(defaultValue = "true") boolean completed) {
        return scheduleApplicationService.complete(id, completed);
    }

    /** 일정 삭제 */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable Long id) {
        return scheduleApplicationService.delete(id);
    }
}
