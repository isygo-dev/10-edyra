# P3 — Reliable asynchronous execution  (priority P1 — executed 2nd, right after P0)

Goal: no job disappears, no job runs twice uncontrolled, restarts/cancellations end consistent, capacity is used
correctly. **Revised after code verification**: much of the lifecycle safety already exists; this phase fixes the
real gaps only. Decisions are final (see overview §6).

## 3.1 Verified current state

- Status enum `IEnumJobStatusCode.Types` (`02-plan-shared/.../enums`): `CREATED, ACCEPTED, VALIDATING, NORMALIZING,
  SOLVING, STOPPING, SUCCEEDED, INFEASIBLE, FAILED, CANCELLED`. (No QUEUED/TIMEOUT: timeout = `FAILED` with
  `errorCode=JOB_PROCESSING_TIMEOUT`. Keep it; do **not** add statuses.)
- `PlanJob` (`01-plan-jpa/.../model/PlanJob.java`): unique `(tenant, code)` and `(tenant, client_ref)` ✔ (idempotent
  submit through `insertCreatedIfAbsent` + `findByTenantAndClientRef`); indexes on `(status, submitted_at)`,
  `(tenant, submitted_at desc)`, `(status, dispatched_at, submitted_at)`; columns `dispatched_at`,
  `dispatch_attempts`, `started_at`, `completed_at`, `error_code`, `message`,
  `request_json/result_json/diagnostics_json`
  (`jsonb`), `@Version`. Schema is created by Hibernate (`ddl-auto: update`) → new **nullable/defaulted** columns and
  new tables are added automatically; constants go in `model/schema/Schema*ConstantName`.
- `PlanJobRepository`: every transition is a native `@Modifying` statement guarded by the expected status:
  `claimForProcessing` (CREATED→NORMALIZING, sets `started_at`), `markSolving`, `completeSolving`,
  `markFailedIfSolving`, `markInfeasibleIfSolving`, `stopIfProcessing`, `completeStopped(WithResult)`,
  `cancelIfRunning`, `releaseClaim`, `claimForDispatch` / `releaseDispatchClaim` / `markDispatched` /
  `failExhaustedDispatch`, `findExpiredProcessingJobIds` / `failExpiredProcessing`, `findExpiredStoppingJobIds` /
  `cancelExpiredStopping`, `deleteIfTerminal`. ⇒ **atomic, status-guarded transitions already in place.**
- `JobDispatchRecovery` (`@Scheduled recovery-interval-ms=30000`): 4 steps — fail stale `NORMALIZING/SOLVING`
  (`started_at < now − (maxTimeSeconds(request, default 30) + stale-job-grace-seconds=240)`), cancel stale `STOPPING`,
  fail exhausted dispatches (`max-dispatch-attempts=5`, `redispatch-grace-seconds=300`), re-dispatch `CREATED`.
- Consumer route `plan-job-camel-routes.xml` (host `80-plan-management/04-plan-service/src/main/resources/camel/`):
  `consumersCount=1&maxPollRecords=1&maxPollIntervalMs={{app.plan.kafka.max-poll-interval-ms:900000}}
  &breakOnFirstError=true&autoCommitEnable=false&allowManualCommit=true`; two `onException` blocks (poison → DLQ,
  other →
  3 exponential redeliveries → DLQ via `planJobDeadLetterProcessor`). DLQ headers exist (
  `PlanDeadLetterProducer.HEADER_*`).
- `SolverCancellationToken.onCancellation(solver::stopSearch)` is registered in `SolveRunner` (line ~260) and
  `CpSatExplainer` ✔ (cancel really stops CP-SAT). Timefold stop: verify in `TimefoldSolverEngine` (item T-1 below).
- Limits: `PlanLimitsProperties.maxTimeSeconds=3600`, `maxWorkers=8`,
  `maxConcurrentSolves=null → max(1, cpus/maxWorkers)`,
  `solveQueueTimeoutSeconds=300`.

## 3.2 Real gaps (final list)

| #  | Gap                                                                                               | Evidence                                                                 | Fix                                                                                      | Prio   |
|----|---------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------|------------------------------------------------------------------------------------------|--------|
| G1 | `maxPollIntervalMs` default **900 000 ms (15 min) < limit 3 600 s**                               | yml + route default; comment itself says "must exceed max solve + grace" | derive + validate at startup (3.3.1)                                                     | **P1** |
| G2 | `consumersCount=1`: one solve per instance although the guard allows `cpus/maxWorkers`            | route URI                                                                | `consumersCount = maxConcurrentSolves`, topic partitions ≥ that (3.3.1)                  | **P1** |
| G3 | Dead/hung worker detected only after `maxTime + 240 s` (up to ~1 h); job is *failed*, not retried | `findExpiredProcessingJobIds`                                            | lease + heartbeat + bounded retry (3.3.2)                                                | P2     |
| G4 | Result/request/diagnostics are columns of the job row; every `findById` (Feign, UI) loads them    | `PlanJob`                                                                | payload table + status endpoint (3.3.4)                                                  | **P1** |
| G5 | Stale redelivery of an old message after a re-run has no attempt marker                           | `PlanJobMessage(jobId, tenant)`                                          | add `attempt` (3.3.3)                                                                    | P2     |
| G6 | Heavy JSON over Feign/REST uncompressed                                                           | no compression keys                                                      | enable gzip (3.3.4)                                                                      | P2     |
| G7 | Dispatch sweep latency 30 s on a lost send                                                        | `recovery-interval-ms=30000`                                             | lower to 5 s + immediate re-publish on producer failure; **no outbox** (decision D-P3-1) | P3     |

Discarded after verification (do not implement): hand-off thread pool for solves, outbox table, new job statuses,
Kafka route suspend/resume. Reason: the existing sequential-consumer design is the documented backpressure mechanism
and works once G1/G2 are fixed; extra layers add risk without benefit.

## 3.3 Implementation details

### 3.3.1 Consumer sizing (G1, G2)  — config + a small startup validator

1. New `@ConfigurationProperties("app.plan.kafka")` class `PlanKafkaProperties` (package `eu.isygoit.config`):
   `maxPollIntervalMs` (nullable → derived), `consumers` (nullable → `limits.resolveMaxConcurrentSolves()`),
   `jobsTopicPartitions` (default 8).
2. Derived value (used when the property is null):
   `maxPollIntervalMs = (limits.maxTimeSeconds + staleJobGraceSeconds + solveQueueTimeoutSeconds + 120) * 1000L`
   = (3600 + 240 + 300 + 120) × 1000 = **4 260 000 ms**. Kafka broker `group.max.poll.interval` is client-side only,
   but check broker `group.max.session.timeout.ms` unaffected.
3. `PlanKafkaStartupValidator` (`@Component`, `ApplicationRunner`): if an explicit `maxPollIntervalMs` <
   `(maxTimeSeconds + staleGrace) * 1000` → fail startup with a clear message (fail fast, no silent mis-config).
4. Route XML: replace literals by placeholders `consumersCount={{app.plan.kafka.consumers}}` and
   `maxPollIntervalMs={{app.plan.kafka.max-poll-interval-ms}}`; compute both in a `PropertySource` (an
   `EnvironmentPostProcessor` or a `@Bean static` `PropertySourcesPlaceholderConfigurer` property) from
   `PlanKafkaProperties` so the XML always receives final numbers.
5. Topic creation: a `NewTopic` bean (`TopicBuilder.name(topics.plan-jobs).partitions(jobsTopicPartitions).replicas(1)`,
   replicas via property) so partitions ≥ consumers. Existing topic with fewer partitions: document
   `kafka-topics --alter --partitions 8` in `docs/operations/deployment.md`.
6. Key = job id (kept) ⇒ spreads across partitions; per-job ordering unaffected (one message per job).
7. Central config `10-edyra/09-docker/config-files/plan-service.yml`: remove the hard-coded
   `max-poll-interval-ms: 900000` default (line ~199) or set it to the derived number, add
   `app.plan.kafka.consumers`, `jobs-topic-partitions`. Memory sizing note: each concurrent solve needs its own heap —
   document `workers × memory` in `operations/configuration.md`.

### 3.3.2 Lease + heartbeat + bounded retry (G3) — implement after 3.3.1

Columns (all nullable/defaulted, added via `ddl-auto: update`) on `PlanJob`: `worker_id varchar(96)`,
`lease_until timestamptz`, `attempt int default 0 not null`. Constants in `SchemaColumnConstantName`
(`C_WORKER_ID`, `C_LEASE_UNTIL`, `C_ATTEMPT`); index `idx_plan_job_status_lease (status, lease_until)`.
Repository changes (`PlanJobRepository`, native, status-guarded like the others):

```sql
-- claimForProcessing: add
set worker_id = :workerId, lease_until = :leaseUntil, attempt = attempt + 1 ...
-- heartbeat (new)
update plan_job set lease_until = :leaseUntil where id in (:ids) and worker_id = :workerId and status in ('NORMALIZING','SOLVING','STOPPING')
-- recovery (new) replaces failExpiredProcessing for rows that have a lease:
select id from plan_job where status in ('NORMALIZING','SOLVING') and lease_until is not null and lease_until < current_timestamp
  order by lease_until limit :n for update skip locked
-- requeue (new): status -> CREATED, started_at/worker_id/lease_until -> null, message='Re-queued after worker loss', dispatched_at -> null
   guarded by attempt < :maxAttempts ; otherwise failExpiredProcessing-like -> FAILED errorCode WORKER_LOST
```

Beans:

- `WorkerIdentity` (`workerId = hostname + ':' + pid + ':' + shortUuid`, created once).
- `JobHeartbeat` (`@Scheduled(fixedDelayString="${app.plan.execution.heartbeat-ms:15000}")`): reads active job ids from
  `JobCancellationRegistry` (add `activeJobIds()`), one batched `UPDATE` extending `lease_until = now + lease`
  (`app.plan.execution.lease-seconds`, default **60**). Skips when shutting down.
- `JobProcessor.process`: pass `workerId`/lease to claim; every terminal write (`completeSolving`,
  `markFailedIfSolving`, `markInfeasibleIfSolving`, `completeStopped*`) gains `and worker_id = :workerId` so a worker
  that
  lost its lease cannot overwrite a re-run (fixes G5 on the result side). If the update returns 0 rows → log WARN
  `lost ownership of job`, drop the result.
- `JobDispatchRecovery`: new step `requeueLeaseExpiredJobs` **before** the existing `failExpiredProcessingJobs` (the
  latter remains as safety net for rows without lease, i.e. legacy). Max attempts `app.plan.execution.max-run-attempts`
  default 2. Retry only worker loss, never domain failures (`InvalidRequest`, `Infeasible`, solver errors).
- Graceful shutdown (`JobWorkerShutdown`) already releases claims; make it also null `worker_id/lease_until`.

### 3.3.3 Message attempt marker (G5)

`PlanJobMessage(Long jobId, String tenant, int attempt)` (record in `eu.isygoit.async.camel.processor`/where it lives —
grep `PlanJobMessage`); `PlanJobKafkaProducer.dispatch` fills `attempt = job.attempt` (reads current value);
consumer: `JobProcessor.process(jobId, messageAttempt)`; if `messageAttempt < current attempt` → ignore + commit.
Backwards parsing: `attempt` optional (default 0) in Jackson.

### 3.3.4 Payload split, light status endpoint, compression (G4, G6)

- New entity `PlanJobPayload` in `01-plan-jpa/.../model`: `@Id job_id` (shared PK with `PlanJob.id`, `@OneToOne` not
  mapped bidirectionally), `request_json jsonb`, `result_json jsonb`, `diagnostics_json jsonb`; table constant
  `T_PLAN_JOB_PAYLOAD`; repository `PlanJobPayloadRepository` (native upserts mirroring existing patterns:
  `insertRequest`, `updateRequest`, `completeResult`, `findResultJson`, `findRequestJson`, `findDiagnosticsJson`).
- Remove `requestJson/resultJson/diagnosticsJson` from `PlanJob` and from `PlanJobDto`? **Keep `PlanJobDto` fields**
  (UI/Feign contract) but populate them only in `GET /{id}` when `?include=request,result,diagnostics` is given;
  default `GET /{id}` returns without payload. Adjust `PlanJobMapper` accordingly. All native SQL touching
  `C_REQUEST_JSON/C_RESULT_JSON/C_DIAGNOSTICS_JSON` in `PlanJobRepository` (`insertCreatedIfAbsent`,
  `updateCreatedRequest`, `completeSolving`, `markInfeasibleIfSolving`, `completeStoppedWithResult`,
  `findCreatedRequestJson`, `findExpiredProcessingJobIds` (reads `request_json -> solverOptions ->> maxTimeSeconds`))
  are rewritten to the payload table (the maxTime query becomes a join, or denormalise `max_time_seconds int` on
  `PlanJob` at insert — **chosen: denormalise** `max_time_seconds`, simpler/faster).
- New endpoint `GET /{id}/status` → `PlanJobStatusDto {id, code, status, engine, submittedAt, startedAt, completedAt,
  errorCode, message, resultAvailable, resultStatus, objective, progress {phase, tier, solutions, objective, bound, gap,
  elapsedMs}, attempt}`. Source: `PlanJob` columns + `result_status`, `objective` (new small columns written by
  `completeSolving`) + last progress (kept in-memory per job in `JobProgressRegistry`, `ConcurrentHashMap`, filled by
  the existing `SolveListener` in `JobProcessor`; falls back to null when the job ran on another instance).
  Add to `PlanJobServiceApi` + `PlanJobController`; Pilot Feign client picks it up (P4-1).
- Compression: in `plan-service.yml` `server.compression.enabled=true`, `mime-types=application/json`,
  `min-response-size=2048`. Pilot side: `feign.compression.response.enabled=true`,
  `feign.compression.request.enabled=true`, `feign.compression.request.min-request-size=2048`.

### 3.3.5 Dispatch latency (G7)

`app.plan.execution.recovery-interval-ms` default 30000 → 5000 (cheap queries, indexed). In
`PlanJobService.submit`, if `dispatch` throws, the existing release-claim path stays; add one immediate retry
(`app.plan.execution.submit-dispatch-retries=1`). No outbox. Record as `docs/decisions/ADR-003-dispatch-no-outbox.md`.

### 3.3.5b Status event for the Pilot (decision D-P4-1)

`PlanJobEvent` record (in `02-plan-shared`, `eu.isygoit.dto.data`) + `PlanJobEventProducer` (`eu.isygoit.async.kafka`,
uses
`PlanKafkaSender`, topic `spring.kafka.topics.plan-jobs-events` =
`${PLAN_KAFKA_JOBS_EVENTS_TOPIC:isygo.plan.jobs.events}`,
`NewTopic` with 8 partitions). Called by `JobProcessor` right after each terminal write returns 1 row; exceptions are
caught and logged (never affect the job). Key = job id. Fields: `jobId, tenant, code, clientRef, status, resultStatus,
resultAvailable, errorCode, objective`. No result payload in the event.

### 3.3.6 Cancellation/timeouts

- T-1: verify Timefold stop: `TimefoldSolverEngine` must register
  `token.onCancellation(() -> solverJob.terminateEarly())`
  (Timefold `SolverJob.terminateEarly()`); add if missing.
- Hard watchdog: `SolveRunner` already honours `maxTimeSeconds` through CP-SAT `max_time_in_seconds`; add
  `app.plan.execution.hard-timeout-grace-seconds=60`: a daemon `ScheduledExecutorService` in `JobProcessor` cancels the
  token at `maxTime + grace` if the engine is still running and logs `SOLVER_OVERRUN`.
- Per-tenant fairness (optional, off by default): `app.plan.execution.max-solves-per-tenant=0` (0 = unlimited); count
  via
  `select count(*) from plan_job where tenant=? and status in ('NORMALIZING','SOLVING')`; when exceeded `JobProcessor`
  releases the claim (`releaseClaim`) and the recovery re-dispatches.

### 3.3.7 Kafka producer settings

In `plan-service.yml` producer: `acks: all`, `enable.idempotence: true`, `retries` default,
`max.in.flight.requests.per.connection: 5`,
`delivery.timeout.ms` ≥ `send-timeout-ms` (15000 existing). Logs topic stays best-effort.

### 3.3.8 Multi-tenancy in the async path

`JobProcessor.process` already loads `tenant` from `PlanJobStatusView`; keep: ignore message tenant if different from DB
(log WARN). `PlanKafkaMetrics`/new metrics carry **no tenant tag**. MDC keys `tenant`, `jobId` set in
`JobProcessor.process` (try/finally) — add if missing.

## 3.4 File list

- New: `PlanKafkaProperties`, `PlanKafkaStartupValidator`, `WorkerIdentity`, `JobHeartbeat`, `JobProgressRegistry`,
  `PlanJobPayload`, `PlanJobPayloadRepository`, `PlanJobStatusDto`, `ADR-003`.
- Modified: `PlanJob` (+ `workerId`, `leaseUntil`, `attempt`, `maxTimeSeconds`, `resultStatus`, `objective`, payload
  fields
  removed), `Schema*ConstantName`, `PlanJobRepository`, `JobProcessor`, `JobDispatchRecovery`, `JobCancellationRegistry`
  (`activeJobIds`), `JobWorkerShutdown`, `PlanJobKafkaProducer`, `PlanJobKafkaConsumerProcessor`, `PlanJobMessage`,
  `PlanJobService`, `PlanJobController`, `PlanJobServiceApi`, `PlanJobMapper`, `PlanJobDto`, `TimefoldSolverEngine` (
  T-1),
  `plan-job-camel-routes.xml`, `plan-service.yml`, `edyra-pilot-service.yml` (Feign compression).

## 3.5 Implementation order (each step compiles on its own)

1. 3.3.1 consumer sizing (config only + validator) → immediate fix of G1/G2.
2. 3.3.4 payload split + `/status` (largest change; unblocks P4-1).
3. 3.3.2 lease/heartbeat/retry (+ 3.3.3 attempt).
4. 3.3.5, 3.3.6, 3.3.7 small items.

## 3.6 Acceptance

- With defaults, a 3 600 s solve never exceeds `maxPollIntervalMs`; misconfiguration stops the app at startup.
- Instances run `min(cpus/workers)` concurrent solves.
- Worker killed mid-solve → re-queued within ≈ lease (60 s) + sweep (5 s); second loss → `FAILED/WORKER_LOST`.
- A stale worker cannot overwrite a newer result.
- `GET /{id}/status` response is ~1 KB independent of result size; `GET /{id}` no longer loads payload by default.
