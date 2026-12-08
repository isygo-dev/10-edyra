# EDYRA STUDIO Teacher Activity Implementation Reference

**Status:** implementation planning reference  
**Scope:** EDYRA STUDIO teacher workflows, service boundaries, and progressive removal of copied Pilot code  
**Specification sources:**

- `poster/02-EDYRA STUDIO – Espace enseignant.html`
- `poster/02-EDYRA STUDIO - Navigation.html`
- `poster/01-EDYRA Education Ecosystem - Overview.html`

> **Review notice (2026-12-04):** see `STUDIO-SPEC-PLAN-REVIEW.md`. Corrections pending validation: Studio Feign
> clients still target `edyra-studio-service` (a data fork), duplicate FQCNs in `studio-shared`/`pilot-shared`, class
> councils route already exists, timetable/substitution/incidents are missing, and the implementation order is replaced.

This document turns the target screens and capabilities into an ordered implementation sequence. The specification
describes a target, not proof that a capability exists or is approved for production. Existing Pilot services and data
must be checked before adding any Studio model or endpoint.

## 1. Product and service boundary

EDYRA STUDIO is the teacher workflow and teacher-authored activity service. EDYRA PILOT remains the system of record
for school, people, enrollment, and other data it already owns. STUDIO must consume those records; it must not create
a second local copy of them.

### 1.1 Data ownership

| Data or capability | Owner to use first | STUDIO behavior |
|---|---|---|
| Institution, school year, academic period, classes, subjects, students, teachers, enrollment | PILOT | Read through PILOT APIs; do not create duplicate STUDIO entities |
| Timetable, attendance, grading policies, assessment results, messages, calendar events, reports | PILOT where the current model/API supports the required workflow | Reuse the PILOT service contract. If a capability is missing, add it to PILOT and expose it through `edyra-pilot-shared`; do not create a parallel STUDIO store |
| Teacher homework/assignment content and submissions | STUDIO when no equivalent authoritative feature exists; confirm before implementation | The existing Pilot `Assignment` is for enrollment/class assignment (class/enrollment, dates, status), not lesson homework. Do not misuse it. If Pilot is selected as owner for the shared homework lifecycle, add a distinct Pilot model/API instead of duplicating it in STUDIO |
| Teacher-authored lesson preparation and classroom delivery records | STUDIO only when no existing PILOT model represents the same business concept | Persist a minimal STUDIO-owned model and reference PILOT records by stable IDs/business keys |
| Shared documents and attachments | Existing document/file service where applicable | Store references through the existing file mechanism; do not duplicate document bytes or file metadata without a confirmed gap |
| Authorization policies and role/permission assignment | KM | Consume KM's established identity and permission context; do not implement or redefine authorization in STUDIO |
| Identity, tenant context, audit | Existing platform/PILOT mechanisms | Reuse the established context and audit conventions; do not create a second identity store |

The table is an ownership starting point, not a substitute for inspecting the current Pilot APIs and model semantics.
In particular, the entities and contracts below already appear in Pilot. Their present scope is narrower than some
teacher-facing wording in the target specification, so reuse only where semantics match and add missing behavior to
the authoritative owner rather than creating duplicate data.

### 1.2 Verified Pilot capability baseline

These are implementation facts to carry into detailed design; they do not imply that every policy or permission is
already production-ready.

| Existing Pilot capability | Verified current shape | Consequence for STUDIO |
|---|---|---|
| `Assignment` | Links enrollment/class with assignment/end dates and status; `AssignmentServiceApi` is generic CRUD | It is not a homework/assignment-content feature. Do not store teacher instructions or due work in this entity |
| `CalendarEvent` | Has title/description, category/status/priority, owner, start/end, participants, recurrence, location, and linked files | Reuse it for calendar events when its ownership and audience semantics fit. It has no explicit class/subject relationship in the model; do not infer one from free-form participants |
| `StudentAttendance` | Records student code, optional class code, date, status, arrival time, notes, and recorder; API is generic CRUD | Keep attendance in Pilot. Add scoped/bulk teacher operations there if generic CRUD is insufficient |
| `AcademicGradingPolicy` | Has revision, scale maximum, pass threshold, aggregation method, DRAFT/SUBMITTED/APPROVED state, and submit/approve actors/times | Reuse Pilot's policy workflow; KM owns access decisions separately from Pilot's policy approval |
| `PedagogicalAssessment` | Defines period/level/class/subject, comparison key/name, maximum score, weight, policy ID, benchmark, and expected student codes | It can represent assessment definitions in its current comparison/benchmark context; confirm whether it supports ordinary teacher-created evaluations before reusing it for that purpose |
| `AcademicAssessmentResult` | Stores assessment ID, student code, and numeric score; unique per tenant/assessment/student | It does not currently store feedback, absence/exemption state, competency evidence, or rubric history. Add those to the owning contract/model only if required |
| `PedagogicalServiceApi` | Exposes policy list/create/submit/approve; assessment create/list; batch result recording; pedagogical review; improvement actions | Assessment and policy operations already exist in Pilot-shared. Inspect validation and result-read behavior before extending them; KM owns authorization |
| `Message`, recipient groups, reports, timetable | Pilot models and API families already exist | Use Pilot APIs for teacher workflows; do not mirror the records in STUDIO |

The verified `StudentAttendance` status values are `PRESENT`, `ABSENT`, `LATE`, and `EXCUSED`. The model also has an
arrival-time field. These values do not by themselves define family justification, early departure, partial-session
absence, or the workflow that validates an excuse; do not encode those concepts as free-form notes or infer them from
`EXCUSED` without an approved Pilot contract.

The current pedagogical API contract includes:

- `GET /policies`, `POST /policies`, `POST /policies/{id}/submit`, and `POST /policies/{id}/approve`.
- `POST /assessments`, `GET /assessments` filtered by period, school level, class, and subject.
- `POST /assessments/{id}/results` with a list of student codes and numeric scores.
- `GET /reviews` and improvement-action endpoints.

This is a useful starting surface, not a complete gradebook specification. Confirm whether result read/list, correction,
publication, student-specific feedback, competencies, and KM access-context propagation are present elsewhere.
If missing, add them to Pilot-shared and the Pilot provider as required by the agreed owner model.

### 1.3 Current copy and route observations

The current STUDIO copy has 108 of 109 Pilot JPA model class names, all 102 Pilot shared API names, and 186 of 194
Pilot shared DTO names in common. Its backend also has 427 of 428 Pilot Java class names in common. These counts are
based on class names; they do not prove that implementations or behavior are identical. Use them to prioritize
ownership review, then compare actual references and contracts before removal.

The STUDIO UI already declares a dependency on `edyra-pilot-shared`. Confirm that all Pilot-owned screens use those
canonical contracts rather than duplicate types from `edyra-studio-shared`. The STUDIO navigation registry is
`04-studio-starter-ui/src/main/java/eu/isygoit/ui/edyra/studio/nav/EdyraStudioNavRegistry.java`. The target navigation
HTML proposes `/classes`; no existing class route was found in the current UI source, so US-030 now provides that route
and a `school-classes` compatibility alias without creating duplicate pages.

### 1.4 API and persistence boundaries

- Pilot-owned service API interfaces and their wire DTOs belong in `03-edyra-pilot/02-pilot-shared`.
- PILOT implements those contracts in its service. STUDIO consumes them through Feign clients using the existing
  service-client pattern.
- STUDIO-owned teacher-activity models, repositories, service APIs, DTOs, and controllers remain in the STUDIO
  modules.
- Do not create JPA entity relationships across the PILOT/STUDIO service boundary. Store the relevant PILOT ID or
  business key, tenant, and any small snapshot needed to preserve the activity's meaning.
- Do not keep duplicate fully qualified API/DTO classes in `edyra-studio-shared` and `edyra-pilot-shared`.
- Prefer an API addition in PILOT when the authoritative data is already there but the needed teacher operation is
  missing.
- Keep user-facing text in the existing i18n resource bundles, not Java literals.

### 1.5 Comprehensive teacher-activity catalogue

This catalogue expands the target beyond the first visible screens. It is an activity inventory, not a promise that
every item belongs in the first release. Implement each workflow against its existing system of record; create a
STUDIO model only for a genuinely new teacher-authored activity.

| Journey stage | Teacher activities to cover | Owner / implementation constraint |
|---|---|---|
| Start and organize the day | Dashboard, assigned classes/subjects, timetable, rooms, meetings, duties, events, deadlines, schedule conflicts | Pilot owns teacher assignment, timetable, and calendar records; STUDIO may compose summaries |
| Prepare teaching | Annual/period progression, reusable lesson plans, objectives, sequence, class adaptations, group work, resources and attachments | Reuse existing curriculum/document services; a minimal STUDIO lesson-plan record is conditional on a verified gap |
| Teach and record | Session delivery, what was actually covered, resources used, class notes, changes from the plan, published class diary | Link to Pilot timetable/calendar; only persist a distinct delivery record if no authoritative equivalent exists |
| Manage class time | Roll call, present/absent/late/excused states, arrival time, correction, attendance history, follow-up for repeated patterns | Attendance remains Pilot-owned; missing states are not absences; partial attendance/early departure require explicit Pilot support |
| Assign learning work | Homework, projects, exercises, instructions, criteria, due dates, attachments, submission inbox, late work, resubmission, correction and feedback | Keep distinct from enrollment `Assignment`; agree owner and submission lifecycle before adding models |
| Assess and examine | Formative/summative assessment, exam/quiz/oral/practical/project scheduling, duration, rubric/barème, permitted materials, accommodations, versions, make-up session | Use Pilot pedagogical APIs; confirm whether assessment definitions cover ordinary teacher-created exams |
| Mark and publish | Batch score entry, moderation, correction history, absent/exempt/missing states, averages, period close, result publication and grade visibility | Pilot owns policies, assessment results, and grades; numeric `AcademicAssessmentResult` cannot represent every non-numeric state |
| Track learning | Competency rubrics, evidence, feedback, mastery history, remediation planning and progress over time | Decide the owner and versioning for individual evidence; do not confuse class benchmarks with learner results |
| Support learners | Prepare student conversations, set learning goals, record agreed actions, coordinate follow-up, refer a concern for human review | Reuse Pilot follow-up/wellbeing workflows where applicable; private notes and sensitive data need explicit retention rules |
| Communicate | Class/family notices, individual messages, assignment reminders, meeting invitations, delivery/read state, accessible language | Pilot message and recipient APIs remain authoritative; use KM-provided access and established notification rules |
| Collaborate | Co-plan lessons, share resources, harmonize assessment criteria, coordinate teaching groups, review learner support with colleagues | Confirm team sharing and edit rights through KM; do not create parallel class, grade, or student records |
| Meet and coordinate | Parent/guardian meetings, educational-team meetings, class councils, agendas, participants, minutes and action owners | Reuse Pilot calendar and meeting-related capabilities where present; sensitive content follows KM access decisions |
| Report and close a period | Gradebook checks, report cards, competency summaries, attendance summaries, exports, class-council preparation and follow-up | Pilot source records stay authoritative; validate period, provenance, missing data, and export behavior |
| Improve teaching | Review class-level trends, adjust sequence, plan revision/remediation, evaluate teaching resources | Analytics are advisory and contextual; no automated educational or disciplinary decisions |
| Work across devices | Responsive in-class UI, accessible keyboard entry, limited offline drafts, safe synchronization | Online workflows first; cache only after retention, device security, conflict, and clear-on-sign-out rules are approved |

Use the journey sequence above to order the teacher experience: **prepare -> teach/attendance -> record delivery ->
assign work -> assess/exam -> mark/publish -> support/communicate -> collaborate/report/close**. Duties, substitutions,
meetings, and calendar events belong in the day-planning context rather than a second STUDIO calendar.

## 2. Ordered implementation scenarios

Each scenario is a vertical slice: a teacher-visible action, the minimum backend/API work, and its acceptance checks.
Do not begin a dependent scenario until its data ownership and KM integration prerequisites are satisfied.

### Scenario 0 - Open STUDIO with KM-managed access

**Teacher activity:** sign in through the established KM flow and enter STUDIO with the identity and access context KM
provides.

**Implementation steps**

1. Trace the existing identity, tenant, and role context from the STUDIO host through the UI and backend.
2. Confirm how the required class, subject, and academic-period context is obtained from Pilot/KM; do not build a
   second teacher-assignment or permission model in STUDIO.
3. Use or add the required Pilot read API in `edyra-pilot-shared`; consume it through Feign under KM's established
   request context. Do not copy teacher/class assignments into STUDIO.
4. Treat KM as the authority for access decisions. STUDIO and Pilot changes in this initiative consume that decision
   and do not implement a parallel role/authorization matrix.
5. Add localized loading, empty, KM-denied, and service-unavailable states.

**Acceptance:** STUDIO uses KM's established identity/access context and displays KM-denied states correctly; tenant
and teacher master data are not duplicated; downstream errors are explicit and localized.

### Scenario 1 - Start the day from a teacher dashboard

**Teacher activity:** quickly see today's teaching context, upcoming work, messages, and items needing attention.

**Implementation steps**

1. Keep the existing STUDIO dashboard shell and shortcuts where useful; remove management-only shortcuts from the
   teacher-facing entry point.
2. Build the dashboard from small PILOT API reads made under KM's established context and STUDIO-owned lesson activity summaries.
3. Show source and time context for each item; distinguish no data from an unavailable service.
4. Link each card to the existing or planned teacher workflow rather than adding a second copy of the underlying
   record.

**Acceptance:** dashboard data reflects the current KM-provided context; it does not fetch full records when a summary
is sufficient; every card has a valid destination and useful empty/error state.

### Scenario 2 - Choose a class, subject, and student

**Teacher activity:** move from the day's work to an assigned class, subject, or student.

**Implementation steps**

1. Reuse PILOT's class, subject, teacher, enrollment, and student contracts through `edyra-pilot-shared`; use the
   teacher assignment relationship confirmed in Scenario 0, not a global school-wide lookup.
2. Provide class/student lookup APIs in PILOT only where the current API is insufficient; pass bounded filters rather
   than loading whole school datasets into STUDIO.
3. Use stable PILOT IDs/business codes in STUDIO routes and activity records. Avoid local master-data copies.
4. Reuse the current STUDIO student/class views only if they can be adapted to read-only views using KM/Pilot context; do not
   retain copied CRUD just because the pages exist.

**Acceptance:** lookups return only assigned scope, support useful search/pagination, and link to one authoritative
student/class record.

### Scenario 3 - Prepare and reuse a lesson

**Teacher activity:** create a draft lesson plan with objectives, sequence, materials, and optional class/subject
context; reuse or revise it later.

**Implementation steps**

1. Inspect PILOT's calendar, assignment, timetable, document, and teaching-related models to confirm none already
   represents a reusable lesson preparation.
2. If a genuine gap remains, add the smallest STUDIO-owned model, initially a `LessonPlan` with tenant, author
   teacher code, title, objectives, content/sequence, optional class/subject/period references, status, version, and
   audit timestamps. Store references to PILOT IDs/codes; no entity association to Pilot JPA classes.
3. Keep the lesson-plan definition reusable and separate from an actual dated delivery record. Decide whether plans
   are private to the author, shared with a teaching team, or institution-wide before implementing visibility.
4. Add the STUDIO service API, request/response DTOs, repository, service validation, controller, and KM-context-aware
   UI. Follow existing service-stack conventions and keep persistence logic out of Vaadin views.
5. Use the existing document/file service for lesson attachments. Add a separate activity-resource entity only if its
   lifecycle or metadata cannot be represented by that service.
6. Add draft, edit, duplicate/reuse, archive, and (if approved) team-share flows. Preserve a plan revision or
   published snapshot when historical deliveries must remain stable.

**Acceptance:** the KM-provided access context is honored for plan operations; references are validated against PILOT;
deleting/archiving a plan does not delete PILOT records or shared documents; concurrent edits do not silently
overwrite a newer revision.

### Scenario 4 - Record what was taught (cahier de texte)

**Teacher activity:** associate a delivered session with its class, subject, date, content covered, and resources; make
the published entry visible to the permitted audience.

**Implementation steps**

1. Confirm whether PILOT `CalendarEvent` or an existing timetable/teaching record is authoritative for the scheduled
   session. `CalendarEvent` currently has owner/participants and schedule fields but no explicit class/subject fields;
   verify the service contract before relying on participant strings as a class link.
2. Decide whether delivery notes are a distinct STUDIO-owned record or fields on an existing teacher activity. Create
   a `LessonDelivery`/diary record only if the existing model cannot represent the delivered-vs-planned distinction.
3. Define draft/published/corrected states, publication rights, and what students/families can read before building
   the UI. Specify whether later edits to a published entry create a new revision or change the visible entry.
4. Reference the lesson plan and PILOT session by ID/code; keep a minimal immutable snapshot only where necessary to
   explain a historical entry. Avoid copying roster, teacher, or class master data.
5. Provide teacher views for the day's/ week's sessions, session detail, plan-to-delivery conversion, and published
   history. Use the calendar/timetable's time as authoritative; do not permit conflicting local schedule edits.

**Acceptance:** planned and delivered activities are distinguishable; publication is explicit; published content is
readable only by the intended class/family scope; historical entries do not silently change when a plan is edited;
calendar links remain valid when events are changed or cancelled.

### Scenario 5 - Assign homework and share resources

**Teacher activity:** create or publish work with instructions, due date, class/recipient scope, and supporting files.

**Implementation steps**

1. Do not use Pilot's current `Assignment` for homework: it represents enrollment/class assignment and contains
   dates/status, not title, instructions, due work, or student submission.
2. Confirm the system-of-record owner for teacher homework. If Pilot owns the student/class records and the shared
   educational assignment lifecycle, add a distinct homework contract/model in Pilot and expose it in
   `edyra-pilot-shared`. If the product boundary assigns authored lesson activity to STUDIO, create a distinct
   STUDIO-owned `TeacherAssignment`; never overload the existing enrollment `Assignment`.
3. Define the minimum record before coding: author teacher, class/subject/period references, title/instructions,
   assigned/published/due timestamps, lifecycle status, linked session/lesson plan, and attachment references.
   Include student submissions only if the feature is in the approved scope; specify one submission or revisions,
   accepted file types/limits, resubmission, late state, and teacher feedback.
4. Use the existing document/file service for attachments, and resolve class/student recipients through Pilot APIs.
   Do not copy the class roster into the homework record; capture only the intended class/scope and resolve members
   when needed.
5. Define draft -> published -> closed/archived transitions, cancellation behavior, late/missing rules, reminders,
   and whether a due-date edit notifies recipients.
6. Link homework to the calendar only through the authoritative event/assignment relationship; avoid duplicate
   calendar events when the assignment itself is the scheduled item.
7. Build list/detail/create/edit/publish/close flows and, if approved, a submission inbox and correction/feedback flow.

**Acceptance:** homework is distinct from enrollment assignment; owner and recipient scope are enforced; due dates and
statuses have explicit semantics; attachments and reminders follow configured policies; any submissions are
idempotent, auditable, and visible to the correct student and teacher.

### Scenario 6 - Schedule and conduct an assessment

**Teacher activity:** prepare and schedule a quiz, exam, oral, practical, project, or formative assessment; conduct it;
then send its results to the gradebook workflow.

**Implementation steps**

1. Use the existing `PedagogicalServiceApi` policy and assessment operations as the initial source of truth; do not
   create Studio grading-policy, assessment-result, or student-grade entities.
2. Verify the Pilot implementation's read/list operations and validation. KM owns access decisions. The current
   shared API supports policy list/create/submit/approve, assessment create/list, and batch result recording; add any
   missing teacher-facing operations to Pilot-shared and the Pilot provider.
3. Before an exam, capture the assessment type, class/subject/period, schedule, duration, instructions, barème,
   permitted materials, linked resources, and any approved accommodations. Check schedule conflicts through the
   authoritative calendar/timetable; do not create a duplicate event when the assessment is already represented there.
4. Define score scale, weighting, absent/exempt/missing behavior, make-up assessment, rounding, correction, result
   visibility, publication, and policy approval rules with the product owner before implementing calculations.
5. Confirm whether `PedagogicalAssessment`'s comparison/benchmark fields cover ordinary class assessments. If not,
   add a distinct assessment-definition model to the owning service (expected Pilot if it owns assessment records),
   not a duplicate in STUDIO. Link it to Pilot class/subject/period and policy identifiers.
6. On the assessment day, connect the roster and attendance state to Pilot records; do not invent exam attendance
   states that are inconsistent with the authoritative attendance workflow. Define the owner and process for incidents
   and make-up sessions.
7. Preserve the current result uniqueness concept (one result per student per assessment) unless revision/history
   requirements call for explicit versioning. Define how a correction replaces or versions a score.
8. Build teacher class-scoped list/create/score-entry/review/publish flows. Submit a batch through the Pilot API
   rather than issuing one Feign call per student; show partial validation errors against the relevant student row.
9. Calculate averages using an approved policy on the authoritative side or a shared tested calculator; never
   duplicate calculation formulas in UI components.

**Acceptance:** agreed examples produce the expected results; duplicate submissions and corrections behave
deterministically; unpublished results are not exposed to students/families; policy transitions are enforced by Pilot,
not inferred from UI state. An exam can be scheduled, prepared, conducted, corrected, and handed off to the gradebook
without duplicating timetable, attendance, policy, or result records.

**Explicit hand-off:** this scenario owns the assessment/exam event and its lifecycle. The next scenario owns the
teacher's class/period view of recorded marks, grade calculations, moderation, and publication. Keep the two screens
distinct if that avoids mixing exam setup with the term gradebook.

### Scenario 6A - Review, correct, and publish marks

**Teacher activity:** review marks for a class and period, resolve incomplete entries, correct mistakes, validate
aggregates, and publish results under the approved grading policy.

**Implementation steps**

1. Build the gradebook as a view over Pilot policies, assessments, and results; do not add a Studio `Grade`,
   `AssessmentResult`, average, or grading-policy table.
2. Read the applicable period/class/subject and approved `AcademicGradingPolicy`; the known aggregation methods
   include `MEAN` and `WEIGHTED_MEAN`, but coefficients, rounding, and edge cases still need approved rules.
3. Show each assessment's maximum score, weight, current mark, last correction/publication state, and data source.
   Clearly distinguish numeric zero from not entered, absent, exempt, excused, pending correction, and not applicable.
4. `AcademicAssessmentResult` currently stores an assessment ID, student code, and numeric score. If status,
   feedback, correction history, moderation, result reads, or publication operations are missing, add them to the
   single authoritative Pilot model/API before enabling that behavior; do not overload a numeric score or free-form
   note to represent these states.
5. Support fast batch entry, row-level validation, review/confirmation, correction with actor/time/reason, and
   period-level publication/locking only where Pilot's policy allows it. Keep unpublished results private to the
   KM-provided access context.
6. Reconcile averages against approved examples, including weighting, rounding, absent/exempt/missing cases,
   corrections, and a student with no marks. Never silently omit a missing score or treat it as zero.
7. Generate or export reports from authoritative Pilot results, with the selected period, policy/revision, freshness,
   missing-data warnings, and recipients resolved through established KM/Pilot behavior.

**Acceptance:** teachers can explain every visible average and status; corrections are auditable; a retry cannot
duplicate a result; publication follows the established KM/Pilot access behavior; report totals match the authoritative
source.

### Scenario 7 - Track competencies and progress

**Teacher activity:** assess a learner against a rubric and review change over time.

**Implementation steps**

1. Check Pilot's pedagogical assessment/competency models and APIs for an individual learner rubric, scale, and result
   history. The existing aggregate `PedagogicalAssessment` is organized by period/level/class/subject and includes
   benchmark data; do not assume it stores individual competency evidence.
2. Inspect the existing Pilot wellbeing/follow-up workflow before designing teacher notes. Distinguish private
   instructional notes from formal follow-up records shared with an educational team; define retention and whether
   a note can be corrected/deleted. KM owns access decisions.
3. Decide the authoritative owner for school-wide competency definitions and individual results. If Pilot owns those
   records, add/extend its model and Pilot-shared API. A STUDIO-owned lesson-specific rubric may exist only when it is
   genuinely a teacher-authored activity artifact and not a duplicate of the school reference catalog.
4. Define competency identifiers, mastery labels, rubric versioning, evidence/feedback, period, and the mapping to
   approved educational standards. Define whether a teacher may change a rubric after recording results.
5. Provide learner history and class overview with filters by period, subject, and competency; identify source,
   rubric version, and missing observations.
6. Keep remediation suggestions advisory; route sensitive follow-up to a human review process defined by the school.

**Acceptance:** old results remain interpretable after a rubric changes; comparisons use compatible scales; missing
observations are not presented as non-acquisition; no automated recommendation makes an educational decision; KM
continues to own access decisions.

### Scenario 8 - Take attendance and follow up

**Teacher activity:** mark class attendance and view follow-up information made available through the established
KM/Pilot context.

**Implementation steps**

1. Reuse Pilot's existing `StudentAttendance` model/service/API and follow-up policy rather than introducing Studio
   attendance tables. Keep correction history and requests in Pilot; Studio is a consumer of Pilot-owned attendance.
2. Check whether generic CRUD supports an efficient class call. If not, add a class/date scoped bulk operation and
   the corresponding DTO to `edyra-pilot-shared` and implement it in Pilot; access decisions remain owned by KM.
3. Reuse the roster lookup from Scenario 2 and the KM-provided context. Pilot validates each record against the
   assigned slot and class, writes changes idempotently, and routes out-of-window changes to a pending school-life
   correction queue.
4. Make an unmarked student a distinct UI state; an unmarked row is never converted to `ABSENT` by a default or
   timeout. Capture arrival time for `LATE`; keep `EXCUSED` separate from the family-submitted justification and any
   validation decision.
5. Confirm whether the school requires partial-session absence, early departure, family justification, supporting
   documents, or reason codes. These are not established by the current four statuses; add explicit Pilot-owned fields
   and transitions only after policy approval. Do not silently encode them in `notes`.
6. Keep repeated-absence/late alerts as contextual prompts for human review; do not add automatic disciplinary or
   educational decisions.
7. Present an explicit save confirmation and per-student change history. Pilot records who/when/old/new/reason and
   uses `Settings.extraSettings["attendance.correction-window-days"]` (default 7) for the correction window. Pilot
   settings expose the tenant-level window; late correction requests are approved or rejected in the school-life queue,
   with the decision actor/time/comment retained and approved changes added to attendance history.

**Acceptance:** attendance changes are auditable, duplicate/late updates have defined behavior, unmarked is distinct
from absent, family justification is not mistaken for an approved excuse, and attendance follows the established
KM/Pilot access behavior.

### Scenario 9 - Communicate with students and families

**Teacher activity:** send an individual/class message available through the KM/Pilot context and review its status.

**Implementation steps**

1. Reuse Pilot's `Message`, recipient-group, and attachment APIs and storage.
2. Add missing Pilot-shared operations for recipient selection under KM context, read status, templates, or delivery
   preferences only where required by the approved policy.
3. Resolve recipients from authoritative class/student/family associations; do not cache or maintain a parallel
   recipient directory in STUDIO. Confirm that Pilot's existing `Message` contract supports the required recipient
   operations and consumes the established KM access context before wiring the screen.
4. Define retention, notification channels, and any translation assistance before enabling delivery; KM remains the
   authority for access decisions.

**Acceptance:** recipient selection follows KM/Pilot behavior; sent messages are auditable; failed delivery and read
status are distinguishable; user-facing text is localized through resource bundles; notification settings and message
retention follow approved policy.

### Scenario 10 - Review progress and produce reports

**Teacher activity:** review class/student progress, prepare a report or bulletin, and share it using established
KM/Pilot access behavior.

**Implementation steps**

1. Reuse Pilot reports, `PedagogicalServiceApi` review, and assessment APIs where they own the source records.
2. Agree on report definitions, calculation periods, data provenance, missing-data behavior, and export format.
3. Implement a STUDIO presentation/aggregation only where it combines teacher-activity data that Pilot does not
   already report; do not copy the source grade/attendance data into a second store.
4. Use KM/Pilot's established access behavior for exports and preserve the source period and calculation version
   with generated outputs where needed.

**Acceptance:** report totals reconcile to authoritative records; missing, stale, and zero values are distinguishable;
exports are scoped and traceable.

### Scenario 11 - Work offline or on mobile (later, opt-in)

**Teacher activity:** prepare or review approved content when connectivity is limited.

**Implementation steps**

1. Defer this scenario until online workflows and ownership contracts are stable.
2. Specify exactly which data can be cached on a device, retention/clear-on-sign-out behavior, conflict rules, and
   which actions cannot be completed offline; KM remains authoritative for access decisions after reconnection.
3. Start with drafts that can be reconciled safely; do not queue grade publication, attendance finalization, or
   sensitive messaging without explicit conflict and KM integration rules.
4. Add observable sync states, retry controls, conflict resolution, and tests for duplicate/out-of-order updates.

**Acceptance:** local data is limited and protected; synchronization is idempotent; conflicts are visible and never
silently overwrite authoritative Pilot data.

## 3. Progressive cleanup sequence

Cleanup is part of each vertical slice, not a final mass deletion. Do not delete a copied class solely because its
name matches Pilot.

1. **Inventory and classify:** build a file-level ownership map of the STUDIO JPA, shared, backend, and UI modules.
   Include imports, injection points, routes, Feign clients, tests, configuration, and runtime dependencies.
2. **Migrate contracts first:** switch Pilot-owned API consumers to `edyra-pilot-shared`; resolve duplicate FQCNs and
   verify which artifact provides each compile-time type.
3. **Remove duplicate STUDIO contracts:** after consumers and tests use the canonical Pilot types, remove the
   corresponding copied API/DTO/enum declarations from `02-studio-shared`.
4. **Remove duplicate persistence/backend:** remove Pilot-owned entities, repositories, mappers, services, and
   controllers from STUDIO only after Studio routes no longer write/read a local copy and service callers use Pilot.
5. **Remove copied screens by scenario:** retire finance, admissions, transport, canteen, compliance, administrative
   CRUD, or other non-teacher screens only after they are excluded from the agreed STUDIO scope and all navigation,
   shortcuts, deep links, and tests are updated.
6. **Prune dependencies and configuration:** remove unused dependencies, properties, Feign clients, i18n keys, styles,
   and resources after reference searches and builds confirm they are unused.
7. **Repeat per slice:** run targeted tests/build after each coherent deletion batch; keep the change reversible and
   avoid mixing unrelated cleanup.

## 4. Cross-cutting acceptance gates

- **KM access integration:** KM owns authorization and role/permission decisions. STUDIO consumes KM's established
  identity/access context and must not implement a parallel authorization model.
- **Ownership:** each business record has one authoritative persistence owner; no duplicate Pilot tables are introduced
  by STUDIO.
- **Contracts:** Pilot-owned operations have one canonical API/DTO definition in `edyra-pilot-shared`; Studio-owned
  activity contracts are separate and do not shadow Pilot class names.
- **Data quality:** dates, academic periods, statuses, calculations, source, and freshness are explicit.
- **Privacy and audit:** sensitive views, mutations, publications, and exports follow the applicable access and audit
  rules.
- **Accessibility and responsiveness:** keyboard, screen reader, mobile, loading, empty, and error states are covered.
- **Localization:** new user-facing messages are added to the existing i18n resource bundles.
- **Performance:** use bounded queries, summary DTOs for lists, batch lookups where appropriate, and avoid repeated
  per-student Feign calls.
- **Verification:** each vertical slice tests KM-provided allow/deny context handling, empty, invalid, and failure
  cases; cleanup waves pass the relevant module build/tests.

## 5. Proposed implementation order

1. Ownership inventory and build/test baseline.
2. Pilot-shared contract consolidation and required class/subject/student lookup APIs, integrated with KM context.
3. Teacher dashboard and class/student/subject navigation.
4. Minimal lesson-plan model and preparation UI.
5. Delivered-session/cahier de texte flow, linked to the authoritative timetable/calendar record.
6. Assignments and resources through Pilot-owned APIs.
7. Assessment/exam lifecycle through Pilot-owned APIs.
8. Gradebook, mark correction/publication, and competency workflows through Pilot-owned APIs.
9. Attendance and communication through Pilot-owned APIs.
10. Teacher reports, class-council preparation, and approved exports.
11. Optional offline/mobile capability after sync policy approval.
12. Final removal of remaining unused copied code and dependencies.

At every step, add only the smallest STUDIO-owned data needed for teacher activity, extend Pilot when Pilot owns the
capability, and delete copied code only after its consumers have moved and verification passes.

## 6. Functional workflow and dependency order

The scenarios form one teacher journey. Dependencies below determine implementation order; they are not a mandate to
ship every capability in the first release.

```text
KM-provided identity/access context
  -> dashboard and Pilot class/subject lookup
  -> lesson plan
  -> scheduled session from Pilot timetable/calendar
  -> delivered-session record (cahier de texte)
  -> homework/resource publication
  -> exam/assessment and attendance
  -> gradebook, correction, and publication
  -> competency evidence and student follow-up
  -> family/team communication and meetings
  -> class council, reports, and exports
```

Attendance and messaging can start after KM context and Pilot class/student lookup are available. Dashboard summaries depend on whichever
vertical slices are implemented; they must not invent or duplicate source records. Offline/mobile behavior depends on
stable online contracts and is intentionally last.

### 6.1 Teacher screen and route mapping

Treat these as route intents from the STUDIO navigation specification. Keep one canonical route per feature and add
aliases only when needed for compatibility.

| Teacher destination | Specification route | Current-code observation | Planned behavior |
|---|---|---|---|
| Dashboard | `/edyra-studio/dashboard` | Existing dashboard route | Make it teacher-first; summarize work available through KM context and link to source workflows |
| Calendar | `/edyra-studio/calendar` | Existing route | Show Pilot-owned events/timetable; link to lesson delivery and homework |
| Classes | `/edyra-studio/classes` | Added as a read-only class view, with `/edyra-studio/school-classes` compatibility alias | Use Pilot-owned class, roster, timetable and attendance APIs; teacher scope is derived from published timetable slots |
| Subjects | `/edyra-studio/subjects` | Existing route | Show only subjects available in the teacher's scope |
| Lesson plans | `/edyra-studio/lesson-plans` | No dedicated route identified in the current route search | Add only after confirming the model gap |
| Lesson diary/delivered sessions | `/edyra-studio/lesson-diary` (proposed; confirm route) | No dedicated route identified in the current route search | Keep preparation separate from the record of what was actually taught; link to Pilot timetable/calendar |
| Assignments | `/edyra-studio/assignments` | No dedicated teacher-homework route identified; Pilot `Assignment` is not homework | Add a teacher activity screen backed by the agreed homework owner |
| Assessments | `/edyra-studio/exams` | No dedicated teacher assessment route identified | Build on Pilot pedagogical APIs; avoid a new score store |
| Gradebook | `/edyra-studio/gradebook` | No dedicated route identified | Class/period view over Pilot policies, assessments, and results; distinct absent/exempt/missing/zero and correction/publication states |
| Competencies | `/edyra-studio/competencies` | No dedicated route identified | Build only after deciding where individual competency evidence is stored |
| Students | `/edyra-studio/students` | Existing route | Adapt to KM-context-aware, read-only lookup/detail |
| Attendance | `/edyra-studio/attendance` | Existing route and Pilot attendance model/API | Keep Pilot as owner; add teacher class-call workflow |
| Messages | `/edyra-studio/messages` | Existing route and Pilot message APIs | Keep Pilot as owner; integrate class/family recipient flow with KM/Pilot |
| Reports | `/edyra-studio/reports` | Existing route | Use Pilot's authoritative reports and assessment data |
| Performance | `/edyra-studio/performance` | Existing route | Show contextualized summaries available through KM/Pilot |
| Class councils/meetings | `/edyra-studio/class-councils` (proposed; confirm route) | No dedicated route identified in the current route search | Prepare period summaries and track decisions/actions using Pilot records and KM context |
| Settings/profile | `/edyra-studio/settings`, `/edyra-studio/profile` | Existing routes | Retain only STUDIO teacher preferences and account information not owned elsewhere |

Confirm routes against `@Route` registrations and `EdyraStudioNavRegistry`; this table is a planning map, not a
replacement for checking aliases, shortcuts, deep links, and KM access integration.

### 6.2 Candidate STUDIO-owned activity records

These are proposed shapes for discussion and implementation; they are not a direction to create every entity. Before
adding any table, search both Pilot and platform services for a matching authoritative concept.

#### `LessonPlan` - candidate

- Identity and ownership: generated ID, tenant, author teacher code, created/updated audit fields, optimistic version.
- Content: title, learning objectives, teaching sequence/content, optional preparation notes.
- Context: optional Pilot class/subject/level/school-year/period identifiers; validate references through Pilot APIs.
- Lifecycle: draft, archived, and any approved sharing/publishing state. Keep the allowed state transitions explicit.
- Reuse: duplicate as a new plan with a new ID/version; never mutate the original when creating a copy.
- Attachments: references to the document/file service, not copied document data.
- Visibility: private by default unless school policy explicitly enables class/team/institution sharing.

#### `LessonDelivery` - candidate

- Identity and ownership: ID, tenant, author teacher code, created/updated audit fields, revision/version.
- Context: Pilot class/subject identifiers, optional Pilot timetable/calendar event ID, optional `LessonPlan` ID.
- Delivery: actual delivery date/time, content covered, optional homework summary, resources used.
- Lifecycle: draft, published, corrected/withdrawn states only after publication and correction policies are agreed.
- Historical semantics: published records should retain the content/audience visible at publication time or an explicit
  revision history; edits to the reusable plan must not silently rewrite past deliveries.
- Audience: resolve permitted students/families using Pilot associations; do not copy the class roster.

#### `TeacherAssignment` and `StudentSubmission` - conditional candidates

Create these only if there is no suitable homework/submission record in Pilot or another authoritative service and the
product boundary assigns teacher-authored work to STUDIO.

- Assignment identity/context: ID, tenant, author teacher code, class/subject/period references, optional linked
  lesson/delivery ID.
- Assignment content: title, instructions, assigned/published/due timestamps, lifecycle status, attachment references.
- Submissions, if approved for scope: assignment ID, student code, submitted timestamp, revision number, attachment
  references, status, and teacher feedback. Link to Pilot grade/result IDs instead of storing a duplicate grade.
- Policy decisions required: one vs multiple submissions, accepted file types and limits, late/missing states,
  resubmission, feedback visibility, notification behavior, retention, and deletion/withdrawal.

Avoid creating a `Teacher`, `Student`, `Class`, `Subject`, `AssessmentResult`, `GradingPolicy`, or attendance table in
STUDIO. The exact teacher activity models should remain minimal after the Pilot/API inventory.

### 6.3 API and Feign implementation pattern

1. Define Pilot-owned API interfaces and request/response DTOs in `03-edyra-pilot/02-pilot-shared`; implement new
   operations in the Pilot service and its owning persistence module only if the existing contract is insufficient.
2. Keep STUDIO-owned activity API/DTOs in `02-studio-shared`. Do not define a second copy of Pilot API classes under
   the same `eu.isygoit.api` package/class names.
3. Preferred call path: Vaadin UI -> STUDIO API -> STUDIO service -> Feign adapter implementing the Pilot-shared
   contract -> Pilot service. Place Feign orchestration in the STUDIO backend where it can pass the established KM
   context, batch lookups, and combine local teacher-activity data with Pilot records. Confirm this matches the
   actual host's deployment configuration before wiring it.
4. Add the `edyra-pilot-shared` dependency to the STUDIO module that owns the Feign adapter; keep the UI on STUDIO
   contracts unless the reviewed host architecture requires a different placement. Remove duplicate transitive
   class definitions before relying on both shared artifacts on one classpath.
5. Propagate the established KM identity/access context to Pilot using the existing Feign conventions; do not create
   a parallel authorization model or trust identity fields supplied in request bodies.
6. Configure bounded connect/read timeouts, explicit downstream error mapping, and request correlation. Surface KM
   denials and service-unavailable errors explicitly; do not return empty success-shaped data when Pilot is unavailable.
7. Prefer batch endpoints for rosters, attendance, and scores. Avoid one Feign call per student and avoid storing
   long-lived duplicate caches of Pilot master data.

Logical endpoint shapes to consider (use the project's established API base path and naming patterns during
implementation):

| Owner | Operation shape | Notes |
|---|---|---|
| STUDIO | List/read/create/update/archive lesson plans | Use established KM context; filters are bounded |
| STUDIO | List today's/upcoming deliveries; create/edit/publish delivery | Refer to Pilot event/class/subject IDs, not copied entities |
| STUDIO or PILOT, by ownership decision | Create/list/publish/close homework; list submissions; submit/resubmit; return feedback | Keep the current enrollment `Assignment` contract separate |
| PILOT | Class/subject/student lookup | Return only minimum fields needed for picker and roster; consume under KM access context |
| PILOT | Class/date attendance batch read/write | Validate teacher assignment, valid statuses, duplicate and correction rules |
| PILOT | Assessment result read/list/correct/publish where missing | Extend `PedagogicalServiceApi`; preserve batch semantics and approved grading policy |
| PILOT | Competency definition/result operations where missing | Decide owner and versioning before exposing endpoints |

These are logical operations, not frozen endpoint names. Add OpenAPI descriptions and validation constraints when
contracts are finalized.

### 6.4 Status and error behavior

- Use explicit draft/published/archived state and legal transitions for teacher-authored records. Do not let generic
  update endpoints bypass a publish/approve transition.
- Keep policy approval separate from teacher score entry. The current grading policy already has DRAFT, SUBMITTED,
  and APPROVED states; enforce them through Pilot operations.
- Distinguish missing, not-yet-marked, exempt, absent, unavailable, stale, and numeric zero where the feature supports
  those concepts.
- Return field-level validation errors for invalid dates, unknown references, score range, and forbidden state
  transitions. KM owns authorization decisions.
- Make create/publish/submit operations idempotent where retries can occur. Use version/ETag/optimistic locking for
  concurrent edits where the existing persistence conventions support it.
- Include correlation IDs and useful domain error codes; avoid returning raw downstream stack traces or
  success-shaped fallback objects.

## 7. Repository and module work map

The copy has separate library modules and runnable host modules. Keep each change at the layer that owns it.

| Location | Planned responsibility |
|---|---|
| `02-edyra-studio/01-studio-jpa` | Only new STUDIO-owned teacher-activity entities/repositories; remove copied Pilot entities incrementally |
| `02-edyra-studio/02-studio-shared` | Only STUDIO-owned API contracts and DTOs after duplicate Pilot types are migrated |
| `02-edyra-studio/03-studio-starter-parent` | Teacher-activity controllers/services/mappers, persistence orchestration, Pilot Feign integration when owned by the backend |
| `02-edyra-studio/04-studio-starter-ui` | Teacher workflow views, navigation, validation/error presentation, and clients to the STUDIO service |
| `10-starter-test/02-edyra-studio/01-studio-service` | Runnable service host; configure Pilot service discovery/base URL, security context, database, and new service module |
| `10-starter-test/02-edyra-studio/02-studio-ui` | Runnable Vaadin host; verify it depends on the intended STUDIO UI artifact and has no copied Pilot CRUD dependency |
| `10-starter-test/02-edyra-studio/scripts` | Keep authoritative Pilot seed order for institution/year/period/staff/subject/class/room/student; add only STUDIO activity fixtures that reference those seeded IDs |

The current host seed scripts already initialize school and user-related records. Do not add a second set of those
records for STUDIO. Add independent, repeatable lesson/activity fixtures only after Pilot fixtures exist, and keep
those fixtures free of real personal data.

## 8. Detailed delivery work packages

### WP0 - Ownership, baseline, and functional decisions

1. Generate a file-level inventory for all four STUDIO library modules and both host modules. Record class name,
   source module, counterpart in Pilot, references, route, and proposed disposition.
2. Compare same-name classes and method signatures; identify duplicate FQCNs on the STUDIO UI classpath.
3. Trace current route registration, Feign target/configuration, KM context propagation, database
   configuration, seed-script order, and build/test entry points.
4. Confirm product rules: teacher assignment source, collaboration, publication lifecycle, academic period, grade
   rules, competency vocabulary, submissions, notifications, retention, and offline scope. KM owns access decisions.
5. Baseline builds/tests for the relevant Pilot and Studio modules. Do not delete code in this package.

**Deliverable:** reviewed ownership matrix, route matrix, API gap list, agreed MVP scenarios, and baseline results.

### WP1 - Canonical contracts and KM context integration

1. Remove duplicate API/DTO classpath ambiguity by selecting Pilot-shared contracts for Pilot-owned data.
2. Add only missing Pilot APIs for the class/subject/student lookups needed by teacher activities; consume them under
   the established KM identity/access context.
3. Implement the Pilot Feign adapter in the agreed server-side module. Propagate KM context, batch results, and map
   downstream errors explicitly; do not implement authorization policies in STUDIO.
4. Add contract tests for KM-provided allow/deny context, empty, wrong-tenant, unknown-ID, and unavailable-Pilot
   responses.

**Deliverable:** no duplicate master-data model/API in the Studio path; required class/subject/student context is
available to later scenarios under KM-managed access.

### WP2 - Teacher shell, dashboard, and lookup

1. Rework the STUDIO entry route and navigation to show teacher workflows, not copied administration functions.
2. Adapt current class/student/subject screens to scoped read-only selection where appropriate.
3. Build the dashboard from existing Pilot summaries and newly available STUDIO summaries; avoid loading large
   detail DTOs into cards.
4. Add localized loading/empty/error states, keyboard navigation, and responsive layouts.
5. Add route tests and verify that KM-provided access decisions are honored for each destination and deep link.

**Deliverable:** teacher can enter STUDIO, see assigned scope, choose a class/subject, and navigate to available
workflows.

### WP3 - Lesson preparation and delivery

1. Confirm with WP0 that no Pilot model is authoritative for reusable lesson plans or delivered lesson notes.
2. Implement only the approved STUDIO-owned model(s), schema constraints, repository, DTOs, service, controller, and
   test fixtures.
3. Add CRUD, duplicate/reuse, draft/archive, and revision behavior for plans.
4. Link a delivery record to an existing Pilot schedule/calendar record; validate references through Pilot, never
   through local JPA joins.
5. Implement delivery draft/publish/correct behavior and use KM/Pilot behavior for student/family visibility.
6. Add service, repository, API, and Vaadin tests for plan changes, publication, stale versions, and invalid
   reference IDs.

**Deliverable:** a teacher can prepare, reuse, and record a lesson without duplicating Pilot schedule/master data.

### WP4 - Homework and resources

1. Confirm whether Pilot or STUDIO owns homework and whether student submissions are in MVP.
2. If Pilot owns it, implement the model/service/API in Pilot and expose it in Pilot-shared; otherwise implement
   distinct STUDIO `TeacherAssignment`/submission records. Do not reuse enrollment `Assignment`.
3. Define and enforce state transitions, recipient resolution, due-date edits, late/resubmission behavior, attachments,
   and notification rules.
4. Add batch/list operations and avoid per-student Feign requests.
5. Test publishing, cancellation, due-date changes, attachment limits, KM-provided recipient outcomes, duplicate
   submission, and downstream outage.

**Deliverable:** published homework has one owner, one authoritative due date/status, and an auditable student
response workflow if that feature is approved.

### WP5 - Assessment, gradebook, and competency workflows

1. Build on Pilot `PedagogicalServiceApi` policy/assessment/result operations.
2. Confirm result-read/correction/publication gaps and extend Pilot-shared/Pilot implementation as needed.
3. Agree and test grading examples before implementing aggregation, including rounding, scale, weighting, absent,
   exempt, missing, and correction behavior.
4. Build class score entry using batch submission and field-level errors; consume Pilot results under KM's established
   access context.
5. Determine whether individual competency evidence is Pilot-owned. Do not treat aggregate benchmark data as an
   individual rubric result.
6. Add rubric/evidence APIs and models to the single chosen owner only after versioning, scale, and retention are
   specified.
7. Add regression tests for policy states, result uniqueness/correction, KM access-context handling, stale policy,
   and rubric-version interpretation.

**Deliverable:** one authoritative assessment/result store, policy-driven gradebook, and clearly separated competency
evidence if approved.

### WP6 - Attendance, messaging, reports

1. Adapt the existing attendance screen to Pilot records; add class/date batch operations to Pilot only if required.
2. Adapt the existing message screen to Pilot message/recipient/file APIs and use KM/Pilot recipient behavior.
3. Reuse Pilot's pedagogical review/report data for class/student progress; add STUDIO aggregation only for local
   teacher-activity records that are not already represented.
4. Test corrections, notification failures, KM export-context integration, and missing/stale values.

**Deliverable:** teacher can manage attendance and communications available through KM/Pilot and review progress
without a second Pilot data store.

### WP7 - Progressive removal, integration, and release readiness

1. After each prior slice, remove only the copied files proven unused by reference search, dependency inspection, route
   inspection, and tests.
2. Remove duplicate Pilot API/DTO/entity/service/UI code in dependency order; retain shared components used by the
   teacher experience.
3. Update Maven dependencies, host configuration, Feign settings, localization, and seed fixtures with each removal.
4. Run module builds/tests, API contract checks, and service-host/UI-host smoke tests after each coherent batch.
5. Verify the teacher journey end-to-end using seeded Pilot master data and synthetic STUDIO teacher-activity records.
6. Document deferred features and unresolved policies; do not label them delivered or available.

**Deliverable:** Studio contains only its teacher-facing workflows, its own minimal activity data, and the adapters
needed to consume Pilot's authoritative services.

## 9. Required decisions before affected scenarios

These are functional gates, not implementation details to silently guess.

| Decision | Needed before | Why it blocks correct behavior |
|---|---|---|
| Which Pilot records provide the class/subject context for teacher workflows | WP1 | Avoids duplicating assignment data and uses the existing KM/Pilot context |
| Whether lesson plans are private, team-shared, or institution-shared | WP3 | Defines the product lifecycle and the KM integration required |
| Whether a delivery is linked to a calendar event, timetable slot, or both | WP3 | Avoids conflicting schedules and orphaned diary entries |
| Whether homework is Pilot-owned or STUDIO-owned; whether submissions are in MVP | WP4 | Establishes one data owner and lifecycle |
| Score scale, aggregation, weighting, rounding, absence/exemption, correction, and publication rules | WP5 | The current numeric-result DTO alone does not define gradebook behavior |
| Individual competency vocabulary, rubric versioning, and storage owner | WP5 | Avoids mixing class benchmarks with student-level evidence |
| Whether teacher notes are private instructional notes or formal shared follow-up records | WP5/WP6 | Determines which existing Pilot follow-up workflow applies, who may read notes, and how long they are retained |
| How KM access decisions map to messages, reports, attachments, and published lesson notes | WP3-WP6 | Confirm integration behavior only; KM owns authorization policy |
| Notification channels, retention, offline cache, sync conflict, and data deletion policy | WP4-WP7 | Affects delivery, privacy, and recovery guarantees |

## 10. Scenario test matrix

Every implemented scenario should cover these classes of cases, not only its happy path:

| Test dimension | Example checks |
|---|---|
| KM integration and tenant | KM-provided allow/deny context is honored; wrong-tenant IDs are rejected; downstream KM errors remain explicit |
| Reference validity | Unknown or inactive class/subject/student/period/event IDs are rejected before persistence |
| State transitions | Draft/publish/archive/correct transitions are valid; illegal transitions return explicit domain errors |
| Idempotency and concurrency | Retry does not duplicate submissions/messages; stale version cannot overwrite a newer revision |
| Data semantics | Zero differs from missing; unmarked attendance differs from absent; period and rubric version are visible |
| Downstream failures | Pilot timeout/unavailable response is shown as an error, never as an empty successful list |
| Scale and performance | Class roster and score updates use bounded/batch APIs; dashboard uses summary responses |
| Accessibility/localization | Keyboard and screen-reader labels, French/other configured translations, responsive viewport behavior |
| Audit and privacy | Publish, correction, attendance update, message, and export capture the required actor/time/action |
| Cleanup regression | Deleted copy no longer has imports/routes/beans/config references; all affected module tests/builds pass |
