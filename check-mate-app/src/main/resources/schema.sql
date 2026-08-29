-- schedule
CREATE TABLE IF NOT EXISTS schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    start_at TIMESTAMP NOT NULL,
    end_at TIMESTAMP,
    memo VARCHAR(2000),
    all_day BOOLEAN DEFAULT FALSE,
    completed BOOLEAN DEFAULT FALSE,
    repeat_type VARCHAR(20) DEFAULT 'NONE',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- checklist
CREATE TABLE IF NOT EXISTS checklist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    checked BOOLEAN DEFAULT FALSE,
    sort_order INT DEFAULT 0,
    date TIMESTAMP NOT NULL,
    schedule_id BIGINT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_schedule_start_at ON schedule (start_at);
CREATE INDEX IF NOT EXISTS idx_schedule_expired ON schedule (completed, end_at);
CREATE INDEX IF NOT EXISTS idx_checklist_date ON checklist (date);
CREATE INDEX IF NOT EXISTS idx_checklist_schedule_sort ON checklist (schedule_id, sort_order);
