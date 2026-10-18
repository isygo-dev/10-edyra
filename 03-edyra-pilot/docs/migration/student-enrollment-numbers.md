# Migration proposal — admission number, registration number, enrollment date

**Status: proposal only. Nothing in this file has been applied. Review it, adapt the SQL to your database and run
it on a copy first.** The schema is managed by Hibernate (`ddl-auto: update`) and the pilot module has no migration
scripts, so these steps are manual.

## What the code change does to the schema

| Table / column                  | Change made by the code                                                        | What `ddl-auto: update` does                                                              |
|---------------------------------|--------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------|
| `T_ENROLLMENT.CODE`             | new nullable column, `updatable=false`, unique constraint `UC_ENROLLMENT_CODE` | adds the column and the constraint (several `NULL` values are accepted by the constraint) |
| `T_STUDENT.ADMISSION_NUMBER`    | kept, now `updatable=false`                                                    | nothing                                                                                   |
| `T_STUDENT.REGISTRATION_NUMBER` | no longer mapped (derived from the latest enrollment through `@Formula`)       | **leaves the column and its values in place**                                             |
| `T_STUDENT.ENROLLMENT_DATE`     | no longer mapped (derived the same way)                                        | **leaves the column and its values in place**                                             |

## Steps, in order

1. **Export the legacy student values** you may want to keep (they were typed by hand and cannot be turned into
   enrollments automatically, because the school year is unknown):
   `SELECT CODE, REGISTRATION_NUMBER, ENROLLMENT_DATE FROM T_STUDENT WHERE REGISTRATION_NUMBER IS NOT NULL OR ENROLLMENT_DATE IS NOT NULL;`
2. **Backfill the admission number** of students that have none (decision to confirm: also overwrite the values
   that were typed by hand, so that every admission number follows `ADM-` + code):
   ```sql
   UPDATE T_STUDENT SET ADMISSION_NUMBER = 'ADM-' || CODE
   WHERE ADMISSION_NUMBER IS NULL OR ADMISSION_NUMBER = '';
   ```
3. **Backfill the enrollment codes** (year of the registration date, one sequence per year, oldest first). PostgreSQL
   syntax, adapt `||`, `LPAD` and `EXTRACT` for another database:
   ```sql
   UPDATE T_ENROLLMENT e
   SET CODE = 'REG-' || s.y || '-' || LPAD(s.n::text, 6, '0')
   FROM (
       SELECT ID,
              EXTRACT(YEAR FROM COALESCE(REGISTRATION_DATE, CURRENT_DATE))::int AS y,
              ROW_NUMBER() OVER (
                  PARTITION BY EXTRACT(YEAR FROM COALESCE(REGISTRATION_DATE, CURRENT_DATE))
                  ORDER BY ID) AS n
       FROM T_ENROLLMENT
       WHERE CODE IS NULL
   ) s
   WHERE e.ID = s.ID;
   ```
4. **Seed the next-code counters**, otherwise the first new enrollment of a year would reuse `000001`. For each year
   `Y` that now has `N` enrollments, the row of `T_APP_NEXT_CODE` with `ENTITY = 'Enrollment-Y'`,
   `ATTRIBUTE = 'CODE'`, `TENANT = <super tenant>` must hold `CODE_VALUE = N`. If a remote key service (KMS) generates
   the codes, the same counter must be set there. Rows missing for a year are created by the application on first use,
   starting at 1.
5. **Check uniqueness before relying on the constraint**:
   `SELECT CODE, COUNT(*) FROM T_ENROLLMENT GROUP BY CODE HAVING COUNT(*) > 1;` must return nothing.
6. **Legacy student columns**: they are ignored by the application. Drop `T_STUDENT.REGISTRATION_NUMBER` and
   `T_STUDENT.ENROLLMENT_DATE` once the export of step 1 is archived (Hibernate will not do it).

## Things I could not check

- The content of your database (students without admission number, enrollments, duplicated values).
- Whether a remote KMS holds the code counters in your deployment.
- The exact database vendor, hence the SQL above is indicative.
