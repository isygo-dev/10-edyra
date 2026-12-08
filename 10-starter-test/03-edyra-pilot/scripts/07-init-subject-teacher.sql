INSERT INTO "edyra-pilot".t_subject (id, status, create_date, update_date, code, tenant, name, description, category,
                                     created_by, updated_by)
VALUES
    -- Langues
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000001', 'super-tenant', 'Arabe', 'Langue arabe, littérature et expression écrite/orale.', 'LANGUES',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000002', 'super-tenant', 'Français', 'Langue française, littérature et expression écrite/orale.', 'LANGUES',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000003', 'super-tenant', 'Anglais', 'Langue anglaise, compréhension et expression.', 'LANGUES', 'super-tenant',
     'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000004', 'super-tenant', 'Italien', 'Langue vivante 2 (optionnelle au lycée).', 'LANGUES', 'super-tenant',
     'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000005', 'super-tenant', 'Espagnol', 'Langue vivante 2 (optionnelle au lycée).', 'LANGUES', 'super-tenant',
     'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000006', 'super-tenant', 'Allemand', 'Langue vivante 2 (optionnelle au lycée).', 'LANGUES', 'super-tenant',
     'super-tenant'),

    -- Sciences exactes et expérimentales
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000007', 'super-tenant', 'Mathématiques', 'Algèbre, géométrie, analyse et probabilités.', 'SCIENCES',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000008', 'super-tenant', 'Sciences Physiques', 'Physique et chimie (programme intégré).', 'SCIENCES',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000009', 'super-tenant', 'Sciences de la Vie et de la Terre', 'Biologie et géologie (SVT).', 'SCIENCES',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000010', 'super-tenant', 'Informatique', 'Algorithmique, programmation et bureautique.', 'TECHNOLOGIE',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000011', 'super-tenant', 'Technologie', 'Éducation technologique et sciences de l''ingénieur.', 'TECHNOLOGIE',
     'super-tenant', 'super-tenant'),

    -- Sciences humaines et sociales
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000012', 'super-tenant', 'Histoire-Géographie', 'Histoire et géographie (programme intégré).',
     'SCIENCES_HUMAINES', 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000013', 'super-tenant', 'Philosophie', 'Philosophie et pensée critique.', 'SCIENCES_HUMAINES', 'super-tenant',
     'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000014', 'super-tenant', 'Éducation Islamique', 'Éducation religieuse et valeurs.', 'SCIENCES_HUMAINES',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000015', 'super-tenant', 'Éducation Civique', 'Instruction civique et citoyenneté.', 'SCIENCES_HUMAINES',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000016', 'super-tenant', 'Économie et Gestion', 'Sciences économiques et gestion (filière EG).',
     'SCIENCES_HUMAINES', 'super-tenant', 'super-tenant'),

    -- Arts et sport
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000017', 'super-tenant', 'Éducation Physique et Sportive', 'Activités physiques et sportives.', 'SPORT',
     'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SUB000018', 'super-tenant', 'Éducation Artistique', 'Arts plastiques et musique.', 'ARTS', 'super-tenant',
     'super-tenant');


INSERT INTO "edyra-pilot".t_subject_for_level (id, create_date, update_date, subject, level, tenant, weekly_hours,
                                               coefficient, created_by, updated_by)
VALUES

    -- ── PRÉSCOLAIRE (SCL000001–003) : éveil global, pas de coefficients ──
    -- PS (SCL000001)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000001', 'super-tenant', 4, 1, 'super-tenant', 'super-tenant'), -- Arabe
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000001', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'), -- Maths
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000001', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'), -- Arts
    -- MS (SCL000002)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000002', 'super-tenant', 5, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000002', 'super-tenant', 4, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000002', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'),
    -- AP (SCL000003) — préparation au primaire
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000003', 'super-tenant', 6, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000003', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000003', 'super-tenant', 5, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000003', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- ── PRIMAIRE (SCL000004–009) ──
    -- 1ère année (SCL000004) — arabe 9h, maths 5h, éveil 2h[reference:3]
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000004', 'super-tenant', 9, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000004', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000004', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000004', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000004', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000004', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 2ème année (SCL000005) — arabe 9h, français 2h, maths 5h[reference:4]
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000005', 'super-tenant', 9, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000005', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000005', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000005', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000005', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000005', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000005', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 3ème année (SCL000006) — arabe 6h, français 8h, anglais 2h, maths 5h[reference:5]
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000006', 'super-tenant', 6, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000006', 'super-tenant', 8, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000006', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000006', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000006', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000006', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000006', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000006', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 4ème année (SCL000007) — similaire à la 3ème avec éveil scientifique
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000007', 'super-tenant', 6, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000007', 'super-tenant', 8, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000007', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000007', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000007', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000007', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 5ème année (SCL000008) — idem 4ème
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000008', 'super-tenant', 6, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000008', 'super-tenant', 8, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000008', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000008', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000008', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000008', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- 6ème année (SCL000009) — année d'examen, coefficients renforcés
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000009', 'super-tenant', 6, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000009', 'super-tenant', 8, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000009', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000009', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000009', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000009', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000009', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000009', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000018',
     'I-SCL000009', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000009', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),

    -- ── COLLÈGE (SCL000010–012) — 7ème, 8ème, 9ème année[reference:6] ──
    -- 7ème année (SCL000010)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000010', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000010', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000010', 'super-tenant', 3, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000010', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000008',
     'I-SCL000010', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000010', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000010', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000010', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000010', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000010',
     'I-SCL000010', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000010', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 8ème année (SCL000011)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000011', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000011', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000011', 'super-tenant', 3, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000011', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000008',
     'I-SCL000011', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000011', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000011', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000011', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000011', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000010',
     'I-SCL000011', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000011', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 9ème année (SCL000012) — année du diplôme de fin d'études de base
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000012', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000012', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000012', 'super-tenant', 3, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000012', 'super-tenant', 4, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000008',
     'I-SCL000012', 'super-tenant', 2, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000012', 'super-tenant', 2, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000012', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000012', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000012', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000010',
     'I-SCL000012', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000012', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- ── LYCÉE (SCL000013–016) ──
    -- 1ère secondaire (Tronc commun) (SCL000013)[reference:7]
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000013', 'super-tenant', 5, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000013', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000008',
     'I-SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000013', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000013', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000013', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000010',
     'I-SCL000013', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000013', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 2ème secondaire (SCL000014) — pré-spécialisation, base commune
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000014', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000014', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000014', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000014', 'super-tenant', 4, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000008',
     'I-SCL000014', 'super-tenant', 3, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000014', 'super-tenant', 3, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000014', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000014', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000015',
     'I-SCL000014', 'super-tenant', 1, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000010',
     'I-SCL000014', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000014', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 3ème secondaire (SCL000015) — spécialisation (exemple : filière Sciences)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000015', 'super-tenant', 4, 3, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000015', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000015', 'super-tenant', 2, 2, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000015', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000008',
     'I-SCL000015', 'super-tenant', 4, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000015', 'super-tenant', 4, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000013',
     'I-SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000010',
     'I-SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000015', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),

    -- 4ème secondaire (Terminale) (SCL000016) — coefficients du Bac (section Mathématiques)
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000001',
     'I-SCL000016', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000002',
     'I-SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000003',
     'I-SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000007',
     'I-SCL000016', 'super-tenant', 6, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000008',
     'I-SCL000016', 'super-tenant', 5, 4, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000009',
     'I-SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000012',
     'I-SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000013',
     'I-SCL000016', 'super-tenant', 3, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000014',
     'I-SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000010',
     'I-SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".subject_for_level_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'I-SUB000017',
     'I-SCL000016', 'super-tenant', 2, 1, 'super-tenant', 'super-tenant');


INSERT INTO "edyra-pilot".t_teacher (id, status, create_date, update_date, code, main_subject, tenant, specialization,
                                     staff, created_by, updated_by)
VALUES
    -- STF000001 — Arabe
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000001', 'I-SUB000001', 'super-tenant', 'Langue et littérature arabes', 'I-STF000001', 'super-tenant',
     'super-tenant'),
    -- STF000002 — Français
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000002', 'I-SUB000002', 'super-tenant', 'Langue et littérature françaises', 'I-STF000002', 'super-tenant',
     'super-tenant'),
    -- STF000003 — Anglais
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000003', 'I-SUB000003', 'super-tenant', 'Langue anglaise', 'I-STF000003', 'super-tenant', 'super-tenant'),
    -- STF000004 — Italien
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000004', 'I-SUB000004', 'super-tenant', 'Langue italienne', 'I-STF000004', 'super-tenant', 'super-tenant'),
    -- STF000005 — Mathématiques
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000005', 'I-SUB000007', 'super-tenant', 'Mathématiques', 'I-STF000005', 'super-tenant', 'super-tenant'),
    -- STF000006 — Sciences Physiques
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000006', 'I-SUB000008', 'super-tenant', 'Physique-Chimie', 'I-STF000006', 'super-tenant', 'super-tenant'),
    -- STF000007 — SVT
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000007', 'I-SUB000009', 'super-tenant', 'Sciences de la Vie et de la Terre', 'I-STF000007', 'super-tenant',
     'super-tenant'),
    -- STF000008 — Philosophie
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000008', 'I-SUB000013', 'super-tenant', 'Philosophie', 'I-STF000008', 'super-tenant', 'super-tenant'),
    -- STF000009 — Histoire-Géographie
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000009', 'I-SUB000012', 'super-tenant', 'Histoire-Géographie', 'I-STF000009', 'super-tenant', 'super-tenant'),
    -- STF000010 — EPS
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000010', 'I-SUB000017', 'super-tenant', 'Éducation Physique et Sportive', 'I-STF000010', 'super-tenant',
     'super-tenant'),
    -- STF000011 — Informatique
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000011', 'I-SUB000010', 'super-tenant', 'Informatique', 'I-STF000011', 'super-tenant', 'super-tenant'),
    -- STF000012 — Mathématiques (collège)
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000012', 'I-SUB000007', 'super-tenant', 'Mathématiques (collège)', 'I-STF000012', 'super-tenant', 'super-tenant'),
    -- STF000013 — Français (collège)
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000013', 'I-SUB000002', 'super-tenant', 'Français (collège)', 'I-STF000013', 'super-tenant', 'super-tenant'),
    -- STF000014 — Économie-Gestion
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000014', 'I-SUB000016', 'super-tenant', 'Économie et Gestion', 'I-STF000014', 'super-tenant', 'super-tenant'),
    -- STF000015 — Primaire (polyvalent)
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000015', 'I-SUB000001', 'super-tenant', 'Enseignement primaire (polyvalent)', 'I-STF000015', 'super-tenant',
     'super-tenant'),
    -- STF000016 — Primaire
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000016', 'I-SUB000001', 'super-tenant', 'Enseignement primaire', 'I-STF000016', 'super-tenant', 'super-tenant'),
    -- STF000017 — Primaire
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000017', 'I-SUB000001', 'super-tenant', 'Enseignement primaire', 'I-STF000017', 'super-tenant', 'super-tenant'),
    -- STF000018 — Primaire
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000018', 'I-SUB000007', 'super-tenant', 'Enseignement primaire', 'I-STF000018', 'super-tenant', 'super-tenant'),
    -- STF000019 — Préscolaire
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000019', 'I-SUB000001', 'super-tenant', 'Préscolaire', 'I-STF000019', 'super-tenant', 'super-tenant'),
    -- STF000020 — Préscolaire (en probation)
    (nextval('"edyra-pilot".teacher_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-TCH000020', 'I-SUB000001', 'super-tenant', 'Préscolaire', 'I-STF000020', 'super-tenant', 'super-tenant');

-- Secondary qualifications for polyvalent primary/preschool and humanities teachers.
INSERT INTO "edyra-pilot".t_teacher_secondary_subjects (teacher, subject)
SELECT t.id, s.id
FROM (VALUES
    ('I-TCH000009', 'I-SUB000014'),
    ('I-TCH000009', 'I-SUB000015'),
    ('I-TCH000015', 'I-SUB000014'),
    ('I-TCH000015', 'I-SUB000015'),
    ('I-TCH000015', 'I-SUB000017'),
    ('I-TCH000015', 'I-SUB000018'),
    ('I-TCH000016', 'I-SUB000014'),
    ('I-TCH000016', 'I-SUB000015'),
    ('I-TCH000016', 'I-SUB000017'),
    ('I-TCH000016', 'I-SUB000018'),
    ('I-TCH000017', 'I-SUB000014'),
    ('I-TCH000017', 'I-SUB000015'),
    ('I-TCH000017', 'I-SUB000017'),
    ('I-TCH000017', 'I-SUB000018'),
    ('I-TCH000018', 'I-SUB000014'),
    ('I-TCH000018', 'I-SUB000015'),
    ('I-TCH000018', 'I-SUB000017'),
    ('I-TCH000018', 'I-SUB000018'),
    ('I-TCH000019', 'I-SUB000007'),
    ('I-TCH000019', 'I-SUB000018'),
    ('I-TCH000020', 'I-SUB000007'),
    ('I-TCH000020', 'I-SUB000018')
) AS qualification(teacher_code, subject_code)
JOIN "edyra-pilot".t_teacher t ON t.code = qualification.teacher_code
JOIN "edyra-pilot".t_subject s ON s.code = qualification.subject_code
WHERE NOT EXISTS (
    SELECT 1
    FROM "edyra-pilot".t_teacher_secondary_subjects existing
    WHERE existing.teacher = t.id
      AND existing.subject = s.id
);


INSERT INTO "edyra-pilot".t_teacher_teaching_levels (teacher, school_level)
VALUES
    -- TCH000001 (Arabe) - PS, 1A, 7B, Bac
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000001'), 'I-SCL000001'),
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000001'), 'I-SCL000004'),
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000001'), 'I-SCL000010'),
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000001'), 'I-SCL000016'),

    -- TCH000005 (Maths) - PS, 1A, 7B, Bac
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000005'), 'I-SCL000001'),
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000005'), 'I-SCL000004'),
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000005'), 'I-SCL000010'),
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000005'), 'I-SCL000016'),

    -- TCH000006 (Physique) - 7B, Bac
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000006'), 'I-SCL000010'),
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000006'), 'I-SCL000016'),

    -- TCH000002 (Français) - 7B
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000002'), 'I-SCL000010'),

    -- TCH000003 (Anglais) - 7B
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000003'), 'I-SCL000010'),

    -- TCH000007 (SVT) - 7B
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000007'), 'I-SCL000010'),

    -- TCH000008 (Philo) - Bac
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000008'), 'I-SCL000016'),

    -- TCH000011 (Informatique) - 7B, Bac
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000011'), 'I-SCL000010'),
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000011'), 'I-SCL000016'),

    -- TCH000015 (Primaire) - 1A
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000015'), 'I-SCL000004'),

    -- TCH000019 (Préscolaire) - PS
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000019'), 'I-SCL000001'),

    -- TCH000010 (EPS) - 1A
    ((SELECT id FROM "edyra-pilot".t_teacher WHERE code = 'I-TCH000010'), 'I-SCL000004');

-- Extend teacher-level qualifications to every level where their subject is taught.
INSERT INTO "edyra-pilot".t_teacher_teaching_levels (teacher, school_level)
SELECT DISTINCT t.id, sf.level
FROM "edyra-pilot".t_teacher t
JOIN "edyra-pilot".t_subject_for_level sf
    ON (
        sf.subject = t.main_subject
        OR EXISTS (
            SELECT 1
            FROM "edyra-pilot".t_teacher_secondary_subjects secondary
            JOIN "edyra-pilot".t_subject s ON s.id = secondary.subject
            WHERE secondary.teacher = t.id
              AND s.code = sf.subject
        )
    )
WHERE NOT EXISTS (
    SELECT 1
    FROM "edyra-pilot".t_teacher_teaching_levels existing
    WHERE existing.teacher = t.id
      AND existing.school_level = sf.level
)
AND (
    (t.code BETWEEN 'I-TCH000015' AND 'I-TCH000018'
        AND sf.level BETWEEN 'I-SCL000004' AND 'I-SCL000009')
    OR (t.code IN ('I-TCH000019', 'I-TCH000020')
        AND sf.level BETWEEN 'I-SCL000001' AND 'I-SCL000003')
    OR t.code NOT BETWEEN 'I-TCH000015' AND 'I-TCH000020'
);
