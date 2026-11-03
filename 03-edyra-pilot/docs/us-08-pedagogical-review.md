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
period, level, class, and subject references. Bulk results are validated
completely before persistence; repeated student codes, out-of-range scores,
and students outside the class are rejected.

Assessment scores are normalized to the linked approved policy's scale.
Assessments within one review scope must share scale, pass threshold, and
aggregation method so that the resulting cohort metric has a single
interpretation; a newer policy revision may be used when those calculation
settings remain the same.
Comparisons show a delta only when evaluation keys, their calculation
settings, complete student populations, and exact student-code populations
match. Reviews expose aggregates only—never student codes or individual
results. An external benchmark is displayed only when its source identity and
HTTP(S) URL are also recorded.

Improvement actions require a recorded baseline review, a distinct
reevaluation period, and a tenant-local staff code. Their reevaluation average
remains absent until that period has recorded results.
