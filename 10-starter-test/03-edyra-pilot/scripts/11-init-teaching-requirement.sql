-- ===========================================================================
-- Teaching Requirements Initialization for edyra-pilot
-- Creates one 2026-2027 requirement for every subject/level curriculum row.
-- ===========================================================================

INSERT INTO "edyra-pilot".t_teaching_requirement (
    id, status, create_date, update_date, code, name, school_year, school_level,
    subject, sessions_per_week, session_duration_minutes, consecutive_slots,
    preferred_period, max_sessions_per_day, required_room_type,
    requires_accessible_room, tenant, created_by, updated_by
)
SELECT
    nextval('"edyra-pilot".teaching_requirement_sequence'),
    'ACTIVE',
    NOW(),
    NOW(),
    'I-REQ-' || sf.level || '-' || sf.subject,
    s.name || ' - ' || sf.level,
    'I-SY-2026-2027',
    sf.level,
    sf.subject,
    sf.weekly_hours,
    CASE WHEN sf.level IN ('I-SCL000001', 'I-SCL000002', 'I-SCL000003') THEN 30 ELSE 60 END,
    CASE WHEN sf.weekly_hours > 1 THEN 2 ELSE 1 END,
    NULL,
    LEAST(sf.weekly_hours, 2),
    CASE
        WHEN sf.subject IN ('I-SUB000008', 'I-SUB000009') THEN 'LABORATORY'
        WHEN sf.subject = 'I-SUB000010' THEN 'COMPUTER_LAB'
        WHEN sf.subject = 'I-SUB000017' THEN 'SPORT'
        ELSE 'CLASSROOM'
    END,
    FALSE,
    'super-tenant',
    'super-tenant',
    'super-tenant'
FROM "edyra-pilot".t_subject_for_level sf
JOIN "edyra-pilot".t_subject s ON s.code = sf.subject
ORDER BY sf.level, sf.subject;

-- A candidate must hold the subject qualification and the matching school level.
INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, t.code
FROM "edyra-pilot".t_teaching_requirement r
JOIN "edyra-pilot".t_subject_for_level sf
    ON sf.level = r.school_level
   AND sf.subject = r.subject
JOIN "edyra-pilot".t_teacher t
    ON (
        t.main_subject = sf.subject
        OR EXISTS (
            SELECT 1
            FROM "edyra-pilot".t_teacher_secondary_subjects secondary
            JOIN "edyra-pilot".t_subject s ON s.id = secondary.subject
            WHERE secondary.teacher = t.id
              AND s.code = sf.subject
        )
    )
JOIN "edyra-pilot".t_teacher_teaching_levels tl
    ON tl.teacher = t.id
   AND tl.school_level = sf.level
WHERE r.school_year = 'I-SY-2026-2027'
  AND NOT EXISTS (
      SELECT 1
      FROM "edyra-pilot".t_teaching_requirement_teachers existing
      WHERE existing.teaching_requirement = r.id
        AND existing.teacher_code = t.code
  );

-- These checks should return no rows after initialization.
SELECT r.code, r.school_level, r.subject
FROM "edyra-pilot".t_teaching_requirement r
WHERE r.school_year = 'I-SY-2026-2027'
  AND NOT EXISTS (
      SELECT 1
      FROM "edyra-pilot".t_teaching_requirement_teachers candidate
      WHERE candidate.teaching_requirement = r.id
  );

SELECT sf.level, sf.subject
FROM "edyra-pilot".t_subject_for_level sf
WHERE NOT EXISTS (
    SELECT 1
    FROM "edyra-pilot".t_teaching_requirement r
    WHERE r.school_year = 'I-SY-2026-2027'
      AND r.school_level = sf.level
      AND r.subject = sf.subject
);
