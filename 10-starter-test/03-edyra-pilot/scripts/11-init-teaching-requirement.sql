-- ===========================================================================
-- Teaching Requirements Initialization for edyra-pilot
-- Provides curriculum demands for a medium size school (2026-2027)
-- ===========================================================================

INSERT INTO "edyra-pilot".t_teaching_requirement (id, status, create_date, update_date, code, name, school_year, school_level, subject, sessions_per_week, session_duration_minutes, consecutive_slots, preferred_period, max_sessions_per_day, required_room_type, requires_accessible_room, tenant, created_by, updated_by)
VALUES
    -- ── PRESCHOOL (SCL000001 - PS) ──
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-PS-AR', 'Arabe PS', 'I-SY-2026-2027', 'I-SCL000001', 'I-SUB000001', 4, 30, 1, 'MORNING', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-PS-MT', 'Maths PS', 'I-SY-2026-2027', 'I-SCL000001', 'I-SUB000007', 3, 30, 1, 'MORNING', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-PS-AT', 'Arts PS', 'I-SY-2026-2027', 'I-SCL000001', 'I-SUB000018', 3, 45, 1, 'AFTERNOON', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),

    -- ── ELEMENTARY (SCL000004 - 1st Grade) ──
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-E1-AR', 'Arabe 1A', 'I-SY-2026-2027', 'I-SCL000004', 'I-SUB000001', 9, 60, 2, 'MORNING', 2, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-E1-MT', 'Maths 1A', 'I-SY-2026-2027', 'I-SCL000004', 'I-SUB000007', 5, 60, 1, 'MORNING', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-E1-IS', 'Edu Islamique 1A', 'I-SY-2026-2027', 'I-SCL000004', 'I-SUB000014', 2, 60, 1, 'AFTERNOON', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-E1-CV', 'Edu Civique 1A', 'I-SY-2026-2027', 'I-SCL000004', 'I-SUB000015', 1, 60, 1, 'AFTERNOON', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-E1-SP', 'EPS 1A', 'I-SY-2026-2027', 'I-SCL000004', 'I-SUB000017', 2, 60, 2, 'AFTERNOON', 1, 'SPORT', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),

    -- ── MIDDLE (SCL000010 - 7th Grade) ──
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-M7-AR', 'Arabe 7B', 'I-SY-2026-2027', 'I-SCL000010', 'I-SUB000001', 5, 60, 2, 'MORNING', 2, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-M7-FR', 'Français 7B', 'I-SY-2026-2027', 'I-SCL000010', 'I-SUB000002', 5, 60, 2, 'MORNING', 2, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-M7-EN', 'Anglais 7B', 'I-SY-2026-2027', 'I-SCL000010', 'I-SUB000003', 3, 60, 1, 'AFTERNOON', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-M7-MT', 'Maths 7B', 'I-SY-2026-2027', 'I-SCL000010', 'I-SUB000007', 4, 60, 2, 'MORNING', 2, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-M7-PC', 'Physique 7B', 'I-SY-2026-2027', 'I-SCL000010', 'I-SUB000008', 2, 60, 2, 'AFTERNOON', 1, 'LABORATORY', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-M7-SVT', 'SVT 7B', 'I-SY-2026-2027', 'I-SCL000010', 'I-SUB000009', 2, 60, 2, 'AFTERNOON', 1, 'LABORATORY', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-M7-INF', 'Informatique 7B', 'I-SY-2026-2027', 'I-SCL000010', 'I-SUB000010', 2, 60, 2, 'AFTERNOON', 1, 'COMPUTER_LAB', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),

    -- ── HIGH (SCL000016 - 4th Secondary / Bac) ──
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-H4-MT', 'Maths Bac', 'I-SY-2026-2027', 'I-SCL000016', 'I-SUB000007', 6, 60, 2, 'MORNING', 2, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-H4-PC', 'Physique Bac', 'I-SY-2026-2027', 'I-SCL000016', 'I-SUB000008', 5, 60, 2, 'MORNING', 2, 'LABORATORY', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-H4-PH', 'Philosophie Bac', 'I-SY-2026-2027', 'I-SCL000016', 'I-SUB000013', 3, 60, 1, 'AFTERNOON', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".teaching_requirement_sequence'), 'ACTIVE', NOW(), NOW(), 'I-REQ-H4-AR', 'Arabe Bac', 'I-SY-2026-2027', 'I-SCL000016', 'I-SUB000001', 3, 60, 1, 'AFTERNOON', 1, 'CLASSROOM', FALSE, 'super-tenant', 'super-tenant', 'super-tenant');


-- ── Candidate Teachers for Requirements ──
-- Linking some teachers to requirements as preferred candidates

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000001' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-PS-AR' OR r.code = 'I-REQ-E1-AR' OR r.code = 'I-REQ-M7-AR';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000005' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-H4-MT' OR r.code = 'I-REQ-M7-MT' OR r.code = 'I-REQ-E1-MT';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000006' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-H4-PC' OR r.code = 'I-REQ-M7-PC';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000011' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-M7-INF';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000002' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-M7-FR';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000003' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-M7-EN';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000007' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-M7-SVT';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000008' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-H4-PH';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000015' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-E1-IS' OR r.code = 'I-REQ-E1-CV';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000019' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-PS-MT' OR r.code = 'I-REQ-PS-AT';

INSERT INTO "edyra-pilot".t_teaching_requirement_teachers (teaching_requirement, teacher_code)
SELECT r.id, 'I-TCH000010' FROM "edyra-pilot".t_teaching_requirement r WHERE r.code = 'I-REQ-E1-SP';
