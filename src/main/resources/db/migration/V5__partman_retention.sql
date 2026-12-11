UPDATE partman.part_config
SET
    retention                = '13 months',
    retention_keep_table     = false,
    infinite_time_partitions = true
WHERE parent_table = 'public.metrics';
