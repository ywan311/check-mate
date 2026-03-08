package com.yoowkim.checkmate.adapter.persistence.mapper;

import com.yoowkim.checkmate.adapter.persistence.entity.ScheduleEntity;
import com.yoowkim.checkmate.domain.schedule.RepeatType;
import com.yoowkim.checkmate.domain.schedule.Schedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/** SchedulePersistenceMapper 단위 테스트 */
class SchedulePersistenceMapperTest {

    private SchedulePersistenceMapper mapper;

    private static final Instant NOW = Instant.parse("2025-03-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        mapper = new SchedulePersistenceMapper();
    }

    @Test
    @DisplayName("toDomain: Entity를 Schedule 도메인으로 변환")
    void toDomain_mapsEntityToSchedule() {
        ScheduleEntity entity = ScheduleEntity.builder()
                .id(1L)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo("주간")
                .allDay(false)
                .completed(true)
                .repeatType("WEEKLY")
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        Schedule domain = mapper.toDomain(entity);

        assertThat(domain).isNotNull();
        assertThat(domain.getId()).isEqualTo(1L);
        assertThat(domain.getTitle()).isEqualTo("회의");
        assertThat(domain.isAllDay()).isFalse();
        assertThat(domain.isCompleted()).isTrue();
        assertThat(domain.getRepeatType()).isEqualTo(RepeatType.WEEKLY);
    }

    @Test
    @DisplayName("toDomain: null 엔티티는 null 반환")
    void toDomain_returnsNullForNullEntity() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    @DisplayName("toEntity: Schedule 도메인을 Entity로 변환")
    void toEntity_mapsScheduleToEntity() {
        Schedule schedule = Schedule.builder()
                .id(2L)
                .title("미팅")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(1800))
                .memo(null)
                .allDay(true)
                .completed(false)
                .repeatType(RepeatType.DAILY)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        ScheduleEntity entity = mapper.toEntity(schedule);

        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(2L);
        assertThat(entity.getTitle()).isEqualTo("미팅");
        assertThat(entity.getAllDay()).isTrue();
        assertThat(entity.getRepeatType()).isEqualTo("DAILY");
    }

    @Test
    @DisplayName("toEntity: null 도메인은 null 반환")
    void toEntity_returnsNullForNullDomain() {
        assertThat(mapper.toEntity(null)).isNull();
    }
}
