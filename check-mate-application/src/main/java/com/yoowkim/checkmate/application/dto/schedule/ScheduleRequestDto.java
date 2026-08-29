package com.yoowkim.checkmate.application.dto.schedule;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

import java.time.Instant;

@Getter
@Builder
@Jacksonized
public class ScheduleRequestDto {

    @Pattern(regexp = ".*\\S.*", message = "title must not be blank")
    private final String title;
    private final Instant startAt;
    private final Instant endAt;
    private final String memo;
    private final Boolean allDay;
    @Pattern(regexp = "(?i)NONE|DAILY|WEEKLY|MONTHLY", message = "repeatType must be NONE, DAILY, WEEKLY, or MONTHLY")
    private final String repeatType;

    @AssertTrue(message = "endAt must not be before startAt")
    public boolean isPeriodValid() {
        return startAt == null || endAt == null || !endAt.isBefore(startAt);
    }
}
