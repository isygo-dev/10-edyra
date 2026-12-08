-- 100 Tunisian demo students distributed across all age-appropriate levels.
WITH roster AS (
    SELECT student_no,
           CASE
               WHEN student_no <= 12 THEN ((student_no - 1) / 4) + 1
               WHEN student_no <= 96 THEN ((student_no - 13) / 7) + 4
               ELSE 16
               END AS level_order,
           ((student_no - 1) / 2) + 1 AS family_no
    FROM generate_series(1, 100) AS g(student_no)
),
student_rows AS (
    SELECT r.*,
           sl.min_age,
           GREATEST(2020, 2026 - (r.level_order - 1)) AS admission_year
    FROM roster r
             JOIN "edyra-pilot".t_school_level sl ON sl.order_index = r.level_order
)
INSERT INTO "edyra-pilot".t_student (birth_date, id, create_date, update_date, code, gender, first_name, last_name,
                                     tenant, status, created_by, updated_by)
SELECT (DATE '2026-09-15' - MAKE_INTERVAL(years => min_age) -
        ((student_no * 37) % 300) * INTERVAL '1 day')::date,
       nextval('"edyra-pilot".student_sequence'),
       MAKE_DATE(admission_year, 9, 1) + TIME '08:00',
       TIMESTAMP '2026-11-13 08:00:00',
       'I-STD' || LPAD(student_no::text, 6, '0'),
       CASE WHEN student_no % 2 = 0 THEN 'MALE' ELSE 'FEMALE' END,
       CASE WHEN student_no % 2 = 0
            THEN (ARRAY['Adam', 'Amine', 'Youssef', 'Hatem', 'Sami', 'Walid',
                        'Nabil', 'Karim', 'Tarek', 'Mehdi', 'Bilel', 'Ilyes'])
                     [((student_no - 1) / 2) % 12 + 1]
            ELSE (ARRAY['Yasmine', 'Ines', 'Fatma', 'Amel', 'Leila', 'Salma',
                        'Sirine', 'Nour', 'Mayssa', 'Mariem', 'Aya', 'Rim'])
                     [((student_no - 1) / 2) % 12 + 1]
            END,
       (ARRAY['TRABELSI', 'BEN SALAH', 'HAMDI', 'GHARBI', 'MANSOURI',
              'CHAABANE', 'RIAHI', 'KHELIFI', 'BOUAZIZI', 'FERCHICHI',
              'BEN AMOR', 'JEBALI', 'SAIDI', 'MEJRI', 'AYARI',
              'ZOUARI', 'MABROUK', 'BEN YOUSSEF', 'KAMEL', 'DRIDI',
              'GUESMI', 'LAABIDI', 'BACCOUCHE', 'ZARROUK', 'BEN JEMAA'])
           [(family_no - 1) % 25 + 1],
       'super-tenant',
       'ENROLLED',
       'super-tenant',
       'super-tenant'
FROM student_rows
ORDER BY student_no;

-- Each student is linked to their current level, derived from age on 2026-09-15.
INSERT INTO "edyra-pilot".t_student_levels (student, school_level)
SELECT s.code, sl.code
FROM "edyra-pilot".t_student s
         JOIN "edyra-pilot".t_school_level sl
              ON sl.min_age = EXTRACT(YEAR FROM AGE(DATE '2026-09-15', s.birth_date))::integer
WHERE s.tenant = 'super-tenant';

-- Each student shares two parent records with one sibling from the same household.
INSERT INTO "edyra-pilot".t_student_parent_link (id, create_date, update_date, father, mother, student,
                                                 parent_situation, parent_primary_contact,
                                                 parent_financial_responsible, parent_legal_guardian,
                                                 parent_emergency_contact)
SELECT nextval('"edyra-pilot".student_parent_link_sequence'),
       TIMESTAMP '2026-11-13 08:00:00',
       TIMESTAMP '2026-11-13 08:00:00',
       'I-PRT' || LPAD((family_no * 2 - 1)::text, 6, '0'),
       'I-PRT' || LPAD((family_no * 2)::text, 6, '0'),
       s.code,
       'MARRIED',
       'BOTH',
       'BOTH',
       'BOTH',
       'BOTH'
FROM (
    SELECT code, ((RIGHT(code, 6)::integer - 1) / 2) + 1 AS family_no
    FROM "edyra-pilot".t_student
    WHERE tenant = 'super-tenant'
) s
ORDER BY s.code;

-- Continuous annual enrollment and class history from first attendance through 2026-2027.
WITH school_years AS (
    SELECT code,
           start_date,
           end_date,
           (ROW_NUMBER() OVER (ORDER BY start_date) - 1)::integer AS year_index
    FROM "edyra-pilot".t_school_year
    WHERE start_date <= DATE '2026-09-15'
),
students AS (
    SELECT s.code,
           RIGHT(s.code, 6)::integer AS student_no,
           ((RIGHT(s.code, 6)::integer - 1) / 2) + 1 AS family_no,
           sl.order_index AS current_level_order
    FROM "edyra-pilot".t_student s
             JOIN "edyra-pilot".t_school_level sl
                  ON sl.min_age = EXTRACT(YEAR FROM AGE(DATE '2026-09-15', s.birth_date))::integer
    WHERE s.tenant = 'super-tenant'
),
history AS (
    SELECT s.code AS student_code,
           s.student_no,
           s.family_no,
           sy.code AS school_year,
           sy.start_date,
           sy.end_date,
           sy.year_index,
           hist_level.order_index AS level_order
    FROM students s
             CROSS JOIN school_years sy
             JOIN "edyra-pilot".t_school_level hist_level
                  ON hist_level.order_index = s.current_level_order - (6 - sy.year_index)
)
INSERT INTO "edyra-pilot".t_enrollment (id, create_date, update_date, code, student, school_year,
                                        registration_date, status, is_repeating, contact_phone, contact_email,
                                        address, notes, tenant, created_by, updated_by)
SELECT nextval('"edyra-pilot".enrollment_sequence'),
       (start_date - INTERVAL '30 days')::date + TIME '08:00',
       CASE WHEN school_year = 'I-SY-2026-2027' THEN TIMESTAMP '2026-11-13 08:00:00'
            ELSE end_date + TIME '18:00' END,
       'I-ENR-' || TO_CHAR(start_date, 'YYYY') || '-' || LPAD(student_no::text, 6, '0'),
       student_code,
       school_year,
       start_date - 30,
       CASE WHEN school_year = 'I-SY-2026-2027' THEN 'ACTIVE' ELSE 'COMPLETED' END,
       FALSE,
       mother.phone,
       mother.email,
       mother.address,
       'Continuous demo enrollment; age-based progression through school levels.',
       'super-tenant',
       'super-tenant',
       'super-tenant'
FROM history
         JOIN "edyra-pilot".t_parent mother
              ON mother.code = 'I-PRT' || LPAD((family_no * 2)::text, 6, '0')
ORDER BY student_no, year_index;

-- The class code resolves the age-appropriate level for each school year.
WITH school_years AS (
    SELECT code,
           start_date,
           (ROW_NUMBER() OVER (ORDER BY start_date) - 1)::integer AS year_index
    FROM "edyra-pilot".t_school_year
    WHERE start_date <= DATE '2026-09-15'
),
students AS (
    SELECT s.code,
           sl.order_index AS current_level_order
    FROM "edyra-pilot".t_student s
             JOIN "edyra-pilot".t_school_level sl
                  ON sl.min_age = EXTRACT(YEAR FROM AGE(DATE '2026-09-15', s.birth_date))::integer
    WHERE s.tenant = 'super-tenant'
)
INSERT INTO "edyra-pilot".t_student_classes (student, school_class)
SELECT s.code,
       'I-CLS-' || TO_CHAR(sy.start_date, 'YYYY') || '-' ||
           LPAD((s.current_level_order - (6 - sy.year_index))::text, 2, '0')
FROM students s
         CROSS JOIN school_years sy
         JOIN "edyra-pilot".t_school_level hist_level
              ON hist_level.order_index = s.current_level_order - (6 - sy.year_index)
ORDER BY s.code, sy.year_index;

-- Quick checks: current headcount, age distribution, and annual continuity.
SELECT sl.order_index, sl.name, COUNT(*) AS students
FROM "edyra-pilot".t_student s
         JOIN "edyra-pilot".t_school_level sl
              ON sl.min_age = EXTRACT(YEAR FROM AGE(DATE '2026-09-15', s.birth_date))::integer
WHERE s.tenant = 'super-tenant'
GROUP BY sl.order_index, sl.name
ORDER BY sl.order_index;

SELECT school_year, COUNT(*) AS enrollments
FROM "edyra-pilot".t_enrollment
WHERE tenant = 'super-tenant'
GROUP BY school_year
ORDER BY school_year;
