-- =============================================================================
-- RESET + GENERATE MANY SCHOOL EVENTS FOR 2025 AND 2026
-- Pattern: 1, 2, 3, 5, 6 events per day (repeating)
-- Time slots: 6 slots between 08:00 and 18:00
-- Titles: 40 rotating titles
-- =============================================================================
BEGIN;

SET
search_path TO "edyra-pilot", public;

-- 1. Remove all existing calendar events and dependent rows
TRUNCATE TABLE "edyra-pilot".t_calendar_event RESTART IDENTITY CASCADE;
ALTER SEQUENCE "edyra-pilot".calendar_event_sequence RESTART WITH 1;

-- 2. Insert generated events
WITH date_series AS (SELECT d::date AS day
FROM generate_series(DATE '2025-01-01', DATE '2026-12-31', INTERVAL '1 day') AS d ), day_counts AS (
SELECT day, CASE ((day - DATE '2025-01-01') % 5) WHEN 0 THEN 1 WHEN 1 THEN 2 WHEN 2 THEN 3 WHEN 3 THEN 5 WHEN 4 THEN 6 END AS event_count
FROM date_series ), expanded AS (
SELECT dc.day, gs.event_num
FROM day_counts dc CROSS JOIN LATERAL generate_series(1, dc.event_count) AS gs(event_num) ), numbered AS (
SELECT e.day, e.event_num, ROW_NUMBER() OVER (ORDER BY e.day, e.event_num) - 1 AS global_idx, ROW_NUMBER() OVER (PARTITION BY e.day ORDER BY e.event_num) AS slot_idx
FROM expanded e )
INSERT
INTO "edyra-pilot".t_calendar_event (id, all_day, color, end_time, start_time, create_date, update_date,
                                     status, category, tenant, owner, title, description, location,
                                     created_by, updated_by)
SELECT nextval('"edyra-pilot".calendar_event_sequence'),
       false,
       (ARRAY['#2E7D32', '#C2185B', '#1976D2', '#37474F', '#6A1B9A',
        '#0288D1', '#D32F2F', '#F9A825', '#9E9E9E', '#43A047'])[(n.global_idx % 10) + 1],
    (n.day + make_interval(hours => s.start_hour, mins => s.start_min)
           + make_interval(mins => s.duration_min))::timestamp,
    (n.day + make_interval(hours => s.start_hour, mins => s.start_min))::timestamp,
    now(),
    now(),
    'SCHEDULED',
    (ARRAY['MEETING', 'EXAM', 'PARENT_MEETING', 'SCHOOL_EVENT', 'MEETING',
           'EXAM', 'PARENT_MEETING', 'SCHOOL_EVENT', 'MEETING', 'SCHOOL_EVENT'])[(n.global_idx % 10) + 1],
    'super-tenant',
    (ARRAY['Direction', 'Vie scolaire', 'Direction', 'Vie scolaire', 'Direction'])[(n.global_idx % 5) + 1],
    (ARRAY[
        'Conseil des maîtres',
        'Évaluation P1',
        'Réunion parents CP',
        'Sortie musée',
        'Conseil de classe',
        'Examen de mathématiques',
        'Café des parents',
        'Tournoi de handball',
        'Concert de Noël',
        'Cinéma CE2',
        'Piscine CM1',
        'Atelier jardinage',
        'Spectacle de fin d''année',
        'Réunion enseignants',
        'Conseil d''école',
        'Sortie à la ferme',
        'Évaluation de français',
        'Projet théâtre',
        'Olympiades scolaires',
        'Journée portes ouvertes',
        'Réunion orientation',
        'Atelier cuisine',
        'Concours de dessin',
        'Chorale de l''école',
        'Sortie au zoo',
        'Examen de sciences',
        'Réunion parents CM2',
        'Fête de la musique',
        'Cross scolaire',
        'Exposition d''arts',
        'Atelier robotique',
        'Lecture contes',
        'Tournoi d''échecs',
        'Réunion du personnel',
        'Sortie cinéma',
        'Évaluation d''anglais',
        'Carnaval de l''école',
        'Plantation d''arbres',
        'Kermesse de fin d''année',
        'Remise des diplômes'
    ])[(n.global_idx % 40) + 1],
    'Description de l''événement ' || (n.global_idx + 1),
    (ARRAY['Salle des maîtres', 'Salle de classe', 'Gymnase',
           'Bibliothèque', 'Cour de récréation'])[(n.global_idx % 5) + 1],
    'system',
    'system'
FROM numbered n JOIN (VALUES (1, 8, 0, 60), -- 08:00 → 09:00
    (2, 9, 0, 90),                          -- 09:00 → 10:30
    (3, 10, 30, 90),                        -- 10:30 → 12:00
    (4, 13, 0, 60),                         -- 13:00 → 14:00
    (5, 14, 0, 90),                         -- 14:00 → 15:30
    (6, 15, 30, 90)                         -- 15:30 → 17:00
    ) AS s(slot_idx, start_hour, start_min, duration_min)
ON s.slot_idx = n.slot_idx;

COMMIT;