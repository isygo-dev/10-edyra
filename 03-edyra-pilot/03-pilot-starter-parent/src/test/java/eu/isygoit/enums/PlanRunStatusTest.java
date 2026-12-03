package eu.isygoit.enums;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanRunStatusTest {

    @Test
    void coversEveryStatusSentByPlanPlusApplyFailed() {
        Set<String> plan = Arrays.stream(IEnumJobStatusCode.Types.values())
                .map(Enum::name).collect(Collectors.toSet());
        Set<String> pilot = Arrays.stream(PlanRunStatus.values())
                .map(Enum::name).collect(Collectors.toSet());
        assertTrue(pilot.containsAll(plan), "Pilot is missing a Plan status: " + plan);
        pilot.removeAll(plan);
        assertEquals(Set.of("APPLY_FAILED"), pilot);
    }

    @Test
    void terminalAndResumableAreExclusive() {
        for (PlanRunStatus status : PlanRunStatus.values()) {
            assertTrue(PlanRunStatus.isTerminal(status.name()) != PlanRunStatus.isResumable(status.name()),
                    status.name());
        }
        assertTrue(PlanRunStatus.isResumable("solving"));
        assertTrue(PlanRunStatus.isResumable("CREATED"));
        assertFalse(PlanRunStatus.isResumable("SUCCEEDED"));
        assertFalse(PlanRunStatus.isResumable("garbage"));
        assertFalse(PlanRunStatus.isTerminal(null));
        assertEquals(PlanRunStatus.TERMINAL, Arrays.stream(PlanRunStatus.values())
                .filter(s -> PlanRunStatus.isTerminal(s.name())).map(Enum::name).collect(Collectors.toSet()));
    }
}
