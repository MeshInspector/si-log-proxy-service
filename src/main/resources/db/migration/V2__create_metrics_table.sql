CREATE TABLE IF NOT EXISTS metrics
(
    id           bigint GENERATED ALWAYS AS IDENTITY,
    created_at   timestamptz      NOT NULL,
    account_uid  UUID             NOT NULL,
    user_uid     UUID             NOT NULL,
    session_id   text,
    app_name     text             NOT NULL,
    app_version  text,
    metric_name  text             NOT NULL,
    metric_value double precision NOT NULL,
    PRIMARY KEY (created_at, id)
) PARTITION BY RANGE (created_at);
