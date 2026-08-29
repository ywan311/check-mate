package com.yoowkim.checkmate.domain.schedule;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

/** 일정 저장소 Port (hexagonal). */
public interface ScheduleRepository {

    Mono<Schedule> save(Schedule schedule);

    Mono<Schedule> findById(Long id);

    Flux<Schedule> findAll(Instant from, Instant to, int page, int size);

    /** 종료 시각이 기준보다 이르고 아직 완료되지 않은 일정 조회 */
    Flux<Schedule> findExpiredBefore(Instant before);

    Mono<Void> deleteById(Long id);
}
