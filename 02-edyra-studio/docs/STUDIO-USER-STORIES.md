# EDYRA STUDIO - Teacher scenarios and user stories

**Version:** 1.0 (draft for review) - 2026-12-04
**Authors' viewpoint:** experienced teacher + school director + senior Java/Vaadin developer + senior UI/UX designer.
**Inputs:** `poster/02-EDYRA STUDIO - Espace enseignant.html`, `poster/02-EDYRA STUDIO - Navigation.html`,
`STUDIO-SPEC-PLAN-REVIEW.md`, and the ownership decisions already taken (section 1.3).

---

## 1. Frame

### 1.1 Personas

| Persona | Profile | What matters to them |
|---|---|---|
| **Claire - subject teacher** (maths, 5 classes, 140 students) | Teaches 22 h/week, back-to-back lessons, often in a room with a poor network | Attendance in under 60 s, diary in under 2 min, marks without re-typing, never loses work |
| **Marc - main teacher ("professeur principal")** of 3e B | Same as Claire + coordinates the class team | One view of the class: marks, absences, incidents, follow-ups; prepares the class council |
| **Sofia - part-time / substitute teacher** | Covers colleagues, sees classes she does not usually teach | Gets today's cover with the right roster and the colleague's plan, only for that day |
| **Nadia - school director / school-life officer** (consumer, not user of STUDIO) | Supervises, receives referrals, publishes timetables, approves grading policies | Teachers do the daily work correctly, data is reliable, sensitive data is controlled |
| **Student / family** (consumer via VUE/SPARK) | Read published diary, homework, results | Trustworthy, timely, never sees drafts or other children's data |

### 1.2 Principles (non-negotiable, derived from the spec)

1. **One owner per record.** PILOT owns timetable, calendar, classes, students, attendance, marks, policies, messages,
   incidents, wellbeing. STUDIO owns only: lesson plans, lesson diary (cahier de texte), homework, exam definitions
   (and later: rubrics if Pilot does not own them). STUDIO links to PILOT by code/ID.
2. **Scope, not security.** Login, authentication, roles and permissions are already handled by the platform and are out of
   scope here. Stories only describe *functional scope* ("my classes", "the class I coordinate").
3. **Missing is not zero, not absent.** Unmarked attendance, not-entered mark, absent copy and exempt are all distinct.
4. **Nothing silent.** Publishing, correcting, withdrawing and exporting are explicit, traceable actions.
5. **Advisory analytics only.** No automatic sanction, diagnosis, grade or orientation.
6. **Reduce typing.** Prefill from timetable, previous session, class roster; keyboard-first; batch operations.

### 1.3 Decisions already taken (inputs to this backlog)

- STUDIO owns lesson plans, diary, homework and exams; links to Pilot by code/ID.
- Marks, policies, attendance, incidents, messages stay in Pilot (exam definition in STUDIO links to the Pilot
  assessment that carries the marks).
- Homework in release 1 is **publishing only** (no student upload or submission inbox).
- Main-teacher assignment is Pilot-owned and must be added to Pilot before main-teacher-only class scope and US-033 are implemented; STUDIO will not store it.
- The UI calls Pilot directly (Feign) for Pilot-owned data.

### 1.4 Priority method

| Tag | Meaning |
|---|---|
| **P0** | Without it a teacher cannot do the job in STUDIO; first usable release |
| **P1** | Strong daily/weekly value; second wave |
| **P2** | Needed for period close or quality; third wave |
| **P3** | Comfort, collaboration, analytics; later |
| **Later** | Explicitly deferred (offline, submissions) |

Ranking criteria: frequency (per lesson > per week > per period), legal/pedagogical obligation, data-risk if wrong,
dependency on other stories, and implementation effort (reuse of existing Pilot API scores higher).

### 1.5 Story template

Each story: **ID - title**, *As a / I want / So that*, **Priority**, **Data owner**, **Depends on**, **UX notes**,
**Acceptance criteria** (Given/When/Then), **Rules / edge cases**, **Out of scope**.

---

## 2. Scenario map by day-in-the-life (prioritized)

| Moment | Teacher scenario | Frequency | Stories | Priority |
|---|---|---|---|---|
| Arrive | Open STUDIO, see my day, spot problems | daily | US-002..004, US-010 | P0 |
| Before class | Check timetable, room, class, plan | daily | US-011, US-040 | P0 / P1 |
| Class start | Call the roll, note lates | every lesson | US-020..023 | P0 |
| During class | Report an incident, quick note | occasional | US-090 | P1 |
| After class | Fill the diary, set homework | every lesson | US-044..046, US-050 | P1 |
| Weekly | Plan the week, prepare lessons, avoid clashes | weekly | US-012, US-013, US-040..043 | P1 |
| Assessment | Plan exam, run it, mark, correct | per period (several) | US-060..067 | P2 |
| Grades | Review, explain, publish marks | per period | US-070..073 | P2 |
| Student support | Prepare an interview, refer a concern | monthly | US-091..093 | P1/P2 |
| Communication | Message class/family, invite to meeting | weekly | US-100..104 | P1 |
| Period end | Competencies, bulletins, council | per period | US-080..083, US-112, US-120..123 | P2/P3 |
| Exceptions | Absent myself, covering a colleague | occasional | US-014, US-015 | P1 |
| Always | Preferences, profile, accessibility, audit | - | US-130..151 | P0..P2 |

**Release waves**

| Wave | Theme | Content |
|---|---|---|
| **R1 - Daily core** | "My day and my class" | E0, E1 (timetable/calendar/dashboard), E2 attendance, E3 class & student read-only, basic messages |
| **R2 - Teaching records** | "Prepare, teach, assign" | E4 lesson plan + diary, E5 homework, incidents (US-090/091), absence/cover |
| **R3 - Assess** | "Exams and marks" | E6 exams, E7 gradebook |
| **R4 - Close the period** | "Competencies, bulletins, council" | E8, E11 councils, E12 reports |
| **R5 - Extend** | "Collaborate and work offline" | team sharing, analytics, offline drafts, student submissions |

---

## 3. Epic E0 - Teacher context

### US-001 - (removed)
Sign-in, authentication, security and authorization are done by the platform; no story. IDs are not renumbered.

### US-002 - Resolve who I am as a teacher  *(P0)*
*As a teacher, I want STUDIO to recognize me as a teacher in the school's records, so that my classes and timetable load automatically.*
- **Owner:** Pilot (`Teacher` <- `Staff` <- user). **Depends on:** US-001, new Pilot read API `GET teacher/me/scope`.
- **Acceptance**
  - Given my login maps to exactly one Teacher, then my scope (classes, subjects, groups, slots) loads.
  - Given my login maps to no Teacher, then I see "Your account is not linked to a teacher record" with the school-admin contact; no data is shown.
  - Given two matches, then STUDIO refuses to guess and reports a configuration error with a correlation ID.
- **Rules:** STUDIO never stores a copy of teacher/class assignment.

### US-003 - Choose the academic period/year context  *(P0)*
*As a teacher, I want a persistent selector for school year and period, so that every screen shows the right data.*
- **Owner:** Pilot (`SchoolYear`, `AcademicPeriod`). **UX:** `Select` in the header, defaulting to the current period
  by date; choice kept per session; period shown as a chip on every list.
- **Acceptance**
  - Given today is inside period T2, then T2 is preselected.
  - Given I switch to T1, then lists (attendance history, marks, diary) reload for T1 and a visible "viewing T1 (past)" banner appears; editing closed periods is blocked if Pilot says the period is locked.
  - Given dates fall between periods, then the nearest upcoming period is used and flagged.

### US-004 - Understand loading, empty and unavailable states  *(P0)*
*As a teacher, I want clear messages when something is missing or a service is down, so that I never mistake an outage for "no data".*
- **Acceptance**
  - Given Pilot times out, then the card/page shows "Data temporarily unavailable - retry" with a retry button, never an empty list.
  - Given a legitimately empty result, then a helpful empty state explains why and offers the next action.
  - Every error carries a correlation ID the teacher can copy for support.
- **UX:** reusable `StateView` component (skeleton, empty, error); no raw exception text; all texts via i18n.

---

## 4. Epic E1 - My day, timetable and calendar

### US-010 - Teacher dashboard  *(P0)*
- **Status (2026-12-04): partly delivered.** Framework (independent cards: loading / empty / error with reference + retry / "updated at") + cards **Today's lessons** (published timetable, current/next highlighted, next teaching day when empty) and **Next 7 days** (own calendar events). **Not yet, no data source:** To do (needs attendance US-020 and diary US-044), Messages (Pilot has no per-user read state: needs a Pilot extension), Alerts (needs attendance follow-up). Card items have no deep link yet (no attendance/diary/calendar routes): to add with those stories.
*As a teacher, I want one screen that shows what matters today, so that I can start the day in 10 seconds.*
- **Owner:** composes Pilot summaries (daily brief, slots, messages) + STUDIO counters (diary/homework). **Depends on:** US-011, US-020.
- **Cards (priority order):**
  1. **Today's lessons**: time, class, subject, room, status (attendance taken? diary filled?). One-click "Take attendance" / "Fill diary".
  2. **To do**: attendance not taken for past lessons, diary entries missing, marks pending, drafts unpublished.
  3. **Next 7 days**: exams, homework due, meetings, duties.
  4. **Messages**: unread count, last 3.
  5. **Alerts for human review**: repeated lateness/absence in my classes (advisory wording).
- **Acceptance**
  - Given I have 4 lessons today, then 4 rows show in time order with the current lesson highlighted.
  - Given a card's service fails, then only that card shows the error state; others still render.
  - Given no lessons today (holiday/free day), then the card says so and shows next teaching day.
  - Every card item deep-links to the exact workflow (right class, right slot, right date).
  - Cards load summary DTOs only (no full records); each shows "as of HH:MM".
- **UX:** responsive grid (`FlexLayout`), max 5 cards, KPI-free; no decorative charts.

### US-011 - Day and week timetable  *(P0)*
*As a teacher, I want to see my published timetable by day and by week, so that I know where I teach and when.*
- **Owner:** Pilot `TimeTable`/`TimeTableSlot` (published only). **Depends on:** US-002.
- **Acceptance**
  - Given a timetable is published, then I see slots with class, subject, room, start/end, week pattern (A/B) resolved for the displayed week.
  - Given the school only has a draft or newly regenerated timetable, then I see the last published one and a notice "Timetable update pending"; drafts are never shown.
  - Given a slot was changed after publication (room/teacher swap), then it is flagged "changed" with the previous value on hover.
  - Given I click a slot, then a side panel offers: take attendance, open/fill diary, open lesson plan, list homework due.
  - Print/export of my week (PDF) is available.
- **UX:** week grid with colour by subject (not by status), breaks shown, current time marker, keyboard navigation between slots, mobile = day list.
- **Rules:** read-only; edits are done by the timetable owner.

### US-012 - Calendar of events, meetings and deadlines  *(P1)*
*As a teacher, I want my meetings, councils, trips, duties and deadlines in one calendar, so that I can plan around them.*
- **Owner:** Pilot `CalendarEvent`. STUDIO shows and creates through Pilot; no STUDIO calendar store.
- **Acceptance**
  - Given events exist where I am owner/participant, then day/week/month views show them, with type filters (meeting, exam, trip, duty, deadline).
  - Given I create a personal event, then it is written to Pilot and appears immediately; participants are people, not class strings.
  - Given an exam or homework due date exists in STUDIO, then it appears as a **read-only linked item** (no duplicate event).
  - Given I cancel an event I own, then participants are notified through the Pilot message mechanism.
- **Out of scope:** external calendar sync (P3).

### US-013 - Detect scheduling conflicts  *(P1)*
*As a teacher, I want to be warned of clashes when planning an exam, meeting or trip, so that I do not double-book.*
- **Acceptance**
  - Given I pick a date/time/room for an exam, then the system checks my timetable, room availability, the class's other exams that day and class load (max assessments/day per school setting) and lists each conflict with the owner.
  - Conflicts are warnings the teacher may override with a reason, unless a hard rule (room occupied) applies.
  - Given the slot is free, then no noise: a green "no conflict found" line.

### US-014 - Cover a colleague's lesson (substitution)  *(P1)*
*As a substitute or covering teacher, I want to see the cover lesson with its class roster and the absent colleague's plan, so that I can teach and record it.*
- **Owner:** Pilot `TimetableReplacementRequest`; plan comes from STUDIO (shared). **Depends on:** US-011, US-040.
- **Acceptance**
  - Given a teacher requests cover for a lesson, then administration selects a compatible substitute and room when approving the dated request.
  - Given a replacement is approved for me, then the slot appears in my day marked "Cover for <colleague>", dated, with the room.
  - Given the colleague's plan for that slot is shared with the cover, then I can read it for that date only; otherwise "No plan shared".
  - Given I take the register and fill the diary, then they are recorded against the original slot with me as the actual teacher.
  - Access to the roster ends when the cover ends.

### US-015 - Declare my own absence or unavailability  *(P1)*
*As a teacher, I want to declare an absence (sick leave, training, trip) for date ranges, so that school life can organise cover.*
- **Owner:** Pilot (`TeacherAbsenceRequest` and shared self-service API); recurring timetable data remains in Pilot and is never copied into Studio.
- **Acceptance**
  - Given I enter a future date range, reason category, optional note and (optionally) cover work, then a pending request is created and appears in the school-life review queue.
  - Given I preview or open a request, then only affected occurrences from published Pilot timetables are listed; draft timetables are excluded.
  - Given school life approves the request, then the teacher's agenda reflects the approved absence and date-specific cover requests are created through US-014; recurring timetable slots remain unchanged.
  - Given a pending request is cancelled or rejected, then its status is visible to the teacher and it does not change the published timetable.
  - Given an absence overlaps an existing pending or approved request for the same teacher, then the duplicate is rejected with a conflict response.
- **Rules:** request note is optional and must not contain diagnoses or medical details; only a reason category is collected. Teachers may cancel pending requests; approved requests are not silently undone after cover work is created.

---

## 5. Epic E2 - Attendance (roll call)

### US-020 - Take attendance for a lesson  *(P0)*
*As a teacher, I want to call the roll from my timetable slot in under a minute, so that attendance is reliable and not a burden.*
- **Status:** Core class-roster flow uses a Pilot-owned bulk API; student photos reuse Pilot's image API, and a non-descriptive learning-support flag comes from Pilot's student record. Slot/date persistence, partial-save confirmation, mark-all-present, retry, audit time/actor, and P/A/L/E shortcuts are implemented. Enter-to-next and teaching-group roster selection remain outstanding because Pilot slots have no teaching-group link; no medical details are exposed.
- **Owner:** Pilot `StudentAttendance` (+ new bulk API). **Depends on:** US-011, roster API.
- **Statuses:** PRESENT, ABSENT, LATE, EXCUSED + **UNMARKED** (UI state only, never stored as absent).
- **UX:** list of photo + name + status segmented control; "Everyone present" shortcut; keyboard: arrows to move, P/A/L/E to set, Enter to next; sticky "Save" with counter "27/30 marked"; students with a **flag** (medical alert, accommodation).
- **Acceptance**
  - Given I open a slot, then the roster of that class/group for that date loads (students in a teaching group only if in the group).
  - Given I press "Everyone present" then change 2 students, then save, when I reopen, then 28 present, 2 as set.
  - Given 3 students are still unmarked, when I save, then the system warns "3 students not marked" and lets me save partially; unmarked rows remain unmarked in Pilot (no record), not absent.
  - Given I already saved for this slot/date, then I reopen in edit mode with a banner "Taken at 08:07 by you".
  - Given Pilot is down on save, then my selections stay on screen, a retry button appears, and nothing is lost.
  - Save is **one bulk request**, idempotent on (class, slot, date, student).
- **Rules:** attendance belongs to a slot+date, not just a day; a lesson cancelled in the timetable is shown as cancelled, no roll call.

### US-021 - Record lateness with arrival time  *(P0)*
- *As a teacher, I want to set LATE with the arrival time prefilled to now, so that lateness is precise.*
- **Status:** implemented in the class roster with a color-coded three-state mark (present/green, absent/red, late/orange), a separate excused action, and a per-student arrival-time field shown for LATE. The time defaults to now bounded by the lesson interval, is persisted in Pilot's existing `StudentAttendance.arrivalTime`, and Pilot rejects times outside the lesson.
- **Acceptance:** choosing LATE shows a time field defaulting to current time, constrained within the lesson hours; arrival after lesson end is rejected; arrival time displays next to the student.

### US-022 - Correct attendance with traceability  *(P0)*
- *As a teacher, I want to fix a mistake after saving and leave a trace, so that records stay trustworthy.*
- **Status:** implemented in Pilot and Studio. In-window edits record old/new status and arrival time, actor, timestamp, and optional reason; the class roster exposes per-student history. Edits older than the tenant's configured window are stored as pending school-life correction requests and do not alter attendance. School life can approve or reject each request; approval applies it only if the underlying attendance still matches the submitted original value, and records the reviewer and decision time.
- **Setting:** `Settings.extraSettings["attendance.correction-window-days"]`; configurable in Pilot settings from 0 to 3650 days, defaulting to 7.
- **Acceptance**
  - Given the lesson is within the correction window (school setting, default current day + 7 days), then I can change a status with an optional reason; beyond the window, a request goes to school life.
  - Every change stores who/when/old/new (Pilot audit); history is viewable per student and per lesson.
  - School life reviews late requests in a Pilot queue; approved requests update the existing Pilot attendance record and create an audit-history entry, while rejected requests retain the decision actor, time, and comment.
  - A request cannot be approved if the underlying attendance changed after it was submitted.
  - A student who attended a different lesson cannot be moved; correction is per record.

### US-023 - Attendance history and repeated patterns  *(P1)*
*As a teacher or main teacher, I want to see a student's/class's attendance trend, so that I can spot patterns and hand over to school life.*
- **Status:** implemented for classes in the signed-in teacher's active published timetable. Counts and subject links are read from Pilot's existing attendance and timetable records; the export includes period, Pilot source, and generation time. Repeated absence/late thresholds are rechecked by Pilot before a school-life follow-up is created. Pilot currently has no persisted main-teacher/class-advisor assignment, so that additional access scope remains unavailable rather than being duplicated in Studio.
- **Acceptance**
  - Given a class, I see per-student counts (absences, lates, excused) for the period and per subject, **without conflating unjustified absence, excused absence and lateness** (separate columns/colours + legend).
  - Given a threshold set by the school (Pilot `AttendanceFollowUpPolicy`) is reached, then a neutral note "Pattern worth a look" appears with a **"Refer to school life"** button (creates a Pilot follow-up/message); no sanction wording.
  - The export lists period, source and generation time.
  - Studio can request trends and create follow-ups only for classes assigned to the signed-in teacher; Pilot revalidates the approved threshold at referral time.

### US-024 - See family justification status  *(P2)*
- *As a teacher, I want to see whether an absence was justified by the family and decided by school life, so that I treat the student fairly.*
- **Owner:** Pilot (field/workflow to add). **Acceptance:** three separate indicators: teacher's constat, family justification (none/submitted), school-life decision (pending/accepted/refused). Teacher cannot edit the last two. **Blocked by** Pilot model decision (see review 4.3).

### US-025 - Early departure and partial absence  *(Later, policy-dependent)*
- Teacher marks a student leaving at HH:MM or present for part of the lesson. **Blocked** until the school approves rules and Pilot supports the fields. Never encoded in free text.

---

## 6. Epic E3 - Classes, groups and students (read-focused)

### US-030 - My classes and class sheet  *(P0 - R1 partial delivery)*
- *As a teacher, I want a list of my classes and a class sheet, so that I can reach rosters and class-level info quickly.*
- **Owner:** Pilot `SchoolClass`, `Enrollment`, `TeachingGroup`.
- **Acceptance**
  - List shows **only** classes evidenced by my published timetable, with level, headcount and subject(s); main-teacher classes and teaching groups require Pilot-owned assignments not currently exposed.
  - Delivered class-sheet tabs: Roster, Timetable and Attendance summary. Marks summary (R3), Diary, Homework and Incidents/Follow-ups (R2) remain future slices.
  - Search/filter by name, level, subject; pagination server-side.
  - Route `edyra-studio/classes`, with `edyra-studio/school-classes` as a compatibility alias.
- **Rules:** read-only; no class creation/edition in STUDIO.
- **R1 implementation:** Pilot returns a teacher-scoped projection for enrolled students in the teacher's published classes; STUDIO opens it from the roster with overview, attendance and guardian tabs. The projection omits health, finance, discipline, accommodation descriptions and other administrative student fields; attendance is limited to the teacher's published lesson slots. Subject results, teacher notes and incident reporting remain deferred to their dependent stories.
- **R1 implementation:** Pilot derives class scope from the signed-in teacher's active published timetable; roster and headcount come from Pilot's student lookup; timetable and attendance are loaded from existing Pilot APIs. Main-teacher and group scope are intentionally not copied into STUDIO and remain deferred until Pilot exposes authoritative assignments.

### US-031 - Student file (what a teacher may see)  *(P0 - R1 partial delivery)*
- *As a teacher, I want a student file with the strictly useful context, so that I can teach and prepare conversations.*
- **Acceptance**
  - Shows: photo, name, class(es), my subject results (R3), attendance in my lessons, my notes (US-093), accommodations flagged for teachers, guardians' contact.
  - Teacher file scope is teaching-relevant data only: health, finance and discipline records are not part of it.
  - Every field group shows its source ("Pilot - Attendance") and freshness.
  - A student not in my scope returns the standard "not available" state, no existence leak.
- **UX:** header with photo/name/class, tabs, quick actions (message guardian, add note, report incident).

### US-032 - Teaching groups and mixed classes  *(P1)*
- *As a teacher, I want my option/support groups (made of students from several classes) to behave like classes in all workflows.*
- **Acceptance:** roster, attendance, diary, homework and marks all accept a **group** as the audience; group membership comes from Pilot `TeachingGroup`; STUDIO never copies it.

### US-033 - Main teacher class overview  *(P1)*
- *As a main teacher, I want a consolidated view of my class (all subjects), so that I can coordinate.*
- **Owner:** Pilot (main-teacher field/API not yet present; prerequisite). **Acceptance:** only the main teacher sees: averages by subject (published only), attendance totals, open incidents/follow-ups, upcoming exams per subject (to avoid overload), teachers list with contacts.

---

## 7. Epic E4 - Prepare and record lessons (STUDIO-owned)

### US-040 - Create a lesson plan  *(P1)*
*As a teacher, I want to prepare a reusable lesson plan, so that I save time and keep quality.*
- **Owner:** STUDIO `LessonPlan`. **Depends on:** US-030.
- **Fields:** title, subject (Pilot code), level, objectives (list), duration, sequence steps (title, minutes, activity type, description), materials, differentiation/adaptations, homework idea, attached resources (document service), tags, status (DRAFT/READY/ARCHIVED), version, author.
- **UX:** form with step builder (add/reorder via drag or keyboard), live total minutes vs the slot length, autosave draft every 30 s, "Preview as students would see".
- **Acceptance**
  - Given I save with title + subject, then a DRAFT exists, private to me.
  - Given step minutes exceed the slot length, then a non-blocking warning shows.
  - Given the subject/level code is unknown in Pilot, then save is rejected with a field error.
  - Given two tabs edit the same plan, then the later save on a stale version is refused with a diff-friendly message (optimistic lock).
- **Rules:** a plan is **not** a dated lesson; it carries no class roster.

### US-041 - Reuse, duplicate and version a plan  *(P1)*
- *As a teacher, I want to duplicate last year's plan and adapt it, so that I do not start from scratch.*
- **Acceptance:** "Duplicate" creates a new plan (new ID, version 1, DRAFT, source reference kept); original untouched; archiving a plan never alters past diary entries; a plan used by a delivery cannot be deleted, only archived.

### US-042 - Link a plan to a timetable slot/date  *(P1)*
- *As a teacher, I want to attach a plan to an upcoming lesson, so that my week is prepared and the diary prefill works.*
- **Acceptance:** from the week view I pick a slot+date and attach a plan; slot cards show a "prepared" badge; unattached lessons are listed in "To prepare"; moving/cancelling the slot in the timetable flags the link as "needs review" instead of silently deleting it.

### US-043 - Share plans and resources with the teaching team  *(P3, Wave R5)*
- *As a teacher, I want to share a plan with colleagues of the same subject/level, so that we co-build and avoid duplicates.*
- **Acceptance:** visibility PRIVATE (default) / TEAM (subject+level) with VIEW or EDIT right; a shared plan edited by a colleague creates a new version with author, never overwrites silently; cover teachers get view access for their dates (US-014).

### US-044 - Record what was actually taught (diary entry)  *(P1)*
*As a teacher, I want to fill the lesson diary after class from a prefilled form, so that the record is accurate and quick.*
- **Owner:** STUDIO `LessonDelivery`. **Depends on:** US-011, US-040 (optional).
- **Fields:** slot ref + date (from Pilot), class/group, subject, planned plan ref, **content covered**, objectives reached (yes/partly/no), adaptations, resources used/shared, homework summary (link to US-050), remarks, status (DRAFT/PUBLISHED/CORRECTED/WITHDRAWN), revision.
- **UX:** opened from the dashboard/slot; prefilled with the plan's objectives and steps (editable); "Same as plan" one-click; 2-minute target; autosave.
- **Acceptance**
  - Given a slot has already occurred or is ongoing, then I can create the entry; future slots are limited to "plan" (not diary).
  - Given one entry per slot+date, a second attempt opens the existing one.
  - Given I publish, then audience = the class/group's students and authorised families (per Pilot class/family associations) and status is PUBLISHED with a timestamp.
  - Given the lesson was cancelled in the timetable, then the diary shows "cancelled" and cannot be published as delivered.

### US-045 - Correct or withdraw a published entry  *(P1)*
- **Acceptance:** editing a published entry creates a **new revision**; students see the current text with "Edited on <date>"; teachers/authorised staff can see the history of revisions; withdrawal hides it from students but keeps the audit; nothing is edited in place without trace; the owning teacher or school life can do it.

### US-046 - Browse the diary and my teaching history  *(P2)*
- *As a teacher or main teacher, I want to browse diary entries by class/subject/period, so that I can check coverage versus the programme.*
- **Acceptance:** filters class, subject, period, status; a coverage view compares planned vs delivered counts; entries missing for past lessons are highlighted ("11 lessons without diary").

---

## 8. Epic E5 - Homework and resources (STUDIO-owned, publish-only in R2)

### US-050 - Create and publish homework  *(P1)*
*As a teacher, I want to set work with instructions, due date and resources, so that students and families know what to do.*
- **Owner:** STUDIO `TeacherAssignment` (never Pilot's `Assignment`). **Depends on:** US-030.
- **Fields:** title, instructions (rich text, limited), class/group scope, subject, type (exercise/reading/project/revision), assigned date, **due date/time**, estimated duration, attachments (document service), link to diary entry or exam, status DRAFT/PUBLISHED/CLOSED/ARCHIVED.
- **Acceptance**
  - Given I publish, then it becomes visible to the class's students/families (VUE/SPARK read API) at the chosen publish time.
  - Given the due date is before today or on a non-school day, then a warning is shown.
  - Given I schedule publication for later, then it stays DRAFT-visible only to me until then.
  - Given I attach a file over the school limit/type list, then it is rejected with the limits shown.

### US-051 - Change a due date and notify  *(P1)*
- **Acceptance:** changing the due date of a published homework asks "Notify students/families?" (default yes) and records old/new date; the history is visible; notification goes through Pilot messaging.

### US-052 - Close, cancel or archive homework  *(P2)*
- **Acceptance:** CLOSED stops showing in "to do" but stays readable; CANCELLED shows clearly "cancelled" with reason; no hard delete once published.

### US-053 - Link homework to a lesson or assessment  *(P1)*
- **Acceptance:** linking from diary/exam creates a reference only; the calendar shows **one** item per homework (no duplicate event); deleting the lesson link doesn't delete the homework.

### US-054 - Workload view across subjects  *(P2)*
- *As a main teacher, I want to see the homework and assessments load per week for my class, so that I can balance the load with colleagues.*
- **Acceptance:** week heatmap by day with count and estimated minutes per subject; overload (school-set threshold) shown as a suggestion, not a block.

### US-055 - Student submissions, annotation and feedback  *(Later)*
- Inbox with received/late/missing, resubmission rules, annotations, return of feedback. **Blocked** on policy decisions (file types/limits, late rules, retention, notifications) and VUE/SPARK upload screens.

---

## 9. Epic E6 - Exams and assessments (STUDIO definition + Pilot marks)

### US-060 - Plan an assessment/exam  *(P2)*
*As a teacher, I want to define a test or exam with all its conditions, so that everyone is prepared and the marks have a home.*
- **Owner:** STUDIO `Assessment` definition **linked to** a Pilot `PedagogicalAssessment` (created on first need; Pilot holds marks, weight, policy).
- **Fields:** type (quiz/test/exam/oral/practical/project/formative), title, class/group, subject, period, date/time/room (from US-013), duration, instructions, permitted materials, maximum score/scale and weight (read from the approved Pilot grading policy), marking scheme (barème per exercise), linked resources, versions of the paper, accommodations (references to approved ones), make-up flag.
- **Acceptance**
  - Given I choose period and subject, then the applicable approved grading policy and scale are shown and cannot be changed by me.
  - Given a conflict exists (US-013), then I can proceed only with a reason or a different slot.
  - Given I publish the announcement, then it appears on the class calendar and homework/exam load views once, and notifies students/families.
  - Given I edit date after announcement, then a change notice is sent and history kept.
- **Rules:** if no approved policy exists, scheduling is allowed but marks entry is blocked until Pilot has one.

### US-061 - Accommodations and versions  *(P2)*
- **Acceptance:** accommodations (extra time, separate room, reader) are selected from the **approved list for each concerned student**, shown to the teachers/invigilators involved; different paper versions are named and assigned to groups; no health details are shown.

### US-062 - Run the exam: roster, presence and incidents  *(P2)*
- **Acceptance:** exam roster comes from Pilot; presence reuses attendance statuses with a link to the exam; incidents (cheating suspicion, disruption, illness) are created via the Pilot incident mechanism (US-090) with a link to the exam; the teacher records facts only, no verdict.

### US-063 - Absent, exempt and make-up  *(P2)*
- **Acceptance:** each student can be marked PRESENT / ABSENT (justified or not, per Pilot) / EXEMPT; absent students are queued for a make-up session which the teacher can schedule (new Assessment linked to the original); none is converted into a zero.

### US-064 - Enter marks for a whole class quickly  *(P2)*
*As a teacher, I want to type all marks from the keyboard in one screen, so that marking is fast.*
- **Owner:** Pilot results API (batch).
- **UX:** grid student x (total or per exercise), Tab/Enter navigation, decimal comma/point per locale, inline range validation (0..max), running average, sticky save; unsaved indicator; paste from spreadsheet.
- **Acceptance**
  - Given a mark above the maximum, then the cell is flagged and save is blocked for that row only; other valid rows can be saved (partial validation shown per row).
  - Given I enter per-exercise points, then the total is computed with the barème; I may override only with a reason.
  - Given I retry after a timeout, then no duplicate result is created (one result per student per assessment).
  - Given not all students have a value, then missing ones stay "not entered" and are counted in a banner.

### US-065 - Mark states that are not numbers  *(P2)*
- **Acceptance:** each cell can be: number (including **0**), NOT ENTERED, ABSENT, EXEMPT, PENDING CORRECTION, NOT APPLICABLE; states have distinct icons/labels (not colour only); averages exclude or include each state according to the grading policy and the exclusion is **explained** on hover.
- **Blocked by:** Pilot result status extension.

### US-066 - Correct a mark with reason and history  *(P2)*
- **Acceptance:** after publication, a correction needs a reason; shows old/new/who/when; students see the new mark with "corrected" marker if the school policy requires; a retry never duplicates.

### US-067 - Second marking / moderation  *(P3)*
- **Acceptance:** teacher requests a second check from a named colleague; moderator sees the copy references and marks, and can validate or propose a change; the final mark requires the owning teacher's confirmation.

---

## 10. Epic E7 - Gradebook and period results

### US-070 - Class gradebook view  *(P2)*
- *As a teacher, I want a class x assessment grid with averages, so that I can see where students stand.*
- **Acceptance:** columns = assessments (date, weight, max, state published/unpublished); rows = students; cell states per US-065; per-student average computed by Pilot per the approved policy; filters by period, subject.

### US-071 - Explain every average  *(P2)*
- *As a teacher, I want to see exactly how an average is computed, so that I can answer a parent in the meeting.*
- **Acceptance:** "How is this computed?" shows the policy name/revision, included marks with weights, excluded states with reasons, rounding rule, result; a student with no marks shows "No marks yet", never 0.

### US-072 - Preview and publish results  *(P2)*
- **Acceptance:** results stay private until I press **Publish**; before publishing I see a preview of exactly what students/families will see; a checklist flags missing marks; publishing is per assessment or per period as policy allows; publication is logged and reversible only through a correction flow; students/families never see unpublished marks.

### US-073 - Close my period entries  *(P2)*
- **Acceptance:** a period-close checklist lists unmarked assessments, unpublished results, missing diary entries (info), pending corrections; "Close my entries" locks my marks for the period (Pilot enforces); reopening needs school-life approval.

### US-074 - Distribution and trends (advisory)  *(P3)*
- **Acceptance:** histogram and class trend vs previous periods with sample size shown; labelled "indicator, not a decision"; small groups (< 5 students) are not charted to avoid identification.

---

## 11. Epic E8 - Competencies and progress

### US-080 - Use or build a rubric  *(P2)*
- **Owner:** Pilot catalogue (decision pending); STUDIO lesson-specific rubric only for teacher-authored artifacts.
- **Acceptance:** choose from the school's competency framework by subject/level; criteria, scale (e.g. Not yet / In progress / Achieved / Exceeded) and **version** are visible; a rubric with recorded results cannot be edited, only versioned.

### US-081 - Record evidence per student  *(P2)*
- **Acceptance:** for a student and competency I record level + date + evidence (note, linked assessment/homework, file reference) + feedback; "not observed" is distinct from "not achieved"; entries are timestamped and attributed.

### US-082 - See progress over time  *(P2)*
- **Acceptance:** per student and per class, a timeline by competency with period, source, rubric version and **missing observations** shown as gaps; comparisons only between compatible scales.

### US-083 - Remediation suggestions (advisory)  *(P3)*
- **Acceptance:** system proposes groups/activities for weak competencies; the teacher accepts or ignores; nothing is sent to families or recorded as a decision automatically; wording is suggestive.

---

## 12. Epic E9 - Incidents and student support

### US-090 - Report a classroom incident  *(P1)*
*As a teacher, I want to report an incident quickly with facts, so that school life can act.*
- **Owner:** Pilot `Incident` (extended with student/class/slot context; STUDIO UI only).
- **Fields:** date/time (default now), class/slot, students involved/witnesses, category (behaviour, safety, bullying concern, damage, health emergency, cheating, other), severity (info/minor/major/urgent), factual description, immediate action taken, attachments.
- **UX:** 3-step bottom sheet usable on mobile; "Urgent" shows a persistent banner "Also call school life: <number>" (STUDIO does not replace emergency procedure).
- **Acceptance**
  - Given I submit, then it is created in Pilot, assigned to school life, and I get a reference and status tracking (Open / In review / Closed).
  - Given a health emergency category, then it follows the school's confidential route.
  - Teachers cannot assign sanctions; the form has no sanction field.
  - Description must be facts: a hint text and a counter encourage objective wording.

### US-091 - Refer a concern for human review  *(P1)*
- *As a teacher, I want to hand a worrying situation (attendance, wellbeing, learning) to the right people, so that the student is supported.*
- **Owner:** Pilot `WellbeingFollowUp`.
- **Acceptance:** I choose a concern type, describe observations (not diagnoses), and the recipient role (school life, counsellor, main teacher); I see its status and acknowledgement; I can see agreed actions.

### US-092 - Prepare a student or parent interview  *(P2)*
- **Acceptance:** one screen aggregates context (marks, attendance, notes, previous actions) ; I can set goals, record agreed actions with owner and date, and book the meeting (calendar + invitation); output can be shared with attendees only.

### US-093 - Private teaching notes about a student  *(P2)*
- **Owner:** to be decided (instructional private notes vs formal follow-up). **Acceptance:** private notes visible only to me, with retention shown and a delete/correct option; anything to be shared moves to a formal follow-up (US-091); no health/sensitive categories in free notes (warning text).

---

## 13. Epic E10 - Communication

### US-100 - Send a message to a class, group or a guardian  *(P1)*
- **Owner:** Pilot `Message`, `RecipientGroup`.
- **Acceptance**
  - Recipient picker offers only my classes/groups/students and their authorised guardians (resolved server-side).
  - Given a class is chosen, then the count is shown ("32 students, 51 guardians") before sending; sending is explicit.
  - Attachments use the file service within limits.
  - Given I send, then it is archived in the class history; failed deliveries show per recipient.
  - No bulk free-text to everyone in the school: scope beyond my classes is not offered.

### US-101 - Templates for frequent messages  *(P2)*
- **Acceptance:** school-validated templates (reminder, congratulations, convocation, document request) with placeholders; the teacher can edit text before sending; templates are managed by the school, not by STUDIO.

### US-102 - Delivery and read status  *(P2)*
- **Acceptance:** per message: sent / delivered / read / failed where Pilot provides it, else "status unavailable"; a "resend to failed" action; never claims "read" if the channel can't tell.

### US-103 - Invite to a meeting  *(P2)*
- **Acceptance:** a parent meeting or class team meeting is a Pilot calendar event with participants, agenda, location/link; invitations go through messages; replies update participant status; minutes can be added afterwards (US-113).

### US-104 - Respect preferences and quiet hours  *(P2)*
- **Acceptance:** messages are scheduled outside the school's quiet hours by default; channel preferences of recipients and the school are respected; the teacher sees "will be delivered at 07:30".

---

## 14. Epic E11 - Collaboration and councils

### US-110 - Shared resource library  *(P3)*
- **Acceptance:** resources are documents in the file service with metadata (subject, level, competency); search and filters; sharing scope per US-043; usage count across plans.

### US-111 - Harmonise assessment criteria within a team  *(P3)*
- **Acceptance:** team members co-edit a shared rubric/criteria sheet (versioned) and each teacher keeps their own gradebook; no merging of marks.

### US-112 - Prepare the class council  *(P2)*
- **Owner:** Pilot data (+ main teacher). **Depends on:** US-033, E7.
- **Acceptance**
  - Main teacher opens the council for a class/period and sees, per student: published averages by subject, trend, attendance totals (separated: unjustified / excused / lateness), competency summary, follow-ups and incidents, teachers' comments.
  - Missing data (unpublished marks, no appreciation yet) is listed with who must provide it.
  - Each subject teacher can enter a short appreciation per student before the council (visible to the main teacher and participants).
  - Output is a draft proposal per student marked "**for decision by the council**"; the system proposes nothing automatically (no orientation, no sanction).

### US-113 - Record minutes and follow-up actions  *(P3)*
- **Acceptance:** decisions, owners, due dates are recorded per meeting/council; actions assigned to people appear in their "To do"; minutes are shared with the meeting participants; sensitive items are excluded from wide sharing.

---

## 15. Epic E12 - Reports and analysis

### US-120 - Produce bulletins and statements  *(P2)*
- **Acceptance:** generated **from Pilot published data** for a period; the document shows period, policy revision, generation date and data freshness; incomplete data blocks or watermarks "incomplete"; PDF export available; recipients are resolved by Pilot rules; re-generation after correction is versioned.

### US-121 - Class statistics for my subject  *(P3)*
- **Acceptance:** averages, pass rate, distribution, absent/exempt counts per assessment and period with sample size; compare with previous period of the same class.

### US-122 - Export my data  *(P3)*
- **Acceptance:** exports (CSV/PDF) are limited to my scope, carry period, filters, user and timestamp; each export is audited.

### US-123 - Teaching improvement review  *(P3)*
- **Acceptance:** shows least-mastered competencies/items, coverage vs plan, suggested follow-ups; advisory label; no ranking of colleagues or students.

---

## 16. Epic E13 - Settings and profile

### US-130 - Notification and display preferences  *(P2)*
- **Acceptance:** toggle alert types (new message, homework due soon, missing attendance, pending marks) with channel (e-mail/push/in-app where available); preferences stored per teacher; defaults sensible; school rules (mandatory notices) cannot be disabled.

### US-131 - Profile and "my assignments"  *(P1)*
- **Acceptance:** shows my name, photo, contact, languages, **classes and subjects attached to me (read-only, from Pilot)**; I can change language and photo.

---

## 17. Cross-cutting stories

### US-140 - Accessibility  *(P0)*
- WCAG 2.1 AA: full keyboard use for roll call and mark entry, visible focus, ARIA labels on status controls, colour never the only signal, 4.5:1 contrast, screen-reader announcements for save/errors, zoom to 200 %.

### US-141 - In-class responsiveness  *(P0)*
- Roll call, diary, incident and message must work on a 10" tablet and a phone; touch targets >= 44 px; one-hand layout for attendance; no horizontal scroll.

### US-142 - Localization  *(P0)*
- All texts in the existing i18n bundles (fr, en, ar incl. RTL, de, es, it as configured); dates/numbers/decimal comma by locale; time zone of the school.

### US-143 - Performance  *(P0)*
- Roster of 35 loads < 1 s p95, bulk save < 1.5 s; dashboard cards load independently; lists paginated server-side; no per-student remote calls.

### US-144 - Change history  *(P0)*
- Publish, correct, withdraw, attendance change, mark change, message and export keep a functional history (who/what/when/old/new) that the teacher can view where relevant; personal data is never written to logs.

### US-145 - Concurrency and idempotency  *(P0)*
- Optimistic locking on STUDIO records; idempotency keys on create/publish/send; conflicting edits show a clear "newer version exists" resolution dialog.

### US-146 - Draft protection  *(P1)*
- Unsaved entry guard on navigation; local temporary draft (memory, cleared at sign-out) for long forms; never persists sensitive student data on the device.

### US-150 - Offline drafts and safe sync  *(Later / R5)*
- Limited offline drafting of plans and diary entries; no offline publication of marks or attendance finalisation; sync indicator, conflict dialog, clear on sign-out; only after retention and security policy approval.

---

## 18. UX/UI design guide for the Vaadin implementation

1. **Navigation (final target):** Overview (Dashboard, Calendar/Timetable) - Teaching (Classes, Subjects, Lesson plans, Diary, Homework) - Assessment (Exams, Gradebook, Competencies) - Students (Students, Attendance, Incidents & follow-up, Messages) - Reports (Reports, Performance, Councils & meetings) - Settings (Settings, Profile). Max 2 levels; teacher quick actions (Take attendance, Fill diary) pinned in the header.
2. **Entry points are contextual:** from a timetable slot you reach attendance, diary, plan and homework for that exact class/date; avoid choosing class+date again.
3. **Patterns:** `Grid` with server paging for lists; card view for mobile; `Dialog` for short forms (< 6 fields), full page for plans, diary, mark grid; `SplitLayout` side panel for slot details.
4. **Status language:** consistent chips (Draft, Published, Corrected, Withdrawn, Closed); labels + icons, not colour alone; distinct visual for NOT ENTERED vs 0.
5. **Forms:** inline validation, field-level server errors, autosave drafts, "Saved at HH:MM" indicator, destructive actions need confirm with the consequence stated.
6. **Speed:** sensible defaults (today, current slot, class from context), recent items, keyboard shortcuts documented in a help popover.
7. **Feedback:** non-blocking `Notification` for success, persistent inline banner for errors affecting data; never swallow exceptions into empty lists.
8. **Visual style:** neutral, high-density-but-calm; reuse existing Studio UI helpers (`StudioDialogLayout`, `StudioGridColumns`, `StudioEnumTag`) to keep one style; no decorative charts.
9. **Tone of copy:** factual, non-judgemental for any student-related alert ("pattern worth a look", never "problem student").

---

## 19. Technical notes per story family (for the developer)

| Family | Data / API | Notes |
|---|---|---|
| E0-E3 | Pilot read APIs via Feign from the UI (`edyra-pilot-shared`), new `teacher/me/scope` | bounded queries, summary DTOs, server paging |
| E2 attendance | Pilot bulk save/read by (class, slot, date) | idempotent, audit via Pilot, unmarked = no record |
| E4-E5 | STUDIO entities `LessonPlan`, `LessonDelivery`, `TeacherAssignment` with tenant, author teacher code, Pilot codes (no JPA joins across services), optimistic version | read API for VUE/SPARK; attachments by document-service reference |
| E6-E7 | STUDIO `Assessment` definition + Pilot `PedagogicalAssessment`/results; Pilot extension for result status, read, correct, publish | calculations only in Pilot |
| E8 | Pilot catalogue (decision pending) | versioned rubrics |
| E9 | Pilot `Incident` (add student/class/slot owner types), `WellbeingFollowUp` | STUDIO UI only |
| E10 | Pilot `Message`, `RecipientGroup`, calendar | recipients resolved server-side |
| E12 | Pilot reports + STUDIO PDF generation helper | include provenance block |

---

## 20. Backlog order (recommended)

| Order | Stories | Why |
|---|---|---|
| 1 | US-002..004, US-140..145 | foundation, context, states, quality gates |
| 2 | US-011, US-010, US-030, US-031 | day, classes, students (no new data) |
| 3 | US-020..022 | attendance: highest frequency, Pilot-owned, one bulk API |
| 4 | US-100, US-131, US-012 | messages, profile, calendar (reuse) |
| 5 | US-023, US-090, US-091, US-014, US-015, US-032 | support and exceptions |
| 6 | US-040..042, US-044..045 | lesson plans and diary (first STUDIO tables) |
| 7 | US-050..053 | homework publish-only |
| 8 | US-060..066, US-070..073 | exams and gradebook (needs Pilot extension) |
| 9 | US-080..082, US-112, US-120 | competencies, council, bulletins |
| 10 | US-024, US-054, US-067, US-074, US-083, US-101..104, US-110, US-111, US-113, US-121..123, US-130, US-146 | enhancements |
| Later | US-025, US-055, US-150 | policy- or platform-dependent |

## 21. Definition of Ready / Done

**Ready:** owner of data identified; Pilot API exists or its extension is specified;
acceptance criteria reviewed by a teacher and a school director; UX sketch available; i18n keys listed.

**Done:** acceptance criteria demonstrated on seeded Pilot data; allow/deny/empty/error/unavailable states tested;
keyboard and screen-reader pass; fr + one other locale present; audit entries verified; no duplicate Pilot data
introduced; module builds and tests pass; unused copied code for this slice removed.

## 22. Open questions to the product owner / director

1. **Resolved (US-022):** tenant-configurable correction window (0–3650 days, default 7); late requests are reviewed by school life.
2. Maximum number of assessments per class per day/week allowed by the school?
3. Do diary entries become visible to families immediately or after a delay? Who may withdraw?
4. Is rich text allowed in instructions (and which HTML subset)?
5. Where do school-wide competency frameworks live and who maintains them?
6. Retention rules for private teaching notes and incident descriptions?
7. Cover teachers: access to the colleague's plan and roster: automatic or explicitly granted?
8. Which grading rules are final (scale, weighting, rounding, treatment of absent/exempt)?
