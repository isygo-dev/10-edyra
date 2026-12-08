-- Historical class groups for each school year in the demo timeline.
-- One age-appropriate class per level, sized for a 100-student school.
WITH school_years AS (
    SELECT code,
           name,
           start_date,
           end_date,
           (ROW_NUMBER() OVER (ORDER BY start_date) - 1)::integer AS year_index
    FROM "edyra-pilot".t_school_year
    WHERE start_date <= DATE '2026-09-15'
),
class_rows AS (
    SELECT sy.code AS school_year,
           sy.name AS school_year_name,
           sy.start_date,
           sy.end_date,
           sy.year_index,
           sl.code AS level_code,
           sl.name AS level_name,
           sl.order_index,
           sl.cycle
    FROM school_years sy
             CROSS JOIN "edyra-pilot".t_school_level sl
    WHERE sl.order_index <= 10 + sy.year_index
)
INSERT INTO "edyra-pilot".t_school_class (max_students, id, status, create_date, update_date, code, home_room, level,
                                          school_year, section, name, tenant, description, created_by, updated_by)
SELECT CASE WHEN cycle = 'PRESCHOOL' THEN 18 ELSE 24 END,
       nextval('"edyra-pilot".school_class_sequence'),
       CASE WHEN year_index = 6 THEN 'ACTIVE' ELSE 'ARCHIVED' END,
       (start_date - INTERVAL '30 days')::date + TIME '08:00',
       CASE WHEN year_index = 6 THEN TIMESTAMP '2026-11-13 08:00:00'
            ELSE end_date + TIME '18:00' END,
       'I-CLS-' || TO_CHAR(start_date, 'YYYY') || '-' || LPAD(order_index::text, 2, '0'),
       NULL,
       level_code,
       school_year,
       NULL,
       CASE order_index
           WHEN 1 THEN 'PS-A'
           WHEN 2 THEN 'MS-A'
           WHEN 3 THEN 'AP-A'
           WHEN 13 THEN '1SEC-A'
           WHEN 14 THEN '2SEC-A'
           WHEN 15 THEN '3SEC-A'
           WHEN 16 THEN '4SEC-A'
           ELSE (order_index - 3)::text || 'A'
           END,
       'super-tenant',
       level_name || ' — classe A (' || school_year_name || ')',
       'super-tenant',
       'super-tenant'
FROM class_rows
ORDER BY start_date, order_index;
