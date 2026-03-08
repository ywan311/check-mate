package com.yoowkim.checkmate.application.dto.checklist;

import com.yoowkim.checkmate.domain.checklist.Checklist;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ChecklistResponseDto {

    private final Long id;
    private final String title;
    private final boolean checked;
    private final Integer sortOrder;
    private final Instant date;
    private final Long scheduleId;
    private final Instant createdAt;
    private final Instant updatedAt;

    public static ChecklistResponseDto from(Checklist checklist) {
        return ChecklistResponseDto.builder()
                .id(checklist.getId())
                .title(checklist.getTitle())
                .checked(checklist.isChecked())
                .sortOrder(checklist.getSortOrder())
                .date(checklist.getDate())
                .scheduleId(checklist.getScheduleId())
                .createdAt(checklist.getCreatedAt())
                .updatedAt(checklist.getUpdatedAt())
                .build();
    }
}
