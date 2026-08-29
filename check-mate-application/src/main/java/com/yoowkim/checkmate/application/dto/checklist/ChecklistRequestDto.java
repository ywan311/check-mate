package com.yoowkim.checkmate.application.dto.checklist;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

import java.time.Instant;

@Getter
@Builder
@Jacksonized
public class ChecklistRequestDto {

    @Pattern(regexp = ".*\\S.*", message = "title must not be blank")
    private final String title;
    private final Boolean checked;
    @Min(value = 0, message = "sortOrder must be zero or greater")
    private final Integer sortOrder;
    private final Instant date;
    private final Long scheduleId;
}
