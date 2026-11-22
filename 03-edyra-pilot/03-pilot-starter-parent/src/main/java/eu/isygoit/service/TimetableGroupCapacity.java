package eu.isygoit.service;

import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Constraint;
import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.Slot;
import eu.isygoit.dto.request.Task;
import eu.isygoit.enums.IEnumEnforcement;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Detects, before the request is sent to Plan, the teachers (or rooms) that cannot give together the lessons only
 * they can give. Every resource may be free enough on its own and the check of each lesson may pass, yet the group is
 * too small: for instance fourteen interchangeable teachers have 420 slots of 55 minutes in the week, while the
 * lessons only they can give need 444.
 * <p>
 * It is a necessary condition (Hall's condition) that a timetable exists: for a set of resources S, the lessons whose
 * candidates all belong to S must fit in the time the members of S can offer. The offer of a resource counts only
 * what it can really give to these lessons: the union of the intervals the lessons can occupy (a start slot plus the
 * duration, inside the recurring windows of its calendar), limited by its weekly load, its daily load and its worked
 * days when these limits are hard. Everything that is left out (breaks, exceptions, dated unavailabilities,
 * preferences, one-teacher-per-class rules) can only reduce the offer further, so a reported shortage is always
 * a real one, while a feasible-looking request is not guaranteed to be solvable.
 * <p>
 * The sets checked are every distinct set of candidates, every group of lessons chained together by common
 * candidates, and all candidates together.
 */
final class TimetableGroupCapacity {

    static final String TEACHER_ROLE = "teacher";
    static final String ROOM_ROLE = "room";
    private static final List<String> ROLES = List.of(TEACHER_ROLE, ROOM_ROLE);
    private static final int MAX_SHORTAGES_PER_ROLE = 3;
    private static final long UNBOUNDED = Long.MAX_VALUE / 4;
    private static final String MAX_LOAD_PER_PERIOD = "max_load_per_period";
    private static final String MAX_WORKED_PERIODS = "max_worked_periods";

    private TimetableGroupCapacity() {
    }

    /**
     * A set of resources that offers less time than the lessons reserved to it need.
     *
     * @param role          {@code teacher} or {@code room}
     * @param resourceIds   the resources of the group
     * @param tasks         the lessons that only these resources can give
     * @param demandMinutes minutes of the week the lessons need
     * @param supplyMinutes minutes of the week the resources can give to these lessons
     */
    record Shortage(String role, List<String> resourceIds, List<Task> tasks, long demandMinutes,
                    long supplyMinutes) {

        long deficitMinutes() {
            return demandMinutes - supplyMinutes;
        }
    }

    static List<Shortage> find(PlanningRequest request) {
        return request == null ? List.of() : find(request.horizon(), request.slots(), request.calendars(),
                request.resources(), request.tasks(), request.constraints());
    }

    /**
     * The shortages of teachers and rooms, the largest first. Each role reports at most a few disjoint groups.
     */
    static List<Shortage> find(Horizon horizon, List<Slot> slots, List<Calendar> calendars,
                               List<Resource> resources, List<Task> tasks, List<Constraint> constraints) {
        if (horizon == null || tasks == null || tasks.isEmpty() || resources == null || resources.isEmpty()) {
            return List.of();
        }
        Analysis analysis = new Analysis(horizon.tickSeconds(), orEmpty(slots), orEmpty(calendars), resources,
                orEmpty(constraints));
        List<Shortage> found = new ArrayList<>();
        for (String role : ROLES) {
            found.addAll(analysis.shortages(role, tasks));
        }
        found.sort(Comparator.comparingLong(Shortage::deficitMinutes).reversed());
        return found;
    }

    private static <T> List<T> orEmpty(List<T> values) {
        return values == null ? List.of() : values;
    }

    private record Lesson(Task task, TreeSet<String> candidates) {
    }

    private record Key(int duration, List<String> startSlots) {
    }

    private static final class Analysis {

        private final int tickSeconds;
        private final List<Slot> slots;
        private final Map<String, Slot> slotsById = new HashMap<>();
        private final Map<String, Calendar> calendars = new HashMap<>();
        private final Map<String, Resource> resources = new HashMap<>();
        private final Map<String, Long> dailyCaps = new HashMap<>();
        private final Map<String, Integer> dayCaps = new HashMap<>();
        private final Map<String, List<long[]>> intervalCache = new HashMap<>();

        Analysis(int tickSeconds, List<Slot> slots, List<Calendar> calendars, List<Resource> resources,
                 List<Constraint> constraints) {
            this.tickSeconds = Math.max(1, tickSeconds);
            this.slots = slots;
            slots.forEach(slot -> slotsById.put(slot.id(), slot));
            calendars.forEach(calendar -> this.calendars.put(calendar.id(), calendar));
            resources.forEach(resource -> this.resources.put(resource.id(), resource));
            readLimits(constraints);
        }

        /**
         * Hard daily load and worked-day limits of a resource: only the limits that always apply are kept.
         */
        private void readLimits(List<Constraint> constraints) {
            for (Constraint constraint : constraints) {
                if (constraint.scope() == null || !"resource".equals(constraint.scope().kind())
                        || constraint.scope().value() == null || !hard(constraint.enforcement())
                        || !dayPeriod(constraint.params())) {
                    continue;
                }
                String resourceId = constraint.scope().value();
                Object max = constraint.params().get("max");
                if (!(max instanceof Number number) || number.longValue() < 0) {
                    continue;
                }
                if (MAX_LOAD_PER_PERIOD.equals(constraint.type())) {
                    Object metric = constraint.params().get("metric");
                    if (metric == null || "TICKS".equalsIgnoreCase(String.valueOf(metric))) {
                        dailyCaps.merge(resourceId, number.longValue() * tickSeconds, Math::min);
                    }
                } else if (MAX_WORKED_PERIODS.equals(constraint.type())) {
                    dayCaps.merge(resourceId, (int) Math.min(Integer.MAX_VALUE, number.longValue()), Math::min);
                }
            }
        }

        private static boolean hard(IEnumEnforcement.Types enforcement) {
            return enforcement == null || enforcement == IEnumEnforcement.Types.STRICTLY_REQUIRED
                    || enforcement == IEnumEnforcement.Types.CONFIGURABLE_HARD;
        }

        private static boolean dayPeriod(Map<String, Object> params) {
            return params != null && params.get("period") instanceof Map<?, ?> period
                    && "DAY".equalsIgnoreCase(String.valueOf(period.get("unit")));
        }

        List<Shortage> shortages(String role, List<Task> tasks) {
            List<Lesson> lessons = lessons(role, tasks);
            if (lessons.isEmpty()) {
                return List.of();
            }
            List<Shortage> violations = new ArrayList<>();
            for (Set<String> group : groupsToCheck(lessons)) {
                List<Lesson> inside = lessons.stream().filter(lesson -> group.containsAll(lesson.candidates()))
                        .toList();
                if (inside.isEmpty()) {
                    continue;
                }
                long demand = 0;
                for (Lesson lesson : inside) {
                    demand += (long) lesson.task().duration() * tickSeconds;
                }
                long supply = 0;
                for (String resourceId : group) {
                    supply = Math.min(UNBOUNDED, supply + supply(resourceId, inside));
                }
                if (demand > supply) {
                    violations.add(new Shortage(role, List.copyOf(group),
                            inside.stream().map(Lesson::task).toList(), Math.round(demand / 60.0),
                            Math.round(supply / 60.0)));
                }
            }
            return disjoint(violations);
        }

        /**
         * The largest shortages first, keeping only groups that share no resource with an already kept one.
         */
        private static List<Shortage> disjoint(List<Shortage> violations) {
            violations.sort(Comparator.comparingLong(Shortage::deficitMinutes).reversed()
                    .thenComparing(shortage -> shortage.resourceIds().size()));
            List<Shortage> kept = new ArrayList<>();
            Set<String> used = new HashSet<>();
            for (Shortage shortage : violations) {
                if (kept.size() >= MAX_SHORTAGES_PER_ROLE) {
                    break;
                }
                if (shortage.resourceIds().stream().noneMatch(used::contains)) {
                    kept.add(shortage);
                    used.addAll(shortage.resourceIds());
                }
            }
            return kept;
        }

        private List<Lesson> lessons(String role, List<Task> tasks) {
            List<Lesson> lessons = new ArrayList<>();
            for (Task task : tasks) {
                if (!task.requiredTask() || task.duration() == null || task.duration() < 1
                        || task.requirements() == null) {
                    continue;
                }
                for (ResourceRequirement requirement : task.requirements()) {
                    if (!role.equals(requirement.role()) || requirement.selector() == null) {
                        continue;
                    }
                    TreeSet<String> candidates = new TreeSet<>(requirement.selector().resourceIds());
                    candidates.removeAll(requirement.selector().excludeResourceIds());
                    candidates.removeIf(id -> !resources.containsKey(id));
                    if (!candidates.isEmpty()) {
                        lessons.add(new Lesson(task, candidates));
                    }
                    break;
                }
            }
            return lessons;
        }

        /**
         * Each distinct candidate set, each chain of overlapping candidate sets, and all candidates together.
         */
        private static Set<Set<String>> groupsToCheck(List<Lesson> lessons) {
            Set<Set<String>> groups = new LinkedHashSet<>();
            Map<String, String> parent = new HashMap<>();
            for (Lesson lesson : lessons) {
                groups.add(lesson.candidates());
                String first = lesson.candidates().first();
                for (String id : lesson.candidates()) {
                    union(parent, first, id);
                }
            }
            Map<String, TreeSet<String>> chains = new LinkedHashMap<>();
            TreeSet<String> all = new TreeSet<>();
            for (String id : new ArrayList<>(parent.keySet())) {
                chains.computeIfAbsent(find(parent, id), root -> new TreeSet<>()).add(id);
                all.add(id);
            }
            groups.addAll(chains.values());
            groups.add(all);
            return groups;
        }

        private static String find(Map<String, String> parent, String id) {
            String root = parent.computeIfAbsent(id, key -> key);
            while (!root.equals(parent.get(root))) {
                parent.put(root, parent.get(parent.get(root)));
                root = parent.get(root);
            }
            return root;
        }

        private static void union(Map<String, String> parent, String first, String second) {
            String a = find(parent, first);
            String b = find(parent, second);
            if (!a.equals(b)) {
                parent.put(b, a);
            }
        }

        /**
         * Seconds of the week a resource can give to the lessons: what its calendar and the start slots let these
         * lessons occupy, within its weekly, daily and worked-day limits.
         */
        private long supply(String resourceId, List<Lesson> lessons) {
            Resource resource = resources.get(resourceId);
            Set<Key> keys = new LinkedHashSet<>();
            for (Lesson lesson : lessons) {
                if (lesson.candidates().contains(resourceId)) {
                    keys.add(new Key(lesson.task().duration(), lesson.task().startSlots()));
                }
            }
            if (keys.isEmpty()) {
                return 0;
            }
            long weeklyCap = resource.maxLoadTicks() == null ? UNBOUNDED
                    : (long) resource.maxLoadTicks() * tickSeconds;
            long capacity = Math.max(1, resource.capacity() == null ? 1 : resource.capacity());
            if (keys.stream().anyMatch(key -> key.startSlots().isEmpty())) {
                return Math.min(UNBOUNDED, weeklyCap * capacity);
            }
            List<long[]> intervals = new ArrayList<>();
            for (Key key : keys) {
                intervals.addAll(validIntervals(resource, key));
            }
            long offered = limited(resourceId, merge(intervals), zoneOf(resource));
            return Math.min(UNBOUNDED, Math.min(weeklyCap, offered) * capacity);
        }

        /**
         * Length of the merged intervals, with the daily load and the worked days limits of the resource applied.
         */
        private long limited(String resourceId, List<long[]> merged, ZoneId zone) {
            long dailyCap = dailyCaps.getOrDefault(resourceId, UNBOUNDED);
            Map<LocalDate, Long> perDay = new TreeMap<>();
            for (long[] interval : merged) {
                LocalDate day = Instant.ofEpochSecond(interval[0]).atZone(zone).toLocalDate();
                perDay.merge(day, interval[1] - interval[0], Long::sum);
            }
            List<Long> lengths = new ArrayList<>();
            perDay.values().forEach(length -> lengths.add(Math.min(length, dailyCap)));
            lengths.sort(Comparator.reverseOrder());
            int days = Math.min(lengths.size(), dayCaps.getOrDefault(resourceId, Integer.MAX_VALUE));
            long total = 0;
            for (int i = 0; i < days; i++) {
                total += lengths.get(i);
            }
            return total;
        }

        private static List<long[]> merge(List<long[]> intervals) {
            List<long[]> sorted = new ArrayList<>(intervals);
            sorted.sort(Comparator.comparingLong((long[] interval) -> interval[0]));
            List<long[]> merged = new ArrayList<>();
            for (long[] interval : sorted) {
                long[] last = merged.isEmpty() ? null : merged.get(merged.size() - 1);
                if (last != null && interval[0] <= last[1]) {
                    last[1] = Math.max(last[1], interval[1]);
                } else {
                    merged.add(new long[]{interval[0], interval[1]});
                }
            }
            return merged;
        }

        /**
         * The intervals a lesson of this duration can occupy on this resource: one per start slot, when the lesson
         * ends within the slot's window and inside a recurring window of the resource's calendar.
         */
        private List<long[]> validIntervals(Resource resource, Key key) {
            String cacheKey = resource.id() + "|" + key;
            List<long[]> cached = intervalCache.get(cacheKey);
            if (cached != null) {
                return cached;
            }
            Calendar calendar = calendars.get(resource.calendarId());
            ZoneId zone = zoneOf(resource);
            Collection<Slot> startSlots = key.startSlots().stream().anyMatch("ALL"::equalsIgnoreCase) ? slots
                    : key.startSlots().stream().map(slotsById::get).filter(Objects::nonNull).toList();
            List<long[]> intervals = new ArrayList<>();
            long length = (long) key.duration() * tickSeconds;
            for (Slot slot : startSlots) {
                long start = slot.start().getEpochSecond();
                long end = start + length;
                if (slot.end() != null && end > slot.end().getEpochSecond()) {
                    continue;
                }
                if (insideCalendar(calendar, zone, start, end)) {
                    intervals.add(new long[]{start, end});
                }
            }
            intervalCache.put(cacheKey, intervals);
            return intervals;
        }

        private ZoneId zoneOf(Resource resource) {
            Calendar calendar = calendars.get(resource.calendarId());
            if (calendar != null && calendar.timezone() != null) {
                try {
                    return ZoneId.of(calendar.timezone());
                } catch (RuntimeException ignored) {
                    return ZoneOffset.UTC;
                }
            }
            return ZoneOffset.UTC;
        }

        /**
         * A calendar without recurring windows, or with explicit ones, does not restrict the check: the offer is then
         * only bounded by the start slots, which keeps the result on the safe side.
         */
        private static boolean insideCalendar(Calendar calendar, ZoneId zone, long start, long end) {
            if (calendar == null || !calendar.windows().isEmpty() || calendar.recurring().isEmpty()) {
                return true;
            }
            ZonedDateTime from = Instant.ofEpochSecond(start).atZone(zone);
            ZonedDateTime to = Instant.ofEpochSecond(end).atZone(zone);
            LocalTime lessonEnd = to.toLocalDate().equals(from.toLocalDate()) ? to.toLocalTime() : LocalTime.MAX;
            for (RecurringWindow window : calendar.recurring()) {
                if (!window.days().isEmpty() && !window.days().contains(from.getDayOfWeek())) {
                    continue;
                }
                LocalTime windowEnd = window.to() == null || window.from() == null
                        || !window.to().isAfter(window.from()) ? LocalTime.MAX : window.to();
                if ((window.from() == null || !from.toLocalTime().isBefore(window.from()))
                        && !lessonEnd.isAfter(windowEnd)) {
                    return true;
                }
            }
            return false;
        }
    }
}
