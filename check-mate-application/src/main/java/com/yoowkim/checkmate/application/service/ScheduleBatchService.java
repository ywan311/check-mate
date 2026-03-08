package com.yoowkim.checkmate.application.service;

import com.yoowkim.checkmate.domain.schedule.Schedule;
import com.yoowkim.checkmate.domain.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * 배치 전용: 만료된 일정 완료 처리 등.
 */
@Service
@RequiredArgsConstructor
public class ScheduleBatchService {

    private final ScheduleRepository scheduleRepository;

    /**
     * 종료 시각이 지났고 미완료인 일정을 완료 처리한다.
     * @return 처리된 건수
     */
    public Mono<Long> completeExpiredSchedules(Instant before) {
        Instant to = before != null ? before : Instant.now();
        return scheduleRepository.findAll(null, to, 0, 10_000)
                .filter(s -> !s.isCompleted())
                .map(s -> s.complete(true))
                .flatMap(scheduleRepository::save)
                .count();
    }
}
