package com.yoowkim.checkmate.application.dto.checklist;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ChecklistRequestDto {

    private final String title;
    private final Boolean checked;
    private final Integer sortOrder;
    private final Instant date;
    private final Long scheduleId;
}
