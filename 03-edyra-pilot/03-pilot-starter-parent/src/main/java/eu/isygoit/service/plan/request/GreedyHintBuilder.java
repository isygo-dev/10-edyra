package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.InitialAssignment;
import eu.isygoit.dto.request.InitialSolution;
import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.Slot;
import eu.isygoit.dto.request.Task;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Fast constructive heuristic that proposes a (probably almost feasible) timetable as an UNLOCKED initial solution.
 * <p>
 * CP-SAT uses it only as a hint ({@code repair_hint}); it repairs or ignores whatever is wrong, so nothing here can make a
 * request infeasible. Its value is on large requests, where the solver otherwise spends the whole budget without a first
 * incumbent: a hint that satisfies most no-overlap rules gives the search a starting point and a fallback quality.
 * <p>
 * Greedy rules: most constrained lessons first (fewest teacher/room/slot options); predecessors are placed before their
 * successors and the FINISH_START lag window is honoured; for each lesson the feasible start slot is the one that loads
 * the class's day the least (then the earliest), and each non-class resource is the free candidate with the smallest
 * accumulated load, preferring the resource already used by the same (requirement, class) pair (same-teacher rule).
 * Teacher/room availability calendars are NOT modelled: the solver repairs those.
 */
@Slf4j
public final class GreedyHintBuilder {

    private static final String CLASS_PREFIX = "class";

    private GreedyHintBuilder() {
    }

    /**
     * @param tasks       the lesson tasks of the request
     * @param slots       the start slots of the request
     * @param tickSeconds the tick length (task durations are in ticks)
     * @return the hint, or {@code null} when nothing could be placed or the heuristic failed
     */
    public static InitialSolution build(List<Task> tasks, List<Slot> slots, int tickSeconds) {
        try {
            List<InitialAssignment> assignments = new Heuristic(tasks, slots, tickSeconds).run();
            return assignments.isEmpty() ? null : new InitialSolution(assignments);
        } catch (RuntimeException failure) {
            log.warn("Greedy hint could not be built, the request is sent without a warm start", failure);
            return null;
        }
    }

    private static final class Heuristic {
        private final Map<String, Task> tasksById = new LinkedHashMap<>();
        private final Map<String, Slot> slotsById = new HashMap<>();
        private final long tickSeconds;
        private final Map<String, List<long[]>> busy = new HashMap<>();
        private final Map<String, Long> load = new HashMap<>();
        private final Map<String, Long> classDayLoad = new HashMap<>();
        private final Map<String, String> pairResource = new HashMap<>();
        private final Map<String, long[]> placedInterval = new HashMap<>();
        private final Map<String, InitialAssignment> placed = new LinkedHashMap<>();
        private final Set<String> visiting = new HashSet<>();

        private Heuristic(List<Task> tasks, List<Slot> slots, int tickSeconds) {
            this.tickSeconds = tickSeconds;
            tasks.forEach(task -> tasksById.put(task.id(), task));
            slots.forEach(slot -> slotsById.put(slot.id(), slot));
        }

        private List<InitialAssignment> run() {
            List<Task> order = new ArrayList<>(tasksById.values());
            order.sort(Comparator.comparingLong(this::options).thenComparing(Task::id));
            for (Task task : order) {
                place(task);
            }
            return new ArrayList<>(placed.values());
        }

        private long options(Task task) {
            long product = Math.max(1, task.startSlots() == null ? 1 : task.startSlots().size());
            for (ResourceRequirement requirement : task.effectiveRequirements()) {
                product = Math.min(Long.MAX_VALUE / 4, product * Math.max(1, candidates(requirement).size()));
            }
            return product;
        }

        private static List<String> candidates(ResourceRequirement requirement) {
            if (requirement.selector() == null) {
                return List.of();
            }
            List<String> ids = requirement.selector().resourceIds();
            return ids == null || ids.contains("ALL") ? List.of() : ids;
        }

        private void place(Task task) {
            if (placed.containsKey(task.id()) || !visiting.add(task.id())) {
                return;
            }
            long lower = Long.MIN_VALUE;
            long upper = Long.MAX_VALUE;
            if (task.predecessors() != null) {
                for (PrecedenceRef reference : task.predecessors()) {
                    Task predecessor = tasksById.get(reference.taskId());
                    if (predecessor != null) {
                        place(predecessor);
                    }
                    long[] interval = placedInterval.get(reference.taskId());
                    if (interval == null || reference.type() != PrecedenceRef.Type.FINISH_START) {
                        continue;
                    }
                    lower = Math.max(lower, interval[1] + (long) reference.minLag() * tickSeconds);
                    if (reference.maxLag() != null) {
                        upper = Math.min(upper, interval[1] + (long) reference.maxLag() * tickSeconds);
                    }
                }
            }
            if (task.duration() == null || task.startSlots() == null || task.startSlots().isEmpty()) {
                return;
            }
            long duration = task.duration().longValue() * tickSeconds;
            String classResource = classResourceOf(task);
            Candidate best = null;
            for (String slotId : task.startSlots()) {
                Slot slot = slotsById.get(slotId);
                if (slot == null) {
                    continue;
                }
                long start = slot.start().getEpochSecond();
                if (start < lower || start > upper) {
                    continue;
                }
                long end = start + duration;
                Map<String, String> chosen = chooseResources(task, start, end);
                if (chosen == null) {
                    continue;
                }
                long dayLoad = classResource == null ? 0
                        : classDayLoad.getOrDefault(classResource + "@" + start / 86_400L, 0L);
                if (best == null || dayLoad < best.dayLoad
                        || dayLoad == best.dayLoad && start < best.start) {
                    best = new Candidate(slot, start, end, dayLoad, chosen);
                }
            }
            if (best == null) {
                return;
            }
            commit(task, best, duration, classResource);
        }

        private Map<String, String> chooseResources(Task task, long start, long end) {
            Map<String, String> chosen = new LinkedHashMap<>();
            Set<String> usedHere = new HashSet<>();
            String pair = pairOf(task);
            for (ResourceRequirement requirement : task.effectiveRequirements()) {
                List<String> candidates = candidates(requirement);
                if (candidates.isEmpty()) {
                    return null;
                }
                String preferred = pair == null ? null : pairResource.get(pair + "|" + requirement.role());
                String pick = null;
                long pickLoad = Long.MAX_VALUE;
                for (String candidate : candidates) {
                    if (usedHere.contains(candidate) || !free(candidate, start, end)) {
                        continue;
                    }
                    long candidateLoad = load.getOrDefault(candidate, 0L);
                    if (candidate.equals(preferred)) {
                        candidateLoad = Long.MIN_VALUE;
                    }
                    if (candidateLoad < pickLoad) {
                        pick = candidate;
                        pickLoad = candidateLoad;
                    }
                }
                if (pick == null) {
                    return null;
                }
                usedHere.add(pick);
                chosen.put(requirement.role(), pick);
            }
            return chosen;
        }

        private boolean free(String resourceId, long start, long end) {
            List<long[]> intervals = busy.get(resourceId);
            if (intervals == null) {
                return true;
            }
            for (long[] interval : intervals) {
                if (start < interval[1] && interval[0] < end) {
                    return false;
                }
            }
            return true;
        }

        private void commit(Task task, Candidate candidate, long duration, String classResource) {
            for (Map.Entry<String, String> entry : candidate.chosen.entrySet()) {
                String resourceId = entry.getValue();
                busy.computeIfAbsent(resourceId, key -> new ArrayList<>())
                        .add(new long[]{candidate.start, candidate.end});
                load.merge(resourceId, duration, Long::sum);
                String pair = pairOf(task);
                if (pair != null) {
                    pairResource.putIfAbsent(pair + "|" + entry.getKey(), resourceId);
                }
            }
            if (classResource != null) {
                classDayLoad.merge(classResource + "@" + candidate.start / 86_400L, duration, Long::sum);
            }
            placedInterval.put(task.id(), new long[]{candidate.start, candidate.end});
            placed.put(task.id(), new InitialAssignment(task.id(), Instant.ofEpochSecond(candidate.start),
                    new ArrayList<>(candidate.chosen.values()), false));
        }

        private static String pairOf(Task task) {
            if (task.tags() == null) {
                return null;
            }
            return task.tags().stream().filter(tag -> tag.contains("-class-")).sorted().findFirst().orElse(null);
        }

        private static String classResourceOf(Task task) {
            for (ResourceRequirement requirement : task.effectiveRequirements()) {
                if (requirement.role() != null && requirement.role().startsWith(CLASS_PREFIX)) {
                    List<String> ids = candidates(requirement);
                    return ids.isEmpty() ? null : ids.get(0);
                }
            }
            return null;
        }

        private record Candidate(Slot slot, long start, long end, long dayLoad, Map<String, String> chosen) {
        }
    }
}
