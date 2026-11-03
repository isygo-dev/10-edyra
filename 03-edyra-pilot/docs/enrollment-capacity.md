# Enrollment and class capacity

The Pilot capacity report is scoped to one school year and includes active classes only. A current assignment is an
assignment with no end date. The status groups used for capacity planning follow the existing dashboard definitions:

- **Confirmed**: `CONFIRMED`, `PARTIALLY_PAID`, and `PAID`.
- **Pending**: `PROMISE`, `PRE_ENROLLED`, and `WAITING_LIST`.
- `REJECTED`, `CANCELLED`, and `COMPLETED` remain visible in the status breakdown but do not consume projected capacity.

The report shows confirmed, pending, and repeating counts separately. Its capacity alert uses confirmed plus pending
students so admissions in progress are visible in the projection. `Enrollment.isRepeating` defines a re-enrollment.
Pending dossiers without an active class assignment are reported separately and remain available from the enrollment
management screen.

Class capacity comes from `SchoolClass.maxStudents`. Level capacity comes from `SchoolLevel.capacity`; when it is not
configured, the report sums class capacities only if every active class at that level has a positive capacity. Missing,
zero, or negative values are reported as unknown, never as zero or unlimited. Each row exposes the capacity source.

The near-capacity threshold is set by
`edyra.pilot.enrollment.capacity.warning-threshold-percent` (default `90`). Configure a value from `1` to `100` in
the application or external configuration properties. An invalid configured value fails the report request rather
than silently changing the threshold.

Enrollment, class, and level management endpoints and the capacity report are restricted to `DIRECTOR` and `ADMIN`,
the privileged roles already used by the Pilot service.
