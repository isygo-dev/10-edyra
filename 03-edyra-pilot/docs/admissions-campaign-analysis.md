# Admission campaign analysis

The PILOT admission funnel stores one prospect per inquiry and an append-only
stage event for each transition. Cohort, original source, campaign, and inquiry
date are immutable after creation. Stages are ordered as request, visit,
application, offer, confirmation, and payment.

The analysis API filters the population by inquiry date (`from` and `to`) and
optionally by cohort. Each prospect is counted once in that population and at
most once per stage, regardless of repeated history events. A stage is counted
when the prospect reached it on or before the report end date. Adjacent-stage
conversion counts only a recorded transition from the preceding stage to the
next stage, divided by the distinct prospects reaching the preceding stage; a
skipped stage does not create an apparent conversion. The rate is unavailable
when the preceding-stage count is zero. This keeps stage comparisons within
the same selected population and cohort.

The API exposes `POST /api/v1/private/admissions/prospects` to register a
prospect, `POST /prospects/{id}/stage` to append a stage transition,
`PUT /prospects/{id}/contact` to grant or revoke contact consent, and
`GET /analysis?from=...&to=...&cohort=...` for the aggregate funnel.

The report contains only aggregate data. Prospect contact details are available
only through authorized prospect endpoints and are returned only while contact
consent is active. Revoking consent clears the stored contact name, email,
phone, preference, and consent timestamp.

The UI and API authorize the `DIRECTOR`, `ADMIN`, `ADMISSIONS`, and
`COMMUNICATION` roles. These role grants must be provisioned by the identity
management service for the institution's intended users.

Cost per enrollment and ROI are intentionally unavailable until expenses are
reconciled and an attribution rule is approved. No financial proxy is computed
from enrollment or payment totals.
