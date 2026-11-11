-- =============================================================================
-- SCHEMA FIX — enum columns declared shorter than the values their own CHECK
-- constraints allow. Idempotent — safe to re-run.
-- =============================================================================
ALTER TABLE "edyra-pilot".t_budget_line_item ALTER COLUMN type TYPE varchar(16);
ALTER TABLE "edyra-pilot".t_project ALTER COLUMN status TYPE varchar(16);
ALTER TABLE "edyra-pilot".t_report ALTER COLUMN type TYPE varchar(16);
ALTER TABLE "edyra-pilot".t_resource ALTER COLUMN status TYPE varchar(16);
ALTER TABLE "edyra-pilot".t_risk_assessment ALTER COLUMN status TYPE varchar(16);

SET
search_path TO "edyra-pilot", public;
BEGIN;

-- =============================================================================
-- 0. CLEANUP + SEQUENCE RESET
-- =============================================================================
TRUNCATE TABLE "edyra-pilot".t_receipt,
    "edyra-pilot".t_message_target_classes,
    "edyra-pilot".t_message_target_levels,
    "edyra-pilot".t_message_target_profiles,
    "edyra-pilot".t_message_attachments,
    "edyra-pilot".t_message,
    "edyra-pilot".t_answer,
    "edyra-pilot".t_question_options,
    "edyra-pilot".t_question,
    "edyra-pilot".t_survey_target_profiles,
    "edyra-pilot".t_survey,
    "edyra-pilot".t_calendar_event_documents,
    "edyra-pilot".t_calendar_event_reminders,
    "edyra-pilot".t_calendar_event_participants,
    "edyra-pilot".t_calendar_event,
    "edyra-pilot".t_budget_allocation_linked_file,
    "edyra-pilot".t_budget_line_linked_file,
    "edyra-pilot".t_budget_linked_file,
    "edyra-pilot".t_budget_allocation,
    "edyra-pilot".t_budget_line_item,
    "edyra-pilot".t_budget,
    "edyra-pilot".t_milestone,
    "edyra-pilot".t_project,
    "edyra-pilot".t_resource,
    "edyra-pilot".t_report_recipients,
    "edyra-pilot".t_report,
    "edyra-pilot".t_regulation,
    "edyra-pilot".t_retention_policy,
    "edyra-pilot".t_risk_assessment,
    "edyra-pilot".t_incident,
    "edyra-pilot".t_compliance,
    "edyra-pilot".t_kpi,
    "edyra-pilot".t_settings,
    "edyra-pilot".t_payment,
    "edyra-pilot".t_assignment,
    "edyra-pilot".t_enrollment,
    "edyra-pilot".t_student_parent_link,
    "edyra-pilot".t_student_levels,
    "edyra-pilot".t_student_languages,
    "edyra-pilot".t_student_classes,
    "edyra-pilot".t_student_file_tags,
    "edyra-pilot".t_student_file,
    "edyra-pilot".t_student_linked_file,
    "edyra-pilot".t_student,
    "edyra-pilot".t_parent_file_tags,
    "edyra-pilot".t_parent_file,
    "edyra-pilot".t_parent_linked_file,
    "edyra-pilot".t_parent,
    "edyra-pilot".t_teacher_qualifications,
    "edyra-pilot".t_teacher_teaching_levels,
    "edyra-pilot".t_teacher_secondary_subjects,
    "edyra-pilot".t_teacher,
    "edyra-pilot".t_staff_skills,
    "edyra-pilot".t_staff_certifications,
    "edyra-pilot".t_staff_trainings,
    "edyra-pilot".t_staff_languages,
    "edyra-pilot".t_staff_file_tags,
    "edyra-pilot".t_staff_file,
    "edyra-pilot".t_staff_linked_file,
    "edyra-pilot".t_staff,
    "edyra-pilot".t_time_table_slot,
    "edyra-pilot".t_time_table,
    "edyra-pilot".t_academic_period_linked_file,
    "edyra-pilot".t_academic_period,
    "edyra-pilot".t_school_class,
    "edyra-pilot".t_room_equipment,
    "edyra-pilot".t_room,
    "edyra-pilot".t_subject,
    "edyra-pilot".t_school_level_linked_file,
    "edyra-pilot".t_school_level,
    "edyra-pilot".t_school_year_linked_file,
    "edyra-pilot".t_school_year,
    "edyra-pilot".t_institution_file_tags,
    "edyra-pilot".t_institution_file,
    "edyra-pilot".t_institution_linked_file,
    "edyra-pilot".t_institution,
    "edyra-pilot".t_institution_profile,
    "edyra-pilot".t_api_permission,
    "edyra-pilot".t_app_next_code,
    "edyra-pilot".t_audit_log,
    "edyra-pilot".t_tenant
RESTART IDENTITY CASCADE;

ALTER SEQUENCE "edyra-pilot".tenant_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".institution_profile_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".institution_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".school_year_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".school_level_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".academic_period_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".subject_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".room_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".school_class_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".staff_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".teacher_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".parent_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".student_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".student_parent_link_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".enrollment_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".assignment_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".payment_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".receipt_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".timetable_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".timetable_slot_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".message_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".survey_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".question_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".answer_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".calendar_event_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".kpi_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".compliance_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".incident_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".retention_policy_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".risk_assessment_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".report_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".regulation_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".project_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".milestone_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".budget_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".budget_line_item_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".budget_allocation_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".resource_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".settings_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".api_permission_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".next_code_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".audit_log_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".institution_file_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".parent_file_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".staff_file_sequence RESTART WITH 1;
ALTER SEQUENCE "edyra-pilot".student_file_sequence RESTART WITH 1;

-- =============================================================================
-- 1. TENANT
-- =============================================================================
INSERT INTO "edyra-pilot".t_tenant (id, check_cancel, admin_status, name, email, url, description,
                                    phone_number, create_date, update_date)
VALUES (nextval('"edyra-pilot".tenant_sequence'), false, 'ENABLED',
        'École Primaire Jules Ferry', 'contact@jules-ferry.fr',
        'https://jules-ferry.fr', 'Tenant de démonstration',
        '+33 5 56 00 00 00', '2023-01-01 00:00:00', '2025-11-15 10:00:00');

-- =============================================================================
-- 2. INSTITUTION
-- =============================================================================
INSERT INTO "edyra-pilot".t_institution_profile (id, established_date, founded_year, maintenance_mode, max_grade,
                                                 max_student_capacity, passing_grade, show_powered_by,
                                                 staff_count, student_count, teacher_count,
                                                 create_date, update_date, default_language, primary_color,
                                                 secondary_color,
                                                 current_academic_period_code, current_school_year_code,
                                                 date_format, grading_system, institution_code, postal_code,
                                                 funding_type, institution_type, phone, legal_form, registration_number,
                                                 short_name, timezone, campus_name, city, country, display_name,
                                                 opening_hours,
                                                 principal_name, state, contact_email, address_line1, legal_name,
                                                 website,
                                                 logo_url, description, academic_school_levels, created_by, updated_by)
VALUES (nextval('"edyra-pilot".institution_profile_sequence'), '1972-09-01', 1972, false, 5,
        720, 10, true, 50, 600, 36,
        '2023-01-01 00:00:00', '2025-11-15 10:00:00',
        'fr', '#1976D2', '#F9A825', 'SY2025-P2', 'SY2025',
        'dd/MM/yyyy', 'FRENCH_20', 'EPJF', '33000',
        'PUBLIC', 'PRIMARY_SCHOOL', '+33 5 56 00 00 00', 'PUBLIC_SCHOOL',
        'RNE-0330001A', 'Jules Ferry', 'Europe/Paris', 'Campus Bordeaux',
        'Bordeaux', 'France', 'École Primaire Jules Ferry', '07:30-18:00',
        'Mme Amina Ben Salah', 'Nouvelle-Aquitaine', 'contact@jules-ferry.fr',
        '12 rue des Écoles', 'École Primaire Jules Ferry', 'https://jules-ferry.fr',
        '/mock/institution/1/logo.png', 'École primaire publique — Bordeaux',
        '[{"code":"CP"},{"code":"CE1"},{"code":"CE2"},{"code":"CM1"},{"code":"CM2"}]'::jsonb,
        'system', 'system');

INSERT INTO "edyra-pilot".t_institution (id, institution_profile, create_date, update_date, code, tenant,
                                         image_path, status, created_by, updated_by)
VALUES (nextval('"edyra-pilot".institution_sequence'),
        currval('"edyra-pilot".institution_profile_sequence'),
        '2023-01-01 00:00:00', '2025-11-15 10:00:00', 'EPJF',
        'super-tenant', '/mock/institution/1/logo.png', 'ENABLED', 'system', 'system');

INSERT INTO "edyra-pilot".t_institution_file (id, create_date, update_date, original_name, category, extension,
                                              file_name, original_file_name, path, type, created_by, updated_by)
VALUES (currval('"edyra-pilot".institution_sequence'),
        '2025-11-15 10:00:00', '2025-11-15 10:00:00',
        'Rapport_annuel_2025.pdf', 'REPORT', 'pdf',
        'Rapport_annuel_2025.pdf', 'Rapport_annuel_2025.pdf',
        '/mock/institution/files/1', 'DOCUMENT', 'system', 'system');

INSERT INTO "edyra-pilot".t_institution_file_tags (institution, tag_owner)
VALUES (currval('"edyra-pilot".institution_sequence'), 'official');

INSERT INTO "edyra-pilot".t_institution_linked_file (id, crc_16, crc_32, extension, size, version,
                                                     create_date, update_date, code, institution, type,
                                                     file_name, original_name, category, mimetype, path,
                                                     tenant, created_by, updated_by)
VALUES (nextval('"edyra-pilot".institution_file_sequence'), 1234, 56789, 'pdf', 1024, 1,
        '2025-11-15 10:00:00', '2025-11-15 10:00:00', 'ILF-0001', 'EPJF', 'REPORT',
        'Rapport_annuel_2025.pdf', 'Rapport_annuel_2025.pdf',
        'REPORT', 'application/pdf', '/mock/institution/files/1',
        'super-tenant', 'system', 'system'),
       (nextval('"edyra-pilot".institution_file_sequence'), 5678, 12345, 'png', 4096, 1,
        '2025-11-15 10:00:00', '2025-11-15 10:00:00', 'ILF-0002', 'EPJF', 'LOGO',
        'logo.png', 'logo.png', 'BRANDING', 'image/png',
        '/mock/institution/images/1', 'super-tenant', 'system', 'system');

-- =============================================================================
-- 3. SCHOOL YEARS
-- =============================================================================
INSERT INTO "edyra-pilot".t_school_year (id, code, name, start_date, end_date, tenant, status,
                                         create_date, update_date, created_by, updated_by)
VALUES (nextval('"edyra-pilot".school_year_sequence'), 'SY2023', '2023-2024', '2023-09-04', '2024-07-05',
        'super-tenant', 'ENABLED', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".school_year_sequence'), 'SY2024', '2024-2025', '2024-09-02', '2025-07-04',
        'super-tenant', 'ENABLED', '2024-06-01 10:00:00', '2024-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".school_year_sequence'), 'SY2025', '2025-2026', '2025-09-01', '2026-07-03',
        'super-tenant', 'ENABLED', '2025-06-01 10:00:00', '2025-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".school_year_sequence'), 'SY2026', '2026-2027', '2026-09-01', '2027-07-02',
        'super-tenant', 'ENABLED', '2025-11-15 10:00:00', '2025-11-15 10:00:00', 'system', 'system');

INSERT INTO "edyra-pilot".t_school_year_linked_file (id, crc_16, crc_32, extension, size, version,
                                                     create_date, update_date, code, school_year, type,
                                                     file_name, original_name, category, mimetype, path,
                                                     tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".schoolyear_multi_file_sequence'),
       1111,
       22222,
       'pdf',
       2048,
       1,
       '2025-06-01 10:00:00',
       '2025-06-01 10:00:00',
       'SYLF-' || sy.code,
       sy.code,
       'NOTE',
       'Note_rentree_' || sy.code || '.pdf',
       'Note_rentree_' || sy.code || '.pdf',
       'ADMIN',
       'application/pdf',
       '/mock/school-year/' || sy.code,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_school_year sy;

-- =============================================================================
-- 4. SCHOOL LEVELS
-- =============================================================================
INSERT INTO "edyra-pilot".t_school_level (id, code, name, description, cycle, order_index, min_age, max_age, capacity,
                                          color_code, icon, tenant, status, create_date, update_date, created_by,
                                          updated_by)
VALUES (nextval('"edyra-pilot".school_level_sequence'), 'CP', 'CP', 'CP — école primaire', 'ELEMENTARY', 1, 6, 7, 75,
        '#3B82F6', 'school', 'super-tenant', 'ENABLED', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system',
        'system'),
       (nextval('"edyra-pilot".school_level_sequence'), 'CE1', 'CE1', 'CE1 — école primaire', 'ELEMENTARY', 2, 7, 8, 75,
        '#3B82F6', 'school', 'super-tenant', 'ENABLED', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system',
        'system'),
       (nextval('"edyra-pilot".school_level_sequence'), 'CE2', 'CE2', 'CE2 — école primaire', 'ELEMENTARY', 3, 8, 9, 75,
        '#3B82F6', 'school', 'super-tenant', 'ENABLED', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system',
        'system'),
       (nextval('"edyra-pilot".school_level_sequence'), 'CM1', 'CM1', 'CM1 — école primaire', 'ELEMENTARY', 4, 9, 10,
        75, '#3B82F6', 'school', 'super-tenant', 'ENABLED', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system',
        'system'),
       (nextval('"edyra-pilot".school_level_sequence'), 'CM2', 'CM2', 'CM2 — école primaire', 'ELEMENTARY', 5, 10, 11,
        75, '#3B82F6', 'school', 'super-tenant', 'ENABLED', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system',
        'system');

INSERT INTO "edyra-pilot".t_school_level_linked_file (id, crc_16, crc_32, extension, size, version,
                                                      create_date, update_date, code, level, type,
                                                      file_name, original_name, category, mimetype, path,
                                                      tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".schoollevel_multi_file_sequence'),
       3333,
       44444,
       'pdf',
       3072,
       1,
       '2023-06-01 10:00:00',
       '2023-06-01 10:00:00',
       'SLLF-' || sl.code,
       sl.code,
       'PROGRAM',
       'Programme_' || sl.code || '.pdf',
       'Programme_' || sl.code || '.pdf',
       'ACADEMIC',
       'application/pdf',
       '/mock/school-level/' || sl.code,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_school_level sl;

-- =============================================================================
-- 5. SUBJECTS
-- =============================================================================
INSERT INTO "edyra-pilot".t_subject (id, code, name, description, coefficient, weekly_hours, category,
                                     tenant, status, create_date, update_date, created_by, updated_by)
VALUES (nextval('"edyra-pilot".subject_sequence'), 'FRAN', 'Français', 'Français', 5, 10, 'FUNDAMENTALS',
        'super-tenant', 'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'MATHS', 'Mathématiques', 'Maths', 5, 5, 'FUNDAMENTALS',
        'super-tenant', 'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'SCIV', 'Questionner le monde', 'Sciences', 2, 3, 'SCIENTIFIC',
        'super-tenant', 'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'HIST', 'Histoire-Géographie', 'Hist-Géo', 2, 3, 'HUMANITIES',
        'super-tenant', 'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'EMC', 'Enseignement moral et civique', 'EMC', 1, 1, 'HUMANITIES',
        'super-tenant', 'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'ANG', 'Anglais', 'Anglais', 2, 2, 'LANGUAGES', 'super-tenant',
        'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'EPS', 'Éducation physique et sportive', 'EPS', 1, 3, 'SPORT',
        'super-tenant', 'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'ARTS', 'Arts plastiques', 'Arts', 1, 1, 'ARTISTIC', 'super-tenant',
        'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'MUS', 'Éducation musicale', 'Musique', 1, 1, 'ARTISTIC',
        'super-tenant', 'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".subject_sequence'), 'INFO', 'Informatique', 'Info', 1, 1, 'TECHNOLOGICAL',
        'super-tenant', 'ACTIVE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system');

-- =============================================================================
-- 6. ROOMS + EQUIPMENT
-- =============================================================================
INSERT INTO "edyra-pilot".t_room (id, code, name, type, capacity, floor, building,
                                  has_projector, has_whiteboard, has_wifi,
                                  tenant, status, create_date, update_date, created_by, updated_by)
SELECT nextval('"edyra-pilot".room_sequence'),
       'SALLE-' || (100 + gs),
       'Salle ' || (100 + gs),
       'CLASSROOM',
       30,
       CASE WHEN gs <= 12 THEN 'RDC' ELSE '1er' END,
       'Bâtiment A',
       true,
       true,
       true,
       'super-tenant',
       'AVAILABLE',
       '2023-06-01 10:00:00',
       '2023-06-01 10:00:00',
       'system',
       'system'
FROM generate_series(1, 24) gs;

INSERT INTO "edyra-pilot".t_room (id, code, name, type, capacity, floor, building,
                                  has_projector, has_whiteboard, has_wifi,
                                  tenant, status, create_date, update_date, created_by, updated_by)
VALUES (nextval('"edyra-pilot".room_sequence'), 'BIB-01', 'Bibliothèque', 'OTHER', 50, 'RDC', 'Bâtiment B', false, true,
        true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".room_sequence'), 'INFO-01', 'Salle informatique', 'COMPUTER_LAB', 30, '1er',
        'Bâtiment B', true, true, true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00',
        'system', 'system'),
       (nextval('"edyra-pilot".room_sequence'), 'GYM-01', 'Gymnase', 'GYM', 150, 'RDC', 'Bâtiment C', false, false,
        true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".room_sequence'), 'CANT-01', 'Cantine', 'OTHER', 300, 'RDC', 'Bâtiment C', false, false,
        true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".room_sequence'), 'REU-01', 'Salle des maîtres', 'MEETING_ROOM', 60, '1er', 'Bâtiment A',
        true, true, true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system',
        'system'),
       (nextval('"edyra-pilot".room_sequence'), 'INF-01', 'Infirmerie', 'OTHER', 5, 'RDC', 'Bâtiment A', false, false,
        true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".room_sequence'), 'COUR-01', 'Cour de récréation', 'OTHER', 600, 'RDC', 'Extérieur',
        false, false, false, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system',
        'system'),
       (nextval('"edyra-pilot".room_sequence'), 'CONS-01', 'Salle de conseil', 'MEETING_ROOM', 30, '1er', 'Bâtiment B',
        true, true, true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system',
        'system'),
       (nextval('"edyra-pilot".room_sequence'), 'ART-01', 'Atelier arts', 'OTHER', 30, 'RDC', 'Bâtiment B', false, true,
        true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system'),
       (nextval('"edyra-pilot".room_sequence'), 'MUS-01', 'Salle de musique', 'OTHER', 30, 'RDC', 'Bâtiment B', false,
        true, true, 'super-tenant', 'AVAILABLE', '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'system', 'system');

INSERT INTO "edyra-pilot".t_room_equipment (room, equipment)
SELECT r.id, e.equipment
FROM "edyra-pilot".t_room r
         CROSS JOIN LATERAL (VALUES (CASE WHEN r.type = 'CLASSROOM' THEN 'Tableau interactif' END),
                                    (CASE WHEN r.type = 'CLASSROOM' THEN '25 tables élèves' END),
                                    (CASE WHEN r.code = 'BIB-01' THEN '10 000 ouvrages' END),
                                    (CASE WHEN r.code = 'BIB-01' THEN 'Coin lecture' END),
                                    (CASE WHEN r.code = 'INFO-01' THEN '30 postes élèves' END),
                                    (CASE WHEN r.code = 'GYM-01' THEN 'Tapis de sol' END),
                                    (CASE WHEN r.code = 'GYM-01' THEN 'Panier de basket' END),
                                    (CASE WHEN r.code = 'CANT-01' THEN 'Ligne self' END),
                                    (CASE WHEN r.code = 'ART-01' THEN 'Chevalets' END),
                                    (CASE WHEN r.code = 'MUS-01' THEN 'Piano' END) ) AS e(equipment)
WHERE e.equipment IS NOT NULL;

-- =============================================================================
-- 7. SCHOOL CLASSES
-- =============================================================================
DO
$$
DECLARE
letters text[] := ARRAY['A','B','C','D','E','F','G','H','I','J','K','L',
                            'M','N','O','P','Q','R','S','T','U','V','W','X'];
    yrs
text[] := ARRAY['SY2023','SY2024','SY2025','SY2026'];
    lvls
text[] := ARRAY['CP','CE1','CE2','CM1'];
    starts
date[] := ARRAY['2023-09-04','2024-09-02','2025-09-01','2026-09-01']::date[];
    ends
date[] := ARRAY['2024-07-05','2025-07-04','2026-07-03','2027-07-02']::date[];
    i
int; j
int;
BEGIN
FOR i IN 1..4 LOOP
        FOR j IN 1..24 LOOP
            INSERT INTO "edyra-pilot".t_school_class
                (id, code, name, section, max_students, level, school_year,
                 tenant, status, description, create_date, update_date, created_by, updated_by)
            VALUES
                (nextval('"edyra-pilot".school_class_sequence'),
                 lvls[i] || '-' || letters[j] || '-' || right(yrs[i], 4),
                 lvls[i] || ' ' || letters[j] || ' ' || right(yrs[i], 4),
                 'Générale', 25, lvls[i], yrs[i], 'super-tenant',
                 CASE WHEN i = 4 THEN 'ACTIVE' ELSE 'ARCHIVED' END,
                 'Classe ' || lvls[i] || ' ' || letters[j],
                 starts[i], ends[i], 'system', 'system');
END LOOP;
END LOOP;
END $$;

-- =============================================================================
-- 8. STAFF
-- =============================================================================
CREATE
TEMP TABLE teacher_subject_seed
(
    staff_code   varchar(64) PRIMARY KEY,
    subject_code varchar(64) NOT NULL
) ON COMMIT DROP;

DO
$$
DECLARE
non_teaching jsonb := '[
      {"fn":"Amina","ln":"Ben Salah","g":"FEMALE","role":"MANAGEMENT","cat":"MANAGEMENT","job":"Directrice","grade":"A1","svc":"Direction","mgr":null,"subj":null},
      {"fn":"Hatem","ln":"Khelifi","g":"MALE","role":"MANAGEMENT","cat":"MANAGEMENT","job":"Directeur adjoint","grade":"A2","svc":"Direction","mgr":null,"subj":"MATHS"},
      {"fn":"Slim","ln":"Hamdi","g":"MALE","role":"ADMINISTRATIVE","cat":"ADMINISTRATIVE","job":"Secrétaire","grade":"B1","svc":"Scolarité","mgr":1,"subj":null},
      {"fn":"Nadia","ln":"Saidi","g":"FEMALE","role":"ADMINISTRATIVE","cat":"ADMINISTRATIVE","job":"Comptable","grade":"B2","svc":"Comptabilité","mgr":1,"subj":null},
      {"fn":"Anis","ln":"Ferchichi","g":"MALE","role":"TECHNICAL","cat":"TECHNICAL","job":"Technicien informatique","grade":"C1","svc":"DSI","mgr":1,"subj":"INFO"},
      {"fn":"Fatma","ln":"Bouhlel","g":"FEMALE","role":"HEALTH","cat":"HEALTH","job":"Infirmière scolaire","grade":"C2","svc":"Infirmerie","mgr":1,"subj":null},
      {"fn":"Wafa","ln":"Dridi","g":"FEMALE","role":"COUNSELLING","cat":"COUNSELLING","job":"Psychologue scolaire","grade":"A2","svc":"Vie scolaire","mgr":1,"subj":null},
      {"fn":"Chiraz","ln":"Ben Amor","g":"FEMALE","role":"LIBRARY","cat":"LIBRARY","job":"Bibliothécaire","grade":"C2","svc":"Bibliothèque","mgr":1,"subj":null},
      {"fn":"Rachid","ln":"Gharbi","g":"MALE","role":"SUPPORT","cat":"SUPPORT","job":"AESH","grade":"C1","svc":"Vie scolaire","mgr":7,"subj":null},
      {"fn":"Sonia","ln":"Mansouri","g":"FEMALE","role":"SUPPORT","cat":"SUPPORT","job":"ATSEM","grade":"C1","svc":"Maternelle","mgr":3,"subj":null},
      {"fn":"Mounir","ln":"Zouari","g":"MALE","role":"SERVICE","cat":"SERVICE","job":"Gardien","grade":"D1","svc":"Sécurité","mgr":3,"subj":null},
      {"fn":"Naima","ln":"Chaabane","g":"FEMALE","role":"SERVICE","cat":"SERVICE","job":"Agent entretien","grade":"D1","svc":"Entretien","mgr":3,"subj":null},
      {"fn":"Lotfi","ln":"Bouazizi","g":"MALE","role":"SERVICE","cat":"SERVICE","job":"Agent entretien","grade":"D1","svc":"Entretien","mgr":3,"subj":null},
      {"fn":"Hana","ln":"Jlassi","g":"FEMALE","role":"ADMINISTRATIVE","cat":"ADMINISTRATIVE","job":"Assistante","grade":"B1","svc":"Scolarité","mgr":1,"subj":null}
    ]'::jsonb;
    teaching
jsonb := '[
      {"fn":"Leila","ln":"Trabelsi","g":"FEMALE","subj":null,"spec":"Polyvalent CP"},
      {"fn":"Ahmed","ln":"Ben Salah","g":"MALE","subj":null,"spec":"Polyvalent CP"},
      {"fn":"Karim","ln":"Khelifi","g":"MALE","subj":null,"spec":"Polyvalent CP"},
      {"fn":"Hichem","ln":"Gharbi","g":"MALE","subj":null,"spec":"Polyvalent CP"},
      {"fn":"Ridha","ln":"Mansouri","g":"MALE","subj":null,"spec":"Polyvalent CP"},
      {"fn":"Slim","ln":"Ferchichi","g":"MALE","subj":null,"spec":"Polyvalent CP"},
      {"fn":"Nabil","ln":"Hamdi","g":"MALE","subj":null,"spec":"Polyvalent CE1"},
      {"fn":"Yassine","ln":"Saidi","g":"MALE","subj":null,"spec":"Polyvalent CE1"},
      {"fn":"Anis","ln":"Bouhlel","g":"MALE","subj":null,"spec":"Polyvalent CE1"},
      {"fn":"Sami","ln":"Dridi","g":"MALE","subj":null,"spec":"Polyvalent CE1"},
      {"fn":"Nizar","ln":"Bouazizi","g":"MALE","subj":null,"spec":"Polyvalent CE1"},
      {"fn":"Walid","ln":"Chaabane","g":"MALE","subj":null,"spec":"Polyvalent CE1"},
      {"fn":"Bilel","ln":"Jlassi","g":"MALE","subj":null,"spec":"Polyvalent CE2"},
      {"fn":"Hatem","ln":"Mejri","g":"MALE","subj":null,"spec":"Polyvalent CE2"},
      {"fn":"Mehdi","ln":"Karoui","g":"MALE","subj":null,"spec":"Polyvalent CE2"},
      {"fn":"Skander","ln":"Sassi","g":"MALE","subj":null,"spec":"Polyvalent CE2"},
      {"fn":"Amine","ln":"Zouari","g":"MALE","subj":null,"spec":"Polyvalent CE2"},
      {"fn":"Fares","ln":"Rekik","g":"MALE","subj":null,"spec":"Polyvalent CE2"},
      {"fn":"Adnen","ln":"Ayari","g":"MALE","subj":null,"spec":"Polyvalent CM1"},
      {"fn":"Tarek","ln":"Trabelsi","g":"MALE","subj":null,"spec":"Polyvalent CM1"},
      {"fn":"Sami","ln":"Ben Salah","g":"MALE","subj":null,"spec":"Polyvalent CM1"},
      {"fn":"Ridha","ln":"Khelifi","g":"MALE","subj":null,"spec":"Polyvalent CM1"},
      {"fn":"Nabil","ln":"Gharbi","g":"MALE","subj":null,"spec":"Polyvalent CM1"},
      {"fn":"Anis","ln":"Mansouri","g":"MALE","subj":null,"spec":"Polyvalent CM1"},
      {"fn":"Alice","ln":"Ricard","g":"FEMALE","subj":"ANG","spec":"Anglais"},
      {"fn":"David","ln":"Mercier","g":"MALE","subj":"ANG","spec":"Anglais"},
      {"fn":"Nora","ln":"Trabelsi","g":"FEMALE","subj":"EPS","spec":"EPS"},
      {"fn":"Marc","ln":"Lefevre","g":"MALE","subj":"ARTS","spec":"Arts"},
      {"fn":"Julie","ln":"Roussel","g":"FEMALE","subj":"MUS","spec":"Musique"},
      {"fn":"Hakim","ln":"Ben Ali","g":"MALE","subj":"SCIV","spec":"Sciences"},
      {"fn":"Sana","ln":"Jlassi","g":"FEMALE","subj":"FRAN","spec":"Français"},
      {"fn":"Walid","ln":"Mejri","g":"MALE","subj":"MATHS","spec":"Mathématiques"},
      {"fn":"Amine","ln":"Karoui","g":"MALE","subj":"HIST","spec":"Histoire-Géo"},
      {"fn":"Ines","ln":"Sassi","g":"FEMALE","subj":"EMC","spec":"EMC"},
      {"fn":"Fares","ln":"Rekik","g":"MALE","subj":"INFO","spec":"Informatique"},
      {"fn":"Adnen","ln":"Ayari","g":"MALE","subj":"FRAN","spec":"Français"}
    ]'::jsonb;
    it
jsonb; idx
int := 0; new_id
bigint;
BEGIN
FOR it IN
SELECT *
FROM jsonb_array_elements(non_teaching) LOOP new_id := nextval('"edyra-pilot".staff_sequence');
INSERT INTO "edyra-pilot".t_staff (id, code, status, first_name, last_name, gender, birth_date,
                                   national_identifier, email, phone, address, city, postal_code, country,
                                   emergency_contact_name, emergency_contact_phone,
                                   role, staff_category, job_title, grade, service, site, department,
                                   manager, hire_date, contract_start_date, contract_type,
                                   workload, weekly_hours, fte, work_schedule, remaining_leave_days,
                                   tenant, create_date, update_date, created_by, updated_by)
VALUES (new_id, 'STF-' || lpad(new_id::text, 5, '0'), 'ACTIVE',
        it ->>'fn', it ->>'ln', it ->>'g',
        (DATE '1975-01-01' + (idx * INTERVAL '1 year')):: date,
        lpad((10000000 + idx)::text, 8, '0'),
        lower(it ->>'fn') || '.' || replace(lower(it ->>'ln'), ' ', '') || '@jules-ferry.edu',
        '+33 5 56 ' || lpad((40 + idx)::text, 2, '0') || ' 00',
        '12 rue des Écoles', 'Bordeaux', '33000', 'France',
        'Famille ' || (it ->>'ln'), '+33 6 12 34 56 78',
        it ->>'role', it ->>'cat', it ->>'job', it ->>'grade',
        it ->>'svc', 'Campus principal', it ->>'svc',
        NULLIF(it ->>'mgr', '')::bigint,
        DATE '2010-09-01', DATE '2025-09-01',
        CASE WHEN it ->>'role' = 'MANAGEMENT' THEN 'PERMANENT' ELSE 'CIVIL_SERVANT' END,
        'FULL_TIME', 35.0, 1.0, 'Lun-Ven 08:00-16:30', 20,
        'super-tenant',
        '2023-01-01 10:00:00', '2025-11-15 10:00:00', 'system', 'system');
idx
:= idx + 1;
END LOOP;

    idx
:= 0;
FOR it IN
SELECT *
FROM jsonb_array_elements(teaching) LOOP new_id := nextval('"edyra-pilot".staff_sequence');
INSERT INTO "edyra-pilot".t_staff (id, code, status, first_name, last_name, gender, birth_date,
                                   national_identifier, email, phone, address, city, postal_code, country,
                                   emergency_contact_name, emergency_contact_phone,
                                   role, staff_category, job_title, grade, service, site, department,
                                   manager, hire_date, contract_start_date, contract_type,
                                   workload, weekly_hours, fte, work_schedule, remaining_leave_days,
                                   tenant, create_date, update_date, created_by, updated_by)
VALUES (new_id, 'TCH-' || lpad((100 + idx + 1)::text, 5, '0'), 'ACTIVE',
        it ->>'fn', it ->>'ln', it ->>'g',
        (DATE '1978-01-01' + (idx * INTERVAL '1 year')):: date,
        lpad((20000000 + idx)::text, 8, '0'),
        lower(it ->>'fn') || '.' || replace(lower(it ->>'ln'), ' ', '') || '@jules-ferry.edu',
        '+33 5 56 ' || lpad((10 + idx)::text, 2, '0') || ' 00',
        '12 rue des Écoles', 'Bordeaux', '33000', 'France',
        'Famille ' || (it ->>'ln'), '+33 6 12 34 56 78',
        'TEACHER', 'TEACHING', 'Enseignant — ' || (it ->>'spec'),
        'A1', it ->>'spec', 'Campus principal', it ->>'spec',
        1, DATE '2010-09-01', DATE '2025-09-01', 'CIVIL_SERVANT',
        'FULL_TIME', 35.0, 1.0, 'Lun-Ven 08:00-16:30', 20,
        'super-tenant',
        '2023-01-01 10:00:00', '2025-11-15 10:00:00', 'system', 'system');
IF
it ->> 'subj' IS NOT NULL THEN
    INSERT INTO teacher_subject_seed (staff_code, subject_code)
    VALUES ('TCH-' || lpad((100 + idx + 1)::text, 5, '0'), it ->> 'subj');
END IF;
idx
:= idx + 1;
END LOOP;
END $$;

INSERT INTO "edyra-pilot".t_staff_languages (staff, language)
SELECT s.id, 'FR'
FROM "edyra-pilot".t_staff s;
INSERT INTO "edyra-pilot".t_staff_languages (staff, language)
SELECT s.id, 'AR'
FROM "edyra-pilot".t_staff s
WHERE s.id % 2 = 0;

INSERT INTO "edyra-pilot".t_staff_skills (staff, skill)
SELECT s.id, v.skill
FROM "edyra-pilot".t_staff s
         CROSS JOIN LATERAL (VALUES ('Pédagogie différenciée'), ('Évaluation par compétences')) AS v(skill)
WHERE s.role = 'TEACHER';

INSERT INTO "edyra-pilot".t_staff_certifications (staff, certification)
SELECT s.id, v.cert
FROM "edyra-pilot".t_staff s
         CROSS JOIN LATERAL (VALUES ('Gestion de classe (2019)'), ('Secourisme PSC1 (2022)')) AS v(cert)
WHERE s.role = 'TEACHER';

INSERT INTO "edyra-pilot".t_staff_trainings (staff, training)
SELECT s.id, 'Formation numérique 2024'
FROM "edyra-pilot".t_staff s
WHERE s.role = 'TEACHER';

INSERT INTO "edyra-pilot".t_staff_file (id, create_date, update_date, original_name, category, extension,
                                        file_name, original_file_name, path, type, created_by, updated_by)
SELECT s.id,
       '2025-11-15 10:00:00',
       '2025-11-15 10:00:00',
       'Contrat_' || s.code || '.pdf',
       'CONTRACT',
       'pdf',
       'Contrat_' || s.code || '.pdf',
       'Contrat_' || s.code || '.pdf',
       '/mock/staff/files/' || s.id,
       'DOCUMENT',
       'system',
       'system'
FROM "edyra-pilot".t_staff s
WHERE s.id % 3 = 0;

INSERT INTO "edyra-pilot".t_staff_file_tags (staff, tag_owner)
SELECT s.id, 'HR'
FROM "edyra-pilot".t_staff s
WHERE s.id % 3 = 0;

INSERT INTO "edyra-pilot".t_staff_linked_file (id, crc_16, crc_32, extension, size, version,
                                               create_date, update_date, code, staff, type,
                                               file_name, original_name, category, mimetype, path,
                                               tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".staff_file_sequence'),
       1111,
       2222,
       'pdf',
       2048,
       1,
       '2025-11-15 10:00:00',
       '2025-11-15 10:00:00',
       'SLF-' || lpad(s.id::text, 5, '0'),
       s.code,
       'CONTRACT',
       'Contrat_' || s.code || '.pdf',
       'Contrat_' || s.code || '.pdf',
       'HR',
       'application/pdf',
       '/mock/staff/files/' || s.id,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_staff s;

-- =============================================================================
-- 9. TEACHERS + QUALIFICATIONS
-- =============================================================================
INSERT INTO "edyra-pilot".t_teacher (id, code, status, first_name, last_name, email, phone, specialization,
                                     main_subject,
                                     hire_date, staff, tenant, create_date, update_date, created_by, updated_by)
SELECT nextval('"edyra-pilot".teacher_sequence'),
       s.code,
       'ACTIVE',
       s.first_name,
       s.last_name,
       s.email,
       s.phone,
       s.job_title,
       subject_seed.subject_code,
       s.hire_date::timestamp, s.code,
       'super-tenant',
       '2023-01-01 10:00:00',
       '2025-11-15 10:00:00',
       'system',
       'system'
FROM "edyra-pilot".t_staff s
         LEFT JOIN teacher_subject_seed subject_seed ON subject_seed.staff_code = s.code
WHERE s.role = 'TEACHER'
ORDER BY s.id;

INSERT INTO "edyra-pilot".t_teacher_qualifications (teacher, qualification)
SELECT t.id, q.q
FROM "edyra-pilot".t_teacher t
         CROSS JOIN LATERAL (VALUES ('Master MEEF'), ('CAP P.E.')) AS q(q)
WHERE t.code LIKE 'TCH-001%';

INSERT INTO "edyra-pilot".t_teacher_qualifications (teacher, qualification)
SELECT t.id, q.q
FROM "edyra-pilot".t_teacher t
         CROSS JOIN LATERAL (VALUES ('Master spécialité')) AS q(q)
WHERE t.code NOT LIKE 'TCH-001%';

INSERT INTO "edyra-pilot".t_teacher_teaching_levels (teacher, school_level)
SELECT t.id, l.id
FROM "edyra-pilot".t_teacher t
         JOIN "edyra-pilot".t_staff s ON s.code = t.staff
         JOIN "edyra-pilot".t_school_level l ON ((s.job_title LIKE '%Polyvalent CP%' AND l.code = 'CP') OR
                                                 (s.job_title LIKE '%Polyvalent CE1%' AND l.code = 'CE1') OR
                                                 (s.job_title LIKE '%Polyvalent CE2%' AND l.code = 'CE2') OR
                                                 (s.job_title LIKE '%Polyvalent CM1%' AND l.code = 'CM1') OR
                                                 (s.job_title LIKE '%Anglais%' OR s.job_title LIKE '%EPS%' OR
                                                  s.job_title LIKE '%Arts%' OR s.job_title LIKE '%Musique%' OR
                                                  s.job_title LIKE '%Sciences%' OR s.job_title LIKE '%Informatique%'))
WHERE s.role = 'TEACHER';

INSERT INTO "edyra-pilot".t_teacher_secondary_subjects (teacher, subject)
SELECT t.id, sub.id
FROM "edyra-pilot".t_teacher t
         JOIN "edyra-pilot".t_staff s ON s.code = t.staff
         JOIN "edyra-pilot".t_subject sub ON (s.job_title LIKE '%Polyvalent%' AND sub.code IN ('INFO', 'EMC'))
WHERE s.role = 'TEACHER';

-- =============================================================================
-- 10. PARENTS
-- =============================================================================
DO
$$
DECLARE
fnames text[] := ARRAY['Mohamed','Ahmed','Karim','Hichem','Ridha','Slim','Nabil','Yassine','Anis','Sami','Tarek','Nizar','Walid','Bilel','Hatem','Mehdi','Skander','Amine','Fares','Adnen'];
    mnames
text[] := ARRAY['Leila','Samira','Fatma','Nadia','Ines','Amina','Sonia','Rym','Wafa','Salma','Yosra','Amel','Hanen','Emna','Sabrine','Nour','Rania','Khaoula','Mariem','Dorra'];
    lnames
text[] := ARRAY['Trabelsi','Ben Salah','Ben Amor','Khelifi','Gharbi','Mansouri','Ferchichi','Hamdi','Saidi','Bouhlel','Dridi','Bouazizi','Chaabane','Jlassi','Mejri','Karoui','Sassi','Zouari','Rekik','Ayari'];
    cities
text[] := ARRAY['Bordeaux','Mérignac','Pessac','Talence','Bègles','Le Bouscat'];
    posts
text[] := ARRAY['33000','33700','33600','33400','33130','33110'];
    occs
text[] := ARRAY['Ingénieur','Enseignant','Infirmier','Commerçant','Fonctionnaire','Artisan','Cadre bancaire','Développeur','Médecin','Technicien'];
    fam
int; fid
bigint; mid
bigint; ln
text; fn
text; mn
text; ci
int;
BEGIN
FOR fam IN 0..299 LOOP
        ln := lnames[(fam % array_length(lnames,1)) + 1];
        fn
:= fnames[(fam % array_length(fnames,1)) + 1];
        mn
:= mnames[(fam % array_length(mnames,1)) + 1];
        ci
:= (fam % array_length(cities,1)) + 1;
        fid
:= nextval('"edyra-pilot".parent_sequence');
        mid
:= nextval('"edyra-pilot".parent_sequence');

INSERT INTO "edyra-pilot".t_parent (id, code, status, first_name, last_name, gender, birth_date,
                                    national_identifier, nationality, phone, email, address,
                                    city, postal_code, country, occupation, employer, account_code,
                                    preferred_language, receive_email_notifications,
                                    receive_push_notifications, receive_sms_notifications,
                                    tenant, create_date, update_date, created_by, updated_by)
VALUES (fid, 'PRT-F' || lpad(fid::text, 5, '0'), 'ENABLED',
        fn, ln, 'MALE',
        (DATE '1975-01-01' + (fam % 20) * INTERVAL '1 year'):: date,
        lpad((4512380 + fid)::text, 8, '0'), 'France',
        '+33 6 ' || lpad((10 + (fid % 90))::text, 2, '0') || ' ' || lpad((10 + (fid % 90))::text, 2, '0') || ' ' ||
        lpad((10 + (fid % 90))::text, 2, '0'),
        lower(fn) || '.' || replace(lower(ln), ' ', '') || '@example.fr',
        (10 + (fid % 90)) || ' rue de la République',
        cities[ci], posts[ci], 'France',
        occs[(fam % array_length(occs,1)) + 1], 'Employeur ' || (fid % 20),
        'ACC-2025-' || lpad(fid::text, 5, '0'), 'FR', true, true, true,
        'super-tenant', '2023-01-01 10:00:00', '2025-11-15 10:00:00',
        'system', 'system');

INSERT INTO "edyra-pilot".t_parent (id, code, status, first_name, last_name, gender, birth_date,
                                    national_identifier, nationality, phone, email, address,
                                    city, postal_code, country, occupation, employer, account_code,
                                    preferred_language, receive_email_notifications,
                                    receive_push_notifications, receive_sms_notifications,
                                    tenant, create_date, update_date, created_by, updated_by)
VALUES (mid, 'PRT-M' || lpad(mid::text, 5, '0'), 'ENABLED',
        mn, ln, 'FEMALE',
        (DATE '1977-01-01' + (fam % 20) * INTERVAL '1 year'):: date,
        lpad((4512580 + mid)::text, 8, '0'), 'France',
        '+33 6 ' || lpad((20 + (mid % 90))::text, 2, '0') || ' ' || lpad((20 + (mid % 90))::text, 2, '0') || ' ' ||
        lpad((20 + (mid % 90))::text, 2, '0'),
        lower(mn) || '.' || replace(lower(ln), ' ', '') || '@example.fr',
        (10 + (mid % 90)) || ' rue de la République',
        cities[ci], posts[ci], 'France',
        occs[((fam + 7) % array_length(occs, 1)) + 1], 'Employeur ' || (mid % 20),
             'ACC-2025-' || lpad(mid::text, 5, '0'), 'FR', true, true, true,
             'super-tenant', '2023-01-01 10:00:00', '2025-11-15 10:00:00',
             'system', 'system');
END LOOP;
END $$;

INSERT INTO "edyra-pilot".t_parent_file (id, create_date, update_date, original_name, category, extension,
                                         file_name, original_file_name, path, type, created_by, updated_by)
SELECT p.id,
       '2025-11-15 10:00:00',
       '2025-11-15 10:00:00',
       'CIN_' || p.code || '.pdf',
       'IDENTITY',
       'pdf',
       'CIN_' || p.code || '.pdf',
       'CIN_' || p.code || '.pdf',
       '/mock/parent/files/' || p.id,
       'DOCUMENT',
       'system',
       'system'
FROM "edyra-pilot".t_parent p
WHERE p.id % 10 = 0;

INSERT INTO "edyra-pilot".t_parent_file_tags (parent, tag_owner)
SELECT p.id, 'IDENTITY'
FROM "edyra-pilot".t_parent p
WHERE p.id % 10 = 0;

INSERT INTO "edyra-pilot".t_parent_linked_file (id, crc_16, crc_32, extension, size, version,
                                                create_date, update_date, code, parent, type,
                                                file_name, original_name, category, mimetype, path,
                                                tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".parent_file_sequence'),
       3333,
       4444,
       'pdf',
       2048,
       1,
       '2025-11-15 10:00:00',
       '2025-11-15 10:00:00',
       'PLF-' || lpad(p.id::text, 5, '0'),
       p.code,
       'IDENTITY',
       'CIN_' || p.code || '.pdf',
       'CIN_' || p.code || '.pdf',
       'IDENTITY',
       'application/pdf',
       '/mock/parent/files/' || p.id,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_parent p;

-- =============================================================================
-- 11. STUDENTS
-- =============================================================================
DO
$$
DECLARE
boys  text[] := ARRAY['Youssef','Omar','Hedi','Adam','Rayan','Ali','Ilyes','Aziz','Malek','Wassim','Ayoub','Bilel','Khalil','Yahya','Zakaria','Anis','Samir','Tarek','Houssem','Aymen'];
    girls
text[] := ARRAY['Yasmine','Sarra','Ines','Lina','Maryem','Aya','Nour','Ranim','Eya','Kenza','Syrine','Hiba','Cyrine','Farah','Amira','Rania','Chaima','Salma','Lilia','Sirine'];
    lnames
text[] := ARRAY['Trabelsi','Ben Salah','Ben Amor','Khelifi','Gharbi','Mansouri','Ferchichi','Hamdi','Saidi','Bouhlel','Dridi','Bouazizi','Chaabane','Jlassi','Mejri','Karoui','Sassi','Zouari','Rekik','Ayari'];
    cities
text[] := ARRAY['Bordeaux','Mérignac','Pessac','Talence','Bègles','Le Bouscat'];
    posts
text[] := ARRAY['33000','33700','33600','33400','33130','33110'];
    fam
int; child
int; sid
bigint; boy
boolean; fn
text; ln
text; ci
int;
BEGIN
FOR fam IN 0..299 LOOP
        ln := lnames[(fam % array_length(lnames,1)) + 1];
        ci
:= (fam % array_length(cities,1)) + 1;
FOR child IN 0..1 LOOP
            boy := ((fam + child) % 2 = 0);
            fn
:= CASE WHEN boy
                THEN boys[((fam*2 + child) % array_length(boys,1)) + 1]
                ELSE girls[((fam*2 + child) % array_length(girls,1)) + 1]
END;
            sid
:= nextval('"edyra-pilot".student_sequence');

INSERT INTO "edyra-pilot".t_student (id, code, status, first_name, last_name, gender, birth_date,
                                     birth_place, national_identifier, nationality, email, phone,
                                     address, city, postal_code, country, student_category,
                                     enrollment_date, admission_number, registration_number,
                                     previous_school, previous_class, blood_type,
                                     has_special_needs, has_scholarship,
                                     tenant, create_date, update_date, created_by, updated_by)
VALUES (sid, 'STU-' || lpad(sid::text, 5, '0'), 'ACTIVE',
        fn, ln,
        CASE WHEN boy THEN 'MALE' ELSE 'FEMALE' END,
        make_date(2016, 1 + (sid % 12)::int, 1 + (sid % 28)::int),
        cities[ci] || ', France',
        lpad((1234500 + sid)::text, 8, '0'), 'France',
        lower(fn) || '.' || replace(lower(ln), ' ', '') || '@eleve.jules-ferry.fr',
        '+33 6 ' || lpad((10 + (sid % 90))::text, 2, '0') || ' ' || lpad((10 + (sid % 90))::text, 2, '0') || ' ' ||
        lpad((10 + (sid % 90))::text, 2, '0'),
        (10 + (sid % 90)) || ' avenue de la République',
        cities[ci], posts[ci], 'France', 'REGULAR',
        DATE '2023-06-01' +
        ((sid % 30)::int), 'ADM-2023-' || lpad(sid::text, 4, '0'), 'REG-2023-' || lpad(sid::text, 4, '0'), 'École maternelle de ' || cities[ci], 'GS',
       (ARRAY['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'])[(sid % 8) + 1],
                 (sid % 25 = 0), (sid % 7 = 0),
                 'super-tenant', '2023-01-01 10:00:00', '2025-11-15 10:00:00',
                 'system', 'system');
END LOOP;
END LOOP;
END $$;

INSERT INTO "edyra-pilot".t_student_languages (student, language)
SELECT s.id, 'FR'
FROM "edyra-pilot".t_student s;
INSERT INTO "edyra-pilot".t_student_languages (student, language)
SELECT s.id, 'EN'
FROM "edyra-pilot".t_student s
WHERE s.id % 5 = 0;

INSERT INTO "edyra-pilot".t_student_file (id, create_date, update_date, original_name, category, extension,
                                          file_name, original_file_name, path, type, created_by, updated_by)
SELECT s.id,
       '2025-11-15 10:00:00',
       '2025-11-15 10:00:00',
       'Fiche_' || s.code || '.pdf',
       'ENROLLMENT',
       'pdf',
       'Fiche_' || s.code || '.pdf',
       'Fiche_' || s.code || '.pdf',
       '/mock/student/files/' || s.id,
       'DOCUMENT',
       'system',
       'system'
FROM "edyra-pilot".t_student s
WHERE s.id % 20 = 0;

INSERT INTO "edyra-pilot".t_student_file_tags (student, tag_owner)
SELECT s.id, 'ENROLLMENT'
FROM "edyra-pilot".t_student s
WHERE s.id % 20 = 0;

INSERT INTO "edyra-pilot".t_student_linked_file (id, crc_16, crc_32, extension, size, version,
                                                 create_date, update_date, code, student, type,
                                                 file_name, original_name, category, mimetype, path,
                                                 tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".student_file_sequence'),
       5555,
       6666,
       'pdf',
       2048,
       1,
       '2025-11-15 10:00:00',
       '2025-11-15 10:00:00',
       'STLF-' || lpad(s.id::text, 5, '0'),
       s.code,
       'ENROLLMENT',
       'Fiche_' || s.code || '.pdf',
       'Fiche_' || s.code || '.pdf',
       'ENROLLMENT',
       'application/pdf',
       '/mock/student/files/' || s.id,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_student s;

INSERT INTO "edyra-pilot".t_student_parent_link (id, father, mother, student, parent_situation,
                                                 parent_primary_contact, parent_financial_responsible,
                                                 parent_legal_guardian, parent_emergency_contact,
                                                 tenant, create_date, update_date, created_by, updated_by)
SELECT nextval('"edyra-pilot".student_parent_link_sequence'),
       'PRT-F' || lpad(((s.id - 1) / 2 * 2 + 1)::text, 5, '0'),
       'PRT-M' || lpad(((s.id - 1) / 2 * 2 + 2)::text, 5, '0'),
       s.code,
       (ARRAY['MARRIED', 'MARRIED', 'MARRIED', 'DIVORCED', 'SEPARATED', 'SINGLE'])[((s.id - 1) / 2 % 6) + 1],
    'MOTHER', 'BOTH', 'BOTH', 'MOTHER',
    'super-tenant', '2023-01-01 10:00:00', '2025-11-15 10:00:00',
    'system', 'system'
FROM "edyra-pilot".t_student s
ORDER BY s.id;

-- =============================================================================
-- 12. STUDENT ↔ CLASS / LEVEL
-- =============================================================================
DO
$$
DECLARE
letters text[] := ARRAY['A','B','C','D','E','F','G','H','I','J','K','L',
                            'M','N','O','P','Q','R','S','T','U','V','W','X'];
    yrs
text[] := ARRAY['SY2023','SY2024','SY2025','SY2026'];
    lvls
text[] := ARRAY['CP','CE1','CE2','CM1'];
    sid
bigint; ci
int; i
int; rank
int;
BEGIN
FOR sid IN (SELECT id FROM "edyra-pilot".t_student ORDER BY id) LOOP
        rank := (sid - 1);
        ci
:= (rank / 25) + 1;
FOR i IN 1..4 LOOP
            INSERT INTO "edyra-pilot".t_student_classes (student, school_class)
SELECT sid, sc.id
FROM "edyra-pilot".t_school_class sc
WHERE sc.code = lvls[i] || '-' || letters[ci] || '-' || right (yrs[i], 4);

INSERT INTO "edyra-pilot".t_student_levels (student, level)
SELECT sid, l.id
FROM "edyra-pilot".t_school_level l
WHERE l.code = lvls[i];
END LOOP;
END LOOP;
END $$;

-- =============================================================================
-- 13. ACADEMIC PERIODS
-- =============================================================================
DO
$$
DECLARE
yrs   text[]  := ARRAY['SY2023','SY2024','SY2025','SY2026'];
    starts
date[][] := ARRAY[
        ARRAY['2023-09-04','2023-11-06','2024-01-08','2024-03-04','2024-04-29']::date[],
        ARRAY['2024-09-02','2024-11-04','2025-01-06','2025-03-03','2025-04-28']::date[],
        ARRAY['2025-09-01','2025-11-03','2026-01-05','2026-03-02','2026-04-27']::date[],
        ARRAY['2026-09-01','2026-11-02','2027-01-04','2027-03-01','2027-04-26']::date[]
    ];
    ends
date[][] := ARRAY[
        ARRAY['2023-10-20','2023-12-22','2024-02-16','2024-04-12','2024-07-05']::date[],
        ARRAY['2024-10-18','2024-12-20','2025-02-14','2025-04-11','2025-07-04']::date[],
        ARRAY['2025-10-17','2025-12-19','2026-02-13','2026-04-10','2026-07-03']::date[],
        ARRAY['2026-10-16','2026-12-18','2027-02-12','2027-04-09','2027-07-02']::date[]
    ];
    i
int; j
int;
BEGIN
FOR i IN 1..4 LOOP
        FOR j IN 1..5 LOOP
            INSERT INTO "edyra-pilot".t_academic_period
                (id, code, name, type, school_year, start_date, end_date,
                 tenant, status, create_date, update_date, created_by, updated_by)
            VALUES
                (nextval('"edyra-pilot".academic_period_sequence'),
                 yrs[i] || '-P' || j, 'P' || j || ' — ' || yrs[i],
                 'BIMESTER', yrs[i], starts[i][j], ends[i][j],
                 'super-tenant', 'ENABLED',
                 starts[i][j], starts[i][j], 'system', 'system');
END LOOP;
END LOOP;
END $$;

INSERT INTO "edyra-pilot".t_academic_period_linked_file (id, crc_16, crc_32, extension, size, version,
                                                         create_date, update_date, code, academic_period, type,
                                                         file_name, original_name, category, mimetype, path,
                                                         tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".academicperiod_multi_file_sequence'),
       7777,
       8888,
       'pdf',
       2048,
       1,
       ap.start_date::timestamp, ap.start_date::timestamp, 'APLF-' || ap.code,
       ap.code,
       'CALENDAR',
       'Calendrier_' || ap.code || '.pdf',
       'Calendrier_' || ap.code || '.pdf',
       'ACADEMIC',
       'application/pdf',
       '/mock/academic-period/' || ap.code,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_academic_period ap;

-- =============================================================================
-- 14. ENROLLMENTS
-- =============================================================================
DO
$$
DECLARE
yrs text[] := ARRAY['SY2023','SY2024','SY2025','SY2026'];
    sid
bigint; i
int; st
text; reg
date;
BEGIN
FOR sid IN (SELECT id FROM "edyra-pilot".t_student ORDER BY id) LOOP
        FOR i IN 1..4 LOOP
            reg := make_date(right(yrs[i], 4)::int, 6, 1 + ((sid + i) % 28)::int);
            st
:= CASE i
                WHEN 1 THEN 'PAID'
                WHEN 2 THEN 'PAID'
                WHEN 3 THEN CASE WHEN sid % 4 = 0 THEN 'PAID' ELSE 'CONFIRMED'
END
ELSE       CASE WHEN sid % 5 = 0 THEN 'PARTIALLY_PAID'
                                ELSE 'PRE_ENROLLED'
END
END;
INSERT INTO "edyra-pilot".t_enrollment (id, student, school_year, registration_date, status,
                                        contact_phone, contact_email, address, emergency_contact,
                                        is_repeating, tenant, create_date, update_date, created_by, updated_by)
SELECT nextval('"edyra-pilot".enrollment_sequence'),
       s.code,
       yrs[i],
       reg,
       st,
       s.phone,
       s.email,
       s.address,
       'Parent ' || s.last_name,
       false,
       'super-tenant',
       reg,
       reg,
       'system',
       'system'
FROM "edyra-pilot".t_student s
WHERE s.id = sid;
END LOOP;
END LOOP;
END $$;

-- =============================================================================
-- 15. ASSIGNMENTS
-- =============================================================================
DO
$$
DECLARE
letters text[] := ARRAY['A','B','C','D','E','F','G','H','I','J','K','L',
                            'M','N','O','P','Q','R','S','T','U','V','W','X'];
    lvls
text[] := ARRAY['CP','CE1','CE2','CM1'];
    rec
record; yr_idx
int; ci
int; ccode
text;
BEGIN
FOR rec IN
SELECT e.id AS eid, e.school_year, s.id AS sid
FROM "edyra-pilot".t_enrollment e
         JOIN "edyra-pilot".t_student s ON s.code = e.student
ORDER BY e.id LOOP
        yr_idx := CASE rec.school_year
            WHEN 'SY2023' THEN 1 WHEN 'SY2024' THEN 2
            WHEN 'SY2025' THEN 3 ELSE 4
END;
        ci
:= ((rec.sid - 1) / 25) + 1;
        ccode
:= lvls[yr_idx] || '-' || letters[ci] || '-' || right(rec.school_year, 4);

INSERT INTO "edyra-pilot".t_assignment (id, assignment_date, enrollment, school_class, status,
                                        tenant, create_date, update_date, created_by, updated_by)
VALUES (nextval('"edyra-pilot".assignment_sequence'),
        make_date(right(rec.school_year, 4)::int, 9, 1),
        rec.eid, ccode, 'DEFINITIVE',
        'super-tenant',
        make_date(right(rec.school_year, 4)::int, 9, 1),
        make_date(right(rec.school_year, 4)::int, 9, 1),
        'system', 'system');
END LOOP;
END $$;

-- =============================================================================
-- 16. PAYMENTS + RECEIPTS
-- =============================================================================
INSERT INTO "edyra-pilot".t_payment (id, amount, payment_date, enrollment, payment_method, code, reference,
                                     tenant, create_date, update_date, created_by, updated_by)
SELECT nextval('"edyra-pilot".payment_sequence'),
       CASE WHEN e.status = 'PARTIALLY_PAID' THEN 800.00 ELSE 1000.00 END,
       e.registration_date + INTERVAL '30 days', e.id, 'TRANSFER', 'PAY-' || lpad(e.id::text, 6, '0'), 'PAY-A1-' || lpad(e.id::text, 4, '0'), 'super-tenant', e.registration_date + INTERVAL '30 days', e.registration_date + INTERVAL '30 days', 'system', 'system'
FROM "edyra-pilot".t_enrollment e
WHERE e.status IN ('PAID', 'CONFIRMED', 'PARTIALLY_PAID');

INSERT INTO "edyra-pilot".t_payment (id, amount, payment_date, enrollment, payment_method, code, reference,
                                     tenant, create_date, update_date, created_by, updated_by)
SELECT nextval('"edyra-pilot".payment_sequence'),
       1000.00,
       make_date(EXTRACT(YEAR FROM e.registration_date)::int, 10, 15),
       e.id,
       'TRANSFER',
       'PA2-' || lpad(e.id::text, 6, '0'),
       'PAY-A2-' || lpad(e.id::text, 4, '0'),
       'super-tenant',
       make_date(EXTRACT(YEAR FROM e.registration_date)::int, 10, 15),
       make_date(EXTRACT(YEAR FROM e.registration_date)::int, 10, 15),
       'system',
       'system'
FROM "edyra-pilot".t_enrollment e
WHERE e.status IN ('PAID', 'CONFIRMED');

INSERT INTO "edyra-pilot".t_receipt (id, read, message, read_date, recipient_profile, recipient_name,
                                     tenant, create_date, update_date, created_by, updated_by)
SELECT nextval('"edyra-pilot".receipt_sequence'),
       true,
       NULL,
       p.payment_date::timestamp, 'FAMILY',
       s.first_name || ' ' || s.last_name,
       'super-tenant',
       p.payment_date,
       p.payment_date,
       'system',
       'system'
FROM "edyra-pilot".t_payment p
         JOIN "edyra-pilot".t_enrollment e ON e.id = p.enrollment
         JOIN "edyra-pilot".t_student s ON s.code = e.student;

-- =============================================================================
-- 17. API PERMISSIONS
-- =============================================================================
INSERT INTO "edyra-pilot".t_api_permission (id, rq_type, create_date, update_date, status, method, object, service,
                                            path, description, created_by, updated_by)
VALUES (nextval('"edyra-pilot".api_permission_sequence'), 'GET', '2023-01-01 10:00:00', '2023-01-01 10:00:00',
        'ENABLED', 'GET', 'Student', 'student', '/api/v1/students', 'Lister les élèves', 'system', 'system'),
       (nextval('"edyra-pilot".api_permission_sequence'), 'POST', '2023-01-01 10:00:00', '2023-01-01 10:00:00',
        'ENABLED', 'POST', 'Student', 'student', '/api/v1/students', 'Créer un élève', 'system', 'system'),
       (nextval('"edyra-pilot".api_permission_sequence'), 'PUT', '2023-01-01 10:00:00', '2023-01-01 10:00:00',
        'ENABLED', 'PUT', 'Student', 'student', '/api/v1/students/*', 'Modifier un élève', 'system', 'system'),
       (nextval('"edyra-pilot".api_permission_sequence'), 'DELETE', '2023-01-01 10:00:00', '2023-01-01 10:00:00',
        'ENABLED', 'DELETE', 'Student', 'student', '/api/v1/students/*', 'Supprimer un élève', 'system', 'system'),
       (nextval('"edyra-pilot".api_permission_sequence'), 'GET', '2023-01-01 10:00:00', '2023-01-01 10:00:00',
        'ENABLED', 'GET', 'Staff', 'staff', '/api/v1/staff', 'Lister le personnel', 'system', 'system'),
       (nextval('"edyra-pilot".api_permission_sequence'), 'GET', '2023-01-01 10:00:00', '2023-01-01 10:00:00',
        'ENABLED', 'GET', 'Class', 'class', '/api/v1/classes', 'Lister les classes', 'system', 'system'),
       (nextval('"edyra-pilot".api_permission_sequence'), 'POST', '2023-01-01 10:00:00', '2023-01-01 10:00:00',
        'ENABLED', 'POST', 'Enroll', 'enroll', '/api/v1/enrollments', 'Créer une inscription', 'system', 'system'),
       (nextval('"edyra-pilot".api_permission_sequence'), 'GET', '2023-01-01 10:00:00', '2023-01-01 10:00:00',
        'ENABLED', 'GET', 'Payment', 'payment', '/api/v1/payments', 'Lister les paiements', 'system', 'system');

-- =============================================================================
-- 18. APP NEXT CODE
-- =============================================================================
INSERT INTO "edyra-pilot".t_app_next_code (id, increment, code_value, value_length, prefix, suffix, tenant,
                                           attribute, entity)
VALUES (nextval('"edyra-pilot".next_code_sequence'), 1, 600, 5, 'STU-', NULL, 'super-tenant', 'code', 'Student'),
       (nextval('"edyra-pilot".next_code_sequence'), 1, 600, 5, 'PRT-', NULL, 'super-tenant', 'code', 'Parent'),
       (nextval('"edyra-pilot".next_code_sequence'), 1, 50, 5, 'STF-', NULL, 'super-tenant', 'code', 'Staff'),
       (nextval('"edyra-pilot".next_code_sequence'), 1, 36, 5, 'TCH-', NULL, 'super-tenant', 'code', 'Teacher');

-- =============================================================================
-- 19. SETTINGS
-- =============================================================================
INSERT INTO "edyra-pilot".t_settings (id, time_format, email_notifications, push_notifications, sms_notifications,
                                      notification_level, email_sender, email_reply_to, sms_provider,
                                      session_timeout_minutes, max_login_attempts, two_factor_auth_required,
                                      password_policy, password_min_length, require_special_char, require_number,
                                      require_uppercase, lockout_duration_minutes, sync_enabled, sync_frequency,
                                      allow_public_api, default_report_format, default_template,
                                      auto_generate_reports, report_footer, include_school_logo_in_report,
                                      default_theme, compact_layout, show_tips, menu_collapse_mode,
                                      debug_mode, log_level, enable_audit_trail, data_retention_days,
                                      backup_schedule, system_email, enable_caching, extra_settings,
                                      tenant, create_date, update_date, created_by, updated_by)
VALUES (nextval('"edyra-pilot".settings_sequence'), 'HH:mm', true, true, false, 'ALL',
        'noreply@jules-ferry.fr', 'contact@jules-ferry.fr', 'Twilio',
        30, 5, false, 'MEDIUM', 8, true, true, true, 15,
        false, 'DAILY', false, 'PDF', 'standard', true, 'Généré par EDYRA PILOT',
        true, 'LIGHT', false, true, 'AUTO', false, 'INFO', true, 365,
        'DAILY', 'admin@jules-ferry.fr', true, '{}'::jsonb,
        'super-tenant', '2023-01-01 10:00:00', '2025-11-15 10:00:00', 'system', 'system');

-- =============================================================================
-- 20. REGULATIONS
-- =============================================================================
INSERT INTO "edyra-pilot".t_regulation (id, effective_from, effective_to, create_date, update_date,
                                        category, mode, scope_type, script_language, value_type,
                                        code, scope_ref, tenant, script_hash, key, description,
                                        input_type, output_type, status, created_by, updated_by)
VALUES (nextval('"edyra-pilot".regulation_sequence'), '2024-09-01', NULL, '2024-09-01 10:00:00', '2024-09-01 10:00:00',
        'GRADING', 'VALUE', 'TENANT', NULL, 'INTEGER',
        'REG-001', NULL, 'super-tenant', NULL, 'grading.passing-grade',
        'Note minimale de validation', NULL, NULL, 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".regulation_sequence'), '2024-09-01', NULL, '2024-09-01 10:00:00', '2024-09-01 10:00:00',
        'ATTENDANCE', 'VALUE', 'TENANT', NULL, 'INTEGER',
        'REG-002', NULL, 'super-tenant', NULL, 'attendance.max-absences',
        'Absences max par an', NULL, NULL, 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".regulation_sequence'), '2024-09-01', NULL, '2024-09-01 10:00:00', '2024-09-01 10:00:00',
        'ENROLLMENT', 'VALUE', 'TENANT', NULL, 'INTEGER',
        'REG-003', NULL, 'super-tenant', NULL, 'enrollment.max-class-size',
        'Effectif max par classe', NULL, NULL, 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".regulation_sequence'), '2024-09-01', NULL, '2024-09-01 10:00:00', '2024-09-01 10:00:00',
        'BUDGET', 'VALUE', 'TENANT', NULL, 'DECIMAL',
        'REG-004', NULL, 'super-tenant', NULL, 'budget.alert-threshold',
        'Seuil d''alerte budgétaire', NULL, NULL, 'ENABLED', 'system', 'system');

-- =============================================================================
-- 21. RETENTION POLICIES
-- =============================================================================
INSERT INTO "edyra-pilot".t_retention_policy (id, auto_purge, effective_date, retention_years, create_date, update_date,
                                              code, data_category, tenant, name, status, created_by, updated_by)
VALUES (nextval('"edyra-pilot".retention_policy_sequence'), true, '2020-01-01', 5, '2020-01-01 10:00:00',
        '2025-11-15 10:00:00', 'RET-001', 'STUDENT_RECORDS', 'super-tenant', 'Conservation dossiers élèves', 'ENABLED',
        'system', 'system'),
       (nextval('"edyra-pilot".retention_policy_sequence'), false, '2020-01-01', 10, '2020-01-01 10:00:00',
        '2025-11-15 10:00:00', 'RET-002', 'STAFF_RECORDS', 'super-tenant', 'Conservation dossiers personnel', 'ENABLED',
        'system', 'system'),
       (nextval('"edyra-pilot".retention_policy_sequence'), true, '2022-01-01', 3, '2022-01-01 10:00:00',
        '2025-11-15 10:00:00', 'RET-003', 'AUDIT_LOGS', 'super-tenant', 'Conservation journaux audit', 'ENABLED',
        'system', 'system'),
       (nextval('"edyra-pilot".retention_policy_sequence'), true, '2023-01-01', 7, '2023-01-01 10:00:00',
        '2025-11-15 10:00:00', 'RET-004', 'FINANCIAL', 'super-tenant', 'Conservation pièces comptables', 'ENABLED',
        'system', 'system');

-- =============================================================================
-- 22. COMPLIANCE
-- =============================================================================
INSERT INTO "edyra-pilot".t_compliance (id, assessment_date, next_assessment_date, create_date, update_date,
                                        status, code, tenant, responsible, name, description, created_by, updated_by)
VALUES (nextval('"edyra-pilot".compliance_sequence'), '2025-02-15', '2026-02-15', '2025-02-15 10:00:00',
        '2025-02-15 10:00:00', 'COMPLIANT', 'CMP-001', 'super-tenant', 'Mme Ben Salah', 'RGPD 2025', 'Conformité RGPD',
        'system', 'system'),
       (nextval('"edyra-pilot".compliance_sequence'), '2025-03-01', '2026-03-01', '2025-03-01 10:00:00',
        '2025-03-01 10:00:00', 'IN_PROGRESS', 'CMP-002', 'super-tenant', 'M. Khelifi', 'Conformité Éducation Nationale',
        'Respect des programmes', 'system', 'system'),
       (nextval('"edyra-pilot".compliance_sequence'), '2025-09-10', '2026-09-10', '2025-09-10 10:00:00',
        '2025-09-10 10:00:00', 'COMPLIANT', 'CMP-003', 'super-tenant', 'M. Zouari', 'Conformité hygiène et sécurité',
        'Contrôles HACCP et incendie', 'system', 'system'),
       (nextval('"edyra-pilot".compliance_sequence'), '2025-06-01', '2026-06-01', '2025-06-01 10:00:00',
        '2025-06-01 10:00:00', 'NON_COMPLIANT', 'CMP-004', 'super-tenant', 'M. Zouari', 'Conformité sécurité ERP',
        'Mise à jour plans évacuation', 'system', 'system');

-- =============================================================================
-- 23. RISK ASSESSMENTS
-- =============================================================================
INSERT INTO "edyra-pilot".t_risk_assessment (id, assessment_date, review_date, create_date, update_date,
                                             risk_level, status, category, tenant, responsible, name, description,
                                             created_by, updated_by)
VALUES (nextval('"edyra-pilot".risk_assessment_sequence'), '2025-01-15', '2026-01-15', '2025-01-15 10:00:00',
        '2025-01-15 10:00:00', 'MEDIUM', 'IN_PROGRESS', 'CYBERSECURITY', 'super-tenant', 'M. Ferchichi',
        'Sécurité informatique 2025', 'Risque de fuite via phishing', 'system', 'system'),
       (nextval('"edyra-pilot".risk_assessment_sequence'), '2025-09-01', '2026-09-01', '2025-09-01 10:00:00',
        '2025-09-01 10:00:00', 'LOW', 'CLOSED', 'SAFETY', 'super-tenant', 'M. Zouari', 'Sécurité incendie',
        'Contrôle extincteurs', 'system', 'system'),
       (nextval('"edyra-pilot".risk_assessment_sequence'), '2025-09-05', '2026-02-05', '2025-09-05 10:00:00',
        '2025-09-05 10:00:00', 'HIGH', 'IN_PROGRESS', 'HEALTH', 'super-tenant', 'Mme Bouhlel', 'Allergies alimentaires',
        'Gestion des PAI en cantine', 'system', 'system'),
       (nextval('"edyra-pilot".risk_assessment_sequence'), '2025-04-01', '2026-04-01', '2025-04-01 10:00:00',
        '2025-04-01 10:00:00', 'MEDIUM', 'OPEN', 'SAFETY', 'super-tenant', 'M. Zouari', 'État bâtiments',
        'Vétusté partielle bâtiment C', 'system', 'system');

-- =============================================================================
-- 24. INCIDENTS
-- =============================================================================
INSERT INTO "edyra-pilot".t_incident (id, reported_date, resolved_date, severity, create_date, update_date,
                                      status, code, tenant, assigned_to, reported_by, title, description,
                                      created_by, updated_by)
VALUES (nextval('"edyra-pilot".incident_sequence'), '2025-10-26 09:00:00', '2025-10-28 15:00:00', 'HIGH',
        '2025-10-26 09:00:00', '2025-10-28 15:00:00', 'RESOLVED', 'INC-001', 'super-tenant', 'M. Ferchichi',
        'Mme Martin', 'Phishing signalé', 'Email de phishing reçu par 3 enseignants', 'system', 'system'),
       (nextval('"edyra-pilot".incident_sequence'), '2025-11-04 10:30:00', '2025-11-04 11:30:00', 'LOW',
        '2025-11-04 10:30:00', '2025-11-04 11:30:00', 'RESOLVED', 'INC-002', 'super-tenant', 'Mme Bouhlel',
        'Mme Martin', 'Chute dans la cour', 'Entorse légère d''un élève', 'system', 'system'),
       (nextval('"edyra-pilot".incident_sequence'), '2025-11-11 14:00:00', NULL, 'MEDIUM', '2025-11-11 14:00:00',
        '2025-11-11 14:00:00', 'INVESTIGATING', 'INC-003', 'super-tenant', 'M. Zouari', 'M. Zouari', 'Dégât des eaux',
        'Fuite plomberie sous-sol bâtiment B', 'system', 'system'),
       (nextval('"edyra-pilot".incident_sequence'), '2025-11-09 16:00:00', '2025-11-10 11:00:00', 'LOW',
        '2025-11-09 16:00:00', '2025-11-10 11:00:00', 'RESOLVED', 'INC-004', 'super-tenant', 'Mme Dridi', 'M. Lefevre',
        'Conflit entre élèves', 'Altercation verbale CM1', 'system', 'system'),
       (nextval('"edyra-pilot".incident_sequence'), '2025-11-13 11:00:00', NULL, 'LOW', '2025-11-13 11:00:00',
        '2025-11-13 11:00:00', 'REPORTED', 'INC-005', 'super-tenant', NULL, 'M. Hamdi', 'Retard bus scolaire',
        'Retard du transport scolaire', 'system', 'system'),
       (nextval('"edyra-pilot".incident_sequence'), '2025-11-12 15:30:00', NULL, 'MEDIUM', '2025-11-12 15:30:00',
        '2025-11-12 15:30:00', 'REPORTED', 'INC-006', 'super-tenant', 'Mme Bouhlel', 'Mme Martin',
        'Intoxication alimentaire', 'Deux élèves avec maux de ventre', 'system', 'system'),
       (nextval('"edyra-pilot".incident_sequence'), '2025-10-15 08:00:00', '2025-10-15 09:00:00', 'LOW',
        '2025-10-15 08:00:00', '2025-10-15 09:00:00', 'CLOSED', 'INC-007', 'super-tenant', 'M. Zouari', 'M. Zouari',
        'Alarme incendie', 'Fausse alerte déclenchée', 'system', 'system'),
       (nextval('"edyra-pilot".incident_sequence'), '2025-09-20 10:00:00', '2025-09-22 12:00:00', 'MEDIUM',
        '2025-09-20 10:00:00', '2025-09-22 12:00:00', 'RESOLVED', 'INC-008', 'super-tenant', 'M. Ferchichi',
        'Mme Martin', 'Panne informatique', 'Coupure réseau dans bâtiment B', 'system', 'system');

-- =============================================================================
-- 25. KPIs
-- =============================================================================
INSERT INTO "edyra-pilot".t_kpi (id, alert_threshold, current_value, target_value, last_calculated,
                                 type, widget_type, create_date, update_date, calculation_frequency,
                                 category, unit, tenant, name, description, status, created_by, updated_by)
VALUES (nextval('"edyra-pilot".kpi_sequence'), 80.0, 88.5, 92.0, '2025-11-13 10:00:00', 'WARNING', 'GAUGE',
        '2023-06-01 10:00:00', '2025-11-13 10:00:00', 'MONTHLY', 'ACADEMIC', '%', 'super-tenant',
        'Taux de réussite global', 'Taux de réussite au niveau primaire', 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".kpi_sequence'), 8.0, 4.8, 4.0, '2025-11-14 10:00:00', 'WARNING', 'NUMBER',
        '2023-06-01 10:00:00', '2025-11-14 10:00:00', 'DAILY', 'ATTENDANCE', 'jours', 'super-tenant',
        'Taux d''absentéisme', 'Absentéisme moyen par élève', 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".kpi_sequence'), 65.0, 82.0, 85.0, '2025-11-12 10:00:00', 'OK', 'GAUGE',
        '2023-06-01 10:00:00', '2025-11-12 10:00:00', 'MONTHLY', 'SATISFACTION', '%', 'super-tenant',
        'Satisfaction familles', 'Satisfaction moyenne des familles', 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".kpi_sequence'), 7500.0, 6800.0, 6500.0, '2025-11-10 10:00:00', 'WARNING', 'NUMBER',
        '2023-06-01 10:00:00', '2025-11-10 10:00:00', 'QUARTERLY', 'FINANCIAL', '€', 'super-tenant', 'Budget par élève',
        'Coût moyen par élève', 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".kpi_sequence'), 90.0, 96.5, 98.0, '2025-11-14 10:00:00', 'OK', 'GAUGE',
        '2023-06-01 10:00:00', '2025-11-14 10:00:00', 'WEEKLY', 'SATISFACTION', '%', 'super-tenant',
        'Présence enseignants', 'Taux de présence des enseignants', 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".kpi_sequence'), 25.0, 25.0, 25.0, '2025-11-13 10:00:00', 'OK', 'NUMBER',
        '2023-06-01 10:00:00', '2025-11-13 10:00:00', 'MONTHLY', 'ACADEMIC', 'élèves', 'super-tenant',
        'Élèves par classe', 'Moyenne élèves par classe', 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".kpi_sequence'), 15.0, 8.0, 10.0, '2025-11-13 10:00:00', 'OK', 'NUMBER',
        '2023-06-01 10:00:00', '2025-11-13 10:00:00', 'MONTHLY', 'ACADEMIC', 'incidents', 'super-tenant',
        'Incidents mensuels', 'Incidents signalés par mois', 'ENABLED', 'system', 'system'),
       (nextval('"edyra-pilot".kpi_sequence'), 100.0, 92.5, 95.0, '2025-11-11 10:00:00', 'OK', 'GAUGE',
        '2023-06-01 10:00:00', '2025-11-11 10:00:00', 'WEEKLY', 'ATTENDANCE', '%', 'super-tenant',
        'Taux de présence élèves', 'Présence moyenne des élèves', 'ENABLED', 'system', 'system');

-- =============================================================================
-- 26. REPORTS + RECIPIENTS
-- =============================================================================
INSERT INTO "edyra-pilot".t_report (id, last_generated_at, create_date, update_date, format, type, code,
                                    tenant, last_generated_by, schedule, name, description, status,
                                    created_by, updated_by, parameters)
VALUES (nextval('"edyra-pilot".report_sequence'), '2025-10-18 10:00:00', '2023-06-01 10:00:00', '2025-10-18 10:00:00',
        'PDF', 'ACADEMIC', 'RPT-001', 'super-tenant', 'admin', 'MONTHLY', 'Bilan académique P1',
        'Résultats du premier bimestre', 'ENABLED', 'system', 'system', '{}'::jsonb),
       (nextval('"edyra-pilot".report_sequence'), NULL, '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'XLSX', 'FINANCE',
        'RPT-002', 'super-tenant', NULL, 'YEARLY', 'Rapport financier 2025', 'Exécution budgétaire annuelle', 'ENABLED',
        'system', 'system', '{}'::jsonb),
       (nextval('"edyra-pilot".report_sequence'), NULL, '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'PDF',
        'ATTENDANCE', 'RPT-003', 'super-tenant', NULL, 'WEEKLY', 'Rapport fréquentation',
        'Taux de présence hebdomadaire', 'ENABLED', 'system', 'system', '{}'::jsonb),
       (nextval('"edyra-pilot".report_sequence'), NULL, '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'PDF',
        'PERFORMANCE', 'RPT-004', 'super-tenant', NULL, 'QUARTERLY', 'Performance enseignants',
        'Analyse des performances pédagogiques', 'ENABLED', 'system', 'system', '{}'::jsonb),
       (nextval('"edyra-pilot".report_sequence'), NULL, '2023-06-01 10:00:00', '2023-06-01 10:00:00', 'PDF',
        'COMPLIANCE', 'RPT-005', 'super-tenant', NULL, 'MONTHLY', 'Incidents sécurité', 'Récapitulatif des incidents',
        'DISABLED', 'system', 'system', '{}'::jsonb);

INSERT INTO "edyra-pilot".t_report_recipients (report, recipient)
SELECT r.id, v.email
FROM "edyra-pilot".t_report r
         CROSS JOIN LATERAL (VALUES ('direction@jules-ferry.fr'), ('adjoint@jules-ferry.fr')) AS v(email);

-- =============================================================================
-- 27. PROJECTS + MILESTONES
-- =============================================================================
INSERT INTO "edyra-pilot".t_project (id, budget, end_date, progress, start_date, create_date, update_date,
                                     status, code, tenant, responsible, name, description, created_by, updated_by)
VALUES (nextval('"edyra-pilot".project_sequence'), 28000, '2026-06-30', 55, '2025-09-01', '2025-06-01 10:00:00',
        '2025-11-15 10:00:00', 'IN_PROGRESS', 'PRJ-001', 'super-tenant', 'Mme Ben Salah', 'Rénovation bibliothèque',
        'Modernisation de la bibliothèque', 'system', 'system'),
       (nextval('"edyra-pilot".project_sequence'), 22000, '2026-12-20', 10, '2026-01-10', '2025-11-15 10:00:00',
        '2025-11-15 10:00:00', 'PLANNED', 'PRJ-002', 'super-tenant', 'M. Khelifi', 'Équipement numérique',
        'Déploiement de tablettes', 'system', 'system'),
       (nextval('"edyra-pilot".project_sequence'), 4500, '2025-11-30', 100, '2025-04-01', '2025-03-01 10:00:00',
        '2025-11-15 10:00:00', 'COMPLETED', 'PRJ-003', 'super-tenant', 'Mme Dridi', 'Jardin pédagogique',
        'Création d''un potager', 'system', 'system'),
       (nextval('"edyra-pilot".project_sequence'), 8000, '2026-12-31', 0, '2026-01-01', '2025-11-15 10:00:00',
        '2025-11-15 10:00:00', 'PLANNED', 'PRJ-004', 'super-tenant', 'Mme Ben Salah', 'Cantine circuit court',
        'Approvisionnement local', 'system', 'system'),
       (nextval('"edyra-pilot".project_sequence'), 45000, '2028-12-20', 0, '2027-01-10', '2025-11-15 10:00:00',
        '2025-11-15 10:00:00', 'PLANNED', 'PRJ-005', 'super-tenant', 'M. Ferchichi', 'Plan numérique 2027',
        'Renouvellement parc informatique', 'system', 'system');

INSERT INTO "edyra-pilot".t_milestone (id, completed, due_date, create_date, update_date, tenant, name,
                                       description, project, created_by, updated_by)
VALUES (nextval('"edyra-pilot".milestone_sequence'), true, '2025-10-15', '2025-09-01 10:00:00', '2025-10-15 10:00:00',
        'super-tenant', 'Étude technique', 'Plans validés', 'PRJ-001', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), false, '2025-12-10', '2025-09-01 10:00:00', '2025-11-15 10:00:00',
        'super-tenant', 'Achat mobilier', 'Commande à passer', 'PRJ-001', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), false, '2026-03-15', '2025-09-01 10:00:00', '2025-09-01 10:00:00',
        'super-tenant', 'Travaux', 'Démarrage en janvier', 'PRJ-001', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), false, '2026-06-20', '2025-09-01 10:00:00', '2025-09-01 10:00:00',
        'super-tenant', 'Réception', 'Inspection finale', 'PRJ-001', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), false, '2026-02-15', '2025-11-15 10:00:00', '2025-11-15 10:00:00',
        'super-tenant', 'Achat matériel', 'Budget validé', 'PRJ-002', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), false, '2026-04-01', '2025-11-15 10:00:00', '2025-11-15 10:00:00',
        'super-tenant', 'Formation', '2 sessions', 'PRJ-002', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), false, '2026-09-01', '2025-11-15 10:00:00', '2025-11-15 10:00:00',
        'super-tenant', 'Déploiement', 'Toutes les classes', 'PRJ-002', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), true, '2025-05-01', '2025-03-01 10:00:00', '2025-05-01 10:00:00',
        'super-tenant', 'Préparation terrain', 'Terrain retourné', 'PRJ-003', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), true, '2025-06-15', '2025-03-01 10:00:00', '2025-06-15 10:00:00',
        'super-tenant', 'Plantations', 'Légumes plantés', 'PRJ-003', 'system', 'system'),
       (nextval('"edyra-pilot".milestone_sequence'), true, '2025-10-01', '2025-03-01 10:00:00', '2025-10-01 10:00:00',
        'super-tenant', 'Récolte', 'Exposition aux parents', 'PRJ-003', 'system', 'system');

-- =============================================================================
-- 28. BUDGETS + LINES + ALLOCATIONS + LINKED FILES
-- =============================================================================
INSERT INTO "edyra-pilot".t_budget (id, actual_amount, budget_year, currency, end_date, planned_amount, start_date,
                                    approved_at, approved_by, department, create_date, update_date, responsible,
                                    status, submitted_at, submitted_by, code, account, category, tenant, name,
                                    description, rejection_reason, notes, project, created_by, updated_by)
VALUES (nextval('"edyra-pilot".budget_sequence'), 0, 2025, 'EUR', '2025-12-31', 0, '2025-01-01', NULL, NULL, NULL,
        '2025-01-01 10:00:00', '2025-01-01 10:00:00', 4, 'ACTIVE', '2025-01-01 10:00:00', 1, 'BUD-001', NULL,
        'OPERATING', 'super-tenant', 'Budget fonctionnement 2025', 'Budget global de fonctionnement', NULL,
        'Budget principal', NULL, 'system', 'system'),
       (nextval('"edyra-pilot".budget_sequence'), 0, 2025, 'EUR', '2025-12-31', 0, '2025-01-01', NULL, NULL, NULL,
        '2025-01-01 10:00:00', '2025-01-01 10:00:00', 4, 'ACTIVE', '2025-01-01 10:00:00', 1, 'BUD-002', NULL, 'PROJECT',
        'super-tenant', 'Budget pédagogique 2025', 'Sorties et projets pédagogiques', NULL, 'Sorties', 'PRJ-003',
        'system', 'system'),
       (nextval('"edyra-pilot".budget_sequence'), 0, 2026, 'EUR', '2026-12-31', 0, '2026-01-01', NULL, NULL, NULL,
        '2025-11-15 10:00:00', '2025-11-15 10:00:00', 4, 'DRAFT', '2025-11-15 10:00:00', 1, 'BUD-003', NULL,
        'OPERATING', 'super-tenant', 'Budget prévisionnel 2026', 'Budget en préparation', NULL, 'En préparation', NULL,
        'system', 'system'),
       (nextval('"edyra-pilot".budget_sequence'), 0, 2024, 'EUR', '2024-12-31', 0, '2024-01-01', '2024-01-15 10:00:00',
        1, NULL, '2024-01-01 10:00:00', '2024-12-31 10:00:00', 4, 'CLOSED', '2024-01-01 10:00:00', 1, 'BUD-004', NULL,
        'OPERATING', 'super-tenant', 'Budget fonctionnement 2024', 'Budget clôturé', NULL, 'Clôturé', NULL, 'system',
        'system'),
       (nextval('"edyra-pilot".budget_sequence'), 0, 2027, 'EUR', '2027-12-31', 0, '2027-01-01', NULL, NULL, NULL,
        '2025-11-15 10:00:00', '2025-11-15 10:00:00', 4, 'DRAFT', '2025-11-15 10:00:00', 1, 'BUD-005', NULL,
        'OPERATING', 'super-tenant', 'Budget prévisionnel 2027', 'Budget en préparation', NULL, 'En préparation',
        'PRJ-005', 'system', 'system');

INSERT INTO "edyra-pilot".t_budget_line_item (id, actual_amount, currency, due_date, incurred_date, payment_date,
                                              planned_amount, position, type, assigned_to, create_date, update_date,
                                              resource, budget, category, code, tenant, name, notes, created_by,
                                              updated_by)
SELECT nextval('"edyra-pilot".budget_line_item_sequence'),
       CASE WHEN b.budget_year >= 2025 THEN (v.planned * 0.5) ELSE v.planned END,
       'EUR',
       make_date(b.budget_year, 12, 31),
       NULL,
       NULL,
       v.planned,
       v.pos,
       v.line_type,
       NULL,
       b.create_date,
       b.update_date,
       NULL,
       b.code,
       v.cat,
       'BLI-' || b.code || '-' || v.pos,
       'super-tenant',
       v.name,
       NULL,
       'system',
       'system'
FROM "edyra-pilot".t_budget b
         CROSS JOIN LATERAL (VALUES ('SALARY', 'Salaires enseignants', 900000.0::numeric, 1, 'EXPENSE'),
                                    ('SALARY', 'Salaires administratifs', 180000.0, 2, 'EXPENSE'),
                                    ('EQUIPMENT', 'Matériel pédagogique', 35000.0, 3, 'EXPENSE'),
                                    ('UTILITIES', 'Électricité / chauffage', 28000.0, 4, 'EXPENSE'),
                                    ('SUPPLIES', 'Fournitures scolaires', 15000.0, 5, 'EXPENSE'),
                                    ('SUBSIDY_INCOME', 'Subventions État', 180000.0, 6,
                                     'REVENUE') ) AS v(cat, name, planned, pos, line_type);

DO
$$
DECLARE
b RECORD;
    new_id
bigint;
    allocs
jsonb := '[
      {"type":"CLASS",   "amount":20000.0, "pct":8.00,  "target":1},
      {"type":"CLASS",   "amount":25000.0, "pct":10.00, "target":2},
      {"type":"STUDENT", "amount":8000.0,  "pct":3.20,  "target":1}
    ]'::jsonb;
    it
jsonb;
BEGIN
FOR b IN
SELECT *
FROM "edyra-pilot".t_budget
WHERE status IN ('ACTIVE', 'DRAFT')
ORDER BY id LOOP
        FOR it IN
SELECT *
FROM jsonb_array_elements(allocs) LOOP new_id := nextval('"edyra-pilot".budget_allocation_sequence');

INSERT INTO "edyra-pilot".t_budget_allocation (id, allocated_amount, allocated_at, percentage, allocation_type,
                                               create_date, update_date, target, budget, code,
                                               tenant, created_by, updated_by)
VALUES (new_id,
        (it ->>'amount'):: numeric,
        make_date(b.budget_year, 1, 15),
        (it ->>'pct'):: numeric,
        it ->>'type',
        b.create_date, b.update_date,
        (it ->>'target')::bigint,
        b.code,
        'BAL-' || lpad(new_id::text, 3, '0'),
        'super-tenant', 'system', 'system');
END LOOP;
END LOOP;
END $$;

INSERT INTO "edyra-pilot".t_budget_linked_file (id, crc_16, crc_32, extension, size, version, create_date, update_date,
                                                code, type, file_name, original_name, category, mimetype, path,
                                                tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".budget_multi_file_sequence'),
       1111,
       2222,
       'pdf',
       2048,
       1,
       b.create_date,
       b.update_date,
       'BLF-' || lpad(b.id::text, 3, '0'),
       'BUDGET',
       'Budget_' || b.code || '.pdf',
       'Budget_' || b.code || '.pdf',
       'FINANCE',
       'application/pdf',
       '/mock/budget/' || b.code,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_budget b;

INSERT INTO "edyra-pilot".t_budget_line_linked_file (id, crc_16, crc_32, extension, size, version, create_date,
                                                     update_date,
                                                     code, type, file_name, original_name, category, mimetype, path,
                                                     tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".budget_line_multi_file_sequence'),
       3333,
       4444,
       'pdf',
       2048,
       1,
       bli.create_date,
       bli.update_date,
       'BLL-' || lpad(bli.id::text, 3, '0'),
       'LINE',
       'Facture_' || bli.code || '.pdf',
       'Facture_' || bli.code || '.pdf',
       'FINANCE',
       'application/pdf',
       '/mock/budget-line/' || bli.code,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_budget_line_item bli;

INSERT INTO "edyra-pilot".t_budget_allocation_linked_file (id, crc_16, crc_32, extension, size, version, create_date,
                                                           update_date,
                                                           code, type, file_name, original_name, category, mimetype,
                                                           path,
                                                           tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".budgetallocation_multi_file_sequence'),
       5555,
       6666,
       'pdf',
       2048,
       1,
       ba.create_date,
       ba.update_date,
       'BAL-' || lpad(ba.id::text, 3, '0'),
       'ALLOC',
       'Alloc_' || ba.code || '.pdf',
       'Alloc_' || ba.code || '.pdf',
       'FINANCE',
       'application/pdf',
       '/mock/budget-allocation/' || ba.code,
       'super-tenant',
       'system',
       'system'
FROM "edyra-pilot".t_budget_allocation ba;

-- =============================================================================
-- 29. RESOURCES  (26 columns — id, …, sub_category, name, description, notes,
--                 created_by, updated_by)
-- =============================================================================
INSERT INTO "edyra-pilot".t_resource (id, acquisition_date, currency, lifetime_years, purchase_cost, quantity,
                                      assigned_to, create_date, update_date, responsible, room, school_class,
                                      service, supplier, status, code, unit, category, tenant, serial_number,
                                      sub_category, name, description, notes, created_by, updated_by)
VALUES (nextval('"edyra-pilot".resource_sequence'), '2024-01-15', 'EUR', 3, 1350.00, 1, NULL, '2024-01-15 10:00:00',
        '2025-11-15 10:00:00', 2, NULL, NULL, NULL, NULL, 'ASSIGNED', 'ORD-001', 'unité', 'INFORMATIQUE',
        'super-tenant', 'DL-2024-001', 'Ordinateur portable', 'Dell Latitude 7430', NULL, NULL, 'system', 'system'),
       (nextval('"edyra-pilot".resource_sequence'), '2024-09-01', 'EUR', 5, 2400.00, 1, NULL, '2024-09-01 10:00:00',
        '2024-09-01 10:00:00', 2, NULL, NULL, NULL, NULL, 'AVAILABLE', 'TAB-001', 'unité', 'EQUIPEMENT_PEDAGOGIQUE',
        'super-tenant', 'PR-2024-001', 'Tableau interactif', 'Promethean 65"', NULL, NULL, 'system', 'system'),
       (nextval('"edyra-pilot".resource_sequence'), '2023-08-20', 'EUR', 5, 890.00, 2, NULL, '2023-08-20 10:00:00',
        '2023-08-20 10:00:00', 2, NULL, NULL, NULL, NULL, 'AVAILABLE', 'VPR-001', 'unité', 'EQUIPEMENT_PEDAGOGIQUE',
        'super-tenant', 'EP-2023-045', 'Vidéoprojecteur', 'Epson EB-2250U', NULL, NULL, 'system', 'system'),
       (nextval('"edyra-pilot".resource_sequence'), '2024-10-01', 'EUR', 4, 8900.00, 30, NULL, '2024-10-01 10:00:00',
        '2024-10-01 10:00:00', 5, NULL, NULL, NULL, NULL, 'ASSIGNED', 'TABL-030', 'lot', 'INFORMATIQUE', 'super-tenant',
        'IP-2024-LOT', 'Tablettes', 'Lot de 30 iPad', NULL, NULL, 'system', 'system'),
       (nextval('"edyra-pilot".resource_sequence'), '2022-06-10', 'EUR', 8, 3200.00, 1, NULL, '2022-06-10 10:00:00',
        '2022-06-10 10:00:00', 5, NULL, NULL, NULL, NULL, 'MAINTENANCE', 'SERV-001', 'unité', 'INFORMATIQUE',
        'super-tenant', 'SRV-2022-001', 'Serveur pédagogique', 'Dell PowerEdge', NULL, NULL, 'system', 'system'),
       (nextval('"edyra-pilot".resource_sequence'), '2020-09-01', 'EUR', 10, 1500.00, 1, NULL, '2020-09-01 10:00:00',
        '2020-09-01 10:00:00', 11, NULL, NULL, NULL, NULL, 'AVAILABLE', 'PIANO-01', 'unité', 'AUDIOVISUEL',
        'super-tenant', 'YN-2020-01', 'Piano numérique', 'Yamaha P-125', NULL, NULL, 'system', 'system'),
       (nextval('"edyra-pilot".resource_sequence'), '2019-09-01', 'EUR', 10, 4500.00, 1, NULL, '2019-09-01 10:00:00',
        '2019-09-01 10:00:00', 11, NULL, NULL, NULL, NULL, 'AVAILABLE', 'TAPIS-01', 'unité', 'MATERIEL_PEDAGOGIQUE',
        'super-tenant', 'TAP-2019-001', 'Tapis gymnastique', 'Tapis 12m', NULL, NULL, 'system', 'system'),
       (nextval('"edyra-pilot".resource_sequence'), '2023-09-01', 'EUR', 5, 350.00, 1, NULL, '2023-09-01 10:00:00',
        '2023-09-01 10:00:00', 12, NULL, NULL, NULL, NULL, 'AVAILABLE', 'CANT-01', 'unité', 'RESTAURATION',
        'super-tenant', 'CF-2023-001', 'Chambre froide', 'Chambre froide pro', NULL, NULL, 'system', 'system');

-- =============================================================================
-- 30. MESSAGES
-- =============================================================================
INSERT INTO "edyra-pilot".t_message (id, read_count, total_recipients, priority, expiry_date, send_date, status,
                                     create_date, update_date, type, tenant, sender, title, created_by, updated_by,
                                     content)
VALUES (nextval('"edyra-pilot".message_sequence'), 180, 600, 'HIGH', '2025-12-15 10:00:00', '2025-11-10 10:00:00',
        'SENT', '2025-11-10 10:00:00', '2025-11-10 10:00:00', 'ANNOUNCEMENT', 'super-tenant', 'Direction',
        'Réunion parents-professeurs', 'system', 'system',
        lo_from_bytea(0, 'Réunion annuelle le 15 mars à 18h.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 420, 600, 'MEDIUM', '2025-12-05 10:00:00', '2025-11-12 10:00:00',
        'SENT', '2025-11-12 10:00:00', '2025-11-12 10:00:00', 'ALERT', 'super-tenant', 'Vie scolaire',
        'Fermeture exceptionnelle', 'system', 'system', lo_from_bytea(0, 'École fermée le 2 mai.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 300, 600, 'MEDIUM', '2025-12-01 10:00:00', '2025-11-13 10:00:00',
        'SENT', '2025-11-13 10:00:00', '2025-11-13 10:00:00', 'INFO', 'super-tenant', 'Infirmerie',
        'Campagne de vaccination', 'system', 'system', lo_from_bytea(0, 'Vaccination le 20 novembre.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 480, 600, 'MEDIUM', '2025-12-31 10:00:00', '2025-11-07 10:00:00',
        'SENT', '2025-11-07 10:00:00', '2025-11-07 10:00:00', 'INFO', 'super-tenant', 'Direction',
        'Bulletins 1er bimestre', 'system', 'system', lo_from_bytea(0, 'Bulletins disponibles.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 22, 150, 'HIGH', '2025-12-20 10:00:00', '2025-11-14 04:00:00',
        'SENT', '2025-11-14 04:00:00', '2025-11-14 04:00:00', 'ALERT', 'super-tenant', 'Vie scolaire',
        'Rappel sortie musée', 'system', 'system', lo_from_bytea(0, 'Autorisation signée requise.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 0, 600, 'MEDIUM', '2025-12-15 10:00:00', '2025-11-15 04:00:00',
        'DRAFT', '2025-11-15 04:00:00', '2025-11-15 04:00:00', 'INFO', 'super-tenant', 'Vie scolaire',
        'Sortie au musée', 'system', 'system', lo_from_bytea(0, 'Sortie pédagogique CM2.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 0, 50, 'HIGH', '2025-11-20 10:00:00', '2025-11-15 08:00:00', 'DRAFT',
        '2025-11-15 08:00:00', '2025-11-15 08:00:00', 'ALERT', 'super-tenant', 'Direction', 'Alerte météo', 'system',
        'system', lo_from_bytea(0, 'Alerte orange vent.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 590, 600, 'LOW', '2026-01-15 10:00:00', '2024-12-20 10:00:00',
        'ARCHIVED', '2024-12-20 10:00:00', '2024-12-20 10:00:00', 'INFO', 'super-tenant', 'Direction',
        'Vœux fin d''année 2024', 'system', 'system', lo_from_bytea(0, 'Bonne fin d''année.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 45, 36, 'MEDIUM', '2025-12-31 10:00:00', '2025-11-05 10:00:00',
        'SENT', '2025-11-05 10:00:00', '2025-11-05 10:00:00', 'ANNOUNCEMENT', 'super-tenant', 'Direction',
        'Conseils de classe 2e trimestre', 'system', 'system',
        lo_from_bytea(0, 'Conseils la semaine du 10 mars.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 200, 600, 'LOW', '2025-12-15 10:00:00', '2025-11-14 10:00:00',
        'SENT', '2025-11-14 10:00:00', '2025-11-14 10:00:00', 'INFO', 'super-tenant', 'Vie scolaire', 'Photo de classe',
        'system', 'system', lo_from_bytea(0, 'Photo le 5 décembre.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 350, 650, 'LOW', '2025-12-31 10:00:00', '2025-11-13 04:00:00',
        'SENT', '2025-11-13 04:00:00', '2025-11-13 04:00:00', 'INFO', 'super-tenant', 'Restauration',
        'Menu cantine semaine 47', 'system', 'system', lo_from_bytea(0, 'Menu disponible en ligne.'::bytea)),
       (nextval('"edyra-pilot".message_sequence'), 590, 650, 'HIGH', '2025-12-31 10:00:00', '2025-11-11 10:00:00',
        'SENT', '2025-11-11 10:00:00', '2025-11-11 10:00:00', 'ALERT', 'super-tenant', 'Direction',
        'Grève — service minimum', 'system', 'system', lo_from_bytea(0, 'Service minimum assuré.'::bytea));

INSERT INTO "edyra-pilot".t_message_target_profiles (message, target_profile)
SELECT m.id, v.p
FROM "edyra-pilot".t_message m
         CROSS JOIN LATERAL (VALUES ('FAMILY'), ('TEACHER'), ('STAFF')) AS v(p)
WHERE m.id % 2 = 1;

INSERT INTO "edyra-pilot".t_message_target_levels (message, target_level)
SELECT m.id, v.l
FROM "edyra-pilot".t_message m
         CROSS JOIN LATERAL (VALUES ('CP'), ('CM1')) AS v(l)
WHERE m.id % 3 = 0;

INSERT INTO "edyra-pilot".t_message_target_classes (message, target_class)
SELECT m.id, v.c
FROM "edyra-pilot".t_message m
         CROSS JOIN LATERAL (VALUES ('CP-A-2023'), ('CM1-A-2026')) AS v(c)
WHERE m.id % 5 = 0;

INSERT INTO "edyra-pilot".t_message_attachments (message, attachment_url)
SELECT m.id, '/mock/messages/' || m.id || '/attachment.pdf'
FROM "edyra-pilot".t_message m
WHERE m.id % 4 = 0;

INSERT INTO "edyra-pilot".t_receipt (id, read, message, read_date, create_date, update_date, recipient_profile,
                                     tenant, recipient_name, created_by, updated_by)
SELECT nextval('"edyra-pilot".receipt_sequence'),
       (gs % 3 = 0),
       m.id,
       CASE WHEN gs % 3 = 0 THEN m.send_date + INTERVAL '1 day' ELSE NULL END, m.send_date, m.send_date, (ARRAY['FAMILY', 'TEACHER', 'STAFF'])[(gs % 3) + 1], 'super-tenant', 'Destinataire ' || gs, 'system', 'system'
FROM "edyra-pilot".t_message m CROSS JOIN generate_series(1, 5) gs
WHERE m.id <= 6;

-- =============================================================================
-- 31. SURVEYS + QUESTIONS + OPTIONS + ANSWERS
-- =============================================================================
INSERT INTO "edyra-pilot".t_survey (id, total_responses, end_date, start_date, status, create_date, update_date,
                                    code, tenant, title, description, created_by, updated_by)
VALUES (nextval('"edyra-pilot".survey_sequence'), 24, '2025-12-05 10:00:00', '2025-11-05 10:00:00', 'ACTIVE',
        '2025-11-05 10:00:00', '2025-11-05 10:00:00', 'SRV-001', 'super-tenant', 'Climat scolaire 2025-2026',
        'Enquête annuelle', 'system', 'system'),
       (nextval('"edyra-pilot".survey_sequence'), 40, '2025-11-05 10:00:00', '2025-09-15 10:00:00', 'CLOSED',
        '2025-09-15 10:00:00', '2025-11-05 10:00:00', 'SRV-002', 'super-tenant', 'Satisfaction des familles',
        'Recueil avis familles', 'system', 'system'),
       (nextval('"edyra-pilot".survey_sequence'), 50, '2025-01-15 10:00:00', '2024-12-01 10:00:00', 'CLOSED',
        '2024-12-01 10:00:00', '2025-01-15 10:00:00', 'SRV-003', 'super-tenant', 'Satisfaction cantine 2024-2025',
        'Retour restauration', 'system', 'system'),
       (nextval('"edyra-pilot".survey_sequence'), 18, '2025-12-01 10:00:00', '2025-11-10 10:00:00', 'ACTIVE',
        '2025-11-10 10:00:00', '2025-11-10 10:00:00', 'SRV-004', 'super-tenant', 'Bien-être au travail (enseignants)',
        'Qualité de vie au travail', 'system', 'system'),
       (nextval('"edyra-pilot".survey_sequence'), 0, '2026-01-15 10:00:00', '2025-12-15 10:00:00', 'DRAFT',
        '2025-11-15 10:00:00', '2025-11-15 10:00:00', 'SRV-005', 'super-tenant', 'Préparation rentrée 2026',
        'Consultation des familles', 'system', 'system');

INSERT INTO "edyra-pilot".t_survey_target_profiles (survey, target_profile)
SELECT s.id, v.p
FROM "edyra-pilot".t_survey s
         CROSS JOIN LATERAL (VALUES ('FAMILY'), ('TEACHER')) AS v(p);

INSERT INTO "edyra-pilot".t_question (id, required, type, create_date, update_date, tenant, text, survey,
                                      created_by, updated_by)
VALUES (nextval('"edyra-pilot".question_sequence'), true, 'RATING', '2025-11-05 10:00:00', '2025-11-05 10:00:00',
        'super-tenant', 'Notez la qualité des relations entre élèves.', 'SRV-001', 'system', 'system'),
       (nextval('"edyra-pilot".question_sequence'), true, 'RATING', '2025-11-05 10:00:00', '2025-11-05 10:00:00',
        'super-tenant', 'Notez la qualité des relations élèves-enseignants.', 'SRV-001', 'system', 'system'),
       (nextval('"edyra-pilot".question_sequence'), false, 'TEXT', '2025-11-05 10:00:00', '2025-11-05 10:00:00',
        'super-tenant', 'Que pensez-vous des installations sportives ?', 'SRV-001', 'system', 'system'),
       (nextval('"edyra-pilot".question_sequence'), true, 'CHOICE', '2025-11-05 10:00:00', '2025-11-05 10:00:00',
        'super-tenant', 'Quel est le principal point à améliorer ?', 'SRV-001', 'system', 'system'),
       (nextval('"edyra-pilot".question_sequence'), true, 'RATING', '2025-09-15 10:00:00', '2025-09-15 10:00:00',
        'super-tenant', 'Êtes-vous satisfait de la communication ?', 'SRV-002', 'system', 'system'),
       (nextval('"edyra-pilot".question_sequence'), true, 'CHOICE', '2025-09-15 10:00:00', '2025-09-15 10:00:00',
        'super-tenant', 'Quel service devrait être amélioré ?', 'SRV-002', 'system', 'system'),
       (nextval('"edyra-pilot".question_sequence'), true, 'RATING', '2024-12-01 10:00:00', '2024-12-01 10:00:00',
        'super-tenant', 'Notez la qualité des repas.', 'SRV-003', 'system', 'system'),
       (nextval('"edyra-pilot".question_sequence'), true, 'RATING', '2025-11-10 10:00:00', '2025-11-10 10:00:00',
        'super-tenant', 'Notez votre charge de travail.', 'SRV-004', 'system', 'system');

INSERT INTO "edyra-pilot".t_question_options (surveyQuestion, option)
SELECT q.id, v.opt
FROM "edyra-pilot".t_question q
         CROSS JOIN LATERAL (VALUES ('Relations'), ('Infrastructures'), ('Communication')) AS v(opt)
WHERE q.text LIKE '%principal point%';

INSERT INTO "edyra-pilot".t_question_options (surveyQuestion, option)
SELECT q.id, v.opt
FROM "edyra-pilot".t_question q
         CROSS JOIN LATERAL (VALUES ('Restauration'), ('Accueil'), ('Infirmerie')) AS v(opt)
WHERE q.text LIKE '%service devrait%';

INSERT INTO "edyra-pilot".t_answer (id, submitted_at, create_date, update_date, respondent_profile, respondent,
                                    tenant, surveyQuestion, value, created_by, updated_by)
SELECT nextval('"edyra-pilot".answer_sequence'),
       '2025-11-10 10:00:00',
       '2025-11-10 10:00:00',
       '2025-11-10 10:00:00',
       (ARRAY['FAMILY', 'TEACHER', 'STAFF'])[(gs % 3) + 1],
    'Anonymous', 'super-tenant', q.id,
    lo_from_bytea(0, ((1 + (gs % 5))::text)::bytea),
    'system', 'system'
FROM "edyra-pilot".t_question q CROSS JOIN generate_series(1, 20) gs
WHERE q.type = 'RATING';

INSERT INTO "edyra-pilot".t_answer (id, submitted_at, create_date, update_date, respondent_profile, respondent,
                                    tenant, surveyQuestion, value, created_by, updated_by)
SELECT nextval('"edyra-pilot".answer_sequence'),
       '2025-11-10 10:00:00',
       '2025-11-10 10:00:00',
       '2025-11-10 10:00:00',
       'FAMILY',
       'Anonymous',
       'super-tenant',
       q.id,
       lo_from_bytea(0, 'Bonnes installations, gymnase parfois occupé.'::bytea),
       'system',
       'system'
FROM "edyra-pilot".t_question q
WHERE q.type = 'TEXT';

-- =============================================================================
-- 32. CALENDAR EVENTS
-- =============================================================================
INSERT INTO "edyra-pilot".t_calendar_event (id, all_day, color, end_time, start_time, create_date, update_date,
                                            status, category, tenant, owner, title, description, location,
                                            created_by, updated_by)
VALUES (nextval('"edyra-pilot".calendar_event_sequence'), false, '#2E7D32', '2025-11-14 18:30:00',
        '2025-11-14 17:00:00', '2025-11-01 10:00:00', '2025-11-14 10:00:00', 'SCHEDULED', 'MEETING', 'super-tenant',
        'Direction', 'Conseil des maîtres', 'Réunion hebdomadaire', 'Salle des maîtres', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#C2185B', '2025-11-15 10:00:00',
        '2025-11-15 08:30:00', '2025-11-01 10:00:00', '2025-11-15 10:00:00', 'SCHEDULED', 'EXAM', 'super-tenant',
        'Direction', 'Évaluation P2 — Maths CM2', 'Épreuve du bimestre', 'Salle CM2-A', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#1976D2', '2025-11-16 19:00:00',
        '2025-11-16 17:30:00', '2025-11-01 10:00:00', '2025-11-16 10:00:00', 'SCHEDULED', 'MEETING', 'super-tenant',
        'Direction', 'Conseil de classe CP-A', 'Bilan du bimestre', 'Salle des maîtres', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#37474F', '2025-11-17 20:00:00',
        '2025-11-17 18:00:00', '2025-11-01 10:00:00', '2025-11-17 10:00:00', 'SCHEDULED', 'MEETING', 'super-tenant',
        'Direction', 'Conseil d''école', 'Conseil du trimestre', 'Salle des maîtres', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#6A1B9A', '2025-11-18 19:30:00',
        '2025-11-18 18:00:00', '2025-11-01 10:00:00', '2025-11-18 10:00:00', 'SCHEDULED', 'PARENT_MEETING',
        'super-tenant', 'Vie scolaire', 'Réunion parents CP', 'Réunion information', 'Salle CP-A', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#0288D1', '2025-11-20 11:30:00',
        '2025-11-20 09:30:00', '2025-11-01 10:00:00', '2025-11-20 10:00:00', 'SCHEDULED', 'SCHOOL_EVENT',
        'super-tenant', 'Direction', 'Piscine natation CM1', 'Séance natation', 'Piscine municipale', 'system',
        'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#D32F2F', '2025-12-20 20:00:00',
        '2025-12-20 18:30:00', '2025-11-01 10:00:00', '2025-12-20 10:00:00', 'SCHEDULED', 'SCHOOL_EVENT',
        'super-tenant', 'Direction', 'Concert de Noël', 'Concert des élèves', 'Gymnase', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#F9A825', '2025-11-22 14:00:00',
        '2025-11-22 09:00:00', '2025-11-01 10:00:00', '2025-11-22 10:00:00', 'SCHEDULED', 'SCHOOL_EVENT',
        'super-tenant', 'Vie scolaire', 'Sortie musée Aquitaine', 'Sortie pédagogique CM1', 'Musée d''Aquitaine',
        'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), true, '#9E9E9E', '2025-12-06 00:00:00', '2025-12-06 00:00:00',
        '2025-11-01 10:00:00', '2025-12-06 10:00:00', 'SCHEDULED', 'MEETING', 'super-tenant', 'Direction',
        'Vacances scolaires', 'Début des congés', '—', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#43A047', '2025-11-29 17:00:00',
        '2025-11-29 13:30:00', '2025-11-01 10:00:00', '2025-11-29 10:00:00', 'SCHEDULED', 'SCHOOL_EVENT',
        'super-tenant', 'Vie scolaire', 'Tournoi handball', 'Tournoi inter-classes', 'Gymnase', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#7E57C2', '2025-12-02 16:00:00',
        '2025-12-02 14:00:00', '2025-11-01 10:00:00', '2025-12-02 10:00:00', 'SCHEDULED', 'SCHOOL_EVENT',
        'super-tenant', 'Vie scolaire', 'Cinéma CE2', 'Film documentaire', 'Cinéma Utopia', 'system', 'system'),
       (nextval('"edyra-pilot".calendar_event_sequence'), false, '#6A1B9A', '2025-12-03 09:30:00',
        '2025-12-03 08:30:00', '2025-11-01 10:00:00', '2025-12-03 10:00:00', 'SCHEDULED', 'PARENT_MEETING',
        'super-tenant', 'Vie scolaire', 'Café des parents', 'Rencontre informelle', 'Hall principal', 'system',
        'system');

INSERT INTO "edyra-pilot".t_calendar_event_participants (event, participant)
SELECT e.id, v.email
FROM "edyra-pilot".t_calendar_event e
         CROSS JOIN LATERAL (VALUES ('familles@jules-ferry.fr'), ('enseignants@jules-ferry.edu')) AS v(email);

INSERT INTO "edyra-pilot".t_calendar_event_reminders (event, reminder)
SELECT e.id, v.r
FROM "edyra-pilot".t_calendar_event e
         CROSS JOIN LATERAL (VALUES ('Rappel 1 semaine avant'), ('Rappel la veille')) AS v(r);

INSERT INTO "edyra-pilot".t_calendar_event_documents (event, document_url)
SELECT e.id, '/mock/events/' || e.id || '/document.pdf'
FROM "edyra-pilot".t_calendar_event e
WHERE e.id % 3 = 0;

-- =============================================================================
-- 33. TIME TABLES + SLOTS
--     t_school_class has no start_date/end_date — those live on t_school_year.
-- =============================================================================
INSERT INTO "edyra-pilot".t_time_table (id, end_date, start_date, create_date, update_date, status, code, tenant,
                                        name, school_class, created_by, updated_by)
SELECT nextval('"edyra-pilot".timetable_sequence'),
       sy.end_date,
       sy.start_date,
       '2025-11-15 10:00:00',
       '2025-11-15 10:00:00',
       'ACTIVE',
       'TT-' || lpad((row_number() OVER (ORDER BY sc.id))::text, 3, '0'),
       'super-tenant',
       'Emploi du temps ' || sc.name,
       sc.code,
       'system',
       'system'
FROM "edyra-pilot".t_school_class sc
         JOIN "edyra-pilot".t_school_year sy ON sy.code = sc.school_year
WHERE sc.school_year = 'SY2026';

-- =============================================================================
-- 34. AUDIT LOG
-- =============================================================================
INSERT INTO "edyra-pilot".t_audit_log (id, user_id, user_name, action, target, timestamp, create_date, update_date,
                                       ip_address, tenant, user_agent, result, details, created_by, updated_by)
VALUES (nextval('"edyra-pilot".audit_log_sequence'), 'u.dir', 'Amina Ben Salah', 'VIEW_STUDENT_DATA',
        'Student: STU-00001', '2025-11-14 08:00:00', '2025-11-14 08:00:00', '2025-11-14 08:00:00', '10.0.0.12',
        'super-tenant', 'Mozilla/5.0', 'SUCCESS', lo_from_bytea(0, 'Consultation fiche élève'::bytea), 'system',
        'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.dir', 'Amina Ben Salah', 'EXPORT_REPORT', 'RPT-001',
        '2025-11-13 15:30:00', '2025-11-13 15:30:00', '2025-11-13 15:30:00', '10.0.0.12', 'super-tenant', 'Mozilla/5.0',
        'SUCCESS', lo_from_bytea(0, 'Export PDF bilan P1'::bytea), 'system', 'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.admin', 'Slim Hamdi', 'UPDATE_ENROLLMENT', 'Enrollment: 42',
        '2025-11-11 09:30:00', '2025-11-11 09:30:00', '2025-11-11 09:30:00', '10.0.0.15', 'super-tenant', 'Mozilla/5.0',
        'SUCCESS', lo_from_bytea(0, 'Mise à jour statut inscription'::bytea), 'system', 'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.tech', 'Anis Ferchichi', 'VIEW_AUDIT_LOG', 'AuditLog',
        '2025-11-08 11:00:00', '2025-11-08 11:00:00', '2025-11-08 11:00:00', '10.0.0.20', 'super-tenant', 'Mozilla/5.0',
        'SUCCESS', lo_from_bytea(0, 'Consultation journaux'::bytea), 'system', 'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.unknown', 'Inconnu', 'LOGIN', 'Account: unknown',
        '2025-11-06 22:14:00', '2025-11-06 22:14:00', '2025-11-06 22:14:00', '203.0.113.7', 'super-tenant',
        'Mozilla/5.0', 'FAILURE', lo_from_bytea(0, 'Mot de passe incorrect'::bytea), 'system', 'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.health', 'Fatma Bouhlel', 'VIEW_MEDICAL_DATA',
        'Student: STU-00005', '2025-11-03 14:00:00', '2025-11-03 14:00:00', '2025-11-03 14:00:00', '10.0.0.31',
        'super-tenant', 'Mozilla/5.0', 'SUCCESS', lo_from_bytea(0, 'Consultation dossier médical'::bytea), 'system',
        'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.finance', 'Nadia Saidi', 'EXPORT_REPORT', 'RPT-002',
        '2025-10-31 10:00:00', '2025-10-31 10:00:00', '2025-10-31 10:00:00', '10.0.0.18', 'super-tenant', 'Mozilla/5.0',
        'SUCCESS', lo_from_bytea(0, 'Export financier annuel'::bytea), 'system', 'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.dir', 'Amina Ben Salah', 'DELETE_MESSAGE', 'Message: 3',
        '2025-10-25 16:20:00', '2025-10-25 16:20:00', '2025-10-25 16:20:00', '10.0.0.12', 'super-tenant', 'Mozilla/5.0',
        'FAILURE', lo_from_bytea(0, 'Suppression refusée'::bytea), 'system', 'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.health', 'Fatma Bouhlel', 'UPDATE_MEDICAL_PAI',
        'Student: STU-00042', '2025-11-12 08:30:00', '2025-11-12 08:30:00', '2025-11-12 08:30:00', '10.0.0.31',
        'super-tenant', 'Mozilla/5.0', 'SUCCESS', lo_from_bytea(0, 'Mise à jour PAI'::bytea), 'system', 'system'),
       (nextval('"edyra-pilot".audit_log_sequence'), 'u.tech', 'Anis Ferchichi', 'BACKUP_RUN', 'System',
        '2025-11-14 04:00:00', '2025-11-14 04:00:00', '2025-11-14 04:00:00', '10.0.0.20', 'super-tenant', 'Mozilla/5.0',
        'SUCCESS', lo_from_bytea(0, 'Sauvegarde quotidienne'::bytea), 'system', 'system');

-- =============================================================================
-- 35. SANITY CHECK
-- =============================================================================
DO
$$
DECLARE
r record;
BEGIN
    RAISE
NOTICE '=== Seed summary ===';
FOR r IN
SELECT 'tenant' t, count(*) c
FROM "edyra-pilot".t_tenant
UNION ALL
SELECT 'institution', count(*)
FROM "edyra-pilot".t_institution
UNION ALL
SELECT 'school_year', count(*)
FROM "edyra-pilot".t_school_year
UNION ALL
SELECT 'school_level', count(*)
FROM "edyra-pilot".t_school_level
UNION ALL
SELECT 'academic_period', count(*)
FROM "edyra-pilot".t_academic_period
UNION ALL
SELECT 'subject', count(*)
FROM "edyra-pilot".t_subject
UNION ALL
SELECT 'room', count(*)
FROM "edyra-pilot".t_room
UNION ALL
SELECT 'school_class', count(*)
FROM "edyra-pilot".t_school_class
UNION ALL
SELECT 'staff', count(*)
FROM "edyra-pilot".t_staff
UNION ALL
SELECT 'teacher', count(*)
FROM "edyra-pilot".t_teacher
UNION ALL
SELECT 'parent', count(*)
FROM "edyra-pilot".t_parent
UNION ALL
SELECT 'student', count(*)
FROM "edyra-pilot".t_student
UNION ALL
SELECT 'student_classes', count(*)
FROM "edyra-pilot".t_student_classes
UNION ALL
SELECT 'student_levels', count(*)
FROM "edyra-pilot".t_student_levels
UNION ALL
SELECT 'student_parent_link', count(*)
FROM "edyra-pilot".t_student_parent_link
UNION ALL
SELECT 'enrollment', count(*)
FROM "edyra-pilot".t_enrollment
UNION ALL
SELECT 'assignment', count(*)
FROM "edyra-pilot".t_assignment
UNION ALL
SELECT 'payment', count(*)
FROM "edyra-pilot".t_payment
UNION ALL
SELECT 'receipt', count(*)
FROM "edyra-pilot".t_receipt
UNION ALL
SELECT 'message', count(*)
FROM "edyra-pilot".t_message
UNION ALL
SELECT 'survey', count(*)
FROM "edyra-pilot".t_survey
UNION ALL
SELECT 'surveyQuestion', count(*)
FROM "edyra-pilot".t_question
UNION ALL
SELECT 'question_options', count(*)
FROM "edyra-pilot".t_question_options
UNION ALL
SELECT 'surveyQuestionAnswer', count(*)
FROM "edyra-pilot".t_answer
UNION ALL
SELECT 'calendar_event', count(*)
FROM "edyra-pilot".t_calendar_event
UNION ALL
SELECT 'kpi', count(*)
FROM "edyra-pilot".t_kpi
UNION ALL
SELECT 'compliance', count(*)
FROM "edyra-pilot".t_compliance
UNION ALL
SELECT 'incident', count(*)
FROM "edyra-pilot".t_incident
UNION ALL
SELECT 'retention_policy', count(*)
FROM "edyra-pilot".t_retention_policy
UNION ALL
SELECT 'risk_assessment', count(*)
FROM "edyra-pilot".t_risk_assessment
UNION ALL
SELECT 'report', count(*)
FROM "edyra-pilot".t_report
UNION ALL
SELECT 'regulation', count(*)
FROM "edyra-pilot".t_regulation
UNION ALL
SELECT 'project', count(*)
FROM "edyra-pilot".t_project
UNION ALL
SELECT 'milestone', count(*)
FROM "edyra-pilot".t_milestone
UNION ALL
SELECT 'budget', count(*)
FROM "edyra-pilot".t_budget
UNION ALL
SELECT 'budget_line_item', count(*)
FROM "edyra-pilot".t_budget_line_item
UNION ALL
SELECT 'budget_allocation', count(*)
FROM "edyra-pilot".t_budget_allocation
UNION ALL
SELECT 'resource', count(*)
FROM "edyra-pilot".t_resource
UNION ALL
SELECT 'time_table', count(*)
FROM "edyra-pilot".t_time_table
UNION ALL
SELECT 'time_table_slot', count(*)
FROM "edyra-pilot".t_time_table_slot
UNION ALL
SELECT 'settings', count(*)
FROM "edyra-pilot".t_settings
UNION ALL
SELECT 'api_permission', count(*)
FROM "edyra-pilot".t_api_permission
UNION ALL
SELECT 'app_next_code', count(*)
FROM "edyra-pilot".t_app_next_code
UNION ALL
SELECT 'audit_log', count(*)
FROM "edyra-pilot".t_audit_log LOOP RAISE NOTICE '  % : %', rpad(r.t, 25), r.c;
END LOOP;
END $$;

COMMIT;