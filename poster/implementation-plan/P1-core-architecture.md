# P1 — Core architecture and contract hardening  (priority P2 — executed 4th)

Goal: a generic, modular ISYGO Plan Core whose public contract is small, versioned, engine-neutral and free of
EDYRA semantics. Mostly moves, boundary enforcement and contract cleanup — not a rewrite.

## 1.1 Current structure (verified) and gaps

| Module                   | Content                                                                        | Gap                                                             |
|--------------------------|--------------------------------------------------------------------------------|-----------------------------------------------------------------|
| `01-plan-jpa`            | `PlanJob`, `PlanLog` (Cassandra), `AppNextCode`, `ApiPermission`, repositories | payload columns in `PlanJob` (see P3)                           |
| `02-plan-shared`         | `PlanJobServiceApi`, `dto.{request,response,data}`, enums, `ImmutableJsonMap`  | IR records good; `SolveResult` has no `metrics`/`schemaVersion` |
| `03-plan-starter-parent` | controller, services, mappers, `solver/**`, Kafka/Camel, config                | one module holds API + domain + engines + infra                 |
| `04-plan-starter-ui`     | Vaadin management UI                                                           | —                                                               |

Packages in `03-plan-starter-parent`: `solver/{spi,family,index,check,diag,cpsat,timefold,registry}`,
`service/impl/planning`, `service/impl/*` (job lifecycle), `async/{kafka,camel}`, `config`, `remote/{ims,kms,mms}`.

The target structure of Analyse-PLAN §9.3 maps onto this; **do not create new Maven modules unless a boundary
rule below cannot be enforced otherwise**.

## 1.2 Target logical layout (packages inside `03-plan-starter-parent`, enforced by ArchUnit-style rules written as

a Maven Enforcer/`jdeps` check or a simple import-lint script — not unit tests)

```
eu.isygoit.planning        PlanningService, validator, normalizer, verifier, estimator   (was service.impl.planning)
eu.isygoit.job             PlanJobService, JobProcessor, dispatch, recovery, cancellation (was service.impl.*)
eu.isygoit.engine.api      SolverEngine, SolverRegistry, EngineCapabilities, SolveContext, SolveListener,
                           SolverCancellationToken, CompiledProblem                       (was solver.*)
eu.isygoit.engine.model    family, spi, index, check, diag  — engine-neutral problem model & checks
eu.isygoit.engine.cpsat    CpSat* + contrib                                                (only place importing com.google.ortools)
eu.isygoit.engine.timefold Timefold* + contrib                                              (only place importing ai.timefold)
eu.isygoit.messaging       Kafka producers, Camel processors, DLQ
eu.isygoit.tenancy         TenantScope, tenant context propagation
eu.isygoit.observability   metrics, StageTimer, health indicators
```

Dependency rules (checked in build):

1. `planning`, `job`, controllers must not import `com.google.ortools.*` or `ai.timefold.*` (only `engine.cpsat`/
   `engine.timefold`).
2. `engine.model` and `engine.api` depend on `02-plan-shared` only.
3. `engine.cpsat` and `engine.timefold` never import each other.
4. No class in Core mentions school terms (`grep -riE "teacher|school|lesson|classroom"` on `src/main` returns only
   Javadoc examples today — keep it at zero outside `docs/` and `examples/`).
   Moving packages is IDE-assisted rename; update Spring `@ComponentScan`/Camel XML bean refs
   (`plan-job-camel-routes.xml`) accordingly.

## 1.3 Contract work (module `02-plan-shared`)

1. **Versioned IR**: `PlanningMeta.version = "2.0"` stays the single accepted schema; add
   `SolveResult.schemaVersion` (`SolveResult` today = `status, solution, relaxations, diagnostics, metrics`; `metrics`
   is
   already there, extended in P0). Document breaking policy in
   `docs/architecture/overview.md`.
2. **Generic names**: keep `Task`, `Resource`, `Constraint`, `Objective`, `Calendar`, `Slot`, `Horizon`. Map the
   conceptual model of Analyse-PLAN §18 explicitly in `data-model.md`: Planning = `PlanningRequest`; Activity = `Task`;
   Assignment = `Assignment`/`ResourceAssignment` (result); Scenario = see 1.5; Solution = `SolveResult`.
3. **Typed constraint params** (`dto.request.params.*Params`, strict Jackson) stay the only way to pass constraint
   options; `Map<String,Object>` is only the wire form. Add a `ConstraintCatalog` endpoint payload (exists as
   `GET /capabilities`) enriched with each family's param schema (JSON-schema generated from the records through
   `jackson-module-jsonSchema` or a hand-written `describe()` on `ConstraintFamily`) so a client can discover them.
4. **Error model** (explicit errors, Analyse-PLAN §8.2 item 20; decision D-ERR-1: **extend, do not add a record**):
   `DiagnosticIssue(code, severity, path, message)` becomes
   `DiagnosticIssue(code, severity, path, message, messageKey, List<String> args, hintKey, List<EntityRef> related)`
   with `EntityRef(kind, id)`; keep the 4-arg constructor delegating with nulls so existing producers
   (`ProblemVerifier`, `PlanningRequestValidator`, `ValidationReportDto.Issue` mapping) compile; migrate them one by
   one to fill `messageKey/args/hintKey/related`. `CoreItem(kind, id, reasonCode, message)` gets `List<String> args`.
   `UnassignedTask(taskId, reasonCode, reason, suggestion, forgonePrize)` is already the unplanned-task reason carrier
   (fill `related` there too via an added `List<EntityRef> related`). Used by validation reports, `InfeasibleException`
   diagnostics (`CoreItems`, `GroupCapacity`), and job `errorCode/message`. Codes are an enum-like registry (
   `ErrorCodes`), documented in `docs/operations/troubleshooting.md`.
   Messages are produced as **key + args** in Core (so the Pilot can render them in the user's language and name
   the entities by their business codes) with an English fallback string. Existing i18n mechanism (`LocaleService`,
   bundles) is reused.
5. **Infeasibility explanation**: keep `PreSolveAnalyzer` (exact structural causes, `GroupCapacity`) +
   assumption-based core; extend `CoreItems` to carry `related` refs (task ids, resource ids, constraint ids) so the
   Pilot can map them back to course/teacher/room/class (P4-4).
6. **Capabilities**: `EngineCapabilities` (features + per-type support) is already exposed; make validation of an
   unsupported feature a hard `ENGINE_UNSUPPORTED_FEATURE` error with the path (already stated in D-10/Timefold subset).

## 1.4 API (controller `PlanJobController`, base `/api/v1/private/plan/job`)

Keep existing endpoints (submit, `{id}`, `/request`, `/result`, `/result/export`, `/logs`, `/stop`, `/cancel`,
`/validate`, `/capabilities`, `/dashboard`). Changes:

- Add `GET /{id}/status` (lightweight: status, progress, timings, error code/message, `resultAvailable`, `objective`)
  — see P3-3.3.5 and P4-1.
- Add `GET /{id}/summary` (result without per-assignment list: counts, unplanned tasks with reasons, tier values,
  metrics) for UI lists.
- Add `POST /{id}/solve-again` (`{profile, maxTimeSeconds, seedFrom: jobId, lockedAssignments?}`) creating a new job
  from a stored request with warm start from a previous result (needed by P4 re-optimisation).
- `result` pagination/streaming: `GET /{id}/result?fields=assignments&page&size` or NDJSON streaming for large
  results; default stays full JSON with gzip.
- OpenAPI doc (`OpenApiConfiguration`) updated; DTO naming consistent (`*Dto` for data, records for IR).

## 1.5 Scenario management (generic)

- Define scenario = **a named lineage of jobs over one logical problem**: new entity `PlanScenario(id, tenant, code,
  name, baseRequestHash, parentScenarioId, createdAt)`, `PlanJob.scenarioId` (nullable). A scenario groups the request
  variants and their results; `compare(jobA, jobB)` returns `ScenarioComparison` (assignments added/removed/moved,
  per-tier objective delta, unplanned delta, constraint violations delta) computed on `Assignment` keys
  (`taskId`, `resourceIds`, `startTick`).
- Only the *mechanism* lives in Core; what a scenario means for a school (variant of the timetable) is the Pilot's
  `TimeTable`/`TimeTablePlanRun` (see P4-2).
- Endpoint: `GET /compare?left={jobId}&right={jobId}`.

## 1.6 Cross-cutting cleanups

- Remove dead code after package move (old handler SPI `ConstraintHandler/ObjectiveHandler/…` per D-15 — verify none
  left),
  `remote/{ims,kms,mms}` clients unused by Plan (verify usage; keep only what Plan really calls: IMS for auth/tenant,
  KMS/MMS only if mail/key features are used).
- Caching: `CacheConfig` + `@Cacheable` in `MaxConsecutiveContributor`/`CpModelContext` — verify these are
  per-request caches, not cross-tenant JVM caches; any cross-request cache key must include the tenant.
- Multi-tenancy review (checklist): REST (tenant from token), `PlanJobService` (`TenantScope.requireTenant`),
  repository queries all filter `tenant`, Kafka message tenant re-validated (P3), Cassandra `PlanLogKey` includes the
  tenant, caches keyed by tenant, metrics free of tenant tags, logs carry MDC tenant.
- Configuration: group under `app.plan.{limits,execution,cpsat,timefold}`; each property documented in
  `docs/operations/configuration.md` with default and effect (the properties classes already carry Javadoc —
  generate the table from `spring-boot-configuration-processor` metadata).

## 1.7 Files

- Package moves per 1.2 are **optional and last** (decision D-PK-1: no performance value); the import-lint rules are
  applied first and are mandatory. Modified: controller, DTOs (`DiagnosticIssue`, `CoreItem`, `UnassignedTask`),
  exception handlers.
- New: `EntityRef`, `ErrorCodes`, `PlanScenario` (+repo/service/controller), `ScenarioComparison`,
  `docs/architecture/{overview,core-architecture,engine-architecture,data-model,multi-tenancy}.md`,
  `docs/decisions/ADR-001-package-layout.md`, `ADR-002-error-model.md`.

## 1.8 Acceptance

- Import-rule checks pass (no solver imports outside engine packages; no school terms in Core).
- One error model on all failure paths; every issue has code, JSON-pointer path, message key and hint.
- Compare and status endpoints documented in OpenAPI; Pilot can consume them (P4).
- Architecture docs match the code (no proposal described as existing).
