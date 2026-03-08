package com.yoowkim.checkmate.domain.schedule;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/** 일정 도메인 모델. 생성/수정 시 불변 복사본 반환. */
@Getter
@Builder
public class Schedule {

    private final Long id;
    private final String title;
    private final Instant startAt;
    private final Instant endAt;
    private final String memo;
    private final boolean allDay;
    private final boolean completed;
    private final RepeatType repeatType;
    private final Instant createdAt;
    private final Instant updatedAt;

    /** 반복 유형 */
    public enum RepeatType {
        NONE, DAILY, WEEKLY, MONTHLY
    }

    /** 저장 후 부여된 id를 반영한 새 인스턴스 반환 */
    public Schedule withId(Long id) {
        return Schedule.builder()
                .id(id)
                .title(title)
                .startAt(startAt)
                .endAt(endAt)
                .memo(memo)
                .allDay(allDay)
                .completed(completed)
                .repeatType(repeatType)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }

    /** 완료 여부만 변경한 새 인스턴스 반환 */
    public Schedule complete(boolean completed) {
        return Schedule.builder()
                .id(id)
                .title(title)
                .startAt(startAt)
                .endAt(endAt)
                .memo(memo)
                .allDay(allDay)
                .completed(completed)
                .repeatType(repeatType)
                .createdAt(createdAt)
                .updatedAt(updatedAt != null ? updatedAt : Instant.now())
                .build();
    }
}
