package com.yoowkim.checkmate.application.dto.schedule;

import com.yoowkim.checkmate.domain.schedule.Schedule;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ScheduleResponseDto {

    private final Long id;
    private final String title;
    private final Instant startAt;
    private final Instant endAt;
    private final String memo;
    private final boolean allDay;
    private final boolean completed;
    private final String repeatType;
    private final Instant createdAt;
    private final Instant updatedAt;

    public static ScheduleResponseDto from(Schedule schedule) {
        return ScheduleResponseDto.builder()
                .id(schedule.getId())
                .title(schedule.getTitle())
                .startAt(schedule.getStartAt())
                .endAt(schedule.getEndAt())
                .memo(schedule.getMemo())
                .allDay(schedule.isAllDay())
                .completed(schedule.isCompleted())
                .repeatType(schedule.getRepeatType() != null ? schedule.getRepeatType().name() : null)
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build();
    }
}
