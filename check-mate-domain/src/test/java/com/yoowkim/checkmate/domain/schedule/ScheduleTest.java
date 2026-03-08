package com.yoowkim.checkmate.domain.schedule;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/** Schedule 도메인 단위 테스트 */
class ScheduleTest {

    private static final Instant NOW = Instant.parse("2025-03-01T10:00:00Z");

    @Test
    @DisplayName("withId는 동일 필드에 id만 반영한 새 인스턴스를 반환한다")
    void withId_returnsNewInstanceWithGivenId() {
        Schedule schedule = Schedule.builder()
                .id(null)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(false)
                .completed(false)
                .repeatType(Schedule.RepeatType.NONE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        Schedule withId = schedule.withId(1L);

        assertThat(withId.getId()).isEqualTo(1L);
        assertThat(withId.getTitle()).isEqualTo(schedule.getTitle());
        assertThat(withId.getStartAt()).isEqualTo(schedule.getStartAt());
    }

    @Test
    @DisplayName("complete(true)는 completed가 true인 새 인스턴스를 반환한다")
    void complete_setsCompletedTrue() {
        Schedule schedule = Schedule.builder()
                .id(1L)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(false)
                .completed(false)
                .repeatType(Schedule.RepeatType.NONE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        Schedule completed = schedule.complete(true);

        assertThat(completed.isCompleted()).isTrue();
        assertThat(completed.getId()).isEqualTo(1L);
        assertThat(completed.getTitle()).isEqualTo("회의");
    }

    @Test
    @DisplayName("complete(false)는 completed가 false인 새 인스턴스를 반환한다")
    void complete_setsCompletedFalse() {
        Schedule schedule = Schedule.builder()
                .id(1L)
                .title("회의")
                .startAt(NOW)
                .endAt(NOW.plusSeconds(3600))
                .memo(null)
                .allDay(true)
                .completed(true)
                .repeatType(Schedule.RepeatType.DAILY)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        Schedule uncompleted = schedule.complete(false);

        assertThat(uncompleted.isCompleted()).isFalse();
        assertThat(uncompleted.getRepeatType()).isEqualTo(Schedule.RepeatType.DAILY);
    }
}
