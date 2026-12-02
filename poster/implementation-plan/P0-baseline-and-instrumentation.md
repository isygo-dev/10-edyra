# P0 — Baseline, reconciliation and instrumentation  (priority P0 — blocker)

Goal: know exactly what runs, make every later change measurable. **No functional/structural change** except
additive instrumentation and docs. (Analyse-PLAN P0 audit is largely done; this phase closes it.)

## 0.1 Work items

### P0-1 Build gate (owner runs Maven)

- Compile order: `01-plan-jpa → 02-plan-shared → 03-plan-starter-parent → 04-plan-starter-ui → host 04-plan-service`;
  same for Pilot. Record compile errors as a list by module; fix only compile/wiring errors (no refactor).
- Start Plan host + Pilot host with the compose in `08-plan-core/docker-compose.yml` (PostgreSQL, Kafka, Cassandra
  for `PlanLog`). Smoke: `POST /api/v1/private/plan/job/submit`, `GET /{id}`, `GET /{id}/result`.
- Output: `docs/audit/build-status.md` (what compiles, what does not, what was smoke-run).

### P0-2 Reconcile documentation with code

- `README.md` + `IMPLEMENTATION_PLAN.md` roadmap table: Phase 3 "Todo" is false (engine v2 exists). Mark each
  work package of `docs/ENGINE_V2_DESIGN.md` §10 as *written / verified / missing* by checking class presence
  (list in the doc: `CpModelBuilder`, `SymmetryBreakingModule`, `SetupCircuitModule`, `PreSolveAnalyzer`,
  `PlanningSolutionValidator`, `TimefoldSolverEngine`, all `solver/family/*Family`, `contrib/*Contributor`).
- Produce `docs/audit/inventory.md`: per component → role, deps, real usage, reuse level, limits (Analyse-PLAN §8.2).
- Produce `docs/audit/edyra-integration-flow.md`: the 12-step flow of §8.4 with the exact classes
  (`TimetablePlanGenerationService.generate/refresh` → `TimetablePlanRequestFactory.create` → `PlanJobServiceApi`
  (Feign `PlanJobFeignService`, path `/api/v1/private/plan/job`) → `PlanJobService.submit` → `JobDispatchService` →
  `PlanJobKafkaProducer` → `PlanJobKafkaConsumerProcessor` → `JobProcessor.process` → `PlanningService.solve` →
  `SolveResult` persisted in `PlanJob.resultJson` → Pilot `refresh()` → `applyResult` → `TimeTable`/`TimeTableSlot`
  drafts).
  For each arrow: transformation + failure points.

### P0-3 Stage timing (additive, in `PlanningService`)

Add a `StageTimer` (new class `eu.isygoit.service.impl.planning.StageTimer`, `AutoCloseable` per stage,
`System.nanoTime()`), recorded around each pipeline step:

| Stage key           | Where                                                 |
|---------------------|-------------------------------------------------------|
| `queue_wait`        | `PlanJob.submittedAt → startedAt` (already persisted) |
| `validate`          | `PlanningRequestValidator`                            |
| `normalize`         | `DomainNormalizer`                                    |
| `verify`            | `ProblemVerifier`                                     |
| `index`             | `CandidateIndexBuilder` (+ `ModelCostEstimator`)      |
| `presolve_analysis` | `PreSolveAnalyzer`                                    |
| `guard_wait`        | `SolveConcurrencyGuard.acquire`                       |
| `model_build`       | `CpModelBuilder.build`                                |
| `cp_presolve`       | parsed from CP-SAT log / first callback (see P0-4)    |
| `search`            | `SolveRunner` first solution → end                    |
| `extract`           | `SolutionExtractor`                                   |
| `post_validate`     | `PlanningSolutionValidator`                           |
| `persist`           | `JobProcessor` result write                           |

- **Extend the existing record** `eu.isygoit.dto.response.Metrics` (already in `SolveResult.metrics`; fields today:
  `durationMillis, buildMillis, solveMillis, timeToFirstSolutionMillis, workersUsed, ModelStats model, SearchStats
  search, List<TierValue> tiers`) with: `Map<String,Long> stagesMillis` (keys of the table above, immutable copy),
  `Long presolveMillis`, `Long usedHeapMb`, `Long objectiveTerms`. Keep a constructor with the old arity so existing
  call sites (`CpSatSolverEngine`, `TimefoldSolverEngine`, `PlanningService`, `PlanningSolutionValidator`,
  `ObjectiveAggregator`) keep compiling, then migrate them. `ModelStats` already holds
  boolVars/intVars/constraints/intervals/optionalIntervals — do not duplicate. One INFO line per job in `JobProcessor`.
- `StageTimer` is created in `PlanningService.solve`, passed to the engine through `SolveContext` (new field `timer`,
  `StageTimer.NOOP` default) so the engine records `model_build`, `search`, `extract`; `queue_wait` and `persist` are
  filled by `JobProcessor` (`submittedAt→startedAt`, own timing) before `completeSolving`.
- Micrometer: `plan.stage.duration` (Timer, tags `stage`, `engine`), `plan.model.size` (DistributionSummary, tags
  `kind=vars|constraints|intervals|terms`), `plan.jobs` gauge by status (already partly in `JobDispatchRecovery`).
  **No tenant/job-id tags** (cardinality). Tenant and job id go to MDC for logs.
- Model counts come from `CpModel` (`model.model().getVariablesCount()`, `getConstraintsCount()`) after build, and
  from `ModelCostEstimator` before build (estimate vs actual is itself a P2 metric).

### P0-4 CP-SAT presolve capture

In `SolveRunner`: set `log_search_progress=true` with a `LogCallback` (OR-Tools `solver.setLogCallback`) routed to a
bounded ring buffer; parse the lines `Starting presolve`, `Starting search at`, `#Model ...var:/constraints:` to get
presolve time and presolved model size. Store in `Metrics.presolveMillis` (+ `ModelStats` of the presolved model in
`Metrics.stagesMillis` side keys
`presolved_vars`, `presolved_constraints` if needed). Do not write the raw 1 MB log to the DB;
keep it behind `solverOptions.logSearch` (already exists) and write to `PlanLog` only on that flag.

### P0-5 Benchmark corpus (data, not tests)

- Export real requests from the Pilot: `GET /{id}/request` of jobs for a small, medium, large school and a tight case.
  Store under `08-plan-core/examples/bench/{small,medium,large,tight,availability-heavy,multi-objective}.json`
  (anonymise names; resource ids only).
- Runner: Spring profile `bench` in the Plan host with a `BenchmarkRunner` (`ApplicationRunner`) that, for each file
  and for each configuration in `bench.yml` (engine, workers, maxTimeSeconds, `app.plan.cpsat.*` overrides), runs
  `PlanningService.solve` directly (no Kafka) and appends a CSV row:
  `file,config,total_ms,<each stage_ms>,vars,constraints,intervals,terms,status,objective,bound,gap,heap_mb`.
  Output `docs/optimization/benchmarks.md` (baseline table with date and git/commit-less checksum of the input).
- Fixed seed (`randomSeed`) and `deterministic=true` runs for comparability, plus 3 wall-clock repeats.

### P0-6 Risk & finding register

`docs/audit/findings.md`: table `id, component(class#method), behaviour, cost/risk, proven|hypothesis,
proposed fix, priority P0–P3`. Seed it with the findings of the overview (§2) and `enhancement.md` §3.

## 0.2 Files

- New: `StageTimer`, `BenchmarkRunner`, `bench.yml`, `docs/audit/*`, `docs/optimization/benchmarks.md`.
- Modified: `PlanningService`, `SolveContext`, `SolveRunner`, `JobProcessor` (log line), `Metrics`, `CpSatSolverEngine`,
  `TimefoldSolverEngine`, `README.md`.

## 0.2b Order of implementation

1. `Metrics` extension + `StageTimer` + `SolveContext.timer` (compiles, no behaviour change).
2. Instrument `PlanningService` stages, then `CpSatSolverEngine`/`SolveRunner` (presolve capture P0-4).
3. Micrometer timers/summaries; one metrics INFO line in `JobProcessor`.
4. `BenchmarkRunner` + `bench.yml` + corpus export (Pilot `GET /{id}/request`).
5. Docs (`audit/*`, `benchmarks.md`); fix README roadmap.

## 0.3 Acceptance

- Both repos build; both hosts start; one job runs end-to-end through Kafka.
- Every job logs one metrics line with all stage timings; Micrometer timers visible at `/actuator/prometheus`.
- Baseline table exists for ≥3 sizes (before any optimisation), reproducible with one command.
- Docs no longer contradict the code.
