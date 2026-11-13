INSERT INTO "edyra-pilot".t_school_site
(id, create_date, update_date, code, tenant, timezone, city, name, address, created_by, updated_by)
VALUES

    -- 1. Primary & Preschool campus (El Menzah 7)
    (nextval('"edyra-pilot".school_site_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SITE000001', 'super-tenant', 'Africa/Tunis', 'Ariana',
     'Campus El Menzah 7 — Préscolaire & Primaire',
     'Lot n°4 El Gammoudi, El Menzah 7, 2037 Ariana',
     'super-tenant', 'super-tenant'),

    -- 2. Middle & High School campus (Cité El Ghazela)
    (nextval('"edyra-pilot".school_site_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'SITE000002', 'super-tenant', 'Africa/Tunis', 'Ariana',
     'Campus Cité El Ghazela — Collège & Lycée',
     'Lot Al Rihab N°5, Cité El Ghazela, Ariana',
     'super-tenant', 'super-tenant');

INSERT INTO "edyra-pilot".t_department
(id, create_date, update_date, code, responsible_staff_code,
 status, department_type, tenant, name, site, description,
 image_path, created_by, updated_by)
VALUES

    -- ==================== ACADEMIC (4) ====================
    -- Site-specific: primary campus
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000001', NULL,
     'ENABLED', 'ACADEMIC', 'super-tenant',
     'Préscolaire & Primaire', 'SITE000001',
     'Département pédagogique du préscolaire (PS, MS, AP) et du primaire (1ère à 6ème année de base).',
     NULL, 'super-tenant', 'super-tenant'),

    -- Site-specific: secondary campus
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000002', NULL,
     'ENABLED', 'ACADEMIC', 'super-tenant',
     'Collège', 'SITE000002',
     'Département pédagogique du cycle préparatoire (7ème, 8ème et 9ème année de base).',
     NULL, 'super-tenant', 'super-tenant'),

    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000003', NULL,
     'ENABLED', 'ACADEMIC', 'super-tenant',
     'Lycée', 'SITE000002',
     'Département pédagogique du cycle secondaire (1ère tronc commun, 2ème, 3ème et 4ème secondaire — baccalauréat).',
     NULL, 'super-tenant', 'super-tenant'),

    -- Cross-campus: languages taught at both sites
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000004', NULL,
     'ENABLED', 'ACADEMIC', 'super-tenant',
     'Langues vivantes', NULL,
     'Département transversal des langues : arabe, français, anglais, italien et espagnol.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== ADMINISTRATIVE (3) — all cross-campus ====================
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000005', NULL,
     'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Direction générale', NULL,
     'Direction, pilotage stratégique et gouvernance du groupe scolaire.',
     NULL, 'super-tenant', 'super-tenant'),

    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000006', NULL,
     'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Scolarité', NULL,
     'Inscriptions, dossiers élèves, suivi de scolarité et communication familles.',
     NULL, 'super-tenant', 'super-tenant'),

    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000007', NULL,
     'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Comptabilité & Finance', NULL,
     'Facturation, paie, budget et gestion financière du groupe.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== TECHNICAL (1) — cross-campus ====================
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000008', NULL,
     'ENABLED', 'TECHNICAL', 'super-tenant',
     'Informatique & Systèmes', NULL,
     'Parc informatique, réseaux, plateformes numériques et support technique aux équipes.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== LOGISTICS (2) — cross-campus ====================
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000009', NULL,
     'ENABLED', 'LOGISTICS', 'super-tenant',
     'Cantine', NULL,
     'Restauration scolaire : menus hebdomadaires équilibrés, repas du mercredi réservés aux classes préparatoires.',
     NULL, 'super-tenant', 'super-tenant'),

    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000010', NULL,
     'ENABLED', 'LOGISTICS', 'super-tenant',
     'Maintenance & Entretien', NULL,
     'Entretien des locaux, des équipements et des espaces extérieurs des deux campus.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== HEALTH (1) — cross-campus ====================
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000011', NULL,
     'ENABLED', 'HEALTH', 'super-tenant',
     'Infirmerie', NULL,
     'Suivi médical des élèves, prise en charge des urgences et campagnes de vaccination.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== SUPPORT (3) ====================
    -- Vie scolaire: both campuses
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000012', NULL,
     'ENABLED', 'SUPPORT', 'super-tenant',
     'Vie scolaire', NULL,
     'Discipline, suivi de présence, médiation et relations avec les familles.',
     NULL, 'super-tenant', 'super-tenant'),

    -- Activités parascolaires: both campuses
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000013', NULL,
     'ENABLED', 'SUPPORT', 'super-tenant',
     'Activités parascolaires', NULL,
     'Clubs, sorties pédagogiques, spectacles et célébrations des fêtes nationales. Inscriptions aux clubs début octobre.',
     NULL, 'super-tenant', 'super-tenant'),

    -- Orientation: secondary campus (Collège + Lycée)
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'DPT000014', NULL,
     'ENABLED', 'SUPPORT', 'super-tenant',
     'Orientation & Psychologie', 'SITE000002',
     'Orientation scolaire (filières du baccalauréat) et soutien psychologique aux élèves.',
     NULL, 'super-tenant', 'super-tenant');