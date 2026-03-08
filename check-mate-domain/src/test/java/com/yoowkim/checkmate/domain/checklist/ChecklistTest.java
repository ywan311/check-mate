package com.yoowkim.checkmate.domain.checklist;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/** Checklist 도메인 단위 테스트 */
class ChecklistTest {

    private static final Instant NOW = Instant.parse("2025-03-01T10:00:00Z");

    @Test
    @DisplayName("withId는 동일 필드에 id만 반영한 새 인스턴스를 반환한다")
    void withId_returnsNewInstanceWithGivenId() {
        Checklist checklist = Checklist.builder()
                .id(null)
                .title("준비물 확인")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(1L)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        Checklist withId = checklist.withId(10L);

        assertThat(withId.getId()).isEqualTo(10L);
        assertThat(withId.getTitle()).isEqualTo("준비물 확인");
        assertThat(withId.getScheduleId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("toggleChecked는 checked를 반전한 새 인스턴스를 반환한다")
    void toggleChecked_invertsChecked() {
        Checklist unchecked = Checklist.builder()
                .id(1L)
                .title("항목")
                .checked(false)
                .sortOrder(0)
                .date(NOW)
                .scheduleId(null)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        Checklist toggled = unchecked.toggleChecked();

        assertThat(toggled.isChecked()).isTrue();
        assertThat(toggled.getId()).isEqualTo(1L);
        assertThat(toggled.getTitle()).isEqualTo("항목");
    }

    @Test
    @DisplayName("toggleChecked는 true를 false로 바꾼다")
    void toggleChecked_fromTrueToFalse() {
        Checklist checked = Checklist.builder()
                .id(2L)
                .title("완료 항목")
                .checked(true)
                .sortOrder(1)
                .date(NOW)
                .scheduleId(5L)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        Checklist toggled = checked.toggleChecked();

        assertThat(toggled.isChecked()).isFalse();
        assertThat(toggled.getSortOrder()).isEqualTo(1);
    }
}
