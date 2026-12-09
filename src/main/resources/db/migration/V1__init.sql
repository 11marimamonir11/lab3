
CREATE TABLE app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(32)  NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE area_draft (
    id        BIGINT PRIMARY KEY CHECK (id = 1),
    offset_x  DOUBLE PRECISION NOT NULL,
    offset_y  DOUBLE PRECISION NOT NULL,
    angle_deg DOUBLE PRECISION NOT NULL,
    version   BIGINT NOT NULL
);

CREATE TABLE area_version (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number       INT              NOT NULL UNIQUE,
    offset_x     DOUBLE PRECISION NOT NULL,
    offset_y     DOUBLE PRECISION NOT NULL,
    angle_deg    DOUBLE PRECISION NOT NULL,
    published_at TIMESTAMPTZ      NOT NULL,
    published_by BIGINT REFERENCES app_user (id)
);

CREATE FUNCTION forbid_area_version_change() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'area_version rows are immutable';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER area_version_immutable
    BEFORE UPDATE OR DELETE ON area_version
    FOR EACH ROW EXECUTE FUNCTION forbid_area_version_change();

CREATE TABLE idempotency_request (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES app_user (id),
    idem_key     VARCHAR(100) NOT NULL,
    request_hash CHAR(64)     NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    UNIQUE (user_id, idem_key)
);

CREATE TABLE check_result (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         BIGINT           NOT NULL REFERENCES app_user (id),
    area_version_id BIGINT           NOT NULL REFERENCES area_version (id),
    request_id      BIGINT REFERENCES idempotency_request (id),
    x               DOUBLE PRECISION NOT NULL CHECK (x BETWEEN -3 AND 3),
    y               INT              NOT NULL CHECK (y BETWEEN -5 AND 3),
    r               DOUBLE PRECISION NOT NULL CHECK (r IN (1, 1.5, 2, 2.5, 3)),
    hit             BOOLEAN          NOT NULL,
    created_at      TIMESTAMPTZ      NOT NULL
);

CREATE INDEX check_result_user_time ON check_result (user_id, created_at DESC);
CREATE INDEX check_result_request ON check_result (request_id);

INSERT INTO area_draft (id, offset_x, offset_y, angle_deg, version) VALUES (1, 0, 0, 0, 0);
INSERT INTO area_version (number, offset_x, offset_y, angle_deg, published_at, published_by)
VALUES (1, 0, 0, 0, now(), NULL);
