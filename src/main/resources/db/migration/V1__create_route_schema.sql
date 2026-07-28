CREATE TABLE routes
(
    id            UUID PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    description   TEXT,
    activity_type VARCHAR(50)  NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE route_points
(
    id              UUID PRIMARY KEY,
    route_id        UUID         NOT NULL,
    sequence_number INTEGER      NOT NULL,
    x               DOUBLE PRECISION NOT NULL,
    y               DOUBLE PRECISION NOT NULL,
    height          DOUBLE PRECISION,
    recorded_at     TIMESTAMP WITH TIME ZONE,
    point_type      VARCHAR(50),
    comment         TEXT,

    CONSTRAINT fk_route_points_route
        FOREIGN KEY (route_id)
            REFERENCES routes (id)
            ON DELETE CASCADE,

    CONSTRAINT uq_route_point_sequence
        UNIQUE (route_id, sequence_number)
);

CREATE TABLE route_analyses
(
    id                         UUID PRIMARY KEY,
    route_id                   UUID NOT NULL UNIQUE,
    total_distance_meters      DOUBLE PRECISION NOT NULL,
    estimated_duration_seconds BIGINT,
    average_speed_kmh          DOUBLE PRECISION,
    point_count                INTEGER NOT NULL,
    elevation_gain_meters      DOUBLE PRECISION,
    difficulty_score           DOUBLE PRECISION,
    calculated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    algorithm_version          VARCHAR(50),

    CONSTRAINT fk_route_analysis_route
        FOREIGN KEY (route_id)
            REFERENCES routes (id)
            ON DELETE CASCADE
);

CREATE INDEX idx_route_points_route_id
    ON route_points (route_id);

CREATE INDEX idx_routes_created_at
    ON routes (created_at);