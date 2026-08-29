package com.yoowkim.checkmate.adapter.persistence.repository;

import com.yoowkim.checkmate.adapter.persistence.entity.ChecklistEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;

import java.time.Instant;

@Repository
public interface ChecklistR2dbcRepository extends R2dbcRepository<ChecklistEntity, Long> {

    Flux<ChecklistEntity> findByDateBetweenOrderBySortOrderAscDateAsc(Instant from, Instant to, Pageable pageable);

    Flux<ChecklistEntity> findByScheduleIdOrderBySortOrderAsc(Long scheduleId, Pageable pageable);
}
