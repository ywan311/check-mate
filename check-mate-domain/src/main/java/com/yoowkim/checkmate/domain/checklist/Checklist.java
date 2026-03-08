package com.yoowkim.checkmate.domain.checklist;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/** 체크리스트 항목 도메인 모델. 일정에 연결되거나 날짜별로 사용. */
@Getter
@Builder
public class Checklist {

    private final Long id;
    private final String title;
    private final boolean checked;
    private final Integer sortOrder;
    private final Instant date;
    private final Long scheduleId;
    private final Instant createdAt;
    private final Instant updatedAt;

    /** 저장 후 부여된 id를 반영한 새 인스턴스 반환 */
    public Checklist withId(Long id) {
        return Checklist.builder()
                .id(id)
                .title(title)
                .checked(checked)
                .sortOrder(sortOrder)
                .date(date)
                .scheduleId(scheduleId)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }

    /** 체크 여부를 반전한 새 인스턴스 반환 */
    public Checklist toggleChecked() {
        return Checklist.builder()
                .id(id)
                .title(title)
                .checked(!checked)
                .sortOrder(sortOrder)
                .date(date)
                .scheduleId(scheduleId)
                .createdAt(createdAt)
                .updatedAt(Instant.now())
                .build();
    }
}
