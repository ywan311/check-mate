package com.yoowkim.checkmate.adapter.persistence.repository;

import com.yoowkim.checkmate.adapter.persistence.entity.ScheduleEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;

import java.time.Instant;

@Repository
public interface ScheduleR2dbcRepository extends R2dbcRepository<ScheduleEntity, Long> {

    Flux<ScheduleEntity> findByStartAtBetweenOrderByStartAtAsc(Instant from, Instant to, Pageable pageable);

    Flux<ScheduleEntity> findByEndAtBeforeAndCompletedFalseOrderByEndAtAsc(Instant before);
}
