# EDYRA STUDIO - Review of the specification and of the implementation plan

**Date:** 2026-12-04
**Reviewed:** `poster/02-EDYRA STUDIO - Espace enseignant.html`, `poster/02-EDYRA STUDIO - Navigation.html`,
`docs/TEACHER-ACTIVITY-IMPLEMENTATION-REFERENCE.md` (the "plan").
**Method:** every factual claim of the plan was re-checked against `02-edyra-studio`, `03-edyra-pilot` and
`10-starter-test`. Nothing in the code has been changed.

`poster/implementation-plan/*` and `Analyse-PLAN.md` concern the ISYGO Plan engine (timetable generation) and
Pilot. They are **not** Studio specs. They matter to Studio in one way only: the timetable a teacher sees is the
one Pilot has *published* (section 3.4).

---

## 1. Verdict

| Item | Verdict |
|---|---|
| Specification | Good functional coverage and the right principles (Pilot owns data, KM owns access, no automatic decisions). It is thin on four things teachers do every day (section 4). |
| Plan - principles | Sound. Keep: one owner per record, reuse Pilot, STUDIO-owned models only for genuinely new teacher activity, clean up per slice. |
| Plan - facts | Mostly accurate, but it **misses the most important fact** (3.1), contains one wrong claim (3.3) and omits the timetable. |
| Plan - executability | Weak. Three overlapping orderings (11 scenarios, 12 steps, 8 work packages), and almost every decision is "confirm...". An engineer cannot start from it. Section 5 replaces the ordering and section 6 proposes answers to the decisions. |

---

## 2. What the plan gets right (verified)

- Pilot `Assignment` is enrollment-oriented, so it must not be reused for homework.
- `StudentAttendance` has `PRESENT/ABSENT/LATE/EXCUSED`, `arrivalTime`, `classCode`, `recordedBy`, and generic CRUD only.
- `PedagogicalServiceApi` exposes policies, assessments, batch results and reviews, and has **no result read/correct/publish**.
- The `edyra-studio-starter-ui` pom already depends on `edyra-pilot-shared`.
- Pilot has no exam, competency, lesson plan or homework model. These are real gaps.
- Spec route `/classes` vs actual `edyra-studio/school-classes`.

---

## 3. Findings that change the plan

### 3.1 CRITICAL - the Studio UI talks to a *copy* of Pilot, not to Pilot

- All 62 Feign clients in `04-studio-starter-ui/.../edyra/feign/pilot/` target `name = "edyra-studio-service"`
  (example: `StudentAttendanceFeignService`, which also carries `@Profile("dev")`).
- The Studio host (`10-starter-test/02-edyra-studio/01-studio-service`) is a full copy of the Pilot service with its
  own `application.name`. The only differences between the Studio and Pilot backends are renamed exception handlers
  (`StudioExceptionHandler`/`PilotExceptionHandler`). The controllers differ in nothing else.
- Consequence: **today, data duplication is real, not hypothetical.** Studio screens read and write a separate
  Studio database copy. The plan describes this only as "copied code".
- Fix (cheap, first): repoint the Pilot-owned Feign clients to `edyra-pilot-service`. This removes the data fork
  before any code is deleted. Delete the `@Profile("dev")` restriction where it hides prod behaviour, and verify
  the Pilot service's `/api/v1/private/...` paths match.

### 3.2 CRITICAL - duplicate FQCNs on one classpath

`04-studio-starter-ui` depends on both `edyra-studio-shared` and `edyra-pilot-shared`. They contain the same
fully qualified `eu.isygoit.api.*` and DTO classes (about 100 APIs). Which version loads is classpath-order luck;
11 API files already differ between the two (Department/Parent/Service/Staff/Message `*Facade|File|Image|MultiFile`).
The plan notes the risk (1.4) but does not make it a **blocking, first** task. It is the build baseline.

### 3.3 Wrong claim: class councils

The plan says class councils have "no dedicated route identified". They do: `EdyraStudioNavRegistry` already
registers `edyra-studio/class-councils`, and `ClassCouncilView` exists under `views/schoollife/classcouncil`.
Likewise `discipline`, `wellbeing-follow-ups`, `timetables` and `recipient-groups` routes exist. Route mapping
(plan 6.1) must be rebuilt from the registry, not from a "route search".

### 3.4 Timetable is missing from the plan and from the spec nav

You asked for calendar **and timetable**. The plan maps `calendar` only. Facts for the design:

- The authoritative timetable is Pilot `TimeTable` + `TimeTableSlot` (day, start/end, `weekPattern`, `teacher`,
  `subject`, `room`, `timetable`, `locked`, `source`), with `TimeTableDaySchedule`, `TimeTableBreak`.
- `TimetablePublicationRecord` exists **only in Pilot** (the Studio copy is already stale: 202 vs 199 JPA classes,
  `StudentClassCountView` also missing). A teacher must only see a **published** timetable, never a draft solver result.
- Substitutions: `TimetableReplacementRequest` (previous/new teacher, room, reason, status) already exists.
  Spec section "Preparer une seance de remplacement" must use it, not a new record.
- Teacher unavailability: `TeacherDatedUnavailability`, `TeacherWorkingDay`, `TeacherWeeklyTimeRule`.
- `TeachingGroup` (classes + students, per school year) already covers "organiser les groupes" and mixed-class groups.

### 3.5 The teacher -> classes/subjects/students link is not defined by anything in the plan

Scenario 0 says "confirm how". Verified: there is **no direct teacher-class table**. The teacher's scope is derived
from `TimeTableSlot.teacher` (+ `TeachingRequirement.candidateTeacherCodes`, `Teacher.mainSubject/teachingLevels`),
resolved to class via the timetable. The logged-in user -> `Teacher` mapping goes through `Teacher.staff` and has
to be traced to the IMS/KMS identity. This is the first real design item (proposal in 6.1).

### 3.6 Call path in the plan contradicts the existing pattern

Plan 6.3 prescribes `UI -> STUDIO API -> STUDIO service -> Feign -> Pilot`. The codebase does the opposite: the UI
module holds Feign clients and calls services directly (the `edyra/feign/*` packages in both Pilot and Studio UI).
Forcing a backend hop for every Pilot read adds a service, latency and code for no ownership benefit.
Proposal: UI -> Pilot directly for Pilot-owned data (existing pattern, KM token propagated by `FeignConfig`);
a STUDIO backend endpoint only where it aggregates Studio-owned data with Pilot data (dashboard, diary).

### 3.7 Incidents are absent from plan and spec

You asked for incidents. Pilot `Incident` (title, issuer, severity, status, reportedBy, assignedTo, resolution) plus
`POST /incident/related/{ownerType}/{ownerId}` is a **compliance/operational** incident attached to an owner
(teacher, staff...). It is not a classroom behaviour incident. The Studio copy has a `DisciplineView` but no
discipline model backs it. See 4.1.

### 3.8 Studio is not the only consumer of what it publishes

Spec: students and families read published diary entries, homework, results. Those are read by **VUE** (and SPARK
for mobile). The plan only covers the teacher side. Whatever owns published diary/homework must expose a read API
consumable by VUE/SPARK, or VUE will end up with a fourth copy. Decide this with the ownership decision (6.2).

### 3.9 Smaller issues

- Spec nav says "Calendar: add personal events, sync with student agendas", while the spec body says calendar stays in
  the owning service. Resolve: events are written to Pilot `CalendarEvent`; Studio keeps no calendar store.
- The spec headline says "accessible online and offline" while the plan defers offline (correctly). State the
  deferral in the delivery notes, otherwise it reads as a missed requirement.
- `CalendarEvent` has no class/subject FK (plan notes it). For diary/homework scheduling prefer
  `TimeTableSlot` (class-resolvable) over `CalendarEvent`.
- 12 successive "confirm whether" items can be reduced to the 7 decisions in section 6.
- Plan 1.3 counts ("108 of 109", "427 of 428") are class-name counts only. The measured delta is in 3.4. Replace by a
  generated inventory (WP0) rather than hand-quoted numbers.
- The Studio nav registry has ~55 entries, about 40 of them admin/finance/transport/canteen/admissions/budget. The plan
  says "remove" but gives no keep/remove list: see section 7.

---

## 4. Specification gaps (teacher activities not covered)

### 4.1 Incidents and discipline (classroom)
Needed: teacher reports a behaviour/safety incident for a student or class (what, when, severity, witnesses,
immediate action), sees its status, and can refer it to school life. Pilot has `Incident` (operational) and
`WellbeingFollowUp(+Action)` (care follow-up). Proposal: extend Pilot `Incident` with `studentCode`/`classCode`/`slot`
context via a new `IncidentOwnerType.STUDENT`/`CLASS` (needs a Pilot change), keep sanctions out of Studio entirely
(school-life decision, human only). Exam-day incidents (spec "Examens") reuse the same record with a link to the
assessment.

### 4.2 Substitution and teacher absence
Teacher declares an absence/unavailability, receives a substitute assignment or covers a colleague's class
(Pilot `TimetableReplacementRequest`, `TeacherDatedUnavailability`). Spec only mentions preparing a replacement
session.

### 4.3 Justification of absences by families
Spec separates teacher constat / family justification / school-life decision, but no model holds the last two.
Pilot attendance has none. This is Pilot-owned (school life); Studio only displays the state.

### 4.4 Exam attendance and exam scheduling conflicts
Spec asks for presence on exam day. Reuse `StudentAttendance` with `classCode` + date and a **link to the
assessment** (new nullable field in Pilot), rather than inventing exam presence states. Room clashes use `Room` and
`TimeTableSlot`.

### 4.5 Cross-cutting needs not written anywhere
- Academic period/year context selector on every screen (most teacher queries are period-scoped).
- Co-teaching (two teachers on one class/subject) and teaching groups.
- Class-teacher ("professeur principal") role, who prepares councils: a Pilot data question.
- GDPR: private teacher notes (retention, access, deletion), audit of every grade/attendance change.

---

## 5. Replacement implementation order

Principle: **value and risk first, new models last.** Attendance, timetable and classes need no new data model;
the plan scheduled attendance 9th.

| # | Slice | Delivers | New data? |
|---|---|---|---|
| 0 | Baseline and de-forking | Build all 4 Studio modules + host; **repoint Feign to `edyra-pilot-service`** (3.1); resolve duplicate FQCNs (3.2); file-level inventory | none |
| 1 | Teacher context | user -> Teacher -> classes/subjects/students (6.1); year/period selector; localized denied/unavailable states | Pilot read API |
| 2 | Today / timetable / calendar | Dashboard from `DailyBrief` + published `TimeTableSlot`; day/week timetable; calendar events; substitutions | none |
| 3 | Attendance | Class call from a timetable slot, bulk save, unmarked != absent, correction trace | Pilot bulk API |
| 4 | Classes and students | Scoped read-only pickers, class sheet, student file | none |
| 5 | Messages | Teacher -> class/student/guardians via Pilot `Message` and `RecipientGroup`; delivery/read state | Pilot ext. if needed |
| 6 | Assessments, gradebook | Exam planning; batch marks; non-numeric states; correction/publication; averages in Pilot | **Pilot** (result status, read, correct, publish; assessment type/schedule) |
| 7 | Lesson plan and diary | `LessonPlan`, `LessonDelivery` | **Studio** (2 tables) |
| 8 | Homework (+ submissions if in MVP) | Publish/close, optional submission inbox | Studio or Pilot (6.2) |
| 9 | Incidents and follow-up | Classroom incident + wellbeing referral | Pilot ext. |
| 10 | Reports, councils, competencies | Period bulletins, council prep, rubrics | Pilot (competency owner decision) |
| 11 | Offline/mobile | Drafts only | later |

Each slice ends with its own cleanup batch (plan section 3 stays valid), a build and a smoke test.

---

## 6. Proposed answers to the blocking decisions (for your confirmation)

### 6.1 Teacher scope
Resolve scope from published `TimeTableSlot.teacher`, extended by `TeachingGroup` membership and, if the school has
one, a class-teacher flag. Add **one** Pilot read API: `GET /teacher/me/scope?schoolYear=&period=` returning class
codes, subject codes, slot summaries. Identity comes from the KM token, never from a request body. Studio keeps no copy.

### 6.2 Ownership of authored content
| Record | Owner | Why |
|---|---|---|
| `LessonPlan` | STUDIO | Teacher-authored, no Pilot equivalent |
| `LessonDelivery` (diary) | STUDIO | Same; exposes a **read API for VUE/SPARK** (3.8) |
| Homework / submissions | **STUDIO** for authoring; submissions only if MVP | Keeps Pilot `Assignment` untouched. If VUE must write submissions, revisit |
| Exams / assessment definitions | PILOT | Next to existing assessments/policies/results |
| Marks, policies, averages | PILOT | Already there |
| Attendance, incidents, messages, timetable | PILOT | Already there |
| Competency rubrics/evidence | PILOT (decide before slice 10) | School-wide catalogue |

### 6.3 Other defaults to validate
- Lesson plans: private by default, optional share with teaching team (no institution-wide in MVP).
- Delivery links to a **`TimeTableSlot` + date** (not `CalendarEvent`); calendar events only for non-timetable items.
- Diary publication: immutable published revision; correction creates a new revision, old stays visible in history.
- Marks: no zero default; statuses `NOT_ENTERED, ABSENT, EXEMPT, PENDING_CORRECTION, NUMERIC` held in Pilot; averages
  computed in Pilot only.
- Submissions, notification channels, retention values: product-owner decision; not blocking slices 0-6.

---

## 7. Navigation: keep / adapt / remove

Target menu follows the spec navigation. Current registry entries:

| Action | Entries |
|---|---|
| **Keep, make teacher-scoped** | dashboard, calendar, students, school-classes (alias `/classes`), subjects, timetables (read-only), attendance, messages, recipient-groups, reports, performance, class-councils, wellbeing-follow-ups, discipline (to be rebuilt as incidents), settings, profile |
| **New** | lesson-plans, lesson-diary, assignments, exams, gradebook, competencies |
| **Remove after reference scan** (not teacher scope) | parents (read-only via student file instead), teachers, rooms, school-sites, room-utilization, enrollments, enrollment-capacity, transport (+3), canteen (+3), health, trips, administration, resources, budget, staff, compliance, admissions (+groups), projects, kpi, surveys |

Removal order inside each slice: route + nav entry -> views/dialogs -> Feign client -> UI-only DTO uses -> i18n keys,
then backend controller/service/repository/entity once no consumer remains.

---

## 8. Changes made to the plan file

Only a correction notice was added at the top of `TEACHER-ACTIVITY-IMPLEMENTATION-REFERENCE.md` pointing to this
review. The plan body is left as is until you validate sections 5-7; then it should be rewritten around the new order
(a single ordering instead of three).

## 9. Questions for you

1. Confirm 6.2 ownership (especially: homework authored in STUDIO; exams in Pilot).
2. Are student submissions (upload by students through VUE/SPARK) in MVP?
3. Is there a "professeur principal" concept in your data (needed for councils)?
4. Do you accept UI -> Pilot Feign directly (3.6) instead of a Studio backend hop?
5. Can I start slice 0 (repoint Feign + inventory + baseline build) after your review?
