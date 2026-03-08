package com.yoowkim.checkmate.adapter.persistence;

import com.yoowkim.checkmate.adapter.persistence.entity.ChecklistEntity;
import com.yoowkim.checkmate.adapter.persistence.mapper.ChecklistPersistenceMapper;
import com.yoowkim.checkmate.adapter.persistence.repository.ChecklistR2dbcRepository;
import com.yoowkim.checkmate.domain.checklist.Checklist;
import com.yoowkim.checkmate.domain.checklist.ChecklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

/** ChecklistRepository Port의 R2DBC 구현. */
@Component
@RequiredArgsConstructor
public class R2dbcChecklistRepository implements ChecklistRepository {

    private final ChecklistR2dbcRepository r2dbcRepository;
    private final ChecklistPersistenceMapper mapper;

    @Override
    public Mono<Checklist> save(Checklist checklist) {
        ChecklistEntity entity = mapper.toEntity(checklist);
        return r2dbcRepository.save(entity).map(mapper::toDomain);
    }

    @Override
    public Mono<Checklist> findById(Long id) {
        return r2dbcRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Flux<Checklist> findAll(Instant from, Instant to, Long scheduleId, int page, int size) {
        if (scheduleId != null) {
            return r2dbcRepository.findByScheduleIdOrderBySortOrderAsc(scheduleId)
                    .skip((long) page * size)
                    .take(size)
                    .map(mapper::toDomain);
        }
        Instant fromInstant = from != null ? from : Instant.EPOCH;
        Instant toInstant = to != null ? to : Instant.now().plusSeconds(365 * 24 * 3600);
        return r2dbcRepository.findByDateBetweenOrderBySortOrderAscDateAsc(fromInstant, toInstant)
                .skip((long) page * size)
                .take(size)
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return r2dbcRepository.deleteById(id);
    }
}
