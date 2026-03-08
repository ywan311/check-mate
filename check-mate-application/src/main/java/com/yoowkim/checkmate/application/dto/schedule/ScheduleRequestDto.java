package com.yoowkim.checkmate.application.dto.schedule;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ScheduleRequestDto {

    private final String title;
    private final Instant startAt;
    private final Instant endAt;
    private final String memo;
    private final Boolean allDay;
    private final String repeatType;
}
