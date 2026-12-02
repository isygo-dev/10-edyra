# P2 — CP-SAT optimization  (priority P1 — executed 3rd, parallel with P3)

Goal: cut total time (not only solve time) and model size on realistic school instances without changing business
semantics. Every step is gated by the P0 baseline (`docs/optimization/benchmarks.md`).

## 2.1 Starting point (verified in code)

- Pipeline v2 already builds an int-indexed `CandidateIndex` (`solver/index/*`: `StartDomainCalculator`,
  `CalendarExpander`, `SelectorEvaluator`, `PrecedenceGraph`, `SymmetryDetector`, CSR arrays).
- `CpModelBuilder` (792 lines) + `ResourceModelBuilder`, `PrecedenceEmitter`, `SetupCircuitModule`,
  `SymmetryBreakingModule`, `TierObjectiveBuilder`, `HintApplier`, `SolveRunner`, `CpSatParameters`,
  `CpSatProperties` (`app.plan.cpsat.*`: `namedVariables=false`, `maxStartChoices=256`, `symmetryBreaking=true`,
  `workerCap=8`, `dtimePerSecond`, progress/incumbent intervals) and `PlanLimitsProperties`
  (`maxWorkers=8`, `maxConcurrentSolves`).
- Constraint/objective logic lives in `solver/family/*Family` (engine-neutral: validate/preprocess/estimate/check)
  and `solver/cpsat/contrib/*Contributor` (CP-SAT formulation behind an `Enforcer` HARD/RELAXABLE/SOFT/EXPLAIN).
- Historical problem (`enhancement.md`, v1 model): 38 488 bool vars, 19 903 optional intervals, Linear1 /
  ExactlyOne heavy, >1.2 M objective terms, presolve 281 s. v2 replaced the per-slot enumeration; **its real size must
  be re-measured first** (P0-3).

## 2.2 Work packages (ordered by expected gain / risk)

### P2-1 Measure v2 model composition (analysis, 1–2 days)

Using `Metrics`/`ModelStats` (P0) + a CP-SAT `model.getStats`-style dump (variables by type, constraints by proto case:
`exactly_one`, `bool_or`, `linear`, `interval`, `no_overlap`, `cumulative`, `circuit`), write
`docs/optimization/cpsat-analysis.md` with, per benchmark: candidates (task×requirement×resource), start-choice
literals, optional intervals, constraints by family, objective terms per tier, estimate vs actual. This decides which of
the items below to do first.

### P2-2 Candidate reduction in `CandidateIndexBuilder` (before any variable exists)

Drop a (task, requirement, resource) candidate when provably impossible. Each rule is a small pure function in a new
`solver/index/CandidateFilters` (ordered list, each with a counter → `Metrics.stagesMillis` side map keys
`removed_<rule>` or a new `Map<String,Long> counters` on `Metrics`):

1. selector mismatch (skills/type/attributes/exclude) — exists in `SelectorEvaluator`;
2. calendar: no working window of the resource contains `[release, deadline - duration]` for the duration
   (use `CalendarExpander` windows, prefix-minimum "next window fitting duration" array → O(1) per candidate);
3. capacity: `demand > capacity`;
4. unavailability/`ResourceAvailabilityFamily` ranges merged into the same window arrays (one pass);
5. total-load bound: resource whose total available ticks < Σ mandatory fixed durations assigned to it only → remove
   only when that makes it provably impossible (never heuristic);
6. dominated candidates only when interchangeable (`SymmetryDetector` classes: keep one per class + count).
   Rules 1–5 are exact (no solution lost). Rule 6 is gated by `app.plan.cpsat.dominance-pruning` (default off until
   benchmarked).

### P2-3 Start-domain compression (`StartDomainCalculator`)

- Intersect start domain with: release/deadline, predecessor earliest-start (CPM forward pass), successor latest-start
  (backward pass), union of resource windows, slot starts (`startSlots`). Result as a sorted `int[]` of allowed starts
  or a `Domain` of intervals; emit `Domain.fromValues` / `fromFlatIntervals`, never `[0,H]` plus linear forbidding.
- `maxStartChoices=256` (literal per allowed start): evaluate 64/128/256/512 on the benchmark; for slot-mode
  timetables the natural count is #slots per day×days (e.g. 8×5 = 40) so one literal per slot start is cheap and gives
  strong propagation — keep but **share** literals between candidates of the same task (one `startChoice[task][s]`,
  candidate presence = AND of resource choice and not an independent literal).

### P2-4 Variable and interval structure (`CpModelBuilder`, `ResourceModelBuilder`)

- One start/end/interval per **task** (not per candidate); one optional interval per (task, requirement,
  resource) candidate **only when the resource is unary or cumulative and more than one candidate exists**. When a
  requirement has exactly 1 candidate, reuse the task interval itself (no optional interval, no presence literal,
  presence = task presence). When all tasks are mandatory (`presence=true` fixed) fold constants.
- Presence literal per candidate with `ExactlyOne(requirement candidates)` (mandatory) / `AtMostOne` (optional task);
  link `candidate.presence ⇒ task.presence` as one clause per task using `addImplication` on the aggregated literal,
  not per pair.
- Use `LinearExpr` builders (`LinearExpr.newBuilder()` / `weightedSum(long[]..)`), never repeated `.add` on immutable
  expressions inside loops. Pre-size arrays from the index CSR counts; avoid boxing (`IntList`, `long[]`).
- Name variables only when `namedVariables` or `logSearch` (exists). Keep it.
- `NoOverlap` per unary resource over candidate intervals; **one global `Cumulative` per cumulative resource**; when two
  resources are always used together (`MultiResourceRequirementFamily` pairs, e.g. class + teacher group) add the
  redundant combined `NoOverlap` only if P2-1 shows it helps (benchmark-gated, `app.plan.cpsat.redundant-*`).
- Class/group "cannot attend two lessons at once" is one `NoOverlap` per class tag (already emitted by the Pilot
  factory as `no_overlap` constraints) — make sure the Core does **not** also derive an overlapping equivalent.

### P2-5 Constraint families audit (`solver/cpsat/contrib/*`)

For each contributor: necessity, redundancy, cost, alternative formulation; record in `cpsat-analysis.md`.
Specific known candidates:

- `MaxTasksPerPeriodFamily` / `MaxLoadPerPeriodFamily` / `MaxWorkedPeriodsFamily`: buckets (`BucketGrid`,
  `PeriodBuckets`) — emit one linear constraint per (resource, period) over **bucket indicator booleans** instead of
  per task×period reifications; compute `bucketOf(start)` through `StartDomainCalculator` so a start-domain that lies
  entirely in one bucket needs no literal.
- `MaxConsecutiveFamily` / `MinRestFamily`: sliding-window with `addLinearConstraint` over boolean "busy in tick
  window" literals; share the busy literals between the two.
- `PreferredWindowsFamily` (teacher preferred windows): soft; implement as **precomputed per-start cost** attached to
  the start-choice literal (`cost[task][start]`) rather than one penalty literal per (candidate, window). This is the
  main objective-term reducer.
- `SetupCircuitModule` (`AddCircuit` per resource, `maxSetupArcs`) — not used for school timetables; ensure it is only
  built when a `SetupMatrix` exists.
- Never drop a business constraint for cost. A formulation change must keep `PlanningSolutionValidator` green on all
  benchmark outputs (independent re-check exists).

### P2-6 Objective (`TierObjectiveBuilder`, `objective/*`)

- Collapse terms by variable: build a `Map<varIndex, long coeff>` per tier (accumulate duplicates, drop zeros) before
  creating the `LinearExpr`; sort by index for determinism.
- Terms that depend only on a start choice are merged into that literal's coefficient (see P2-5).
- Tier mode: AUTO (D-9) = single weighted solve when the lexicographic weights fit 2^53; otherwise sequential with
  fixing. Add `app.plan.cpsat.tier-mode` override and report the per-tier values (exists). Ensure weights are the
  minimum exact separation (`w_k = 1 + Σ_{j>k} maxPossible_j`), computed from **index bounds** (max number of candidate
  hits), not from loose caps, so coefficients stay small (helps presolve).
- Normalise weights by GCD when all coefficients of a tier share one.

### P2-7 Hints / warm start (`HintApplier`)

- `initialSolution` and the previous run's solution as hints (`model.addHint`) for re-optimisation; lock pinned
  assignments by domain fixing (`FixedAssignmentFamily`), not by hint.
- Add a cheap constructive heuristic for first feasibility in `solver/cpsat/GreedyHint` (earliest-fit by priority and
  candidate count ascending — most constrained first) only if benchmarks show first-solution time dominates.

### P2-8 Solver parameters and profiles (`CpSatParameters`)

Introduce `solverOptions.profile` with **three documented presets** (override-able by explicit options):

| Profile              | Intent                        | Parameters (starting values, to be tuned)                                                                                                                |
|----------------------|-------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------|
| `FAST_FEASIBLE`      | first valid timetable quickly | `num_workers=min(cap,8)`, `stop_after_first_solution=true`, `cp_model_probing_level=0..1`, `symmetry_level=1`, `linearization_level=0`, short `max_time` |
| `BALANCED` (default) | compromise                    | `num_workers=8`, default probing, `relative_gap_limit=0.02`, `max_time` from options                                                                     |
| `OPTIMAL_QUALITY`    | best objective in budget      | `num_workers=8`, `linearization_level=2`, `use_lns_only=false`, `relative_gap_limit=0`                                                                   |

- Presolve cost levers to evaluate on the benchmark, one at a time: `cp_model_probing_level` (0/1/2),
  `presolve_probing_deterministic_time_limit`, `symmetry_level`, `cp_model_presolve` on/off (keep on unless
  presolve > X% of budget), `max_presolve_iterations`, `use_optional_variables`,
  `search_branching` (`PORTFOLIO_SEARCH` default; compare `FIXED_SEARCH` with a task-ordered decision strategy for
  FAST_FEASIBLE), `random_seed` fixed, `num_workers` sweep 1/2/4/8 for the `maxConcurrentSolves` sizing.
- Workers: effective = `min(solverOptions.numWorkers, workerCap, limits.maxWorkers)`; `maxConcurrentSolves` default
  `cpus / workers` — validate on the target host (document in `operations/configuration.md`).
- Time budget accounting: `solverOptions.maxTimeSeconds` is the **whole-request** budget (existing `SolveContext`
  start). Presolve counts inside `max_time_in_seconds`; set
  `max_time_in_seconds = budget - elapsedBeforeSolve - reserve`
  and make `PreSolveAnalyzer` bounded by `app.plan.limits.preanalysis-ms`.
- Reject early (not at presolve) when `ModelCostEstimator` exceeds `PlanLimitsProperties` (vars/constraints/terms);
  the error must carry the numbers and the dominant family so the Pilot can tell the user which input is too large.

### P2-9 Memory and GC

- Free the `CandidateIndex` and builders before `solver.solve` (`BuiltModel` keeps only the `CpModel`); run the
  solve on a dedicated thread with large-enough heap budget: `-Xmx` documented per profile, `-XX:+UseG1GC` or
  `-XX:+UseZGC`; record `usedHeapMb` in `Metrics`.
- Avoid serialising the full result 3× (job row, log, response): see P3-3.3.5.

## 2.3 Files

- Modified: `CandidateIndexBuilder`, `StartDomainCalculator`, `CpModelBuilder`, `ResourceModelBuilder`,
  `TierObjectiveBuilder`, `HintApplier`, `CpSatParameters`, `CpSatProperties`, `SolverOptions` (`profile`),
  `ModelCostEstimator`, selected `contrib/*Contributor`.
- New: `solver/index/CandidateFilters`, optional `solver/cpsat/GreedyHint`, `docs/optimization/{cpsat-analysis,
  performance-decisions}.md`, ADR per decision (probing level, start-choice sharing, tier mode).

## 2.4 Acceptance

- Each WP reports before/after for every benchmark (total, build, presolve, search, memory, vars, constraints,
  objective terms, status, objective value).
- Target (to be confirmed by baseline, not promised): presolve of the large case ≥ 5× faster; model build ≤ 10 % of
  total; first feasible solution of the large case under the `FAST_FEASIBLE` budget.
- `PlanningSolutionValidator` passes on all outputs; objective values per tier not worse than baseline within the
  profile's gap; regressions explained in `performance-decisions.md`.
