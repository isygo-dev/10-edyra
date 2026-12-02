# ISYGO Plan + EDYRA Pilot — Implementation Plan (overview)

Source: `Analyse-PLAN.md` v2.0. Scope: **ISYGO Plan Core** and **EDYRA Pilot** only (phases P0–P5).
P6–P9 (Workforce, Dispatch, APS, Maintenance) are out of scope. Tests and data migration are out of scope
(the products are not in production; schema is recreated/evolved freely).

## 1. Repositories (verified on disk)

| Part                 | Path                                                                                                                        |
|----------------------|-----------------------------------------------------------------------------------------------------------------------------|
| Plan modules         | `02-wams-core/08-plan-core/{01-plan-jpa, 02-plan-shared, 03-plan-starter-parent, 04-plan-starter-ui}`                       |
| Plan host            | `02-wams-core/10-starter-test/80-plan-management/04-plan-service` (port 40417; UI 60607)                                    |
| Pilot modules        | `10-edyra/03-edyra-pilot/{01-pilot-jpa, 02-pilot-shared, 03-pilot-starter-parent, 04-pilot-starter-ui}`                     |
| Pilot host           | `10-edyra/10-starter-test/03-edyra-pilot/{01-pilot-service, 02-pilot-ui}`                                                   |
| Existing design docs | `08-plan-core/{README.md, IMPLEMENTATION_PLAN.md, enhancement.md, docs/ENGINE_V2_DESIGN.md, docs/ENGINE_V2_WAVE2_BRIEF.md}` |

## 2. Key findings from the audit (they drive the priorities)

1. **Engine v2 is already written in code** (`solver/{spi,family,index,check,diag,cpsat,timefold,registry}`,
   `PlanningService` pipeline: validate → normalize → verify → index → pre-solve analysis → guard → engine → solution
   validator) although `README.md` still says "Phase 3 – Todo" and states **"nothing compiled yet"**.
   → First blocker: nothing is proven to build/run. Docs and reality must be reconciled (P0).
2. **Core is clean of EDYRA rules**: the only school words in Core are Javadoc examples. The boundary
   Core ⇄ Pilot is the `PlanningRequest` IR (`eu.isygoit.dto.request`) and `SolveResult`. Keep it that way.
3. **Solver runs on the Kafka consumer thread**: `PlanJobKafkaConsumerProcessor.process` → `JobProcessor.process`
   blocks for the whole solve. A solve longer than `max.poll.interval.ms` triggers a consumer rebalance and a
   duplicate delivery. The local-mode executor (`planJobExecutorPool`, core 2 / max 8 / queue 100) is separate and fine.
   `SolveConcurrencyGuard` (semaphore, `maxConcurrentSolves = max(1, cpus / maxWorkers)`) limits CPU but not the thread
   issue.
4. **Observed CP-SAT cost** (`enhancement.md`): 39 004 vars / 71 431 constraints / 20 419 intervals /
   19 903 optional intervals / 38 488 bools / >1.2 M objective terms, ~281 s presolve. Must be re-measured on the v2
   builder.
5. **Pilot polls with a heavy call**: `TimetablePlanGenerationService.refresh` calls `PlanJobServiceApi.findById`,
   which returns the full `PlanJobDto` (request + result, "over a megabyte for a school") at every poll.
6. **Pilot request factory is a god class**: `TimetablePlanRequestFactory` 1 358 lines, `TimetablePlanningService`
   1 140 lines, `TimetablePlanDiagnosis` 730 lines, `TimetablePlanGenerationService` 629 lines.
7. **Observability is thin**: Micrometer only in `PlanKafkaMetrics`, `JobDispatchRecovery`, `JobProcessor`,
   `SlotOptionsBuilder`.
   No per-stage timing of the pipeline; no Redis in Plan (only `CacheConfig`).

## 3. Priority scale (from Analyse-PLAN §26)

P0 blocker/critical · P1 major architecture/perf/reliability · P2 maintainability/reuse · P3 complementary.

## 4. Phase files, priorities and order

| Order | File                                 | Phase | Priority  | Depends on    | Result                                                           |
|-------|--------------------------------------|-------|-----------|---------------|------------------------------------------------------------------|
| 1     | `P0-baseline-and-instrumentation.md` | P0    | **P0**    | —             | Builds, docs true, stage metrics, benchmark corpus + baseline    |
| 2     | `P3-reliable-async-execution.md`     | P3    | **P1**    | P0            | Solve off the Kafka thread, idempotent, recoverable, cancellable |
| 3     | `P2-cpsat-optimization.md`           | P2    | **P1**    | P0 (baseline) | Smaller models, shorter presolve, tuned profiles                 |
| 4     | `P1-core-architecture.md`            | P1    | **P2**    | P0            | Clean Core contract, module/package cleanup, error model         |
| 5     | `P4-edyra-integration.md`            | P4    | **P1/P2** | P1, P3        | Light job API, factory split, scenarios, diagnosis, UI           |
| 6     | `P5-engine-selection.md`             | P5    | **P3**    | P2, P1        | Explicit engine choice, benchmarks decide Timefold/Routing       |

Rationale for the order (differs from the document order P0→P5 on purpose):

- P3 before P2/P1: the consumer-thread blocking and lack of recovery are *correctness* risks, cheap to fix, and
  every later benchmark/UI change is run through the async path.
- P2 right after P3: performance is the stated major objective, and needs the P0 baseline only.
- P1 (module refactor) is deliberately *after* the two fixes that touch behaviour, to avoid refactoring code that is
  about to change; it is mostly renames/moves and contract hardening.
- P4 needs the new Core contracts (P1) and the new job API (P3).
- P5 is benchmark driven; do not decide on Timefold/Routing before P2 numbers exist.

Parallelisation: after P0, **P3** (Plan, job/messaging packages) and **P2** (Plan, `solver/**`) touch disjoint
packages and may run in parallel. P4 Pilot-side refactors (factory split, DTO) can start in parallel with P2.

## 6. Final decisions (taken, no more open questions)

| ID       | Decision                                                                                                                                                                                                                                                                                                                                                            | Reason                                                                              |
|----------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------|
| D-P3-1   | **No outbox table.** Keep `claimForDispatch` recovery sweep, interval 30 s → 5 s                                                                                                                                                                                                                                                                                    | Existing dispatch claims already give at-least-once; fewer moving parts             |
| D-P3-2   | **No hand-off thread pool.** Keep sequential Kafka consumers; fix `maxPollIntervalMs` (derived 4 260 000 ms) and `consumersCount = maxConcurrentSolves`                                                                                                                                                                                                             | Existing documented design; backpressure for free                                   |
| D-P3-3   | No new job statuses (timeout = `FAILED/JOB_PROCESSING_TIMEOUT`, worker loss = `FAILED/WORKER_LOST`)                                                                                                                                                                                                                                                                 | Enum used by Pilot/UI; avoids contract churn                                        |
| D-P4-1   | **Performance rule applied: event-driven.** Plan publishes a tiny status event on topic `isygo.plan.jobs.events` (best-effort, after the terminal DB commit, no outbox on the hot path); Pilot consumes it and applies the result immediately. Fallback: Pilot polls `GET /{id}/status` every 30 s only for runs still non-terminal (covers a lost event / restart) | Zero polling load, instant apply, no browser dependency; fallback keeps correctness |
| D-PERF-1 | Whenever two options are equal functionally, the lower-latency / lower-load one wins (user rule: "better decision for better performance"): no outbox (extra DB write per job), no hand-off pool (extra queue), payload table (smaller hot rows), gzip, batched inserts, denormalised `max_time_seconds`                                                            | Performance is the primary objective                                                |
| D-DB-1   | New tables/columns allowed; Hibernate `ddl-auto: update` creates them (nullable/defaulted columns only)                                                                                                                                                                                                                                                             | Both configs use `update`; no production data                                       |
| D-PK-1   | Package renames of P1 are **deferred to the end of P1 and limited to** `service.impl.planning → planning`, `solver.* → engine.*`; if IDE refactor is not wanted, keep packages and only add the import-lint rules                                                                                                                                                   | Rename is mechanical, low value vs risk                                             |
| D-ERR-1  | No new `PlanError` record: **extend `DiagnosticIssue`** (`code, severity, path, message` → + `messageKey, args, hint, related`) and `CoreItem`                                                                                                                                                                                                                      | Records already used across Core/Pilot                                              |
| D-MET-1  | No new `SolveMetrics`: **extend `Metrics`** (`stagesMillis`, `presolveMillis`, `usedHeapMb`, `objectiveTerms`)                                                                                                                                                                                                                                                      | `SolveResult.metrics`, `ModelStats`, `SearchStats` already exist                    |
| D-ENG-1  | Routing engine: design only. Timefold kept, feature-flagged, decision by benchmark ADR                                                                                                                                                                                                                                                                              | EDYRA does not need routing                                                         |

## 7. Code facts verified (supersede earlier assumptions in the phase files)

- `Metrics(durationMillis, buildMillis, solveMillis, timeToFirstSolutionMillis, workersUsed, ModelStats model,
  SearchStats search, List<TierValue> tiers)`; `ModelStats(tasks, resources, candidates, boolVars, intVars, constraints,
  intervals, optionalIntervals, circuitArcs, softLiterals, relaxLiterals)`; `SearchStats(branches, conflicts,
  solutionsFound, objective, bestBound, gap, tiersSolved)`;
  `SolveResult(status, solution, relaxations, diagnostics, metrics)`.
- `UnassignedTask(taskId, reasonCode, reason, suggestion, forgonePrize)` already carries unplanned-task reasons.
- `DiagnosticIssue(code, severity, path, message)`, `CoreItem(kind, id, reasonCode, message)`,
  `Diagnostics(message, infeasibilityCore, core, warnings, details)`.
- Job statuses:
  `CREATED, ACCEPTED, VALIDATING, NORMALIZING, SOLVING, STOPPING, SUCCEEDED, INFEASIBLE, FAILED, CANCELLED`.
- Schema by Hibernate `ddl-auto: update` in both `plan-service.yml` and `edyra-pilot-service.yml`
  (`10-edyra/09-docker/config-files/`); Pilot Flyway block exists but `enabled: false` → no SQL scripts needed.
- Camel route file lives in the **host**:
  `02-wams-core/10-starter-test/80-plan-management/04-plan-service/src/main/resources/camel/plan-job-camel-routes.xml`.
- No Redis and no `@Cacheable` in Plan; `CacheConfig` is an empty Caffeine manager (30 min, 100 entries) → no
  tenant-leak risk today.
- `remote/{ims,kms,mms}` are used by `PlanJobService` (KMS next-code via `@InjectCodeGenKms`) and mail/chat senders:
  keep; do not remove in P1.
- Limits in `PlanLimitsProperties`: tasks 5 000, resources 1 000, slots 2 000, variables 2 M, horizonTicks 2 M,
  candidates 500 k, intervals 1 M, constraints 20 000, constraint instances 2 M, request bytes 5 MB,
  `maxTimeSeconds` 3 600, `maxWorkers` 8.

## 5. Cross-phase technical rules

- Keep Core free of EDYRA semantics; Pilot owns subject/teacher/room/class → `Task`/`Resource`/`Constraint` mapping.
- All contract changes are breaking-allowed (no production), but every change updates the shared module
  `02-plan-shared` once, then both sides.
- Tenant scoping: every new repository method, Kafka message, cache key, and metric tag-free log line carries
  the tenant (use `TenantScope.requireTenant`; never add tenant as a high-cardinality metric tag).
- Every phase ends with: docs updated (`README.md`, `docs/`), config keys documented, phase report
  (changes, decisions, before/after numbers).
- Build/run commands are executed by the owner (Maven is run by the user, not by the agent).
