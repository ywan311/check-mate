package com.yoowkim.checkmate.adapter.persistence;

import com.yoowkim.checkmate.adapter.persistence.entity.ScheduleEntity;
import com.yoowkim.checkmate.adapter.persistence.mapper.SchedulePersistenceMapper;
import com.yoowkim.checkmate.adapter.persistence.repository.ScheduleR2dbcRepository;
import com.yoowkim.checkmate.domain.schedule.Schedule;
import com.yoowkim.checkmate.domain.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.PageRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

/** ScheduleRepository Port의 R2DBC 구현. */
@Component
@RequiredArgsConstructor
public class R2dbcScheduleRepository implements ScheduleRepository {

    private final ScheduleR2dbcRepository r2dbcRepository;
    private final SchedulePersistenceMapper mapper;

    @Override
    public Mono<Schedule> save(Schedule schedule) {
        ScheduleEntity entity = mapper.toEntity(schedule);
        return r2dbcRepository.save(entity).map(mapper::toDomain);
    }

    @Override
    public Mono<Schedule> findById(Long id) {
        return r2dbcRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Flux<Schedule> findAll(Instant from, Instant to, int page, int size) {
        Instant fromInstant = from != null ? from : Instant.EPOCH;
        Instant toInstant = to != null ? to : Instant.now().plusSeconds(365 * 24 * 3600);
        return r2dbcRepository.findByStartAtBetweenOrderByStartAtAsc(fromInstant, toInstant, PageRequest.of(page, size))
                .map(mapper::toDomain);
    }

    @Override
    public Flux<Schedule> findExpiredBefore(Instant before) {
        return r2dbcRepository.findByEndAtBeforeAndCompletedFalseOrderByEndAtAsc(before)
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return r2dbcRepository.deleteById(id);
    }
}
