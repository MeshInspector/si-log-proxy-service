CREATE TABLE IF NOT EXISTS metrics
(
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at   timestamptz      NOT NULL,
    account_uid  uuid             NOT NULL,
    user_uid     uuid             NOT NULL,
    session_id   text,
    service_name text             NOT NULL,
    service_version text,
    platform     text,
    metric_name  text             NOT NULL,
    metric_value double precision NOT NULL,
    custom_fields jsonb           NOT NULL DEFAULT '{}'::jsonb
);

CREATE INDEX IF NOT EXISTS idx_metrics_account_time
    ON metrics (account_uid, created_at);

CREATE INDEX IF NOT EXISTS idx_metrics_account_metric_time
    ON metrics (account_uid, metric_name, created_at);

CREATE INDEX IF NOT EXISTS idx_metrics_user_time
    ON metrics (user_uid, created_at);

CREATE INDEX IF NOT EXISTS idx_metrics_session_time
    ON metrics (session_id, created_at);

CREATE INDEX IF NOT EXISTS idx_metrics_custom_fields_gin
    ON metrics USING gin (custom_fields);
