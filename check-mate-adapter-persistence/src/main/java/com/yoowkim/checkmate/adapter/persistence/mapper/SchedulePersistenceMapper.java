package com.yoowkim.checkmate.adapter.persistence.mapper;

import com.yoowkim.checkmate.adapter.persistence.entity.ScheduleEntity;
import com.yoowkim.checkmate.domain.schedule.RepeatType;
import com.yoowkim.checkmate.domain.schedule.Schedule;
import org.springframework.stereotype.Component;

/** Schedule 도메인 ↔ ScheduleEntity 변환 */
@Component
public class SchedulePersistenceMapper {

    /** 엔티티 → 도메인 */
    public Schedule toDomain(ScheduleEntity entity) {
        if (entity == null) return null;
        RepeatType repeatType = entity.getRepeatType() != null ? parseRepeatType(entity.getRepeatType()) : RepeatType.NONE;
        return Schedule.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .startAt(entity.getStartAt())
                .endAt(entity.getEndAt())
                .memo(entity.getMemo())
                .allDay(Boolean.TRUE.equals(entity.getAllDay()))
                .completed(Boolean.TRUE.equals(entity.getCompleted()))
                .repeatType(repeatType)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /** 도메인 → 엔티티 */
    public ScheduleEntity toEntity(Schedule domain) {
        if (domain == null) return null;
        return ScheduleEntity.builder()
                .id(domain.getId())
                .title(domain.getTitle())
                .startAt(domain.getStartAt())
                .endAt(domain.getEndAt())
                .memo(domain.getMemo())
                .allDay(domain.isAllDay())
                .completed(domain.isCompleted())
                .repeatType(domain.getRepeatType() != null ? domain.getRepeatType().name() : null)
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    private static RepeatType parseRepeatType(String value) {
        if (value == null || value.isBlank()) return RepeatType.NONE;
        try {
            return RepeatType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return RepeatType.NONE;
        }
    }
}
