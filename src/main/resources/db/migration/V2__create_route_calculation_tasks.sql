CREATE TABLE route_calculation_tasks
(
    id                UUID PRIMARY KEY,
    status            VARCHAR(50)      NOT NULL,
    start_x           DOUBLE PRECISION NOT NULL,
    start_y           DOUBLE PRECISION NOT NULL,
    finish_x          DOUBLE PRECISION NOT NULL,
    finish_y          DOUBLE PRECISION NOT NULL,
    criterion         VARCHAR(50)      NOT NULL,
    progress_percent  INTEGER          NOT NULL,
    result_route_id   UUID,
    error_message     TEXT,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    started_at        TIMESTAMP WITH TIME ZONE,
    completed_at      TIMESTAMP WITH TIME ZONE,

    CONSTRAINT chk_calculation_progress
        CHECK (
            progress_percent >= 0
                AND progress_percent <= 100
            ),

    CONSTRAINT fk_calculation_result_route
        FOREIGN KEY (result_route_id)
            REFERENCES routes (id)
            ON DELETE SET NULL
);

CREATE INDEX idx_calculation_tasks_status
    ON route_calculation_tasks (status);

CREATE INDEX idx_calculation_tasks_created_at
    ON route_calculation_tasks (created_at);

CREATE INDEX idx_calculation_tasks_result_route
    ON route_calculation_tasks (result_route_id);