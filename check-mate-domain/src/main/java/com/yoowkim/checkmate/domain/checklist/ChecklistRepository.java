package com.yoowkim.checkmate.domain.checklist;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

/** 체크리스트 저장소 Port (hexagonal). */
public interface ChecklistRepository {

    Mono<Checklist> save(Checklist checklist);

    Mono<Checklist> findById(Long id);

    Flux<Checklist> findAll(Instant from, Instant to, Long scheduleId, int page, int size);

    Mono<Void> deleteById(Long id);
}
