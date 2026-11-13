INSERT INTO "edyra-pilot".t_parent
(birth_date, preferred_language, receive_email_notifications, receive_push_notifications, receive_sms_notifications,
 id, create_date, update_date, code, gender, phone, phone_alt, postal_code, title,
 account_code, first_name, last_name, national_identifier, tenant, city, country, email,
 employer, nationality, occupation, address, image_path, status, created_by, updated_by)
VALUES
    -- BEN ALI (single mother — Yasmine BEN ALI)
    ('1985-05-12', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000001', 'FEMALE', '+216 22 300 001', NULL, '2037', 'Mme.', NULL, 'Ines', 'ZOUARI', '05123456', 'super-tenant',
     'Ariana', 'Tunisia', 'ines.zouari@email.tn', 'Ministère de la Santé', 'Tunisienne', 'Fonctionnaire', 'El Menzah 6, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- TRABELSI-M (Adam TRABELSI)
    ('1982-03-08', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000002', 'MALE', '+216 22 300 002', NULL, '2083', 'M.', NULL, 'Mohamed', 'TRABELSI', '05123457', 'super-tenant',
     'Ariana', 'Tunisia', 'mohamed.trabelsi@email.tn', 'STEG', 'Tunisienne', 'Ingénieur', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1984-07-15', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000003', 'FEMALE', '+216 22 300 003', NULL, '2083', 'Mme.', NULL, 'Sonia', 'KHELIFI', '05123458', 'super-tenant',
     'Ariana', 'Tunisia', 'sonia.khelifi@email.tn', 'Ministère de l''Éducation', 'Tunisienne', 'Enseignante', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- HAMDI (Lina 1A, Ines 6A)
    ('1980-11-22', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000004', 'MALE', '+216 22 300 004', NULL, '2037', 'M.', NULL, 'Sami', 'HAMDI', '05123459', 'super-tenant',
     'Ariana', 'Tunisia', 'sami.hamdi@email.tn', 'Banque BIAT', 'Tunisienne', 'Directeur agence', 'El Menzah 7, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1983-02-14', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000005', 'FEMALE', '+216 22 300 005', NULL, '2037', 'Mme.', NULL, 'Fatma', 'BEN KHALED', '05123460', 'super-tenant',
     'Ariana', 'Tunisia', 'fatma.benk@email.tn', NULL, 'Tunisienne', 'Femme au foyer', 'El Menzah 7, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- BEN SALAH-N (Rayan PS-A)
    ('1978-09-30', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000006', 'MALE', '+216 22 300 006', NULL, '2037', 'M.', NULL, 'Nizar', 'BEN SALAH', '05123461', 'super-tenant',
     'Ariana', 'Tunisia', 'nizar.bensalah@email.tn', 'Tunisair', 'Tunisienne', 'Pilote', 'El Menzah 7, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1981-12-05', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000007', 'FEMALE', '+216 22 300 007', NULL, '2037', 'Mme.', NULL, 'Dorra', 'SAIDI', '05123462', 'super-tenant',
     'Ariana', 'Tunisia', 'dorra.saidi@email.tn', 'Clinique Les Oliviers', 'Tunisienne', 'Médecin', 'El Menzah 7, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- BOUAZIZI (Mayssa PS-A, Malek 1A)
    ('1979-06-18', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000008', 'MALE', '+216 22 300 008', NULL, '2083', 'M.', NULL, 'Hatem', 'BOUAZIZI', '05123463', 'super-tenant',
     'Ariana', 'Tunisia', 'hatem.bouazizi@email.tn', 'Tunisie Telecom', 'Tunisienne', 'Chef de projet', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1982-01-27', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000009', 'FEMALE', '+216 22 300 009', NULL, '2083', 'Mme.', NULL, 'Naima', 'BEN ALI', '05123464', 'super-tenant',
     'Ariana', 'Tunisia', 'naima.benali@email.tn', 'Pharmacie Centrale', 'Tunisienne', 'Pharmacienne', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- GHARBI (Wassim PS-A, Yasmine G. 1A, Bilel G. 6A)
    ('1977-04-09', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000010', 'MALE', '+216 22 300 010', NULL, '2083', 'M.', NULL, 'Karim', 'GHARBI', '05123465', 'super-tenant',
     'Ariana', 'Tunisia', 'karim.gharbi@email.tn', 'Ministère de l''Intérieur', 'Tunisienne', 'Commissaire', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1980-08-11', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000011', 'FEMALE', '+216 22 300 011', NULL, '2083', 'Mme.', NULL, 'Amel', 'BEN YOUSSEF', '05123466', 'super-tenant',
     'Ariana', 'Tunisia', 'amel.benyoussef@email.tn', NULL, 'Tunisienne', 'Femme au foyer', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- MANSOURI (Aya PS-A, Bilel M. 1A, Salma M. 6A)
    ('1976-10-04', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000012', 'MALE', '+216 22 300 012', NULL, '2083', 'M.', NULL, 'Ahmed', 'MANSOURI', '05123467', 'super-tenant',
     'Ariana', 'Tunisia', 'ahmed.mansouri@email.tn', 'SOTETEL', 'Tunisienne', 'Directeur technique', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1979-02-16', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000013', 'FEMALE', '+216 22 300 013', NULL, '2083', 'Mme.', NULL, 'Khadija', 'TRABELSI', '05123468', 'super-tenant',
     'Ariana', 'Tunisia', 'khadija.trabelsi@email.tn', NULL, 'Tunisienne', 'Femme au foyer', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- CHAABANE (Mohamed Aziz PS-A, Oussama 1A, Maryem 6A) — DIVORCED
    ('1975-07-23', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000014', 'MALE', '+216 22 300 014', NULL, '2037', 'M.', NULL, 'Youssef', 'CHAABANE', '05123469', 'super-tenant',
     'Tunis', 'Tunisia', 'youssef.chaabane@email.tn', 'Ministère des Finances', 'Tunisienne', 'Inspecteur', 'Centre-ville, Tunis', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1978-09-12', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000015', 'FEMALE', '+216 22 300 015', NULL, '2037', 'Mme.', NULL, 'Samira', 'BEN JEMAA', '05123470', 'super-tenant',
     'Ariana', 'Tunisia', 'samira.benjemaa@email.tn', 'Clinique Amen', 'Tunisienne', 'Infirmière', 'El Menzah 5, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- RIAHI (Nour PS-A, Sirine 1A, Youssef R. 6A)
    ('1981-05-30', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000016', 'MALE', '+216 22 300 016', NULL, '2083', 'M.', NULL, 'Mehdi', 'RIAHI', '05123471', 'super-tenant',
     'Ariana', 'Tunisia', 'mehdi.riahi@email.tn', 'Tunisie Câbles', 'Tunisienne', 'Ingénieur électricien', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1983-11-18', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000017', 'FEMALE', '+216 22 300 017', NULL, '2083', 'Mme.', NULL, 'Hela', 'BEN SASSI', '05123472', 'super-tenant',
     'Ariana', 'Tunisia', 'hela.bensassi@email.tn', 'Banque UIB', 'Tunisienne', 'Chargée de clientèle', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- KHELIFI (Youssef K. PS-A, Amine K. 1A, Karim K. 6A)
    ('1978-12-25', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000018', 'MALE', '+216 22 300 018', NULL, '2083', 'M.', NULL, 'Walid', 'KHELIFI', '05123473', 'super-tenant',
     'Ariana', 'Tunisia', 'walid.khelifi@email.tn', 'Ministère de la Défense', 'Tunisienne', 'Officier', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1981-03-10', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000019', 'FEMALE', '+216 22 300 019', NULL, '2083', 'Mme.', NULL, 'Leila', 'MANSOURI', '05123474', 'super-tenant',
     'Ariana', 'Tunisia', 'leila.mansouri@email.tn', NULL, 'Tunisienne', 'Femme au foyer', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- BEN SALAH-T (Mariem 1A, Amine B.S. 6A)
    ('1976-08-22', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000020', 'MALE', '+216 22 300 020', NULL, '2037', 'M.', NULL, 'Tarek', 'BEN SALAH', '05123475', 'super-tenant',
     'Ariana', 'Tunisia', 'tarek.bensalah@email.tn', 'Groupe Poulina', 'Tunisienne', 'Directeur commercial', 'El Menzah 7, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1979-01-14', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000021', 'FEMALE', '+216 22 300 021', NULL, '2037', 'Mme.', NULL, 'Salma', 'BEN ALI', '05123476', 'super-tenant',
     'Ariana', 'Tunisia', 'salma.benali@email.tn', 'Lycée El Menzah', 'Tunisienne', 'Professeure', 'El Menzah 7, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- FERCHICHI (Nourhène 1A, Yasmine F. 6A)
    ('1979-10-27', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000022', 'MALE', '+216 22 300 022', NULL, '2083', 'M.', NULL, 'Ali', 'FERCHICHI', '05123477', 'super-tenant',
     'Ariana', 'Tunisia', 'ali.ferchichi@email.tn', 'Banque BH', 'Tunisienne', 'Directeur d''agence', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1982-04-03', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000023', 'FEMALE', '+216 22 300 023', NULL, '2083', 'Mme.', NULL, 'Leila', 'BEN AMOR', '05123478', 'super-tenant',
     'Ariana', 'Tunisia', 'leila.benamor@email.tn', NULL, 'Tunisienne', 'Femme au foyer', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- TRABELSI-N (Ilyes 1A, Mohamed Ali T. 6A)
    ('1980-06-19', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000024', 'MALE', '+216 22 300 024', NULL, '2083', 'M.', NULL, 'Nabil', 'TRABELSI', '05123479', 'super-tenant',
     'Ariana', 'Tunisia', 'nabil.trabelsi@email.tn', 'CNAM', 'Tunisienne', 'Cadre', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1983-09-07', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000025', 'FEMALE', '+216 22 300 025', NULL, '2083', 'Mme.', NULL, 'Yosra', 'HAMDI', '05123480', 'super-tenant',
     'Ariana', 'Tunisia', 'yosra.hamdi@email.tn', 'Hôpital Charles-Nicolle', 'Tunisienne', 'Infirmière', 'Cité El Ghazela, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),

    -- BEN AMOR (Rahma 1A, Nour B.A. 6A)
    ('1981-08-16', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000026', 'MALE', '+216 22 300 026', NULL, '2037', 'M.', NULL, 'Samir', 'BEN AMOR', '05123481', 'super-tenant',
     'Ariana', 'Tunisia', 'samir.benamor@email.tn', 'Ministère de l''Agriculture', 'Tunisienne', 'Ingénieur agronome', 'El Menzah 6, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant'),
    ('1984-12-11', 'FR', TRUE, TRUE, TRUE, nextval('"edyra-pilot".parent_sequence'), '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PRT000027', 'FEMALE', '+216 22 300 027', NULL, '2037', 'Mme.', NULL, 'Yosra', 'TRABELSI', '05123482', 'super-tenant',
     'Ariana', 'Tunisia', 'yosra.trabelsi@email.tn', 'Lycée Ariana', 'Tunisienne', 'Professeure', 'El Menzah 6, Ariana', NULL, 'ENABLED', 'super-tenant', 'super-tenant');


