# EDYRA timetable planning results

## Compare planning runs

`GET /api/v1/private/timetable/plan/compare?leftRunId={id}&rightRunId={id}` compares two
tenant-owned timetable planning runs. The response includes Core's assignment additions,
removals and moves, objective-tier deltas, task and resource display labels, and persisted
quality summaries for each side. Both Pilot runs must reference submitted Plan jobs, and
the corresponding Plan request payloads must still be available to resolve labels.

## Publication history

`GET /api/v1/private/timetable/{id}/publication-history` returns publication records for the
timetable's school class and school year, newest first. A record is created in the same
transaction as a successful `DRAFT` to `ACTIVE` transition, after Pilot validation succeeds.
Each record contains the publisher, timestamp, Plan run and scenario lineage, a schedule
snapshot, and a diff against the previous publication for that class and school year.

The first publication has no predecessor, so every scheduled assignment is represented as
an addition. Later diffs identify additions, removals, and changed assignments using the
teaching-requirement (or subject) identity and occurrence within the schedule.

## Local re-optimization

`POST /api/v1/private/timetable/{id}/plan/reoptimize` creates a new run from the successful
Plan job linked to the selected timetable. The selected class is re-optimized; assignments
for the other class timetables from that source run are locked, as are slots marked `locked`
in the selected timetable. The source timetable and any published version remain unchanged;
the new run creates a fresh set of draft timetables and records `parentRunId`.

The optional request fields are `profile`, `maxTimeSeconds` (10–3600), and `clientRef`.
`clientRef` is stable across retries for idempotent submission. Solver-generated slots expose
their Core `planTaskId`, source, and lock metadata. In a draft slot editor, enable **Keep this
slot fixed during re-optimization** to preserve its time and assigned teacher/room. Newly
created manual slots do not have a Core task id and therefore cannot be pinned to a solver task.
