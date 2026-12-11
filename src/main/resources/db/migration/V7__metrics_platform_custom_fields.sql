ALTER TABLE metrics ADD COLUMN IF NOT EXISTS platform text;
ALTER TABLE metrics ADD COLUMN IF NOT EXISTS custom_fields jsonb NOT NULL DEFAULT '{}'::jsonb;

CREATE INDEX IF NOT EXISTS idx_metrics_custom_fields_gin
    ON metrics USING gin (custom_fields);
