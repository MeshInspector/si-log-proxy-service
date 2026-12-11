SELECT partman.create_parent(
    p_parent_table := 'public.metrics',
    p_control      := 'created_at',
    p_type         := 'range',
    p_interval     := '1 month',
    p_premake      := 4
);
