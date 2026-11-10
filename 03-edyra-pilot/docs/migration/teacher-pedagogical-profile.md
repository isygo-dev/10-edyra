# Migration proposal — teacher pedagogical profile

**Status: manual migration required.** The pilot schema is managed by Hibernate (`ddl-auto: update`); it creates the
new `Teacher` mappings but does not copy data from the legacy `Staff` columns and join tables. Back up the database and
run this migration on a copy before production use.

Run the statements after the application has created `T_TEACHER.MAIN_SUBJECT`, `T_TEACHER_SECONDARY_SUBJECTS`, and
`T_TEACHER_TEACHING_LEVELS`. The SQL below targets PostgreSQL and the `edyra-pilot` schema.

```sql
UPDATE "edyra-pilot".t_teacher t
SET main_subject = s.main_subject
FROM "edyra-pilot".t_staff s
WHERE s.code = t.staff
  AND t.main_subject IS NULL
  AND s.main_subject IS NOT NULL;

INSERT INTO "edyra-pilot".t_teacher_secondary_subjects (teacher, subject)
SELECT t.id, legacy.subject
FROM "edyra-pilot".t_teacher t
         JOIN "edyra-pilot".t_staff s ON s.code = t.staff
         JOIN "edyra-pilot".t_staff_secondary_subjects legacy ON legacy.staff = s.id
WHERE NOT EXISTS (
    SELECT 1
    FROM "edyra-pilot".t_teacher_secondary_subjects existing
    WHERE existing.teacher = t.id
      AND existing.subject = legacy.subject
);

INSERT INTO "edyra-pilot".t_teacher_teaching_levels (teacher, school_level)
SELECT t.id, legacy.level
FROM "edyra-pilot".t_teacher t
         JOIN "edyra-pilot".t_staff s ON s.code = t.staff
         JOIN "edyra-pilot".t_staff_teaching_levels legacy ON legacy.staff = s.id
WHERE NOT EXISTS (
    SELECT 1
    FROM "edyra-pilot".t_teacher_teaching_levels existing
    WHERE existing.teacher = t.id
      AND existing.school_level = legacy.level
);
```

Verify the teacher forms and timetable eligibility checks before considering the migration complete. Keep the legacy
`Staff` columns and join tables until the copied data has been checked and backed up; Hibernate does not drop them.

## Teacher planning profiles

Phase 1.3 stores planning limits and availability separately from `Staff.weeklyHours`. A
`TeacherPlanningProfile` is scoped to one teacher and school year; its limits are in minutes, and its working days
and recurring rules can use `DEFAULT`, `A`, or `B` week patterns. Dated unavailability accepts a date range and
optional time range; omitting times means the whole day.

Teacher candidates are saved on `TeachingRequirement.candidateTeacherCodes`. An empty list means no additional
restriction beyond the teacher's subject and level qualifications. To validate a candidate restriction for a planned
session, the slot must link to its teaching requirement through `TimeTableSlot.teachingRequirement`. The timetable
slot's `weekPattern` also distinguishes alternating-week sessions; legacy null values are treated as `DEFAULT`.

The timetable validator checks candidate eligibility, working days, recurring and dated unavailability, and
weekly/daily/consecutive workload limits. Weighted preferred-time rules are stored for a future solver but are not
currently optimized. These new tables/profile fields are created by the application's Hibernate schema update; this
does not replace the manual Staff-to-Teacher association copy above.
