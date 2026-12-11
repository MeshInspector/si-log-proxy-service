CREATE INDEX IF NOT EXISTS idx_metrics_account_time
    ON metrics (account_uid, created_at);

CREATE INDEX IF NOT EXISTS idx_metrics_account_metric_time
    ON metrics (account_uid, metric_name, created_at);

CREATE INDEX IF NOT EXISTS idx_metrics_user_time
    ON metrics (user_uid, created_at);

CREATE INDEX IF NOT EXISTS idx_metrics_session_time
    ON metrics (session_id, created_at);