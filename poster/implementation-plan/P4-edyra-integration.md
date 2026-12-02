# P4 — EDYRA Pilot integration and evolution  (priority P1 for 4-1/4-2/4-3, P2 for the rest — executed 5th)

Goal: Pilot exploits the Core properly (light job calls, clear explanations, scenarios, re-optimisation) while all
school rules stay in the Pilot. Depends on P3 (status/payload split, status event) and P1 (extended `DiagnosticIssue`,
`summary`, `compare`).

## 4.1 Current state (verified)

Pilot `03-pilot-starter-parent` `eu.isygoit.service`:

- `TimetablePlanGenerationService` (629 l): `generate(tenant, dto)` (idempotent by `clientRef`, unique per tenant),
  `refresh(tenant, runId)` (polls Plan, applies result → drafts), `retryEssential` (re-submits a reduced "-essential"
  request on FAILED), `applyResult`, `findTimetablesForRun`.
- `TimetablePlanRequestFactory` (148 l): public compatibility facade over `PlanRequestAssembler` (218 l); generation
  policy, school-week validation, school resources, requirement tasks, and request diagnostics are separate
  collaborators.
  The request builders remain below 250 lines (`RequirementPlanBuilder`: 207, `SchoolResourceBuilder`: 158,
  `RequestDiagnostics`: 118, `SchoolWeekBuilder`: 97; `TimetableCapacityDiagnostics`: 89).
  `SchoolPlanningData` now bulk-loads class sizes, active subject/level state and labels, room equipment, and equipment
  labels into one immutable per-request snapshot, avoiding per-requirement subject/level/equipment lookups.
  `LabelCatalog` owns reusable labels, locale tagging, and translated durations. `PlanHorizonBuilder` and
  `ObjectiveBuilder` own horizon and objective creation. The factory extraction and representative mocked-input
  characterization are implemented; the focused factory/integration selection passed 22 tests (0 failures/errors).
  The frozen canonical serialized-request SHA-256 is
  `090a90c6de01fb4f4e5c9f2092b4b6cffc8c2073ab169f79c183e664ea4e8a1d`; it characterizes post-refactor output,
  not a pre-refactor baseline. The horizon tick now uses the GCD of schedule boundaries, slot/session durations,
  and teacher load limits. The remaining P4-2 gap is the absent historical/benchmark-corpus serialized comparison.
- `TimetablePlanDiagnosis` (730 l): i18n explanation of INFEASIBLE/FAILED/no-result (uses `Diagnostics`, group
  capacity).
- `TimetableGroupCapacity` (392 l) — weekly capacity pre-check; `TimetablePlanningService` (1 140 l): validation of a
  timetable, replacement requests/approval, change history, lifecycle.
- Entities: `TimeTable`, `TimeTableSlot`, `TimeTableConfiguration` (+`DaySchedule`, `Break`), `TimeTablePlanRun`
  (`clientRef`, `planJobId`, `status`, `resultStatus`, `message`, `generatedTimetableCount`, `appliedAt`),
  `TeacherPlanningProfile` (+weekly rules, working days, dated unavailability), `TeachingRequirement`, `TeachingGroup`,
  `TimetableChangeHistory`, `TimetableReplacementRequest`. Remote: `PlanJobFeignService` (Feign, `plan-service`).
- UI `04-pilot-starter-ui` `views/academic/timetable/*`: `TimeTableConfigurationView`, `TimetablePlanResultsPanel`,
  `PlanErrorMessages`, `TimetableDayTimeline`, `TeachingPlanningSection`, slot/replacement dialogs.

## 4.2 Work packages

### P4-1 Cheap, event-light job following (P1)

- Replace the polling `findById` (full payload) with `GET /{id}/status` (P3/P1-1.4). Fields needed by `refresh`:
  `status, resultStatus, errorCode, message, objective, metrics, resultAvailable`.
- Fetch the result **once**, when `status` becomes terminal and `appliedAt == null`: `GET /{id}/result` (gzip),
  then apply inside one transaction. Never re-read it for display: the UI reads drafts from `TimeTable`/`TimeTableSlot`.
- Server-driven progress to the UI: Pilot exposes `GET /timetable-plan/runs/{id}` (existing refresh endpoint) with
  `progress {phase, solutions, objective, bound, gap, elapsedMs}` taken from `status.progress` (Plan already publishes
  throttled PROGRESS logs; surface the last one in `/status`).
- **Event-driven (decision D-P4-1).** Plan side (P3 add-on): after the terminal DB commit in `JobProcessor`
  (`completeSolving`, `markFailedIfSolving`, `markInfeasibleIfSolving`, `completeStopped*`) publish
  `PlanJobEvent{jobId, tenant, code, clientRef, status, resultStatus, resultAvailable, errorCode, objective}` (JSON,
  key = job id)
  to topic `isygo.plan.jobs.events` (new property `spring.kafka.topics.plan-jobs-events`, producer =
  new `PlanJobEventProducer` reusing `PlanKafkaSender`, fire-and-forget, failures logged only; no outbox). Pilot side:
  `PlanJobEventConsumer` (Camel route or `@KafkaListener` as the Pilot already does for other topics — copy its
  pattern),
  group `edyra-pilot-plan-events`; on event: find `TimeTablePlanRun` by `(tenant, planJobId)` (index it), call
  `refresh(tenant, runId)` (status → `GET /{id}/status`, result fetched once only if `SUCCEEDED/…` usable) and
  `applyResult` in one transaction. Idempotent: `appliedAt != null` ⇒ ignore.
  Fallback poller: `@Scheduled(fixedDelay=30s)` refreshes only runs with non-terminal status older than 30 s
  (one indexed query, no per-user polling). UI reads the run row only (no Plan call from the browser path).
  Progress (phase/solutions/gap) for the UI during solving is read by the UI from the run via a cheap
  `GET /runs/{id}` that calls Plan `/status` at most once per 2 s (server-side cache of 2 s per run id).
- Run record: add `progressJson`, `startedAt`, `finishedAt`, `planMetricsJson`, `profile`, `scenarioId`; keep
  `clientRef` idempotency.

### P4-2 Request factory decomposition (P1 maintainability, no behaviour change)

Split `TimetablePlanRequestFactory` into small single-purpose collaborators in package
`eu.isygoit.service.plan.request` (each pure, input DTO/entities → IR fragment):

```
PlanHorizonBuilder          Horizon, tickSeconds (gcd of slot/break/duration minutes), timezone, meta
SchoolSlotBuilder           createSchoolSlots / splitAroundBreaks (day plans -> Slot list)
CalendarBuilder             school/teacher/room Calendar + RecurringWindow (intersect/subtract helpers -> TimeRanges util)
ResourceBuilder             teachers (profiles, skills = subject/level), rooms (capacity, equipment), classes (size)
TaskBuilder                 TeachingRequirement x SchoolClass/TeachingGroup -> Task (duration, startSlots, requirements, pairing)
EligibilityBuilder          eligibleTeachers / eligibleRooms (room capacity vs headcount, equipment, level)
ConstraintBuilder           no_overlap per class, pair constraints, teacher preferred windows, max daily load, rest rules
ObjectiveBuilder            tiers: coverage > teacher preferences > compactness > room fit
LabelCatalog                labels/language for names in diagnostics (subjectLabel, levelLabel, translated(...))
PlanRequestAssembler        orchestrates the above; the only public entry (`create(tenant, input, mode)`)
```

- Data access: **one** read-model loader `SchoolPlanningData` (a single method per aggregate with `IN (...)` queries,
  fetch joins) instead of repository calls from inside the builders (today: `subjectLabel`, `levelLabel`,
  `studentCount`, `roomEquipmentCodesByRoom` hit repositories in loops). Cache per request in a plain object, no
  JVM-wide cache.
- Mode enum `PlanMode {FULL, ESSENTIAL, REOPTIMIZE}` replacing the boolean `essential` and the `-essential` suffix
  hack; the mode is a parameter of `ConstraintBuilder`/`ObjectiveBuilder` (which families are hard/soft/omitted).

### P4-3 Pre-submit validation and user-readable errors (P1)

- Pilot-side `PlanPrecheck` runs **before** calling Plan (cheap, deterministic): weekly capacity per class/teacher/room
  (`TimetableGroupCapacity`), requirements without any eligible teacher/room, teacher availability < required hours,
  room too small, subject/level inactive, duplicated codes. Output = list of `PlanIssue(code, severity, entityKind,
  entityCode, messageKey, args, fixHint, deepLink)`; blocks submission only on ERROR.
- Then call Plan `POST /validate` (structural report) and merge its `DiagnosticIssue`s (P1-1.3.4), mapping `path`/
  `related`
  back to business entities through an index built by the factory (`taskId → (requirementId, class, subject)`,
  `resourceId → (teacher|room)`). Keep ids in the IR stable and reversible: `task = "{requirementId}:{classId}:{n}"`,
  `resource = "T{teacherId}" | "R{roomId}" | "C{classId}"`.
- `TimetablePlanDiagnosis` (730 l) refactor: input = `DiagnosticIssue`/`CoreItem`/`UnassignedTask` + the reverse index;
  output = the
  existing structured text (`first line / # facts / #> corrections`) **and** a JSON form (`PlanIssue[]`) so the UI
  renders links ("open teacher X availability") instead of parsing text. Message bundles stay
  `timetable.plan.diagnosis.*` (en/fr/ar).
- UI: `PlanErrorMessages` consumes the JSON form; keep text fallback.

### P4-4 Result application and scenarios (P1)

- `applyResult` creates one draft `TimeTable` per class (existing). Add `TimeTable.scenarioId`,
  `TimeTable.planRunId`, `TimeTable.qualityJson` (tier values, unplanned count, soft-violation counts).
- Scenario = `TimeTablePlanRun` lineage: `PlanScenarioFeignService` (Core `PlanScenario`, P1-1.5). A "variant"
  is a new run with a different `PlanMode`/profile/option set and `parentRunId`.
- Comparison view: `GET /timetable-plan/compare?left&right` → Pilot enriches Core `ScenarioComparison` with business
  names (class/subject/teacher/room) and quality metrics; UI: side-by-side grid + delta list.
- Publication: keep `IEnumTimetableStatus` flow (draft → validated → published); publication is gated by
  `TimetablePlanningService.validate` (school rules: no teacher double booking, room capacity, availabilities,
  weekly hours per subject) — **a solver-valid result is not auto-valid for the school**. Add `PublicationRecord`
  (who/when/scenario/run/diff vs previous published) → history of publications and before/after comparison.

### P4-5 Locked lessons, preserved assignments, local re-optimisation (P2)

- Entity flag `TimeTableSlot.locked` (+`lockedBy`, `lockedAt`) and `TimeTableSlot.source {SOLVER, MANUAL}`.
- Factory mode `REOPTIMIZE(runId)`: locked/published slots become `Task.pin {start, resourceIds}`
  (Core `FixedAssignmentFamily`); other slots of the selected scope (class set / teacher / day range) are free;
  warm start via `initialSolution` from the current timetable; objective adds tier "minimise moves" (penalty per
  changed assignment using `Preference` / `minimize_changes`—add this objective family in Core if missing).
- Triggers: teacher becomes unavailable (dated unavailability), room closed (`RoomAvailabilityPeriod`,
  `SchoolCalendarException`), replacement approved (`TimetableReplacementRequest`) → "Re-optimise affected scope".
- Needs Core `POST /{id}/solve-again` (P1-1.4).

### P4-6 Unplanned lessons explanation and conflict visualisation (P2)

- Core `SolveResult.unplanned[] {taskId, reasons[]}` (`UnselectedReasoner` in `solver/check`) → Pilot maps to
  "lesson X of class Y could not be placed because: no teacher available / room capacity / teacher max load".
- Store as `TimeTablePlanRun.unplannedJson`; UI list with a "fix" deep link (opens teacher profile / room availability /
  requirement). Conflict view = `TimetableConflictDto` already exists; fill from solver check + school validation.

### P4-7 Quality analysis (P3)

- `TimetableQualityService`: gaps per class/teacher, daily load balance, subject spread over the week, room utilisation
  (`RoomUtilizationService` exists), preference satisfaction rate; computed on the persisted slots (pure SQL/Java),
  exposed in `TimeTableDto.quality` and the KPI catalog (`DashboardKpiCatalog`).

### P4-8 Network and load-time reductions (P2)

- One Feign call to submit (`submit`), one to `/status`, one to `/result`. Enable Feign response compression
  (`feign.compression.response.enabled=true`) and request compression for the large submit
  (`feign.compression.request.enabled`, `min-request-size=2048`).
- Submit payload size: send ticks and ids only; labels go to `meta`/`domain` only when `solverOptions.logSearch` or
  explanation needed — keep labels in the Pilot reverse index instead (reduces JSON ~30–50 %, to be measured).
- DB: bulk-insert slots (`saveAll` with `hibernate.jdbc.batch_size=100`, `order_inserts=true`), no `findBy` in the
  `applyResult` loop (load classes/teachers/rooms into maps once). Index `time_table_slot(tenant, timetable_id)`,
  `(tenant, teacher_id, day, start)`, `(tenant, room_id, day, start)`.
- UI: `TimetablePlanResultsPanel` reads the run summary only; timetable grids are lazy by class.

## 4.3 Boundaries to keep

- Core never learns "class/teacher/subject": they are `typeId`/`role` strings chosen by the Pilot factory.
- School rules (levels, equipment, teaching hours rules, replacement workflow, publication) stay in Pilot.
- The Pilot never imports `eu.isygoit.solver.*`; it uses only `02-plan-shared` DTOs and `PlanJobServiceApi`.

## 4.4 Files

- New (Pilot): `service/plan/request/*` (above), `SchoolPlanningData`, `PlanPrecheck`, `PlanIssue`,
  `TimetableQualityService`, `PublicationRecord` entity/repo/service, `PlanScenarioFeignService`, plan-event consumer.
- Modified: `TimetablePlanGenerationService` (status/result split, scenarios, modes), `TimetablePlanDiagnosis`,
  `TimeTablePlanRun`, `TimeTable`, `TimeTableSlot`, `TimetablePlanningService` (split replacement workflow into
  `TimetableReplacementService`, history into `TimetableHistoryService`), Feign client, UI views listed in 4.1.
- Docs: `docs/applications/edyra/{integration,request-mapping,diagnosis,publication}.md`.

## 4.5 Acceptance

- Poll cost: no call returns more than a few KB while the job runs; result fetched once.
- `TimetablePlanRequestFactory` no longer exists as a god class; each builder < ~250 lines, same IR output for the
  same input (diff of serialized IR on the benchmark inputs is empty in FULL mode).
- A user sees, for any failure, which course/teacher/room/class and which correction (named, linked).
- Scenarios can be compared; published timetables keep history; locked lessons survive re-optimisation.
- No school rule is added to Core; no Core solver class is imported by Pilot.

**P4-2 status (2026-12-02):** The facade/decomposition, GCD-based horizon tick, and a post-refactor golden for one
representative mocked school input are in place. The GCD includes slot/session durations, school-day and break
boundaries, applicable teacher weekly-rule and room-availability boundaries, and teacher weekly/daily load limits.
Task durations and teacher load limits are converted from minutes into the selected horizon ticks. The canonical
serialized request is SHA-256
`090a90c6de01fb4f4e5c9f2092b4b6cffc8c2073ab169f79c183e664ea4e8a1d`. This is a frozen post-refactor
characterization, not proof of historical equivalence. The remaining gap is a pre-refactor golden or benchmark-corpus
serialized diff.
