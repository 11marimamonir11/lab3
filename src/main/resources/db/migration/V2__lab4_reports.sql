CREATE TABLE comparison_report (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      BIGINT           NOT NULL REFERENCES app_user (id),
    version_a_id BIGINT           NOT NULL REFERENCES area_version (id),
    version_b_id BIGINT           NOT NULL REFERENCES area_version (id),
    r            DOUBLE PRECISION NOT NULL CHECK (r IN (1, 1.5, 2, 2.5, 3)),
    created_at   TIMESTAMPTZ      NOT NULL,
    total_points INT              NOT NULL,
    both_hit     INT              NOT NULL,
    both_miss    INT              NOT NULL,
    became_hit   INT              NOT NULL,
    became_miss  INT              NOT NULL,
    CHECK (version_a_id <> version_b_id)
);

CREATE INDEX comparison_report_user ON comparison_report (user_id, created_at DESC);

CREATE TABLE report_point (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    report_id BIGINT           NOT NULL REFERENCES comparison_report (id) ON DELETE CASCADE,
    x         DOUBLE PRECISION NOT NULL,
    y         DOUBLE PRECISION NOT NULL,
    hit_a     BOOLEAN          NOT NULL,
    hit_b     BOOLEAN          NOT NULL,
    CHECK (hit_a <> hit_b)
);

CREATE TABLE report_cleanup (
    user_id    BIGINT PRIMARY KEY REFERENCES app_user (id),
    cleared_at TIMESTAMPTZ NOT NULL
);