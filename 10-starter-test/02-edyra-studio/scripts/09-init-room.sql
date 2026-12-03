INSERT INTO "edyra-studio".t_room (accessible, capacity, has_projector, has_whiteboard, has_wifi, id, create_date,
                                   update_date,
                                   type, status, code, site, floor, tenant, building, name, created_by, updated_by)
VALUES

    -- ═══════════════ CLASSROOMS — SITE000001 (Menzah) — 8 ═══════════════
    (TRUE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000001', 'SITE000001', 'RDC', 'super-tenant', 'Bâtiment Menzah', 'Salle CM-01',
     'super-tenant', 'super-tenant'),
    (TRUE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000002', 'SITE000001', 'RDC', 'super-tenant', 'Bâtiment Menzah', 'Salle CM-02',
     'super-tenant', 'super-tenant'),
    (FALSE, 28, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000003', 'SITE000001', '1er étage', 'super-tenant', 'Bâtiment Menzah', 'Salle CM-03',
     'super-tenant', 'super-tenant'),
    (FALSE, 28, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000004', 'SITE000001', '1er étage', 'super-tenant', 'Bâtiment Menzah', 'Salle CM-04',
     'super-tenant', 'super-tenant'),
    (FALSE, 27, FALSE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00',
     '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000005', 'SITE000001', '1er étage', 'super-tenant', 'Bâtiment Menzah', 'Salle CM-05',
     'super-tenant', 'super-tenant'),
    (FALSE, 27, FALSE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00',
     '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000006', 'SITE000001', '2ème étage', 'super-tenant', 'Bâtiment Menzah', 'Salle CM-06',
     'super-tenant', 'super-tenant'),
    (FALSE, 25, FALSE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00',
     '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000007', 'SITE000001', '2ème étage', 'super-tenant', 'Bâtiment Menzah', 'Salle CM-07',
     'super-tenant', 'super-tenant'),
    (FALSE, 25, FALSE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00',
     '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000008', 'SITE000001', '2ème étage', 'super-tenant', 'Bâtiment Menzah', 'Salle CM-08',
     'super-tenant', 'super-tenant'),

    -- ═══════════════ CLASSROOMS — SITE000002 (Ghazela) — 12 ═══════════════
    (TRUE, 32, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000009', 'SITE000002', 'RDC', 'super-tenant', 'Bâtiment A Ghazela', 'Salle CG-01',
     'super-tenant', 'super-tenant'),
    (TRUE, 32, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000010', 'SITE000002', 'RDC', 'super-tenant', 'Bâtiment A Ghazela', 'Salle CG-02',
     'super-tenant', 'super-tenant'),
    (TRUE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000011', 'SITE000002', 'RDC', 'super-tenant', 'Bâtiment A Ghazela', 'Salle CG-03',
     'super-tenant', 'super-tenant'),
    (FALSE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000012', 'SITE000002', '1er étage', 'super-tenant', 'Bâtiment A Ghazela',
     'Salle CG-04', 'super-tenant', 'super-tenant'),
    (FALSE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000013', 'SITE000002', '1er étage', 'super-tenant', 'Bâtiment A Ghazela',
     'Salle CG-05', 'super-tenant', 'super-tenant'),
    (FALSE, 28, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000014', 'SITE000002', '1er étage', 'super-tenant', 'Bâtiment A Ghazela',
     'Salle CG-06', 'super-tenant', 'super-tenant'),
    (FALSE, 28, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000015', 'SITE000002', '1er étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Salle CG-07', 'super-tenant', 'super-tenant'),
    (FALSE, 28, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000016', 'SITE000002', '2ème étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Salle CG-08', 'super-tenant', 'super-tenant'),
    (FALSE, 28, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000017', 'SITE000002', '2ème étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Salle CG-09', 'super-tenant', 'super-tenant'),
    (FALSE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000018', 'SITE000002', '2ème étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Salle CG-10', 'super-tenant', 'super-tenant'),
    (FALSE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000019', 'SITE000002', '2ème étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Salle CG-11', 'super-tenant', 'super-tenant'),
    (FALSE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'CLASSROOM', 'AVAILABLE', 'RM000020', 'SITE000002', '3ème étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Salle CG-12', 'super-tenant', 'super-tenant'),

    -- ═══════════════ MEETING ROOMS — 4 ═══════════════
    (TRUE, 12, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'MEETING_ROOM', 'AVAILABLE', 'RM000021', 'SITE000001', 'RDC', 'super-tenant', 'Bâtiment Menzah',
     'Salle de réunion CM', 'super-tenant', 'super-tenant'),
    (TRUE, 15, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'MEETING_ROOM', 'AVAILABLE', 'RM000022', 'SITE000002', 'RDC', 'super-tenant', 'Bâtiment A Ghazela',
     'Salle de réunion CG-1', 'super-tenant', 'super-tenant'),
    (FALSE, 20, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'MEETING_ROOM', 'AVAILABLE', 'RM000023', 'SITE000002', '1er étage', 'super-tenant', 'Bâtiment A Ghazela',
     'Salle de réunion CG-2', 'super-tenant', 'super-tenant'),
    (FALSE, 25, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'MEETING_ROOM', 'AVAILABLE', 'RM000024', 'SITE000002', '2ème étage', 'super-tenant', 'Bâtiment A Ghazela',
     'Salle du conseil', 'super-tenant', 'super-tenant'),

    -- ═══════════════ LABORATORIES — 5 (SITE000002) ═══════════════
    (FALSE, 24, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'LABORATORY', 'AVAILABLE', 'RM000025', 'SITE000002', '1er étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Laboratoire de Physique', 'super-tenant', 'super-tenant'),
    (FALSE, 24, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'LABORATORY', 'AVAILABLE', 'RM000026', 'SITE000002', '1er étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Laboratoire de Chimie', 'super-tenant', 'super-tenant'),
    (FALSE, 24, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'LABORATORY', 'AVAILABLE', 'RM000027', 'SITE000002', '2ème étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Laboratoire SVT', 'super-tenant', 'super-tenant'),
    (FALSE, 30, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'COMPUTER_LAB', 'AVAILABLE', 'RM000028', 'SITE000002', '2ème étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Salle informatique', 'super-tenant', 'super-tenant'),
    (FALSE, 20, TRUE, TRUE, TRUE, nextval('"edyra-studio".room_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'LABORATORY', 'AVAILABLE', 'RM000029', 'SITE000002', '2ème étage', 'super-tenant', 'Bâtiment B Ghazela',
     'Laboratoire de Langues', 'super-tenant', 'super-tenant');

INSERT INTO "edyra-studio".t_room_availability (room, day_of_week, start_time, end_time, start_date, end_date,
                                                school_year)
SELECT r.id, d.day, '00:00:00'::time, '23:59:59'::time, '2026-09-15'::date, '2027-06-26'::date, 'SY-2026-2027'
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('MONDAY'),
                            ('TUESDAY'),
                            ('WEDNESDAY'),
                            ('THURSDAY'),
                            ('FRIDAY'),
                            ('SATURDAY'),
                            ('SUNDAY')) AS d(day)
WHERE r.tenant = 'super-tenant';


-- Classrooms
INSERT INTO "edyra-studio".t_room_equipment (room, equipment)
SELECT r.id, e.equip
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('Tableau blanc'), ('Bureau enseignant'), ('Chaises'), ('Ventilateur')) AS e(equip)
WHERE r.type = 'CLASSROOM'
  AND r.tenant = 'super-tenant';

-- Meeting rooms
INSERT INTO "edyra-studio".t_room_equipment (room, equipment)
SELECT r.id, e.equip
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('Tableau'), ('Table de réunion'), ('Chaises'), ('Écran'), ('Vidéoprojecteur')) AS e(equip)
WHERE r.type = 'MEETING_ROOM'
  AND r.tenant = 'super-tenant';

-- Computer lab
INSERT INTO "edyra-studio".t_room_equipment (room, equipment)
SELECT r.id, e.equip
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('Postes informatiques'),
                            ('Projecteur'),
                            ('Tableau interactif'),
                            ('Imprimante')) AS e(equip)
WHERE r.type = 'COMPUTER_LAB'
  AND r.tenant = 'super-tenant';

-- Physics lab
INSERT INTO "edyra-studio".t_room_equipment (room, equipment)
SELECT r.id, e.equip
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('Paillasses'), ('Matériel de physique'), ('Hotte'), ('Tableau')) AS e(equip)
WHERE r.code = 'RM000025'
  AND r.tenant = 'super-tenant';

-- Chemistry lab
INSERT INTO "edyra-studio".t_room_equipment (room, equipment)
SELECT r.id, e.equip
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('Paillasses'), ('Produits chimiques'), ('Hotte'), ('Tableau')) AS e(equip)
WHERE r.code = 'RM000026'
  AND r.tenant = 'super-tenant';

-- SVT lab
INSERT INTO "edyra-studio".t_room_equipment (room, equipment)
SELECT r.id, e.equip
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('Paillasses'), ('Microscopes'), ('Modèles anatomiques'), ('Tableau')) AS e(equip)
WHERE r.code = 'RM000027'
  AND r.tenant = 'super-tenant';

-- Languages lab
INSERT INTO "edyra-studio".t_room_equipment (room, equipment)
SELECT r.id, e.equip
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('Cabines'), ('Casques'), ('Tableau interactif'), ('Magnétophones')) AS e(equip)
WHERE r.code = 'RM000029'
  AND r.tenant = 'super-tenant';

-- Generic closed dates (t_room_closed_dates)
INSERT INTO "edyra-studio".t_room_closed_dates (room, closed_date)
SELECT r.id, d.date::date
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('2027-01-01'), -- Nouvel An
                            ('2027-01-14'), -- Fête de la Révolution
                            ('2027-03-20'), -- Fête de l'Indépendance
                            ('2027-04-09'), -- Journée des Martyrs
                            ('2027-05-01') -- Fête du Travail
) AS d(date)
WHERE r.tenant = 'super-tenant';

-- Per-school-year closed dates (t_room_school_year_closed_dates)
INSERT INTO "edyra-studio".t_room_school_year_closed_dates (room, school_year, closed_date)
SELECT r.id, 'SY-2026-2027', d.date::date
FROM "edyra-studio".t_room r
         CROSS JOIN (VALUES ('2027-01-01'), ('2027-01-14'), ('2027-03-20'), ('2027-04-09'), ('2027-05-01')) AS d(date)
WHERE r.tenant = 'super-tenant';