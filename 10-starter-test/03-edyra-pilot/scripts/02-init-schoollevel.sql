-- ============================================================
-- 1. Seed — 16 levels
--    cycle ∈ { PRESCHOOL, ELEMENTARY, MIDDLE, HIGH }  (IEnumSchoolCycle)
--    status = ENABLED | tenant = super-tenant
--    code   = SCL000001 … SCL000016
-- ============================================================
INSERT INTO "edyra-pilot".t_school_level (capacity, max_age, min_age, order_index, id, create_date, update_date,
                                          color_code, code, cycle, end_grade, start_grade, icon, tenant, name,
                                          description,
                                          status, created_by, updated_by)
VALUES

    -- ==================== PRESCHOOL (3 niveaux) ====================
    (25, 4, 3, 1, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#FFB6C1', 'I-SCL000001', 'PRESCHOOL', 'PS', 'PS', 'baby', 'super-tenant',
     'Petite Section (PS)',
     'Première année du préscolaire, accueil des enfants de 3 à 4 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (25, 5, 4, 2, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#FFB6C1', 'I-SCL000002', 'PRESCHOOL', 'MS', 'MS', 'baby', 'super-tenant',
     'Moyenne Section (MS)',
     'Deuxième année du préscolaire, enfants de 4 à 5 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (25, 6, 5, 3, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#FFB6C1', 'I-SCL000003', 'PRESCHOOL', 'AP', 'AP', 'baby', 'super-tenant',
     'Année Préparatoire (AP)',
     'Dernière année du préscolaire, préparation à l''entrée en primaire, enfants de 5 à 6 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    -- ==================== ELEMENTARY (6 niveaux) ====================
    (30, 7, 6, 4, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#4CAF50', 'I-SCL000004', 'ELEMENTARY', '1', '1', 'book-open', 'super-tenant',
     '1ère année de base',
     'Première année de l''enseignement primaire, enfants de 6 à 7 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (30, 8, 7, 5, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#4CAF50', 'I-SCL000005', 'ELEMENTARY', '2', '2', 'book-open', 'super-tenant',
     '2ème année de base',
     'Deuxième année du primaire, enfants de 7 à 8 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (30, 9, 8, 6, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#4CAF50', 'I-SCL000006', 'ELEMENTARY', '3', '3', 'book-open', 'super-tenant',
     '3ème année de base',
     'Troisième année du primaire, enfants de 8 à 9 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (30, 10, 9, 7, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#4CAF50', 'I-SCL000007', 'ELEMENTARY', '4', '4', 'book-open', 'super-tenant',
     '4ème année de base',
     'Quatrième année du primaire, enfants de 9 à 10 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (30, 11, 10, 8, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#4CAF50', 'I-SCL000008', 'ELEMENTARY', '5', '5', 'book-open', 'super-tenant',
     '5ème année de base',
     'Cinquième année du primaire, enfants de 10 à 11 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (30, 12, 11, 9, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#4CAF50', 'I-SCL000009', 'ELEMENTARY', '6', '6', 'book-open', 'super-tenant',
     '6ème année de base',
     'Dernière année du primaire, préparation au concours de la sixième, enfants de 11 à 12 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    -- ==================== MIDDLE (3 niveaux) ====================
    (30, 13, 12, 10, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#2196F3', 'I-SCL000010', 'MIDDLE', '7', '7', 'pencil', 'super-tenant',
     '7ème année de base',
     'Première année du collège, enfants de 12 à 13 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (30, 14, 13, 11, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#2196F3', 'I-SCL000011', 'MIDDLE', '8', '8', 'pencil', 'super-tenant',
     '8ème année de base',
     'Deuxième année du collège, enfants de 13 à 14 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (30, 15, 14, 12, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#2196F3', 'I-SCL000012', 'MIDDLE', '9', '9', 'pencil', 'super-tenant',
     '9ème année de base',
     'Dernière année du collège, préparation au diplôme de fin d''études de l''enseignement de base, enfants de 14 à 15 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    -- ==================== HIGH (4 niveaux) ====================
    (35, 16, 15, 13, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#9C27B0', 'I-SCL000013', 'HIGH', '1SEC', '1SEC', 'graduation-cap', 'super-tenant',
     '1ère année secondaire (Tronc commun)',
     'Année de tronc commun du lycée, orientation vers les filières du baccalauréat, élèves de 15 à 16 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (35, 17, 16, 14, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#9C27B0', 'I-SCL000014', 'HIGH', '2SEC', '2SEC', 'graduation-cap', 'super-tenant',
     '2ème année secondaire',
     'Première année de spécialisation (Mathématiques, Sciences, Économie, Lettres...), élèves de 16 à 17 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (35, 18, 17, 15, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#9C27B0', 'I-SCL000015', 'HIGH', '3SEC', '3SEC', 'graduation-cap', 'super-tenant',
     '3ème année secondaire',
     'Deuxième année de spécialisation, élèves de 17 à 18 ans.',
     'ENABLED', 'super-tenant', 'super-tenant'),

    (35, 19, 18, 16, nextval('"edyra-pilot".school_level_sequence'),
     '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     '#9C27B0', 'I-SCL000016', 'HIGH', '4SEC', '4SEC', 'graduation-cap', 'super-tenant',
     '4ème année secondaire (Terminale - Baccalauréat)',
     'Année du baccalauréat tunisien, élèves de 18 à 19 ans.',
     'ENABLED', 'super-tenant', 'super-tenant');


-- ============================================================
-- 2. Verify
-- ============================================================
SELECT order_index, code, cycle, name, min_age, max_age, status
FROM "edyra-pilot".t_school_level
ORDER BY order_index;
