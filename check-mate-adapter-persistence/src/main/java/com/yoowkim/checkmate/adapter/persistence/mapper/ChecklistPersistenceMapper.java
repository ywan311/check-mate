package com.yoowkim.checkmate.adapter.persistence.mapper;

import com.yoowkim.checkmate.adapter.persistence.entity.ChecklistEntity;
import com.yoowkim.checkmate.domain.checklist.Checklist;
import org.springframework.stereotype.Component;

/** Checklist 도메인 ↔ ChecklistEntity 변환 */
@Component
public class ChecklistPersistenceMapper {

    /** 엔티티 → 도메인 */
    public Checklist toDomain(ChecklistEntity entity) {
        if (entity == null) return null;
        return Checklist.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .checked(Boolean.TRUE.equals(entity.getChecked()))
                .sortOrder(entity.getSortOrder())
                .date(entity.getDate())
                .scheduleId(entity.getScheduleId())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /** 도메인 → 엔티티 */
    public ChecklistEntity toEntity(Checklist domain) {
        if (domain == null) return null;
        return ChecklistEntity.builder()
                .id(domain.getId())
                .title(domain.getTitle())
                .checked(domain.isChecked())
                .sortOrder(domain.getSortOrder())
                .date(domain.getDate())
                .scheduleId(domain.getScheduleId())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
