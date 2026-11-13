INSERT INTO "edyra-pilot".t_school_class
(max_students, id, status, create_date, update_date, code, home_room, level, school_year, section, name, tenant, description, created_by, updated_by)
VALUES

    -- ══════════════════════ PRÉSCOLAIRE ══════════════════════
    -- PS (SCL000001)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000001', NULL, 'SCL000001', 'SY-2026-2027', NULL, 'PS-A', 'super-tenant', 'Petite section A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000002', NULL, 'SCL000001', 'SY-2026-2027', NULL, 'PS-B', 'super-tenant', 'Petite section B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000003', NULL, 'SCL000001', 'SY-2026-2027', NULL, 'PS-C', 'super-tenant', 'Petite section C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000004', NULL, 'SCL000001', 'SY-2026-2027', NULL, 'PS-D', 'super-tenant', 'Petite section D', 'super-tenant', 'super-tenant'),

    -- MS (SCL000002)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000005', NULL, 'SCL000002', 'SY-2026-2027', NULL, 'MS-A', 'super-tenant', 'Moyenne section A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000006', NULL, 'SCL000002', 'SY-2026-2027', NULL, 'MS-B', 'super-tenant', 'Moyenne section B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000007', NULL, 'SCL000002', 'SY-2026-2027', NULL, 'MS-C', 'super-tenant', 'Moyenne section C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000008', NULL, 'SCL000002', 'SY-2026-2027', NULL, 'MS-D', 'super-tenant', 'Moyenne section D', 'super-tenant', 'super-tenant'),

    -- AP (SCL000003)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000009', NULL, 'SCL000003', 'SY-2026-2027', NULL, 'AP-A', 'super-tenant', 'Année préparatoire A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000010', NULL, 'SCL000003', 'SY-2026-2027', NULL, 'AP-B', 'super-tenant', 'Année préparatoire B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000011', NULL, 'SCL000003', 'SY-2026-2027', NULL, 'AP-C', 'super-tenant', 'Année préparatoire C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000012', NULL, 'SCL000003', 'SY-2026-2027', NULL, 'AP-D', 'super-tenant', 'Année préparatoire D', 'super-tenant', 'super-tenant'),

    -- ══════════════════════ PRIMAIRE ══════════════════════
    -- 1ère année (SCL000004)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000013', NULL, 'SCL000004', 'SY-2026-2027', NULL, '1A', 'super-tenant', '1ère année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000014', NULL, 'SCL000004', 'SY-2026-2027', NULL, '1B', 'super-tenant', '1ère année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000015', NULL, 'SCL000004', 'SY-2026-2027', NULL, '1C', 'super-tenant', '1ère année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000016', NULL, 'SCL000004', 'SY-2026-2027', NULL, '1D', 'super-tenant', '1ère année de base — D', 'super-tenant', 'super-tenant'),

    -- 2ème année (SCL000005)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000017', NULL, 'SCL000005', 'SY-2026-2027', NULL, '2A', 'super-tenant', '2ème année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000018', NULL, 'SCL000005', 'SY-2026-2027', NULL, '2B', 'super-tenant', '2ème année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000019', NULL, 'SCL000005', 'SY-2026-2027', NULL, '2C', 'super-tenant', '2ème année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000020', NULL, 'SCL000005', 'SY-2026-2027', NULL, '2D', 'super-tenant', '2ème année de base — D', 'super-tenant', 'super-tenant'),

    -- 3ème année (SCL000006)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000021', NULL, 'SCL000006', 'SY-2026-2027', NULL, '3A', 'super-tenant', '3ème année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000022', NULL, 'SCL000006', 'SY-2026-2027', NULL, '3B', 'super-tenant', '3ème année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000023', NULL, 'SCL000006', 'SY-2026-2027', NULL, '3C', 'super-tenant', '3ème année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000024', NULL, 'SCL000006', 'SY-2026-2027', NULL, '3D', 'super-tenant', '3ème année de base — D', 'super-tenant', 'super-tenant'),

    -- 4ème année (SCL000007)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000025', NULL, 'SCL000007', 'SY-2026-2027', NULL, '4A', 'super-tenant', '4ème année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000026', NULL, 'SCL000007', 'SY-2026-2027', NULL, '4B', 'super-tenant', '4ème année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000027', NULL, 'SCL000007', 'SY-2026-2027', NULL, '4C', 'super-tenant', '4ème année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000028', NULL, 'SCL000007', 'SY-2026-2027', NULL, '4D', 'super-tenant', '4ème année de base — D', 'super-tenant', 'super-tenant'),

    -- 5ème année (SCL000008)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000029', NULL, 'SCL000008', 'SY-2026-2027', NULL, '5A', 'super-tenant', '5ème année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000030', NULL, 'SCL000008', 'SY-2026-2027', NULL, '5B', 'super-tenant', '5ème année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000031', NULL, 'SCL000008', 'SY-2026-2027', NULL, '5C', 'super-tenant', '5ème année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000032', NULL, 'SCL000008', 'SY-2026-2027', NULL, '5D', 'super-tenant', '5ème année de base — D', 'super-tenant', 'super-tenant'),

    -- 6ème année (SCL000009)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000033', NULL, 'SCL000009', 'SY-2026-2027', NULL, '6A', 'super-tenant', '6ème année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000034', NULL, 'SCL000009', 'SY-2026-2027', NULL, '6B', 'super-tenant', '6ème année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000035', NULL, 'SCL000009', 'SY-2026-2027', NULL, '6C', 'super-tenant', '6ème année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000036', NULL, 'SCL000009', 'SY-2026-2027', NULL, '6D', 'super-tenant', '6ème année de base — D', 'super-tenant', 'super-tenant'),

    -- ══════════════════════ COLLÈGE ══════════════════════
    -- 7ème année (SCL000010)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000037', NULL, 'SCL000010', 'SY-2026-2027', NULL, '7A', 'super-tenant', '7ème année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000038', NULL, 'SCL000010', 'SY-2026-2027', NULL, '7B', 'super-tenant', '7ème année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000039', NULL, 'SCL000010', 'SY-2026-2027', NULL, '7C', 'super-tenant', '7ème année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000040', NULL, 'SCL000010', 'SY-2026-2027', NULL, '7D', 'super-tenant', '7ème année de base — D', 'super-tenant', 'super-tenant'),

    -- 8ème année (SCL000011)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000041', NULL, 'SCL000011', 'SY-2026-2027', NULL, '8A', 'super-tenant', '8ème année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000042', NULL, 'SCL000011', 'SY-2026-2027', NULL, '8B', 'super-tenant', '8ème année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000043', NULL, 'SCL000011', 'SY-2026-2027', NULL, '8C', 'super-tenant', '8ème année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000044', NULL, 'SCL000011', 'SY-2026-2027', NULL, '8D', 'super-tenant', '8ème année de base — D', 'super-tenant', 'super-tenant'),

    -- 9ème année (SCL000012)
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000045', NULL, 'SCL000012', 'SY-2026-2027', NULL, '9A', 'super-tenant', '9ème année de base — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000046', NULL, 'SCL000012', 'SY-2026-2027', NULL, '9B', 'super-tenant', '9ème année de base — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000047', NULL, 'SCL000012', 'SY-2026-2027', NULL, '9C', 'super-tenant', '9ème année de base — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000048', NULL, 'SCL000012', 'SY-2026-2027', NULL, '9D', 'super-tenant', '9ème année de base — D', 'super-tenant', 'super-tenant'),

    -- ══════════════════════ LYCÉE ══════════════════════
    -- 1ère secondaire — Tronc commun (SCL000013) — pas de section
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000049', NULL, 'SCL000013', 'SY-2026-2027', NULL, '1SEC-A', 'super-tenant', '1ère secondaire (Tronc commun) — A', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000050', NULL, 'SCL000013', 'SY-2026-2027', NULL, '1SEC-B', 'super-tenant', '1ère secondaire (Tronc commun) — B', 'super-tenant', 'super-tenant'),
    (27, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000051', NULL, 'SCL000013', 'SY-2026-2027', NULL, '1SEC-C', 'super-tenant', '1ère secondaire (Tronc commun) — C', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000052', NULL, 'SCL000013', 'SY-2026-2027', NULL, '1SEC-D', 'super-tenant', '1ère secondaire (Tronc commun) — D', 'super-tenant', 'super-tenant'),

    -- 2ème secondaire (SCL000014) — 4 sections
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000053', NULL, 'SCL000014', 'SY-2026-2027', 'SEC-MATH', '2SEC-MATH', 'super-tenant', '2ème secondaire — Mathématiques', 'super-tenant', 'super-tenant'),
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000054', NULL, 'SCL000014', 'SY-2026-2027', 'SEC-SE', '2SEC-SE', 'super-tenant', '2ème secondaire — Sciences Expérimentales', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000055', NULL, 'SCL000014', 'SY-2026-2027', 'SEC-EG', '2SEC-EG', 'super-tenant', '2ème secondaire — Économie et Gestion', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000056', NULL, 'SCL000014', 'SY-2026-2027', 'SEC-LET', '2SEC-LET', 'super-tenant', '2ème secondaire — Lettres', 'super-tenant', 'super-tenant'),

    -- 3ème secondaire (SCL000015) — 4 sections
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000057', NULL, 'SCL000015', 'SY-2026-2027', 'SEC-MATH', '3SEC-MATH', 'super-tenant', '3ème secondaire — Mathématiques', 'super-tenant', 'super-tenant'),
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000058', NULL, 'SCL000015', 'SY-2026-2027', 'SEC-SE', '3SEC-SE', 'super-tenant', '3ème secondaire — Sciences Expérimentales', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000059', NULL, 'SCL000015', 'SY-2026-2027', 'SEC-EG', '3SEC-EG', 'super-tenant', '3ème secondaire — Économie et Gestion', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000060', NULL, 'SCL000015', 'SY-2026-2027', 'SEC-LET', '3SEC-LET', 'super-tenant', '3ème secondaire — Lettres', 'super-tenant', 'super-tenant'),

    -- 4ème secondaire (SCL000016) — 4 sections
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000061', NULL, 'SCL000016', 'SY-2026-2027', 'SEC-MATH', '4SEC-MATH', 'super-tenant', '4ème secondaire (Terminale) — Mathématiques', 'super-tenant', 'super-tenant'),
    (30, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000062', NULL, 'SCL000016', 'SY-2026-2027', 'SEC-SE', '4SEC-SE', 'super-tenant', '4ème secondaire (Terminale) — Sciences Expérimentales', 'super-tenant', 'super-tenant'),
    (28, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000063', NULL, 'SCL000016', 'SY-2026-2027', 'SEC-EG', '4SEC-EG', 'super-tenant', '4ème secondaire (Terminale) — Économie et Gestion', 'super-tenant', 'super-tenant'),
    (25, nextval('"edyra-pilot".school_class_sequence'), 'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00', 'CLS000064', NULL, 'SCL000016', 'SY-2026-2027', 'SEC-LET', '4SEC-LET', 'super-tenant', '4ème secondaire (Terminale) — Lettres', 'super-tenant', 'super-tenant');