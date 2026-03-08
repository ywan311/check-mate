package com.yoowkim.checkmate.application.event;

import com.yoowkim.checkmate.domain.event.DomainEvent;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ScheduleEvent implements DomainEvent {

    public static final String TYPE_CREATED = "schedule.created";
    public static final String TYPE_UPDATED = "schedule.updated";
    public static final String TYPE_DELETED = "schedule.deleted";
    public static final String TYPE_COMPLETED = "schedule.completed";

    private final String type;
    private final Long scheduleId;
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
