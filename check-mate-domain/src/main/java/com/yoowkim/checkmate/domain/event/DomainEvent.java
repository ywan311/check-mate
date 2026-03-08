package com.yoowkim.checkmate.domain.event;

import java.time.Instant;

/** 도메인 이벤트 마커. 생성/수정/삭제 등 발생 시 EventPublisher로 발행. */
public interface DomainEvent {

    String getType();

    Instant getOccurredAt();

    String getPayload();
}
