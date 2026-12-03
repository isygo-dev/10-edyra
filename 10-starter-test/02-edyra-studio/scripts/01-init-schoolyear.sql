INSERT INTO "edyra-studio".t_school_year (end_date, start_date, id, create_date, update_date, code, name, tenant,
                                          status,
                                          created_by, updated_by)
VALUES
    -- 2020–2021
    ('2021-07-03', '2020-09-15',
     nextval('"edyra-studio".school_year_sequence'),
     '2020-06-01 08:00:00', '2021-07-03 18:00:00',
     'SY-2020-2021', 'Année scolaire 2020-2021', 'super-tenant', 'CLOSED',
     'super-tenant', 'super-tenant'),

    -- 2021–2022
    ('2022-07-02', '2021-09-14',
     nextval('"edyra-studio".school_year_sequence'),
     '2021-06-01 08:00:00', '2022-07-02 18:00:00',
     'SY-2021-2022', 'Année scolaire 2021-2022', 'super-tenant', 'CLOSED',
     'super-tenant', 'super-tenant'),

    -- 2022–2023
    ('2023-07-01', '2022-09-13',
     nextval('"edyra-studio".school_year_sequence'),
     '2022-06-01 08:00:00', '2023-07-01 18:00:00',
     'SY-2022-2023', 'Année scolaire 2022-2023', 'super-tenant', 'CLOSED',
     'super-tenant', 'super-tenant'),

    -- 2023–2024
    ('2024-06-29', '2023-09-19',
     nextval('"edyra-studio".school_year_sequence'),
     '2023-06-01 08:00:00', '2024-06-29 18:00:00',
     'SY-2023-2024', 'Année scolaire 2023-2024', 'super-tenant', 'CLOSED',
     'super-tenant', 'super-tenant'),

    -- 2024–2025
    ('2025-06-28', '2024-09-17',
     nextval('"edyra-studio".school_year_sequence'),
     '2024-06-01 08:00:00', '2025-06-28 18:00:00',
     'SY-2024-2025', 'Année scolaire 2024-2025', 'super-tenant', 'CLOSED',
     'super-tenant', 'super-tenant'),

    -- 2025–2026
    ('2026-06-27', '2025-09-16',
     nextval('"edyra-studio".school_year_sequence'),
     '2025-06-01 08:00:00', '2026-06-27 18:00:00',
     'SY-2025-2026', 'Année scolaire 2025-2026', 'super-tenant', 'CLOSED',
     'super-tenant', 'super-tenant'),

    -- 2026–2027 (currently open)
    ('2027-06-26', '2026-09-15',
     nextval('"edyra-studio".school_year_sequence'),
     '2026-06-01 08:00:00', '2026-09-15 08:00:00',
     'SY-2026-2027', 'Année scolaire 2026-2027', 'super-tenant', 'OPEN',
     'super-tenant', 'super-tenant'),

    -- 2027–2028 (planned)
    ('2028-07-01', '2027-09-14',
     nextval('"edyra-studio".school_year_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SY-2027-2028', 'Année scolaire 2027-2028', 'super-tenant', 'PLANNED',
     'super-tenant', 'super-tenant');