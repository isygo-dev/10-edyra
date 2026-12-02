package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.InitialAssignment;
import eu.isygoit.dto.request.InitialSolution;
import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.ResourceSelector;
import eu.isygoit.dto.request.Slot;
import eu.isygoit.dto.request.Task;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GreedyHintBuilderTest {

    private static final Instant BASE = Instant.parse("2026-09-07T08:00:00Z");

    private static Slot slot(String id, int hourOffset) {
        Instant start = BASE.plusSeconds(hourOffset * 3600L);
        return new Slot(id, "slot", id, start, start.plusSeconds(3600), 0.0, Map.of());
    }

    private static ResourceRequirement requirement(String role, String... ids) {
        return new ResourceRequirement(role, new ResourceSelector(List.of(ids), null, null, null, null, null), 1, null);
    }

    private static Task lesson(String id, List<PrecedenceRef> predecessors, List<String> teachers) {
        return new Task(id, "lesson", id, 12, null, 1, 0, true, null,
                List.of(requirement("teacher", teachers.toArray(new String[0])),
                        requirement("room", "room:R1"),
                        requirement("class-7A", "class:7A")),
                null, null, null, List.of("s0", "s1", "s2"), null, predecessors, null,
                Set.of("school-lesson", "pair-class-7A"), List.of(), Map.of());
    }

    private final List<Slot> slots = List.of(slot("s0", 0), slot("s1", 1), slot("s2", 2));

    @Test
    void sameClassLessonsGetDifferentSlotsAndResourcesAreNamed() {
        InitialSolution hint = GreedyHintBuilder.build(
                List.of(lesson("a", List.of(), List.of("teacher:T1")), lesson("b", List.of(), List.of("teacher:T1"))),
                slots, 300);

        assertNotNull(hint);
        assertEquals(2, hint.assignments().size());
        InitialAssignment first = hint.assignments().get(0);
        InitialAssignment second = hint.assignments().get(1);
        assertNotEquals(first.start(), second.start());
        assertTrue(first.resourceIds().containsAll(List.of("teacher:T1", "room:R1", "class:7A")));
        assertTrue(hint.assignments().stream().noneMatch(InitialAssignment::locked));
    }

    @Test
    void successorStartsAfterItsPredecessorEnds() {
        PrecedenceRef after = new PrecedenceRef("a", PrecedenceRef.Type.FINISH_START, 0, null, null);
        InitialSolution hint = GreedyHintBuilder.build(
                List.of(lesson("b", List.of(after), List.of("teacher:T1")),
                        lesson("a", List.of(), List.of("teacher:T1"))),
                slots, 300);

        Map<String, Instant> startById = new java.util.HashMap<>();
        hint.assignments().forEach(item -> startById.put(item.taskId(), item.start()));
        assertTrue(!startById.get("b").isBefore(startById.get("a").plusSeconds(12 * 300L)));
    }

    @Test
    void aLessonWithNoFreeSlotIsLeftOutOfTheHint() {
        // four lessons of the same class, three slots: one cannot be placed and is simply not hinted
        InitialSolution hint = GreedyHintBuilder.build(
                List.of(lesson("a", List.of(), List.of("teacher:T1")), lesson("b", List.of(), List.of("teacher:T1")),
                        lesson("c", List.of(), List.of("teacher:T1")), lesson("d", List.of(), List.of("teacher:T1"))),
                slots, 300);

        assertEquals(3, hint.assignments().size());
    }

    @Test
    void nothingPlaceableGivesNoHint() {
        assertNull(GreedyHintBuilder.build(List.of(), slots, 300));
    }
}
