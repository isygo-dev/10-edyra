-- ============================================================
-- 1. Students initialization — 27 students
--    status = ENROLLED | tenant = super-tenant
--    code   = STD000001 … STD000027
-- ============================================================
INSERT INTO "edyra-pilot".t_student (birth_date, id, create_date, update_date, code, gender, first_name, last_name,
                                     tenant, status, created_by, updated_by)
VALUES
    -- Family BEN ALI (Yasmine — PS-A)
    ('2022-04-15', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000001', 'FEMALE', 'Yasmine', 'BEN ALI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family TRABELSI-M (Adam — 1A)
    ('2020-03-08', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000002', 'MALE', 'Adam', 'TRABELSI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family HAMDI (Lina — 1A, Ines — 6A)
    ('2020-05-22', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000003', 'FEMALE', 'Lina', 'HAMDI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2015-11-10', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000004', 'FEMALE', 'Ines', 'HAMDI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family BEN SALAH-N (Rayan — PS-A)
    ('2022-09-12', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000005', 'MALE', 'Rayan', 'BEN SALAH', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family BOUAZIZI (Mayssa — PS-A, Malek — 1A)
    ('2022-02-28', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000006', 'FEMALE', 'Mayssa', 'BOUAZIZI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2020-08-15', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000007', 'MALE', 'Malek', 'BOUAZIZI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family GHARBI (Wassim — PS-A, Yasmine — 1A, Bilel — 6A)
    ('2022-06-05', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000008', 'MALE', 'Wassim', 'GHARBI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2020-02-14', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000009', 'FEMALE', 'Yasmine', 'GHARBI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2015-09-20', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000010', 'MALE', 'Bilel', 'GHARBI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family MANSOURI (Aya — PS-A, Bilel — 1A, Salma — 6A)
    ('2022-10-30', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000011', 'FEMALE', 'Aya', 'MANSOURI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2020-04-12', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000012', 'MALE', 'Bilel', 'MANSOURI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2015-03-18', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000013', 'FEMALE', 'Salma', 'MANSOURI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family CHAABANE (Mohamed Aziz — PS-A, Oussama — 1A, Maryem — 6A)
    ('2022-12-01', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000014', 'MALE', 'Mohamed Aziz', 'CHAABANE', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2020-07-04', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000015', 'MALE', 'Oussama', 'CHAABANE', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2015-05-25', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000016', 'FEMALE', 'Maryem', 'CHAABANE', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family RIAHI (Nour — PS-A, Sirine — 1A, Youssef — 6A)
    ('2022-01-20', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000017', 'FEMALE', 'Nour', 'RIAHI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2020-11-11', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000018', 'FEMALE', 'Sirine', 'RIAHI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2015-08-30', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000019', 'MALE', 'Youssef', 'RIAHI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family KHELIFI (Youssef — PS-A, Amine — 1A, Karim — 6A)
    ('2022-07-14', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000020', 'MALE', 'Youssef', 'KHELIFI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2020-01-27', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000021', 'MALE', 'Amine', 'KHELIFI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2015-12-05', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000022', 'MALE', 'Karim', 'KHELIFI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family BEN SALAH-T (Mariem — 1A, Amine — 6A)
    ('2020-09-30', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000023', 'FEMALE', 'Mariem', 'BEN SALAH', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2015-02-14', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000024', 'MALE', 'Amine', 'BEN SALAH', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family FERCHICHI (Nourhène — 1A, Yasmine — 6A)
    ('2020-10-18', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000025', 'FEMALE', 'Nourhène', 'FERCHICHI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),
    ('2015-04-03', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000026', 'FEMALE', 'Yasmine', 'FERCHICHI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant'),

    -- Family TRABELSI-N (Ilyes — 1A, Mohamed Ali — 6A)
    ('2020-06-19', nextval('"edyra-pilot".student_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-STD000027', 'MALE', 'Ilyes', 'TRABELSI', 'super-tenant', 'ENROLLED', 'super-tenant', 'super-tenant');

-- ============================================================
-- 2. Student-Level assignments (t_student_levels)
--    SCL000001 = PS | SCL000004 = 1A | SCL000009 = 6A
-- ============================================================
INSERT INTO "edyra-pilot".t_student_levels (student, school_level)
VALUES
    ('I-STD000001', 'I-SCL000001'), ('I-STD000002', 'I-SCL000004'), ('I-STD000003', 'I-SCL000004'),
    ('I-STD000004', 'I-SCL000009'), ('I-STD000005', 'I-SCL000001'), ('I-STD000006', 'I-SCL000001'),
    ('I-STD000007', 'I-SCL000004'), ('I-STD000008', 'I-SCL000001'), ('I-STD000009', 'I-SCL000004'),
    ('I-STD000010', 'I-SCL000009'), ('I-STD000011', 'I-SCL000001'), ('I-STD000012', 'I-SCL000004'),
    ('I-STD000013', 'I-SCL000009'), ('I-STD000014', 'I-SCL000001'), ('I-STD000015', 'I-SCL000004'),
    ('I-STD000016', 'I-SCL000009'), ('I-STD000017', 'I-SCL000001'), ('I-STD000018', 'I-SCL000004'),
    ('I-STD000019', 'I-SCL000009'), ('I-STD000020', 'I-SCL000001'), ('I-STD000021', 'I-SCL000004'),
    ('I-STD000022', 'I-SCL000009'), ('I-STD000023', 'I-SCL000004'), ('I-STD000024', 'I-SCL000009'),
    ('I-STD000025', 'I-SCL000004'), ('I-STD000026', 'I-SCL000009'), ('I-STD000027', 'I-SCL000004');

-- ============================================================
-- 3. Student-Class assignments (t_student_classes)
--    CLS000001 = PS-A | CLS000013 = 1A | CLS000033 = 6A
-- ============================================================
INSERT INTO "edyra-pilot".t_student_classes (student, school_class)
VALUES
    ('I-STD000001', 'I-CLS000001'), ('I-STD000002', 'I-CLS000013'), ('I-STD000003', 'I-CLS000013'),
    ('I-STD000004', 'I-CLS000033'), ('I-STD000005', 'I-CLS000001'), ('I-STD000006', 'I-CLS000001'),
    ('I-STD000007', 'I-CLS000013'), ('I-STD000008', 'I-CLS000001'), ('I-STD000009', 'I-CLS000013'),
    ('I-STD000010', 'I-CLS000033'), ('I-STD000011', 'I-CLS000001'), ('I-STD000012', 'I-CLS000013'),
    ('I-STD000013', 'I-CLS000033'), ('I-STD000014', 'I-CLS000001'), ('I-STD000015', 'I-CLS000013'),
    ('I-STD000016', 'I-CLS000033'), ('I-STD000017', 'I-CLS000001'), ('I-STD000018', 'I-CLS000013'),
    ('I-STD000019', 'I-CLS000033'), ('I-STD000020', 'I-CLS000001'), ('I-STD000021', 'I-CLS000013'),
    ('I-STD000022', 'I-CLS000033'), ('I-STD000023', 'I-CLS000013'), ('I-STD000024', 'I-CLS000033'),
    ('I-STD000025', 'I-CLS000013'), ('I-STD000026', 'I-CLS000033'), ('I-STD000027', 'I-CLS000013');

-- ============================================================
-- 4. Parent Links (t_student_parent_link)
-- ============================================================
INSERT INTO "edyra-pilot".t_student_parent_link (id, create_date, update_date, father, mother, student,
                                                 parent_situation, parent_primary_contact,
                                                 parent_financial_responsible, parent_legal_guardian,
                                                 parent_emergency_contact)
VALUES
    -- Family BEN ALI (Yasmine)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     NULL, 'I-PRT000001', 'I-STD000001', 'SINGLE_MOTHER', 'MOTHER', 'MOTHER', 'MOTHER', 'MOTHER'),

    -- Family TRABELSI-M (Adam)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000002', 'I-PRT000003', 'I-STD000002', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family HAMDI (Lina & Ines)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000004', 'I-PRT000005', 'I-STD000003', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000004', 'I-PRT000005', 'I-STD000004', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family BEN SALAH-N (Rayan)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000006', 'I-PRT000007', 'I-STD000005', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family BOUAZIZI (Mayssa & Malek)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000008', 'I-PRT000009', 'I-STD000006', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000008', 'I-PRT000009', 'I-STD000007', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family GHARBI (Wassim & Yasmine & Bilel)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000010', 'I-PRT000011', 'I-STD000008', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000010', 'I-PRT000011', 'I-STD000009', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000010', 'I-PRT000011', 'I-STD000010', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family MANSOURI (Aya & Bilel & Salma)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000012', 'I-PRT000013', 'I-STD000011', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000012', 'I-PRT000013', 'I-STD000012', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000012', 'I-PRT000013', 'I-STD000013', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family CHAABANE (Mohamed Aziz & Oussama & Maryem) — DIVORCED
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000014', 'I-PRT000015', 'I-STD000014', 'DIVORCED', 'MOTHER', 'MOTHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000014', 'I-PRT000015', 'I-STD000015', 'DIVORCED', 'MOTHER', 'MOTHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000014', 'I-PRT000015', 'I-STD000016', 'DIVORCED', 'MOTHER', 'MOTHER', 'BOTH', 'BOTH'),

    -- Family RIAHI (Nour & Sirine & Youssef)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000016', 'I-PRT000017', 'I-STD000017', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000016', 'I-PRT000017', 'I-STD000018', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000016', 'I-PRT000017', 'I-STD000019', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family KHELIFI (Youssef & Amine & Karim)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000018', 'I-PRT000019', 'I-STD000020', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000018', 'I-PRT000019', 'I-STD000021', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000018', 'I-PRT000019', 'I-STD000022', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family BEN SALAH-T (Mariem & Amine)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000020', 'I-PRT000021', 'I-STD000023', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000020', 'I-PRT000021', 'I-STD000024', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family FERCHICHI (Nourhène & Yasmine)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000022', 'I-PRT000023', 'I-STD000025', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000022', 'I-PRT000023', 'I-STD000026', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH'),

    -- Family TRABELSI-N (Ilyes & Mohamed Ali)
    (nextval('"edyra-pilot".student_parent_link_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-PRT000024', 'I-PRT000025', 'I-STD000027', 'MARRIED', 'FATHER', 'FATHER', 'BOTH', 'BOTH');
