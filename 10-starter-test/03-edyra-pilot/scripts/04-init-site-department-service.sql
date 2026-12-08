INSERT INTO "edyra-pilot".t_school_site (id, create_date, update_date, code, tenant, timezone, city, name, address,
                                         created_by, updated_by)
VALUES

    -- 1. Primary & Preschool campus (El Menzah 7)
    (nextval('"edyra-pilot".school_site_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SITE000001', 'super-tenant', 'Africa/Tunis', 'Ariana',
     'Campus El Menzah 7 — Préscolaire & Primaire',
     'Lot n°4 El Gammoudi, El Menzah 7, 2037 Ariana',
     'super-tenant', 'super-tenant'),

    -- 2. Middle & High School campus (Cité El Ghazela)
    (nextval('"edyra-pilot".school_site_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SITE000002', 'super-tenant', 'Africa/Tunis', 'Ariana',
     'Campus Cité El Ghazela — Collège & Lycée',
     'Lot Al Rihab N°5, Cité El Ghazela, Ariana',
     'super-tenant', 'super-tenant');

INSERT INTO "edyra-pilot".t_department (id, create_date, update_date, code, responsible_staff_code,
                                        status, department_type, tenant, name, site, description,
                                        image_path, created_by, updated_by)
VALUES

    -- ==================== ACADEMIC (4) ====================
    -- Site-specific: primary campus
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000001', NULL,
     'ENABLED', 'ACADEMIC', 'super-tenant',
     'Préscolaire & Primaire', 'I-SITE000001',
     'Département pédagogique du préscolaire (PS, MS, AP) et du primaire (1ère à 6ème année de base).',
     NULL, 'super-tenant', 'super-tenant'),

    -- Site-specific: secondary campus
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000002', NULL,
     'ENABLED', 'ACADEMIC', 'super-tenant',
     'Collège', 'I-SITE000002',
     'Département pédagogique du cycle préparatoire (7ème, 8ème et 9ème année de base).',
     NULL, 'super-tenant', 'super-tenant'),

    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000003', NULL,
     'ENABLED', 'ACADEMIC', 'super-tenant',
     'Lycée', 'I-SITE000002',
     'Département pédagogique du cycle secondaire (1ère tronc commun, 2ème, 3ème et 4ème secondaire — baccalauréat).',
     NULL, 'super-tenant', 'super-tenant'),

    -- Cross-campus: languages taught at both sites
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000004', NULL,
     'ENABLED', 'ACADEMIC', 'super-tenant',
     'Langues vivantes', NULL,
     'Département transversal des langues : arabe, français, anglais, italien et espagnol.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== ADMINISTRATIVE (3) — all cross-campus ====================
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000005', NULL,
     'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Direction générale', NULL,
     'Direction, pilotage stratégique et gouvernance du groupe scolaire.',
     NULL, 'super-tenant', 'super-tenant'),

    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000006', NULL,
     'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Scolarité', NULL,
     'Inscriptions, dossiers élèves, suivi de scolarité et communication familles.',
     NULL, 'super-tenant', 'super-tenant'),

    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000007', NULL,
     'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Comptabilité & Finance', NULL,
     'Facturation, paie, budget et gestion financière du groupe.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== TECHNICAL (1) — cross-campus ====================
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000008', NULL,
     'ENABLED', 'TECHNICAL', 'super-tenant',
     'Informatique & Systèmes', NULL,
     'Parc informatique, réseaux, plateformes numériques et support technique aux équipes.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== LOGISTICS (2) — cross-campus ====================
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000009', NULL,
     'ENABLED', 'LOGISTICS', 'super-tenant',
     'Cantine', NULL,
     'Restauration scolaire : menus hebdomadaires équilibrés, repas du mercredi réservés aux classes préparatoires.',
     NULL, 'super-tenant', 'super-tenant'),

    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000010', NULL,
     'ENABLED', 'LOGISTICS', 'super-tenant',
     'Maintenance & Entretien', NULL,
     'Entretien des locaux, des équipements et des espaces extérieurs des deux campus.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== HEALTH (1) — cross-campus ====================
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000011', NULL,
     'ENABLED', 'HEALTH', 'super-tenant',
     'Infirmerie', NULL,
     'Suivi médical des élèves, prise en charge des urgences et campagnes de vaccination.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== SUPPORT (3) ====================
    -- Vie scolaire: both campuses
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000012', NULL,
     'ENABLED', 'SUPPORT', 'super-tenant',
     'Vie scolaire', NULL,
     'Discipline, suivi de présence, médiation et relations avec les familles.',
     NULL, 'super-tenant', 'super-tenant'),

    -- Activités parascolaires: both campuses
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000013', NULL,
     'ENABLED', 'SUPPORT', 'super-tenant',
     'Activités parascolaires', NULL,
     'Clubs, sorties pédagogiques, spectacles et célébrations des fêtes nationales. Inscriptions aux clubs début octobre.',
     NULL, 'super-tenant', 'super-tenant'),

    -- Orientation: secondary campus (Collège + Lycée)
    (nextval('"edyra-pilot".department_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-DPT000014', NULL,
     'ENABLED', 'SUPPORT', 'super-tenant',
     'Orientation & Psychologie', 'I-SITE000002',
     'Orientation scolaire (filières du baccalauréat) et soutien psychologique aux élèves.',
     NULL, 'super-tenant', 'super-tenant');

INSERT INTO "edyra-pilot".t_service (id, create_date, update_date, code, department, responsible_staff_code,
                                     status, service_type, tenant, name, site, description,
                                     image_path, created_by, updated_by)
VALUES

    -- ==================== DPT000001 — Préscolaire & Primaire ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000001', 'I-DPT000001', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Enseignement préscolaire', NULL,
     'Accueil, éveil et préparation à l''entrée en primaire (PS, MS, AP).',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000002', 'I-DPT000001', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Enseignement primaire', NULL,
     'Classes de la 1ère à la 6ème année de base, suivi pédagogique et évaluations.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000002 — Collège ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000003', 'I-DPT000002', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Enseignement collège', NULL,
     'Classes de 7ème, 8ème et 9ème année de base ; préparation au diplôme de fin d''études de base.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000003 — Lycée ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000004', 'I-DPT000003', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Enseignement lycée', NULL,
     '1ère année secondaire (tronc commun), 2ème et 3ème secondaire — filières Mathématiques, Sciences expérimentales, Économie et Lettres.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000005', 'I-DPT000003', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Préparation baccalauréat', NULL,
     '4ème année secondaire (Terminale) : révisions intensives et examens blancs du baccalauréat tunisien.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000004 — Langues vivantes ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000006', 'I-DPT000004', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Arabe', NULL, 'Enseignement de la langue arabe, de la littérature et de la culture.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000007', 'I-DPT000004', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Français', NULL, 'Enseignement renforcé du français, langue principale d''enseignement.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000008', 'I-DPT000004', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Anglais', NULL, 'Enseignement de l''anglais, langue vivante 1.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000009', 'I-DPT000004', NULL, 'ENABLED', 'PEDAGOGICAL', 'super-tenant',
     'Italien & Espagnol', NULL, 'Langues vivantes 2 et 3 proposées au lycée.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000005 — Direction générale ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000010', 'I-DPT000005', NULL, 'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'I-SECrétariat de direction', NULL, 'Accueil de la direction, gestion du courrier et des rendez-vous.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000011', 'I-DPT000005', NULL, 'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Communication institutionnelle', NULL,
     'Communication externe, réseaux sociaux, relations presse et partenariats.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000006 — Scolarité ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000012', 'I-DPT000006', NULL, 'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Inscriptions & admissions', NULL,
     'Campagnes d''inscription (janvier–avril), traitement des dossiers et listes d''attente.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000013', 'I-DPT000006', NULL, 'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Suivi de scolarité', NULL, 'Dossiers élèves, attestations, certificats de scolarité.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000014', 'I-DPT000006', NULL, 'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Archives scolaires', NULL, 'Archivage des bulletins, livrets et dossiers historiques.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000007 — Comptabilité & Finance ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000015', 'I-DPT000007', NULL, 'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Facturation & recouvrement', NULL,
     'Émission des factures de scolarité, cantine et garderie ; suivi des paiements.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000016', 'I-DPT000007', NULL, 'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Paie & ressources humaines', NULL, 'Gestion de la paie, des contrats et des congés du personnel.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000017', 'I-DPT000007', NULL, 'ENABLED', 'ADMINISTRATIVE', 'super-tenant',
     'Budget & trésorerie', NULL, 'Élaboration du budget annuel, suivi des dépenses et trésorerie.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000008 — Informatique & Systèmes ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000018', 'I-DPT000008', NULL, 'ENABLED', 'TECHNICAL', 'super-tenant',
     'Support informatique', NULL,
     'Assistance aux enseignants et au personnel administratif (postes, imprimantes, comptes).',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000019', 'I-DPT000008', NULL, 'ENABLED', 'TECHNICAL', 'super-tenant',
     'Réseaux & infrastructure', NULL, 'Maintenance du réseau, Wi-Fi, serveurs et téléphonie.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000020', 'I-DPT000008', NULL, 'ENABLED', 'TECHNICAL', 'super-tenant',
     'Plateformes numériques', NULL,
     'Gestion de la plateforme edyra-pilot, du site web et des outils numériques pédagogiques.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000009 — Cantine ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000021', 'I-DPT000009', NULL, 'ENABLED', 'LOGISTICAL', 'super-tenant',
     'Restauration scolaire', NULL,
     'Menus hebdomadaires équilibrés du lundi au vendredi ; repas du mercredi réservés aux classes préparatoires.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000010 — Maintenance & Entretien ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000022', 'I-DPT000010', NULL, 'ENABLED', 'LOGISTICAL', 'super-tenant',
     'Maintenance bâtiments', NULL, 'Maintenance préventive et curative des bâtiments et équipements.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000023', 'I-DPT000010', NULL, 'ENABLED', 'LOGISTICAL', 'super-tenant',
     'Entretien & propreté', NULL, 'Nettoyage quotidien des salles, sanitaires et espaces communs.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000024', 'I-DPT000010', NULL, 'ENABLED', 'LOGISTICAL', 'super-tenant',
     'Transport scolaire', NULL, 'Circuits de bus scolaires, coordination avec les familles.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000011 — Infirmerie ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000025', 'I-DPT000011', NULL, 'ENABLED', 'SUPPORT', 'super-tenant',
     'Soins infirmiers', NULL, 'Suivi médical, prise en charge des urgences et campagnes de vaccination.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000012 — Vie scolaire ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000026', 'I-DPT000012', NULL, 'ENABLED', 'SUPPORT', 'super-tenant',
     'Discipline & présence', NULL, 'Suivi de l''assiduité, gestion des absences et de la discipline.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000027', 'I-DPT000012', NULL, 'ENABLED', 'SUPPORT', 'super-tenant',
     'Relations familles', NULL, 'Communication parents-école, réunions et médiation.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000013 — Activités parascolaires ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000028', 'I-DPT000013', NULL, 'ENABLED', 'SUPPORT', 'super-tenant',
     'Clubs & activités', NULL, 'Clubs sportifs, artistiques et scientifiques ; inscriptions début octobre.',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000029', 'I-DPT000013', NULL, 'ENABLED', 'SUPPORT', 'super-tenant',
     'Sorties & événements', NULL, 'Sorties pédagogiques (plage, culture), spectacles et fêtes nationales.',
     NULL, 'super-tenant', 'super-tenant'),

    -- ==================== DPT000014 — Orientation & Psychologie ====================
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000030', 'I-DPT000014', NULL, 'ENABLED', 'SUPPORT', 'super-tenant',
     'Orientation scolaire', NULL,
     'Orientation vers les filières du baccalauréat (Mathématiques, Sciences, Économie, Lettres…).',
     NULL, 'super-tenant', 'super-tenant'),
    (nextval('"edyra-pilot".service_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SVC000031', 'I-DPT000014', NULL, 'ENABLED', 'SUPPORT', 'super-tenant',
     'Soutien psychologique', NULL, 'Accompagnement individuel et ateliers de bien-être pour les élèves.',
     NULL, 'super-tenant', 'super-tenant');
