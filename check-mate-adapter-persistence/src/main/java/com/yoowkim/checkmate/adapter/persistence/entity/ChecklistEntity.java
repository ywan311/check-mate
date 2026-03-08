package com.yoowkim.checkmate.adapter.persistence.entity;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Data
@Builder
@Table("checklist")
public class ChecklistEntity {

    @Id
    private Long id;
    private String title;
    private Boolean checked;
    @Column("sort_order")
    private Integer sortOrder;
    private Instant date;
    @Column("schedule_id")
    private Long scheduleId;
    @Column("created_at")
    private Instant createdAt;
    @Column("updated_at")
    private Instant updatedAt;
}
