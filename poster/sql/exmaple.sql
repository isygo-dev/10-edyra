INSERT INTO "edyra-pilot".t_school_year(active, end_date, start_date, id, create_date, update_date, code, name, tenant,
                                        created_by, updated_by)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

INSERT INTO "edyra-pilot".t_school_level(active, capacity, max_age, min_age, order_index, id, create_date, update_date,
                                         color_code, code, cycle, end_grade, start_grade, icon, name, tenant,
                                         description, created_by, updated_by)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

INSERT INTO "edyra-pilot".t_academic_period(active, end_date, start_date, id, create_date, update_date, type, code,
                                            school_year, name, tenant, created_by, updated_by)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);