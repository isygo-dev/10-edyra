# P5 — Engine abstraction and selection  (priority P3 — executed last)

Goal: explicit, capability-driven engine choice backed by benchmarks. CP-SAT stays the reference; Timefold kept as a
documented subset until benchmarks say otherwise; Routing is added only when a routing use case exists.
(Scope note: Plan + EDYRA only; EDYRA needs no routing. Routing adapter is designed as an extension point, **not
implemented now**.)

## 5.1 Current state (verified)

- `SolverEngine` SPI (`name()`, `capabilities()`, `solve(CompiledProblem, SolveContext)`), `SolverRegistry`,
  `EngineCapabilities(engineId, features, constraints→EnforcementSupport, objectives, provesOptimality)`.
- Engines: `cp_sat` (`CpSatSolverEngine`, full v2) and `timefold` (`TimefoldSolverEngine`, subset: requires slot mode,
  non-overlapping slots; unsupported features rejected at validation — decision D-10). Selected by
  `solverOptions.engine` (aliases `cp-sat`, `cpsat` normalised), default `cp_sat`; stored in `PlanJob.engine`.
- Contributors per engine through registries (`CpSatContributorRegistry`, `TimefoldContributorRegistry`).

## 5.2 Work packages

### P5-1 Selection policy (`EngineSelector`)

New `eu.isygoit.planning.EngineSelector` used when `solverOptions.engine` is `AUTO` (new accepted value) or absent:

1. Filter engines by `capabilities` ⊇ features/constraint types/objective types of the problem (`FeatureScanner` already
   computes the required features).
2. Prefer by problem class (ordered rules, all configurable in `app.plan.engine.rules`):
    - needs lexicographic tiers / proof of infeasibility / relaxation core / cumulative / setup circuit → `cp_sat`;
    - pure slot-assignment, soft-heavy, huge but loose, with `startSlots` on all tasks → candidate for `timefold` **only
      if benchmarks (5.2-P5-3) showed it better** for that size band;
    - routing features (`vehicles`, `depots`, travel matrices) → `routing` (future).
3. Size guard: when `ModelCostEstimator` exceeds the CP-SAT limit and Timefold supports the problem → suggest
   `timefold` in the validation warning rather than failing silently.
   The selected engine and the reason are returned in `SolveResult.engine` + `engineSelectionReason` and logged.
   Explicit `solverOptions.engine` always wins; incompatible → `ENGINE_UNSUPPORTED_FEATURE` with the missing features.

### P5-2 Result normalisation

- Engine-neutral `SolveResult` (statuses: `OPTIMAL, FEASIBLE, STOPPED_FEASIBLE, INFEASIBLE, UNKNOWN, ...`,
  `provesOptimality` flag from capabilities). Timefold results must populate: assignments (ticks + instants), per-tier
  objective values (re-evaluated by `PlanningSolutionValidator`/`ObjectiveEvaluator`, never trusted from the engine),
  `unplanned`, `metrics`.
- `PlanningSolutionValidator` is engine-independent and mandatory for **every** engine output.

### P5-3 Benchmark Timefold vs CP-SAT (decision input)

Using the P0 harness: same benchmark requests (those that fit the Timefold subset: slot mode), configs
`engine ∈ {cp_sat/BALANCED, cp_sat/FAST_FEASIBLE, timefold}`, equal wall budget. Record: time to first feasible, final
objective per tier, hard-violation count, memory, build time, constraint expressiveness gaps. Write
`docs/optimization/benchmarks.md#engines` and `ADR-004-timefold-keep-or-drop.md`:

- keep Timefold if it wins on a documented size/shape band (then encode that band in `EngineSelector` rules);
- otherwise keep it feature-flagged (`app.plan.engines.timefold.enabled=false`), do not delete without the ADR.

### P5-4 Routing adapter extension point (design only)

- Document in `docs/architecture/engine-architecture.md` how a `routing` engine plugs in: new `engine.routing`
  package, implements `SolverEngine`, declares `Feature.ROUTING`, consumes a `CompiledProblem` extended with a
  `TravelMatrix` (new optional IR field `travel: {matrixRef | coordinates, mode}`), maps vehicles → `Resource` with a
  `depot`, stops → `Task` with `location`. No code in this phase; the IR extension is added when a consumer exists.

### P5-5 Engine plug-in hygiene

- Each engine module registers via `@Bean SolverEngine` + `@ConditionalOnProperty(app.plan.engines.<id>.enabled)`;
  `SolverRegistry` builds the map from `List<SolverEngine>` (no manual wiring).
- `GET /capabilities` lists engines with `features`, `constraints`, `objectives`, `enabled`, `defaultFor`.
- Engine-specific parameters live under `solverOptions.engineOptions` (free map validated by the engine) so the
  shared IR stays engine-neutral; CP-SAT profile (P2-8) is the first user of it.

## 5.3 Files

- New: `EngineSelector`, `EngineSelectionReason`, `ADR-004`, docs updates.
- Modified: `SolverRegistry`, `PlanningService` (select before compile), `SolverOptions` (`engine=AUTO`,
  `engineOptions`), `SolveResult` (+`engine`, `engineSelectionReason`), `TimefoldSolverEngine` (normalised output),
  `PlanningEngineConfiguration`, capabilities DTO.

## 5.4 Acceptance

- Engine chosen explicitly (request) or by documented rules; reason visible in the result.
- All engine outputs pass the same independent validator and share one result shape.
- Benchmark table + ADR justify keeping/limiting Timefold.
- EDYRA runs unchanged on `cp_sat` default; no Pilot dependency on engine internals.
