package com.yoowkim.checkmate.adapter.persistence.mapper;

import com.yoowkim.checkmate.adapter.persistence.entity.ChecklistEntity;
import com.yoowkim.checkmate.domain.checklist.Checklist;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/** ChecklistPersistenceMapper 단위 테스트 */
class ChecklistPersistenceMapperTest {

    private ChecklistPersistenceMapper mapper;

    private static final Instant NOW = Instant.parse("2025-03-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        mapper = new ChecklistPersistenceMapper();
    }

    @Test
    @DisplayName("toDomain: Entity를 Checklist 도메인으로 변환")
    void toDomain_mapsEntityToChecklist() {
        ChecklistEntity entity = ChecklistEntity.builder()
                .id(1L)
                .title("준비물")
                .checked(true)
                .sortOrder(1)
                .date(NOW)
                .scheduleId(10L)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        Checklist domain = mapper.toDomain(entity);

        assertThat(domain).isNotNull();
        assertThat(domain.getId()).isEqualTo(1L);
        assertThat(domain.getTitle()).isEqualTo("준비물");
        assertThat(domain.isChecked()).isTrue();
        assertThat(domain.getSortOrder()).isEqualTo(1);
        assertThat(domain.getScheduleId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("toDomain: null 엔티티는 null 반환")
    void toDomain_returnsNullForNullEntity() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    @DisplayName("toEntity: Checklist 도메인을 Entity로 변환")
    void toEntity_mapsChecklistToEntity() {
        Checklist checklist = Checklist.builder()
                .id(5L)
                .title("항목")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(null)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        ChecklistEntity entity = mapper.toEntity(checklist);

        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(5L);
        assertThat(entity.getTitle()).isEqualTo("항목");
        assertThat(entity.getChecked()).isFalse();
        assertThat(entity.getScheduleId()).isNull();
    }

    @Test
    @DisplayName("toEntity: null 도메인은 null 반환")
    void toEntity_returnsNullForNullDomain() {
        assertThat(mapper.toEntity(null)).isNull();
    }
}
