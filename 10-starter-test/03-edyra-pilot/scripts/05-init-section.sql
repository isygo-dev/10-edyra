INSERT INTO "edyra-pilot".t_school_section (id, status, create_date, update_date, code, name, tenant, description,
                                            created_by, updated_by)
VALUES

    -- 1. Mathématiques (رياضيات)
    (nextval('"edyra-pilot".school_section_sequence'),
     'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SEC-MATH', 'Mathématiques', 'super-tenant',
     'I-SECtion Mathématiques — forte dominante en mathématiques, physique et sciences de la vie et de la Terre. Vocation : sciences exactes et abstraites. Débouchés : classes préparatoires MP/PC, ENIT, Polytechnique.',
     'super-tenant', 'super-tenant'),

    -- 2. Sciences Expérimentales (علوم تجريبية)
    (nextval('"edyra-pilot".school_section_sequence'),
     'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SEC-SE', 'Sciences Expérimentales', 'super-tenant',
     'I-SECtion Sciences Expérimentales — dominante en sciences de la vie et de la Terre, physique et mathématiques. Vocation : sciences du vivant et expérimentales. Débouchés : Médecine, Pharmacie, Médecine vétérinaire, INSAT.',
     'super-tenant', 'super-tenant'),

    -- 3. Économie et Gestion (اقتصاد وتصرف)
    (nextval('"edyra-pilot".school_section_sequence'),
     'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SEC-EG', 'Économie et Gestion', 'super-tenant',
     'I-SECtion Économie et Gestion — dominante en économie, gestion et mathématiques. Vocation : sciences économiques et de gestion. Débouchés : IHEC, ISG, ISCAE, ENA, Sciences de gestion.',
     'super-tenant', 'super-tenant'),

    -- 4. Sciences Techniques (علوم تقنية)
    (nextval('"edyra-pilot".school_section_sequence'),
     'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SEC-ST', 'Sciences Techniques', 'super-tenant',
     'I-SECtion Sciences Techniques — dominante en technologie, mathématiques et physique. Vocation : sciences et technologies industrielles. Débouchés : écoles d''ingénieurs, INSAT, cycles techniques universitaires.',
     'super-tenant', 'super-tenant'),

    -- 5. Lettres (آداب)
    (nextval('"edyra-pilot".school_section_sequence'),
     'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SEC-LET', 'Lettres', 'super-tenant',
     'I-SECtion Lettres — dominante en philosophie, arabe et histoire-géographie. Vocation : humanités, langues, philosophie. Débouchés : Lettres, Droit, Sciences humaines, ISLT, ISG.',
     'super-tenant', 'super-tenant'),

    -- 6. Sciences de l'Informatique (علوم إعلامية)
    (nextval('"edyra-pilot".school_section_sequence'),
     'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SEC-SI', 'Sciences de l''Informatique', 'super-tenant',
     'I-SECtion Sciences de l''Informatique — dominante en algorithmique, programmation et mathématiques. Vocation : informatique et sciences du numérique. Débouchés : écoles d''ingénieurs en informatique, licences en sciences de l''informatique.',
     'super-tenant', 'super-tenant'),

    -- 7. Sport (رياضة)
    (nextval('"edyra-pilot".school_section_sequence'),
     'ACTIVE', '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'I-SEC-SPT', 'Sport', 'super-tenant',
     'I-SECtion Sport — spécialisation sportive et sciences biologiques. Vocation : sport de haut niveau et sciences du sport. Débouchés : ISSEP, STAPS, carrières sportives et encadrement.',
     'super-tenant', 'super-tenant');
