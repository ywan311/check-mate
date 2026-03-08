package com.yoowkim.checkmate.application.event;

import com.yoowkim.checkmate.domain.event.DomainEvent;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ChecklistEvent implements DomainEvent {

    public static final String TYPE_CREATED = "checklist.created";
    public static final String TYPE_UPDATED = "checklist.updated";
    public static final String TYPE_DELETED = "checklist.deleted";
    public static final String TYPE_TOGGLED = "checklist.toggled";

    private final String type;
    private final Long checklistId;
    private final String payload;
    private final Instant occurredAt;

    @Override
    public String getType() {
        return type;
    }

    @Override
    public Instant getOccurredAt() {
        return occurredAt;
    }

    @Override
    public String getPayload() {
        return payload;
    }
}
