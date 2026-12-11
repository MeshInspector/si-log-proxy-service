SELECT cron.schedule(
    'partman-maintenance-hourly',
    '0 * * * *',
    $$CALL partman.run_maintenance_proc()$$
);
