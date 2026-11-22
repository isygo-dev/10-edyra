package eu.isygoit.service;

import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Constraint;
import eu.isygoit.dto.request.ConstraintScope;
import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.ResourceSelector;
import eu.isygoit.dto.request.Slot;
import eu.isygoit.dto.request.Task;
import eu.isygoit.enums.IEnumEnforcement;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Week of five days with six 55-minute slots a day (5 minutes between two slots), as in a real school grid.
 */
class TimetableGroupCapacityTest {

    private static final int LESSON = 55;
    private static final Horizon HORIZON = new Horizon(
            LocalDateTime.of(2026, 1, 5, 0, 0).toInstant(ZoneOffset.UTC),
            LocalDateTime.of(2026, 1, 12, 0, 0).toInstant(ZoneOffset.UTC), 60);

    private final List<Slot> slots = grid();
    private final List<String> slotIds = slots.stream().map(Slot::id).toList();

    @Test
    void fourteenInterchangeableTeachersWhoseWeekIsTooShortAreReported() {
        List<Resource> teachers = teachers(14, null, "all-week");
        List<Task> tasks = lessons(444, "teacher", ids(teachers), slotIds);

        List<TimetableGroupCapacity.Shortage> shortages = TimetableGroupCapacity.find(
                HORIZON, slots, List.of(weekCalendar("all-week", DayOfWeek.values())), teachers, tasks, List.of());

        assertEquals(1, shortages.size());
        TimetableGroupCapacity.Shortage shortage = shortages.get(0);
        assertEquals("teacher", shortage.role());
        assertEquals(14, shortage.resourceIds().size());
        assertEquals(444, shortage.tasks().size());
        assertEquals(444L * LESSON, shortage.demandMinutes());
        assertEquals(14L * 30 * LESSON, shortage.supplyMinutes());
        assertEquals(24L * LESSON, shortage.deficitMinutes());
    }

    @Test
    void enoughTeacherTimeIsNotReported() {
        List<Resource> teachers = teachers(14, null, "all-week");
        List<Task> tasks = lessons(420, "teacher", ids(teachers), slotIds);

        assertTrue(TimetableGroupCapacity.find(HORIZON, slots,
                List.of(weekCalendar("all-week", DayOfWeek.values())), teachers, tasks, List.of()).isEmpty());
    }

    @Test
    void theWeeklyLoadLimitOfATeacherCapsHisOffer() {
        List<Resource> teachers = teachers(1, 2 * LESSON, "all-week");

        List<TimetableGroupCapacity.Shortage> shortages = TimetableGroupCapacity.find(HORIZON, slots,
                List.of(weekCalendar("all-week", DayOfWeek.values())), teachers,
                lessons(3, "teacher", ids(teachers), slotIds), List.of());

        assertEquals(1, shortages.size());
        assertEquals(LESSON, shortages.get(0).deficitMinutes());
    }

    @Test
    void theDailyLoadLimitCapsTheOfferOfEachDay() {
        List<Resource> teachers = teachers(1, null, "all-week");
        List<Constraint> daily = List.of(limit("daily-load", "max_load_per_period", null, teachers.get(0).id(),
                Map.of("period", Map.of("unit", "DAY"), "metric", "TICKS", "max", 2 * LESSON)));

        // five days of two lessons
        assertTrue(find(teachers, lessons(10, "teacher", ids(teachers), slotIds), daily).isEmpty());
        assertEquals(1, find(teachers, lessons(11, "teacher", ids(teachers), slotIds), daily).size());
    }

    @Test
    void theWorkedDaysLimitKeepsOnlyTheLargestDays() {
        List<Resource> teachers = teachers(1, null, "all-week");
        List<Constraint> days = List.of(limit("max-days", "max_worked_periods", null, teachers.get(0).id(),
                Map.of("period", Map.of("unit", "DAY"), "max", 2)));

        // two days of six lessons
        assertTrue(find(teachers, lessons(12, "teacher", ids(teachers), slotIds), days).isEmpty());
        assertEquals(1, find(teachers, lessons(13, "teacher", ids(teachers), slotIds), days).size());
    }

    @Test
    void aSoftLimitDoesNotReduceTheOffer() {
        List<Resource> teachers = teachers(1, null, "all-week");
        List<Constraint> soft = List.of(limit("daily-load", "max_load_per_period",
                IEnumEnforcement.Types.SOFT, teachers.get(0).id(),
                Map.of("period", Map.of("unit", "DAY"), "metric", "TICKS", "max", LESSON)));

        assertTrue(find(teachers, lessons(30, "teacher", ids(teachers), slotIds), soft).isEmpty());
    }

    @Test
    void daysOutsideTheCalendarOfATeacherAreNotCounted() {
        List<Resource> teachers = teachers(1, null, "monday-to-wednesday");
        List<Calendar> calendars = List.of(
                weekCalendar("monday-to-wednesday", DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY));

        assertTrue(TimetableGroupCapacity.find(HORIZON, slots, calendars, teachers,
                lessons(18, "teacher", ids(teachers), slotIds), List.of()).isEmpty());
        assertEquals(1, TimetableGroupCapacity.find(HORIZON, slots, calendars, teachers,
                lessons(19, "teacher", ids(teachers), slotIds), List.of()).size());
    }

    @Test
    void aTeacherWithoutRecurringWindowIsOnlyBoundedByTheStartSlots() {
        List<Resource> teachers = teachers(1, null, "open");
        List<Calendar> calendars = List.of(new Calendar("open", "open", "UTC", List.of(), List.of(), List.of(),
                List.of()));

        assertTrue(TimetableGroupCapacity.find(HORIZON, slots, calendars, teachers,
                lessons(30, "teacher", ids(teachers), slotIds), List.of()).isEmpty());
        assertEquals(1, TimetableGroupCapacity.find(HORIZON, slots, calendars, teachers,
                lessons(31, "teacher", ids(teachers), slotIds), List.of()).size());
    }

    @Test
    void aGroupIsCheckedEvenWhenTheOtherTeachersHaveRoomToSpare() {
        List<Resource> specialists = teachers(2, null, "all-week");
        List<Resource> others = teachers(5, null, "all-week").stream()
                .map(resource -> renamed(resource, "other-" + resource.id())).toList();
        List<Resource> all = new ArrayList<>(specialists);
        all.addAll(others);
        List<Task> tasks = new ArrayList<>(lessons(61, "teacher", ids(specialists), slotIds));
        tasks.addAll(lessons(10, "teacher", ids(others), slotIds, "free-"));

        List<TimetableGroupCapacity.Shortage> shortages = TimetableGroupCapacity.find(HORIZON, slots,
                List.of(weekCalendar("all-week", DayOfWeek.values())), all, tasks, List.of());

        assertEquals(1, shortages.size());
        assertEquals(Set.copyOf(ids(specialists)), Set.copyOf(shortages.get(0).resourceIds()));
        assertEquals(61, shortages.get(0).tasks().size());
        assertEquals(LESSON, shortages.get(0).deficitMinutes());
    }

    @Test
    void roomsAreCheckedLikeTeachers() {
        List<Resource> teachers = teachers(10, null, "all-week");
        List<Resource> rooms = List.of(resource("room:LAB", "room", null, "all-week"));
        List<Resource> all = new ArrayList<>(teachers);
        all.addAll(rooms);
        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 31; i++) {
            tasks.add(lesson("lesson-" + i, List.of(
                    requirement("teacher", ids(teachers)), requirement("room", ids(rooms))), slotIds));
        }

        List<TimetableGroupCapacity.Shortage> shortages = TimetableGroupCapacity.find(HORIZON, slots,
                List.of(weekCalendar("all-week", DayOfWeek.values())), all, tasks, List.of());

        assertEquals(1, shortages.size());
        assertEquals("room", shortages.get(0).role());
        assertEquals(List.of("room:LAB"), shortages.get(0).resourceIds());
        assertEquals(LESSON, shortages.get(0).deficitMinutes());
    }

    @Test
    void unknownAndExcludedCandidatesAreIgnored() {
        List<Resource> teachers = teachers(2, null, "all-week");
        ResourceSelector selector = new ResourceSelector(List.of(teachers.get(0).id(), teachers.get(1).id(), "ghost"),
                null, null, null, null, List.of(teachers.get(1).id()));
        List<Task> tasks = IntStream.range(0, 31)
                .mapToObj(i -> lesson("lesson-" + i, List.of(new ResourceRequirement("teacher", selector, 1, null)),
                        slotIds)).toList();

        List<TimetableGroupCapacity.Shortage> shortages = TimetableGroupCapacity.find(HORIZON, slots,
                List.of(weekCalendar("all-week", DayOfWeek.values())), teachers, tasks, List.of());

        assertEquals(1, shortages.size());
        assertEquals(List.of(teachers.get(0).id()), shortages.get(0).resourceIds());
    }

    @Test
    void lessonsWithoutStartSlotsAreOnlyBoundedByTheWeeklyLoad() {
        List<Resource> teachers = teachers(1, 3 * LESSON, "all-week");

        assertTrue(TimetableGroupCapacity.find(HORIZON, slots,
                List.of(weekCalendar("all-week", DayOfWeek.values())), teachers,
                lessons(3, "teacher", ids(teachers), List.of()), List.of()).isEmpty());
        assertEquals(1, TimetableGroupCapacity.find(HORIZON, slots,
                List.of(weekCalendar("all-week", DayOfWeek.values())), teachers,
                lessons(4, "teacher", ids(teachers), List.of()), List.of()).size());
    }

    private List<TimetableGroupCapacity.Shortage> find(List<Resource> teachers, List<Task> tasks,
                                                       List<Constraint> constraints) {
        return TimetableGroupCapacity.find(HORIZON, slots,
                List.of(weekCalendar("all-week", DayOfWeek.values())), teachers, tasks, constraints);
    }

    private static List<Slot> grid() {
        List<Slot> result = new ArrayList<>();
        for (int day = 0; day < 5; day++) {
            for (int index = 0; index < 6; index++) {
                Instant start = LocalDateTime.of(2026, 1, 5 + day, 8 + index, 0).toInstant(ZoneOffset.UTC);
                result.add(new Slot("d" + day + "-s" + index, "lesson-start", "d" + day + "-s" + index, start,
                        start.plusSeconds(LESSON * 60L), 0, Map.of()));
            }
        }
        return result;
    }

    private static Calendar weekCalendar(String id, DayOfWeek... days) {
        return new Calendar(id, id, "UTC", List.of(),
                List.of(new RecurringWindow(Set.of(days), LocalTime.of(8, 0), LocalTime.of(18, 0), null, null)),
                List.of(), List.of());
    }

    private static List<Resource> teachers(int count, Integer maxLoadMinutes, String calendarId) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> resource("teacher:T" + i, "teacher", maxLoadMinutes, calendarId)).toList();
    }

    private static Resource resource(String id, String type, Integer maxLoadTicks, String calendarId) {
        return new Resource(id, type, id, null, Set.of(), Set.of(), calendarId, List.of(), null, null, maxLoadTicks,
                null, Map.of());
    }

    private static Resource renamed(Resource resource, String id) {
        return resource(id, resource.typeId(), resource.maxLoadTicks(), resource.calendarId());
    }

    private static List<String> ids(List<Resource> resources) {
        return resources.stream().map(Resource::id).toList();
    }

    private static ResourceRequirement requirement(String role, List<String> candidates) {
        return new ResourceRequirement(role, new ResourceSelector(candidates, null, null, null, null, null), 1, null);
    }

    private static List<Task> lessons(int count, String role, List<String> candidates, List<String> startSlots) {
        return lessons(count, role, candidates, startSlots, "lesson-");
    }

    private static List<Task> lessons(int count, String role, List<String> candidates, List<String> startSlots,
                                      String prefix) {
        return IntStream.range(0, count)
                .mapToObj(i -> lesson(prefix + candidates.get(0) + "-" + i, List.of(requirement(role, candidates)),
                        startSlots)).toList();
    }

    private static Task lesson(String id, List<ResourceRequirement> requirements, List<String> startSlots) {
        return new Task(id, "lesson", id, LESSON, null, 1, 0, true, null, requirements, null, null, null,
                startSlots, null, List.of(), null, Set.of(), List.of(), Map.of());
    }

    private static Constraint limit(String id, String type, IEnumEnforcement.Types enforcement, String resourceId,
                                    Map<String, Object> params) {
        return new Constraint(id, type, enforcement, new ConstraintScope("resource", resourceId), params, null, 0,
                null);
    }
}
