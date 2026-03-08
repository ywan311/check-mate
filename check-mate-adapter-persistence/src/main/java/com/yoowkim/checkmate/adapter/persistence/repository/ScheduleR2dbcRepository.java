package com.yoowkim.checkmate.adapter.persistence.repository;

import com.yoowkim.checkmate.adapter.persistence.entity.ScheduleEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.time.Instant;

@Repository
public interface ScheduleR2dbcRepository extends R2dbcRepository<ScheduleEntity, Long> {

    Flux<ScheduleEntity> findByStartAtBetweenOrderByStartAtAsc(Instant from, Instant to);
}
