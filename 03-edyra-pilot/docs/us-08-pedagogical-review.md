# US-08 pedagogical review

The performance route (`edyra-pilot/performance`) now displays aggregate
assessment reviews from tenant-owned assessment and result records. It no
longer serves synthetic performance metrics.

## Provisioning and access

All `/api/v1/private/pedagogy/**` endpoints and the performance route require
`DIRECTOR`, `ADMIN`, or `PEDAGOGICAL_MANAGER`. Role creation and assignment are
provided by the external identity service; deployments must provision and
assign `PEDAGOGICAL_MANAGER` to the intended pedagogical reviewers. The app
does not create that identity role.

## Assessment lifecycle

Create a grading policy with `POST /policies`, submit it with
`POST /policies/{id}/submit`, and approve it with
`POST /policies/{id}/approve`. Approved policies are not editable through the
API; create a new revision to change an approved scale, threshold, or
aggregation method. Assessments require an approved policy and tenant-local
enabled period, level, class, and subject references. Use
`GET /assessments` with the review scope to list assessments and their recorded
versus expected result counts. Bulk result batches are validated completely
before persistence; repeated student codes, out-of-range scores, disabled
periods, and students outside the assessment's captured class-population
snapshot are rejected. The snapshot is captured when the assessment is
created, so later class membership changes do not silently redefine its
expected population.

Assessment scores are normalized to the linked approved policy's scale.
Assessments within one review scope must share scale, pass threshold, and
aggregation method so that the resulting cohort metric has a single
interpretation; a newer policy revision may be used when those calculation
settings remain the same.
Reviews display incomplete result sets as provisional aggregates with recorded
and expected population counts. Comparisons show a delta only when evaluation
keys, their calculation settings, consistent assessment population snapshots,
complete class populations, and exact student-code populations match;
otherwise the response includes a reason and does not include a comparison
delta. Reviews expose aggregates only—never student codes or individual
results. An external benchmark is displayed only when its source identity and
HTTP(S) URL are also recorded.

Improvement actions require a recorded baseline review, a distinct
enabled reevaluation period, a complete baseline review, and a tenant-local
staff code. Action statuses progress from `ASSIGNED` to `OPEN`, then
`IN_PROGRESS`, then `COMPLETED`. Completion is allowed only after the
reevaluation period has a complete, comparable result set. Until then, the
action shows an explicit pending or incomparability reason instead of an
unqualified reevaluation average. Update a status with
`PUT /actions/{id}/status`.

The performance page supports policy creation, submission and approval,
assessment creation, result entry by `studentCode,score` rows, aggregate period
review, action creation, and action status updates. Result codes are validated
against the selected class by the service; individual results are not returned
by the review API.
