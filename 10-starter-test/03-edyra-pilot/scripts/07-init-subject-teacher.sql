INSERT INTO "edyra-pilot".t_subject
(id, status, create_date, update_date, code, tenant, name, description, category, created_by, updated_by)
VALUES
    -- Langues
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000001', 'super-tenant', 'Arabe', 'Langue arabe, littérature et expression écrite/orale.', 'LANGUES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000002', 'super-tenant', 'Français', 'Langue française, littérature et expression écrite/orale.', 'LANGUES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000003', 'super-tenant', 'Anglais', 'Langue anglaise, compréhension et expression.', 'LANGUES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000004', 'super-tenant', 'Italien', 'Langue vivante 2 (optionnelle au lycée).', 'LANGUES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000005', 'super-tenant', 'Espagnol', 'Langue vivante 2 (optionnelle au lycée).', 'LANGUES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000006', 'super-tenant', 'Allemand', 'Langue vivante 2 (optionnelle au lycée).', 'LANGUES', 'super-tenant', 'super-tenant'),

    -- Sciences exactes et expérimentales
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000007', 'super-tenant', 'Mathématiques', 'Algèbre, géométrie, analyse et probabilités.', 'SCIENCES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000008', 'super-tenant', 'Sciences Physiques', 'Physique et chimie (programme intégré).', 'SCIENCES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000009', 'super-tenant', 'Sciences de la Vie et de la Terre', 'Biologie et géologie (SVT).', 'SCIENCES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000010', 'super-tenant', 'Informatique', 'Algorithmique, programmation et bureautique.', 'TECHNOLOGIE', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000011', 'super-tenant', 'Technologie', 'Éducation technologique et sciences de l''ingénieur.', 'TECHNOLOGIE', 'super-tenant', 'super-tenant'),

    -- Sciences humaines et sociales
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000012', 'super-tenant', 'Histoire-Géographie', 'Histoire et géographie (programme intégré).', 'SCIENCES_HUMAINES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000013', 'super-tenant', 'Philosophie', 'Philosophie et pensée critique.', 'SCIENCES_HUMAINES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000014', 'super-tenant', 'Éducation Islamique', 'Éducation religieuse et valeurs.', 'SCIENCES_HUMAINES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000015', 'super-tenant', 'Éducation Civique', 'Instruction civique et citoyenneté.', 'SCIENCES_HUMAINES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000016', 'super-tenant', 'Économie et Gestion', 'Sciences économiques et gestion (filière EG).', 'SCIENCES_HUMAINES', 'super-tenant', 'super-tenant'),

    -- Arts et sport
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000017', 'super-tenant', 'Éducation Physique et Sportive', 'Activités physiques et sportives.', 'SPORT', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SUB000018', 'super-tenant', 'Éducation Artistique', 'Arts plastiques et musique.', 'ARTS', 'super-tenant', 'super-tenant');


INSERT INTO "edyra-pilot".t_subject_for_level
(id, create_date, update_date, subject, level, tenant, weekly_hours, coefficient, created_by, updated_by)
VALUES

    -- ── PRÉSCOLAIRE (SCL000001–003) : éveil global, pas de coefficients ──
    -- PS (SCL000001)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000001', 'super-tenant', 4, 1, 'super-tenant', 'super-tenant'),  -- Arabe
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000001', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'),  -- Maths
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000001', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'),  -- Arts
    -- MS (SCL000002)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000002', 'super-tenant', 5, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000002', 'super-tenant', 4, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000002', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'),
    -- AP (SCL000003) — préparation au primaire
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000003', 'super-tenant', 6, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000003', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000003', 'super-tenant', 5, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000003', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- ── PRIMAIRE (SCL000004–009) ──
    -- 1ère année (SCL000004) — arabe 9h, maths 5h, éveil 2h[reference:3]
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000004', 'super-tenant', 9, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000004', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000004', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000004', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000004', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000004', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 2ème année (SCL000005) — arabe 9h, français 2h, maths 5h[reference:4]
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000005', 'super-tenant', 9, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000005', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000005', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000005', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000005', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000005', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000005', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 3ème année (SCL000006) — arabe 6h, français 8h, anglais 2h, maths 5h[reference:5]
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000006', 'super-tenant', 6, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000006', 'super-tenant', 8, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000006', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000006', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000006', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000006', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000006', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000006', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 4ème année (SCL000007) — similaire à la 3ème avec éveil scientifique
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000007', 'super-tenant', 6, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000007', 'super-tenant', 8, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000007', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000007', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000007', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 5ème année (SCL000008) — idem 4ème
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000008', 'super-tenant', 6, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000008', 'super-tenant', 8, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000008', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000008', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000008', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 6ème année (SCL000009) — année d'examen, coefficients renforcés
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000009', 'super-tenant', 6, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000009', 'super-tenant', 8, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000009', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000009', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000009', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000009', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000009', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000009', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000018', 'SCL000009', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000009', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- ── COLLÈGE (SCL000010–012) — 7ème, 8ème, 9ème année[reference:6] ──
    -- 7ème année (SCL000010)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000010', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000010', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000010', 'super-tenant', 3, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000010', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000008', 'SCL000010', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000010', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000010', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000010', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000010', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000010', 'SCL000010', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000010', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 8ème année (SCL000011)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000011', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000011', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000011', 'super-tenant', 3, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000011', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000008', 'SCL000011', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000011', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000011', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000011', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000011', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000010', 'SCL000011', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000011', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 9ème année (SCL000012) — année du diplôme de fin d'études de base
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000012', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000012', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000012', 'super-tenant', 3, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000012', 'super-tenant', 4, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000008', 'SCL000012', 'super-tenant', 2, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000012', 'super-tenant', 2, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000012', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000012', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000012', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000010', 'SCL000012', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000012', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- ── LYCÉE (SCL000013–016) ──
    -- 1ère secondaire (Tronc commun) (SCL000013)[reference:7]
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000013', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000013', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000008', 'SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000013', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000013', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000010', 'SCL000013', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000013', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 2ème secondaire (SCL000014) — pré-spécialisation, base commune
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000014', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000014', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000014', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000014', 'super-tenant', 4, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000008', 'SCL000014', 'super-tenant', 3, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000014', 'super-tenant', 3, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000014', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000014', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000015', 'SCL000014', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000010', 'SCL000014', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000014', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 3ème secondaire (SCL000015) — spécialisation (exemple : filière Sciences)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000015', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000015', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000015', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000015', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000008', 'SCL000015', 'super-tenant', 4, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000015', 'super-tenant', 4, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000013', 'SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000010', 'SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 4ème secondaire (Terminale) (SCL000016) — coefficients du Bac (section Mathématiques)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000001', 'SCL000016', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000002', 'SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000003', 'SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000007', 'SCL000016', 'super-tenant', 6, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000008', 'SCL000016', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000009', 'SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000012', 'SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000013', 'SCL000016', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000014', 'SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000010', 'SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'SUB000017', 'SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant');


INSERT INTO "edyra-pilot".t_teacher
(id, status, create_date, update_date, code, main_subject, tenant, specialization, staff, created_by, updated_by)
VALUES
    -- STF000001 — Arabe
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000001', 'SUB000001', 'super-tenant', 'Langue et littérature arabes', 'STF000001', 'super-tenant', 'super-tenant'),
    -- STF000002 — Français
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000002', 'SUB000002', 'super-tenant', 'Langue et littérature françaises', 'STF000002', 'super-tenant', 'super-tenant'),
    -- STF000003 — Anglais
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000003', 'SUB000003', 'super-tenant', 'Langue anglaise', 'STF000003', 'super-tenant', 'super-tenant'),
    -- STF000004 — Italien
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000004', 'SUB000004', 'super-tenant', 'Langue italienne', 'STF000004', 'super-tenant', 'super-tenant'),
    -- STF000005 — Mathématiques
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000005', 'SUB000007', 'super-tenant', 'Mathématiques', 'STF000005', 'super-tenant', 'super-tenant'),
    -- STF000006 — Sciences Physiques
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000006', 'SUB000008', 'super-tenant', 'Physique-Chimie', 'STF000006', 'super-tenant', 'super-tenant'),
    -- STF000007 — SVT (actuellement en congé)
    (nextval('"edyra-pilot".teacher_sequence'), 'ON_LEAVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000007', 'SUB000009', 'super-tenant', 'Sciences de la Vie et de la Terre', 'STF000007', 'super-tenant', 'super-tenant'),
    -- STF000008 — Philosophie
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000008', 'SUB000013', 'super-tenant', 'Philosophie', 'STF000008', 'super-tenant', 'super-tenant'),
    -- STF000009 — Histoire-Géographie
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000009', 'SUB000012', 'super-tenant', 'Histoire-Géographie', 'STF000009', 'super-tenant', 'super-tenant'),
    -- STF000010 — EPS
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000010', 'SUB000017', 'super-tenant', 'Éducation Physique et Sportive', 'STF000010', 'super-tenant', 'super-tenant'),
    -- STF000011 — Informatique
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000011', 'SUB000010', 'super-tenant', 'Informatique', 'STF000011', 'super-tenant', 'super-tenant'),
    -- STF000012 — Mathématiques (collège)
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000012', 'SUB000007', 'super-tenant', 'Mathématiques (collège)', 'STF000012', 'super-tenant', 'super-tenant'),
    -- STF000013 — Français (collège)
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000013', 'SUB000002', 'super-tenant', 'Français (collège)', 'STF000013', 'super-tenant', 'super-tenant'),
    -- STF000014 — Économie-Gestion
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000014', 'SUB000016', 'super-tenant', 'Économie et Gestion', 'STF000014', 'super-tenant', 'super-tenant'),
    -- STF000015 — Primaire (polyvalent)
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000015', 'SUB000001', 'super-tenant', 'Enseignement primaire (polyvalent)', 'STF000015', 'super-tenant', 'super-tenant'),
    -- STF000016 — Primaire
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000016', 'SUB000001', 'super-tenant', 'Enseignement primaire', 'STF000016', 'super-tenant', 'super-tenant'),
    -- STF000017 — Primaire
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000017', 'SUB000001', 'super-tenant', 'Enseignement primaire', 'STF000017', 'super-tenant', 'super-tenant'),
    -- STF000018 — Primaire
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000018', 'SUB000007', 'super-tenant', 'Enseignement primaire', 'STF000018', 'super-tenant', 'super-tenant'),
    -- STF000019 — Préscolaire
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000019', 'SUB000001', 'super-tenant', 'Préscolaire', 'STF000019', 'super-tenant', 'super-tenant'),
    -- STF000020 — Préscolaire (en probation)
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TCH000020', 'SUB000001', 'super-tenant', 'Préscolaire', 'STF000020', 'super-tenant', 'super-tenant');
