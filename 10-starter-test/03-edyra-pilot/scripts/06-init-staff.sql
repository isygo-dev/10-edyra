INSERT INTO "edyra-pilot".t_staff
(birth_date, contract_end_date, contract_start_date, fte, hire_date, probation_end_date, remaining_leave_days, weekly_hours, id, manager, create_date, update_date, contract_type, role, status, workload, code, emergency_contact_phone, gender, phone, postal_code, title, first_name, grade, last_name, national_identifier, staff_category, tenant, city, country, department, email, emergency_contact_name, job_title, service, site, work_schedule, notes, address, image_path, created_by, updated_by)
VALUES

    -- ==================== TEACHERS (20) ====================
    ('1982-04-12', NULL, '2010-09-01', 1.0, '2010-09-01', NULL, 25, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000001', '+216 98 200 101', 'FEMALE', '+216 22 200 001', '2037', 'Mme.', 'Fatma', 'Professeur principal', 'BEN SALAH', '00112201', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000004', 'fatma.bensalah@lafontaine.tn', 'Ahmed BEN SALAH', 'Enseignante en langue arabe', 'SVC000006', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Rue du Lac Turkana, Les Berges du Lac, Tunis', NULL, 'super-tenant', 'super-tenant'),

    ('1978-08-22', NULL, '2005-09-01', 1.0, '2005-09-01', NULL, 28, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000002', '+216 98 200 102', 'MALE', '+216 22 200 002', '2083', 'M.', 'Mohamed', 'Professeur principal', 'TRABELSI', '00112202', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000004', 'mohamed.trabelsi@lafontaine.tn', 'Salma TRABELSI', 'Enseignant en langue française', 'SVC000007', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Avenue Habib Bourguiba, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1985-03-10', NULL, '2012-09-01', 1.0, '2012-09-01', NULL, 22, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000003', '+216 98 200 103', 'FEMALE', '+216 22 200 003', '2083', 'Mme.', 'Sonia', 'Professeur', 'MANSOURI', '00112203', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000004', 'sonia.mansouri@lafontaine.tn', 'Karim MANSOURI', 'Enseignante en langue anglaise', 'SVC000008', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1990-11-05', '2027-08-31', '2024-09-01', 0.2, '2024-09-01', NULL, 5, 8.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'HOURLY', 'TEACHER', 'ACTIVE', 'HOURLY', 'STF000004', '+216 98 200 104', 'MALE', '+216 22 200 004', '2083', 'M.', 'Karim', 'Vacataire', 'JEBALI', '00112204', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000004', 'karim.jebali@lafontaine.tn', 'Ines JEBALI', 'Enseignant en langue italienne', 'SVC000009', 'SITE000002', 'Lun-Ven 08:00-12:00', 'Vacataire (8h/semaine)', 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1975-06-18', NULL, '2000-09-01', 1.0, '2000-09-01', NULL, 30, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000005', '+216 98 200 105', 'FEMALE', '+216 22 200 005', '2083', 'Mme.', 'Amel', 'Professeur principal', 'HAMDI', '00112205', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000003', 'amel.hamdi@lafontaine.tn', 'Sami HAMDI', 'Enseignante en mathématiques', 'SVC000004', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1980-09-25', NULL, '2008-09-01', 1.0, '2008-09-01', NULL, 24, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000006', '+216 98 200 106', 'MALE', '+216 22 200 006', '2083', 'M.', 'Yassine', 'Professeur', 'CHAABANE', '00112206', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000003', 'yassine.chaabane@lafontaine.tn', 'Rim CHAABANE', 'Enseignant en physique-chimie', 'SVC000004', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1983-07-14', NULL, '2011-09-01', 1.0, '2011-09-01', NULL, 5, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ON_LEAVE', 'FULL_TIME', 'STF000007', '+216 98 200 107', 'FEMALE', '+216 22 200 007', '2083', 'Mme.', 'Leila', 'Professeur', 'FERCHICHI', '00112207', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000003', 'leila.ferchichi@lafontaine.tn', 'Ali FERCHICHI', 'Enseignante en SVT', 'SVC000004', 'SITE000002', 'Lun-Ven 08:00-16:00', 'Congé maternité', 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1976-02-28', NULL, '2003-09-01', 1.0, '2003-09-01', NULL, 28, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000008', '+216 98 200 108', 'MALE', '+216 22 200 008', '2083', 'M.', 'Hatem', 'Professeur principal', 'GHARBI', '00112208', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000003', 'hatem.gharbi@lafontaine.tn', 'Sonia GHARBI', 'Enseignant en philosophie', 'SVC000004', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1988-12-03', '2028-08-31', '2015-09-01', 1.0, '2015-09-01', NULL, 18, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000009', '+216 98 200 109', 'FEMALE', '+216 22 200 009', '2083', 'Mme.', 'Ines', 'Professeur', 'MEJRI', '00112209', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000003', 'ines.mejri@lafontaine.tn', 'Walid MEJRI', 'Enseignante en histoire-géographie', 'SVC000004', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1992-05-20', '2027-08-31', '2024-09-01', 0.2, '2024-09-01', NULL, 5, 8.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'HOURLY', 'TEACHER', 'ACTIVE', 'HOURLY', 'STF000010', '+216 98 200 110', 'MALE', '+216 22 200 010', '2083', 'M.', 'Slim', 'Vacataire', 'SAIDI', '00112210', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000003', 'slim.saidi@lafontaine.tn', 'Hela SAIDI', 'Enseignant en éducation physique', 'SVC000004', 'SITE000002', 'Lun-Ven 08:00-12:00', 'Vacataire (8h/semaine)', 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1986-10-08', '2027-08-31', '2014-09-01', 1.0, '2014-09-01', NULL, 20, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000011', '+216 98 200 111', 'FEMALE', '+216 22 200 011', '2083', 'Mme.', 'Rim', 'Professeur', 'BACCOUCHE', '00112211', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000003', 'rim.baccouche@lafontaine.tn', 'Ines BACCOUCHE', 'Enseignante en informatique', 'SVC000004', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1977-04-30', NULL, '2004-09-01', 1.0, '2004-09-01', NULL, 26, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000012', '+216 98 200 112', 'MALE', '+216 22 200 012', '2083', 'M.', 'Walid', 'Professeur principal', 'ZARROUK', '00112212', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000002', 'walid.zarrouk@lafontaine.tn', 'Nadia ZARROUK', 'Enseignant en mathématiques (collège)', 'SVC000003', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1984-08-17', '2027-08-31', '2013-09-01', 1.0, '2013-09-01', NULL, 21, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000013', '+216 98 200 113', 'FEMALE', '+216 22 200 013', '2083', 'Mme.', 'Nadia', 'Professeur', 'RIAHI', '00112213', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000002', 'nadia.riahi@lafontaine.tn', 'Mehdi RIAHI', 'Enseignante en français (collège)', 'SVC000003', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1979-11-11', NULL, '2007-09-01', 1.0, '2007-09-01', NULL, 25, 22.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000014', '+216 98 200 114', 'MALE', '+216 22 200 014', '2083', 'M.', 'Tarek', 'Professeur principal', 'BOUAZIZI', '00112214', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000003', 'tarek.bouazizi@lafontaine.tn', 'Yosra BOUAZIZI', 'Enseignant en économie-gestion (bac)', 'SVC000005', 'SITE000002', 'Lun-Ven 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1981-03-22', NULL, '2009-09-01', 1.0, '2009-09-01', NULL, 24, 18.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000015', '+216 98 200 115', 'FEMALE', '+216 22 200 015', '2037', 'Mme.', 'Emna', 'Instituteur principal', 'BEN AMOR', '00112215', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000001', 'emna.benamor@lafontaine.tn', 'Sami BEN AMOR', 'Enseignante en primaire', 'SVC000002', 'SITE000001', 'Lun-Ven 07:30-15:30', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1987-07-07', '2027-08-31', '2016-09-01', 1.0, '2016-09-01', NULL, 20, 18.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000016', '+216 98 200 116', 'MALE', '+216 22 200 016', '2037', 'M.', 'Bilel', 'Instituteur', 'AYARI', '00112216', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000001', 'bilel.ayari@lafontaine.tn', 'Dorra AYARI', 'Enseignant en primaire', 'SVC000002', 'SITE000001', 'Lun-Ven 07:30-15:30', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1982-01-15', NULL, '2010-09-01', 1.0, '2010-09-01', NULL, 26, 18.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000017', '+216 98 200 117', 'FEMALE', '+216 22 200 017', '2037', 'Mme.', 'Salma', 'Instituteur principal', 'KHELIFI', '00112217', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000001', 'salma.khelifi@lafontaine.tn', 'Walid KHELIFI', 'Enseignante en primaire', 'SVC000002', 'SITE000001', 'Lun-Ven 07:30-15:30', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1980-05-09', NULL, '2008-09-01', 1.0, '2008-09-01', NULL, 27, 18.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000018', '+216 98 200 118', 'MALE', '+216 22 200 018', '2037', 'M.', 'Nizar', 'Instituteur principal', 'BEN SALAH', '00112218', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000001', 'nizar.bensalah@lafontaine.tn', 'Fatma BEN SALAH', 'Enseignant en primaire', 'SVC000002', 'SITE000001', 'Lun-Ven 07:30-15:30', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1989-02-26', NULL, '2017-09-01', 1.0, '2017-09-01', NULL, 22, 18.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TEACHER', 'ACTIVE', 'FULL_TIME', 'STF000019', '+216 98 200 119', 'FEMALE', '+216 22 200 019', '2037', 'Mme.', 'Dorra', 'Instituteur préscolaire', 'BOUZID', '00112219', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000001', 'dorra.bouzid@lafontaine.tn', 'Nizar BOUZID', 'Enseignante au préscolaire', 'SVC000001', 'SITE000001', 'Lun-Ven 07:30-15:30', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1995-09-12', '2027-08-31', '2025-09-01', 1.0, '2025-09-01', '2026-03-01', 10, 18.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'TEACHER', 'PROBATION', 'FULL_TIME', 'STF000020', '+216 98 200 120', 'FEMALE', '+216 22 200 020', '2037', 'Mme.', 'Hela', 'Instituteur préscolaire', 'TRABELSI', '00112220', 'ENSEIGNANT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000001', 'hela.trabelsi@lafontaine.tn', 'Ahmed TRABELSI', 'Enseignante au préscolaire', 'SVC000001', 'SITE000001', 'Lun-Ven 07:30-15:30', 'Période d''essai en cours', 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    -- ==================== MANAGEMENT (4) ====================
    ('1965-10-05', NULL, '1991-09-15', 1.0, '1991-09-15', NULL, 30, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'MANAGEMENT', 'ACTIVE', 'FULL_TIME', 'STF000021', '+216 98 200 121', 'MALE', '+216 22 200 021', '2083', 'M.', 'Ahmed', 'Directeur général', 'BEN SALAH', '00112221', 'DIRECTION', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000005', 'ahmed.bensalah@lafontaine.tn', 'Fatma BEN SALAH', 'Directeur général', 'SVC000010', 'SITE000002', 'Lun-Sam 08:00-17:00', 'Fondateur du groupe scolaire', 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1970-03-18', NULL, '2000-09-01', 1.0, '2000-09-01', NULL, 28, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'MANAGEMENT', 'ACTIVE', 'FULL_TIME', 'STF000022', '+216 98 200 122', 'MALE', '+216 22 200 022', '2083', 'M.', 'Sami', 'Directeur académique', 'TRABELSI', '00112222', 'DIRECTION', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000005', 'sami.trabelsi@lafontaine.tn', 'Sonia TRABELSI', 'Directeur académique', 'SVC000010', 'SITE000002', 'Lun-Sam 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1975-11-30', NULL, '2005-09-01', 1.0, '2005-09-01', NULL, 26, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'MANAGEMENT', 'ACTIVE', 'FULL_TIME', 'STF000023', '+216 98 200 123', 'FEMALE', '+216 22 200 023', '2037', 'Mme.', 'Yosra', 'Directeur d''école', 'BEN AMOR', '00112223', 'DIRECTION', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000001', 'yosra.benamor@lafontaine.tn', 'Sami BEN AMOR', 'Principale du primaire', 'SVC000010', 'SITE000001', 'Lun-Sam 07:30-16:30', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1974-07-22', NULL, '2003-09-01', 1.0, '2003-09-01', NULL, 27, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'MANAGEMENT', 'ACTIVE', 'FULL_TIME', 'STF000024', '+216 98 200 124', 'MALE', '+216 22 200 024', '2083', 'M.', 'Khaled', 'Directeur adjoint', 'MANSOURI', '00112224', 'DIRECTION', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000002', 'khaled.mansouri@lafontaine.tn', 'Sonia MANSOURI', 'Vice-principal (collège & lycée)', 'SVC000010', 'SITE000002', 'Lun-Sam 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    -- ==================== ADMINISTRATIVE (8) ====================
    ('1988-04-14', NULL, '2014-01-15', 1.0, '2014-01-15', NULL, 22, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'ADMINISTRATIVE', 'ACTIVE', 'FULL_TIME', 'STF000025', '+216 98 200 125', 'FEMALE', '+216 22 200 025', '2083', 'Mme.', 'Sonia', 'Administrateur principal', 'KHELIFI', '00112225', 'ADMINISTRATIF', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000005', 'sonia.khelifi@lafontaine.tn', 'Walid KHELIFI', 'Secrétaire de direction', 'SVC000010', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1991-12-08', '2027-08-31', '2019-09-01', 1.0, '2019-09-01', NULL, 15, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'ADMINISTRATIVE', 'ACTIVE', 'FULL_TIME', 'STF000026', '+216 98 200 126', 'FEMALE', '+216 22 200 026', '2037', 'Mme.', 'Rim', 'Administrateur', 'BEN SALAH', '00112226', 'ADMINISTRATIF', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000005', 'rim.bensalah@lafontaine.tn', 'Nizar BEN SALAH', 'Secrétaire de direction', 'SVC000010', 'SITE000001', 'Lun-Ven 08:00-17:00', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1980-06-16', NULL, '2009-01-15', 1.0, '2009-01-15', NULL, 26, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'ADMINISTRATIVE', 'ACTIVE', 'FULL_TIME', 'STF000027', '+216 98 200 127', 'MALE', '+216 22 200 027', '2083', 'M.', 'Ali', 'Administrateur principal', 'FERCHICHI', '00112227', 'ADMINISTRATIF', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000006', 'ali.ferchichi@lafontaine.tn', 'Leila FERCHICHI', 'Responsable scolarité', 'SVC000012', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1992-09-19', '2027-08-31', '2020-09-01', 1.0, '2020-09-01', NULL, 14, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'ADMINISTRATIVE', 'ACTIVE', 'FULL_TIME', 'STF000028', '+216 98 200 128', 'FEMALE', '+216 22 200 028', '2083', 'Mme.', 'Sarra', 'Administrateur', 'HAMDI', '00112228', 'ADMINISTRATIF', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000006', 'sarra.hamdi@lafontaine.tn', 'Amel HAMDI', 'Agent de scolarité', 'SVC000013', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1986-03-27', '2027-08-31', '2018-09-01', 1.0, '2018-09-01', NULL, 16, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'ADMINISTRATIVE', 'ACTIVE', 'FULL_TIME', 'STF000029', '+216 98 200 129', 'MALE', '+216 22 200 029', '2037', 'M.', 'Nizar', 'Administrateur', 'ZARROUK', '00112229', 'ADMINISTRATIF', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000006', 'nizar.zarrouk@lafontaine.tn', 'Nadia ZARROUK', 'Agent de scolarité', 'SVC000013', 'SITE000001', 'Lun-Ven 08:00-17:00', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1978-08-03', NULL, '2007-01-15', 1.0, '2007-01-15', NULL, 28, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'ADMINISTRATIVE', 'ACTIVE', 'FULL_TIME', 'STF000030', '+216 98 200 130', 'MALE', '+216 22 200 030', '2083', 'M.', 'Sami', 'Administrateur principal', 'GHARBI', '00112230', 'ADMINISTRATIF', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000007', 'sami.gharbi@lafontaine.tn', 'Hatem GHARBI', 'Comptable principal', 'SVC000015', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1990-05-12', '2027-08-31', '2017-09-01', 1.0, '2017-09-01', NULL, 17, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'ADMINISTRATIVE', 'ACTIVE', 'FULL_TIME', 'STF000031', '+216 98 200 131', 'FEMALE', '+216 22 200 031', '2083', 'Mme.', 'Yosra', 'Administrateur', 'AYARI', '00112231', 'ADMINISTRATIF', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000007', 'yosra.ayari@lafontaine.tn', 'Bilel AYARI', 'Assistante comptable', 'SVC000015', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1983-10-21', NULL, '2013-01-15', 1.0, '2013-01-15', NULL, 24, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'ADMINISTRATIVE', 'ACTIVE', 'FULL_TIME', 'STF000032', '+216 98 200 132', 'MALE', '+216 22 200 032', '2083', 'M.', 'Mehdi', 'Administrateur principal', 'RIAHI', '00112232', 'ADMINISTRATIF', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000007', 'mehdi.riahi@lafontaine.tn', 'Nadia RIAHI', 'Responsable RH', 'SVC000016', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    -- ==================== TECHNICAL (4) ====================
    ('1985-07-09', NULL, '2014-09-01', 1.0, '2014-09-01', NULL, 23, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TECHNICAL', 'ACTIVE', 'FULL_TIME', 'STF000033', '+216 98 200 133', 'MALE', '+216 22 200 033', '2083', 'M.', 'Karim', 'Ingénieur principal', 'BOUAZIZI', '00112233', 'TECHNIQUE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000008', 'karim.bouazizi@lafontaine.tn', 'Yosra BOUAZIZI', 'Responsable informatique', 'SVC000018', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1989-02-14', '2027-08-31', '2025-01-15', 1.0, '2025-01-15', NULL, 12, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TEMPORARY', 'TECHNICAL', 'ACTIVE', 'FULL_TIME', 'STF000034', '+216 98 200 134', 'MALE', '+216 22 200 034', '2037', 'M.', 'Tarek', 'Technicien', 'BEN AMOR', '00112234', 'TECHNIQUE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000008', 'tarek.benamor@lafontaine.tn', 'Emna BEN AMOR', 'Technicien support informatique', 'SVC000018', 'SITE000001', 'Lun-Ven 08:00-17:00', 'Contrat de remplacement', 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1987-11-23', '2027-08-31', '2016-09-01', 1.0, '2016-09-01', NULL, 21, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'TECHNICAL', 'ACTIVE', 'FULL_TIME', 'STF000035', '+216 98 200 135', 'MALE', '+216 22 200 035', '2083', 'M.', 'Slim', 'Technicien principal', 'CHAABANE', '00112235', 'TECHNIQUE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000010', 'slim.chaabane@lafontaine.tn', 'Rim CHAABANE', 'Technicien de maintenance', 'SVC000022', 'SITE000002', 'Lun-Sam 07:00-15:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1992-06-11', NULL, '2020-09-01', 1.0, '2020-09-01', NULL, 19, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'TECHNICAL', 'ACTIVE', 'FULL_TIME', 'STF000036', '+216 98 200 136', 'FEMALE', '+216 22 200 036', '2083', 'Mme.', 'Ines', 'Ingénieur', 'BACCOUCHE', '00112236', 'TECHNIQUE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000008', 'ines.baccouche@lafontaine.tn', 'Rim BACCOUCHE', 'Responsable plateforme numérique', 'SVC000020', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    -- ==================== SERVICE (6) ====================
    ('1980-09-06', '2027-08-31', '2012-09-01', 1.0, '2012-09-01', NULL, 20, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'SERVICE', 'ACTIVE', 'FULL_TIME', 'STF000037', '+216 98 200 137', 'MALE', '+216 22 200 037', '2083', 'M.', 'Ahmed', 'Chef de cuisine', 'TRABELSI', '00112237', 'SERVICE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000009', 'ahmed.trabelsi@lafontaine.tn', 'Hela TRABELSI', 'Chef cuisinier (cantine)', 'SVC000021', 'SITE000002', 'Lun-Sam 07:00-15:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1997-04-18', '2027-08-31', '2025-09-01', 0.5, '2025-09-01', '2026-03-01', 5, 20.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'SERVICE', 'PROBATION', 'HALF_TIME', 'STF000038', '+216 98 200 138', 'FEMALE', '+216 22 200 038', '2037', 'Mme.', 'Hela', 'Agent de service', 'SAIDI', '00112238', 'SERVICE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000009', 'hela.saidi@lafontaine.tn', 'Slim SAIDI', 'Aide cantine (mi-temps)', 'SVC000021', 'SITE000001', 'Lun-Ven 10:00-15:00', 'Période d''essai en cours', 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1984-08-29', '2027-08-31', '2015-01-15', 1.0, '2015-01-15', NULL, 22, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'SERVICE', 'ACTIVE', 'FULL_TIME', 'STF000039', '+216 98 200 139', 'MALE', '+216 22 200 039', '2083', 'M.', 'Bilel', 'Agent de service', 'MEJRI', '00112239', 'SERVICE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000010', 'bilel.mejri@lafontaine.tn', 'Ines MEJRI', 'Agent d''entretien', 'SVC000023', 'SITE000002', 'Lun-Sam 07:00-15:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1990-01-25', '2027-08-31', '2018-09-01', 0.5, '2018-09-01', NULL, 18, 20.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'SERVICE', 'ACTIVE', 'HALF_TIME', 'STF000040', '+216 98 200 140', 'FEMALE', '+216 22 200 040', '2037', 'Mme.', 'Dorra', 'Agent de service', 'RIAHI', '00112240', 'SERVICE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000010', 'dorra.riahi@lafontaine.tn', 'Mehdi RIAHI', 'Agent d''entretien (mi-temps)', 'SVC000023', 'SITE000001', 'Lun-Ven 07:00-12:00', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1993-06-07', '2027-08-31', '2025-09-01', 1.0, '2025-09-01', NULL, 10, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'TEMPORARY', 'SERVICE', 'ACTIVE', 'FULL_TIME', 'STF000041', '+216 98 200 141', 'MALE', '+216 22 200 041', '2083', 'M.', 'Nizar', 'Agent de service', 'ZARROUK', '00112241', 'SERVICE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000010', 'nizar.zarrouk2@lafontaine.tn', 'Nadia ZARROUK', 'Agent de sécurité', 'SVC000023', 'SITE000002', 'Lun-Sam 15:00-23:00', 'Contrat de remplacement', 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1994-11-02', '2027-08-31', '2021-09-01', 1.0, '2021-09-01', NULL, 16, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'SERVICE', 'ACTIVE', 'FULL_TIME', 'STF000042', '+216 98 200 142', 'FEMALE', '+216 22 200 042', '2083', 'Mme.', 'Emna', 'Agent d''accueil', 'BEN SALAH', '00112242', 'SERVICE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000005', 'emna.bensalah@lafontaine.tn', 'Nizar BEN SALAH', 'Agent d''accueil principal', 'SVC000010', 'SITE000002', 'Lun-Ven 07:30-16:30', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    -- ==================== HEALTH (2) ====================
    ('1976-07-20', NULL, '2008-09-01', 1.0, '2008-09-01', NULL, 26, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'HEALTH', 'ACTIVE', 'FULL_TIME', 'STF000043', '+216 98 200 143', 'FEMALE', '+216 22 200 043', '2083', 'Mme.', 'Salma', 'Infirmière principale', 'MANSOURI', '00112243', 'SANTE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000011', 'salma.mansouri@lafontaine.tn', 'Karim MANSOURI', 'Infirmière principale', 'SVC000025', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1988-03-05', '2027-08-31', '2016-09-01', 0.5, '2016-09-01', NULL, 19, 20.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'HEALTH', 'ACTIVE', 'HALF_TIME', 'STF000044', '+216 98 200 144', 'FEMALE', '+216 22 200 044', '2037', 'Mme.', 'Nadia', 'Infirmière', 'JEBALI', '00112244', 'SANTE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000011', 'nadia.jebali@lafontaine.tn', 'Karim JEBALI', 'Infirmière (mi-temps)', 'SVC000025', 'SITE000001', 'Lun-Ven 08:00-13:00', NULL, 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant'),

    -- ==================== COUNSELLING (3) ====================
    ('1982-09-13', NULL, '2011-09-01', 1.0, '2011-09-01', NULL, 24, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'COUNSELLING', 'ACTIVE', 'FULL_TIME', 'STF000045', '+216 98 200 145', 'MALE', '+216 22 200 045', '2083', 'M.', 'Yassine', 'Conseiller principal', 'FERCHICHI', '00112245', 'CONSEIL', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000014', 'yassine.ferchichi@lafontaine.tn', 'Leila FERCHICHI', 'Conseiller d''orientation', 'SVC000030', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1986-05-28', NULL, '2015-09-01', 1.0, '2015-09-01', NULL, 21, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'COUNSELLING', 'ACTIVE', 'FULL_TIME', 'STF000046', '+216 98 200 146', 'FEMALE', '+216 22 200 046', '2083', 'Mme.', 'Amel', 'Conseiller', 'BEN AMOR', '00112246', 'CONSEIL', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000014', 'amel.benamor@lafontaine.tn', 'Tarek BEN AMOR', 'Conseillère d''orientation', 'SVC000030', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1984-12-16', NULL, '2013-09-01', 1.0, '2013-09-01', NULL, 3, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'COUNSELLING', 'ON_LEAVE', 'FULL_TIME', 'STF000047', '+216 98 200 147', 'FEMALE', '+216 22 200 047', '2083', 'Mme.', 'Rim', 'Psychologue', 'CHAABANE', '00112247', 'CONSEIL', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000014', 'rim.chaabane@lafontaine.tn', 'Yassine CHAABANE', 'Psychologue scolaire', 'SVC000031', 'SITE000002', 'Lun-Ven 08:00-17:00', 'Congé maternité', 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    -- ==================== LIBRARY (1) ====================
    ('1979-02-08', NULL, '2006-09-01', 0.75, '2006-09-01', NULL, 25, 30.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'PERMANENT', 'LIBRARY', 'ACTIVE', 'THREE_QUARTER', 'STF000048', '+216 98 200 148', 'MALE', '+216 22 200 048', '2083', 'M.', 'Walid', 'Bibliothécaire', 'KHELIFI', '00112248', 'BIBLIOTHEQUE', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000004', 'walid.khelifi@lafontaine.tn', 'Salma KHELIFI', 'Bibliothécaire (3/4 temps)', 'SVC000006', 'SITE000002', 'Lun-Jeu 08:00-16:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    -- ==================== SUPPORT (2) ====================
    ('1993-10-24', '2027-08-31', '2021-09-01', 1.0, '2021-09-01', NULL, 15, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'SUPPORT', 'ACTIVE', 'FULL_TIME', 'STF000049', '+216 98 200 149', 'FEMALE', '+216 22 200 049', '2083', 'Mme.', 'Rania', 'Agent de support', 'GHARBI', '00112249', 'SUPPORT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000012', 'rania.gharbi@lafontaine.tn', 'Sami GHARBI', 'Assistante vie scolaire', 'SVC000026', 'SITE000002', 'Lun-Ven 08:00-17:00', NULL, 'Cité El Ghazela, Ariana', NULL, 'super-tenant', 'super-tenant'),

    ('1991-07-07', '2027-08-31', '2019-09-01', 1.0, '2019-09-01', NULL, 12, 40.0, nextval('"edyra-pilot".staff_sequence'), NULL, '2026-11-13 08:00:00', '2026-11-13 08:00:00',
     'FIXED_TERM', 'SUPPORT', 'TRAINING', 'FULL_TIME', 'STF000050', '+216 98 200 150', 'MALE', '+216 22 200 050', '2037', 'M.', 'Hatem', 'Animateur', 'BEN SALAH', '00112250', 'SUPPORT', 'super-tenant', 'Ariana', 'Tunisia', 'DPT000013', 'hatem.bensalah@lafontaine.tn', 'Emna BEN SALAH', 'Animateur activités parascolaires', 'SVC000028', 'SITE000001', 'Lun-Ven 08:00-17:00', 'Formation BPJEPS en cours', 'El Menzah 7, Ariana', NULL, 'super-tenant', 'super-tenant');