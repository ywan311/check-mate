package com.yoowkim.checkmate.adapter.persistence.entity;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Data
@Builder
@Table("schedule")
public class ScheduleEntity {

    @Id
    private Long id;
    private String title;
    @Column("start_at")
    private Instant startAt;
    @Column("end_at")
    private Instant endAt;
    private String memo;
    @Column("all_day")
    private Boolean allDay;
    private Boolean completed;
    @Column("repeat_type")
    private String repeatType;
    @Column("created_at")
    private Instant createdAt;
    @Column("updated_at")
    private Instant updatedAt;
}
