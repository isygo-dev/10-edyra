-- Two parents per family; 50 households cover all 100 demo students.
WITH families AS (
    SELECT family_no,
           (ARRAY['TRABELSI', 'BEN SALAH', 'HAMDI', 'GHARBI', 'MANSOURI',
                  'CHAABANE', 'RIAHI', 'KHELIFI', 'BOUAZIZI', 'FERCHICHI',
                  'BEN AMOR', 'JEBALI', 'SAIDI', 'MEJRI', 'AYARI',
                  'ZOUARI', 'MABROUK', 'BEN YOUSSEF', 'KAMEL', 'DRIDI',
                  'GUESMI', 'LAABIDI', 'BACCOUCHE', 'ZARROUK', 'BEN JEMAA'])
               [((family_no - 1) % 25) + 1] AS last_name
    FROM generate_series(1, 50) AS g(family_no)
),
parent_rows AS (
    SELECT f.family_no,
           f.last_name,
           p.parent_order,
           f.family_no * 2 - 1 + p.parent_order AS parent_no,
           p.parent_role
    FROM families f
             CROSS JOIN (VALUES (0, 'FATHER'), (1, 'MOTHER')) AS p(parent_order, parent_role)
)
INSERT INTO "edyra-pilot".t_parent (birth_date, preferred_language, receive_email_notifications,
                                    receive_push_notifications, receive_sms_notifications,
                                    id, create_date, update_date, code, gender, phone, phone_alt, postal_code, title,
                                    account_code, first_name, last_name, national_identifier, tenant, city, country,
                                    email, employer, nationality, occupation, address, image_path, status, created_by,
                                    updated_by)
SELECT (DATE '1974-01-01' + ((family_no * 97 + parent_order * 365) % 5000))::date,
       'FR',
       TRUE,
       TRUE,
       TRUE,
       nextval('"edyra-pilot".parent_sequence'),
       TIMESTAMP '2026-11-13 08:00:00',
       TIMESTAMP '2026-11-13 08:00:00',
       'I-PRT' || LPAD(parent_no::text, 6, '0'),
       CASE parent_role WHEN 'FATHER' THEN 'MALE' ELSE 'FEMALE' END,
       '+216 2' || CASE parent_role WHEN 'FATHER' THEN '2' ELSE '3' END ||
           ' 300 ' || LPAD(parent_no::text, 3, '0'),
       NULL,
       CASE WHEN family_no % 2 = 0 THEN '2037' ELSE '2083' END,
       CASE parent_role WHEN 'FATHER' THEN 'M.' ELSE 'Mme.' END,
       NULL,
       CASE parent_role
           WHEN 'FATHER' THEN (ARRAY['Mohamed', 'Amine', 'Youssef', 'Hatem', 'Sami',
                                     'Walid', 'Nabil', 'Karim', 'Tarek', 'Mehdi'])
                                [(family_no - 1) % 10 + 1]
           ELSE (ARRAY['Sonia', 'Fatma', 'Amel', 'Ines', 'Yosra',
                       'Leila', 'Salma', 'Samira', 'Hela', 'Rim'])
                    [(family_no - 1) % 10 + 1]
           END,
       last_name,
       LPAD((6000000 + parent_no)::text, 8, '0'),
       'super-tenant',
       'Ariana',
       'Tunisia',
       LOWER(
           CASE parent_role
               WHEN 'FATHER' THEN (ARRAY['mohamed', 'amine', 'youssef', 'hatem', 'sami',
                                         'walid', 'nabil', 'karim', 'tarek', 'mehdi'])
                                    [(family_no - 1) % 10 + 1]
               ELSE (ARRAY['sonia', 'fatma', 'amel', 'ines', 'yosra',
                           'leila', 'salma', 'samira', 'hela', 'rim'])
                        [(family_no - 1) % 10 + 1]
               END || '.' || last_name || '.' || parent_no || '@demo-edyra.tn'),
       CASE WHEN parent_role = 'FATHER'
            THEN (ARRAY['STEG', 'Tunisie Telecom', 'Banque BIAT', 'Ministère de l''Éducation',
                        'SNCFT', 'Clinique Ariana', 'Office des céréales', 'Entreprise familiale'])
                     [(family_no - 1) % 8 + 1]
            ELSE CASE WHEN family_no % 4 = 0
                      THEN NULL
                      ELSE (ARRAY['Ministère de la Santé', 'École primaire Ariana', 'Banque UIB',
                                  'Pharmacie', 'Hôpital Charles-Nicolle', 'Société de services',
                                  'Enseignement', 'Entreprise familiale'])
                               [(family_no - 1) % 8 + 1]
                 END
           END,
       CASE parent_role WHEN 'FATHER' THEN 'Tunisien' ELSE 'Tunisienne' END,
       CASE parent_role
           WHEN 'FATHER' THEN (ARRAY['Ingénieur', 'Enseignant', 'Comptable', 'Cadre',
                                     'Technicien', 'Médecin', 'Artisan', 'Entrepreneur'])
                                [(family_no - 1) % 8 + 1]
           ELSE (ARRAY['Enseignante', 'Infirmière', 'Comptable', 'Cadre',
                       'Pharmacienne', 'Médecin', 'Artisane', 'Entrepreneuse'])
                    [(family_no - 1) % 8 + 1]
           END,
       CASE WHEN family_no % 2 = 0 THEN 'El Menzah, Ariana' ELSE 'Cité El Ghazela, Ariana' END,
       NULL,
       'ENABLED',
       'super-tenant',
       'super-tenant'
FROM parent_rows
ORDER BY parent_no;
