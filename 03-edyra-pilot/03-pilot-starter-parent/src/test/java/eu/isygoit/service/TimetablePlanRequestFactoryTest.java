package eu.isygoit.service;

import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.model.TeachingRequirement;
import eu.isygoit.repository.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class TimetablePlanRequestFactoryTest {

    private TimetablePlanRequestFactory factory() {
        return new TimetablePlanRequestFactory(
                mock(ITimeTableConfigurationService.class),
                mock(SchoolYearRepository.class),
                mock(SchoolClassRepository.class),
                mock(StudentRepository.class),
                mock(TeachingRequirementRepository.class),
                mock(TeacherRepository.class),
                mock(TeacherPlanningProfileRepository.class),
                mock(RoomRepository.class),
                mock(ResourceRepository.class));
    }

    @Test
    void consecutiveSessionsFormOnlyTheConfiguredAdjacentBlock() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(42L);
        requirement.setConsecutiveSlots(2);
        TimetablePlanRequestFactory factory = factory();

        assertEquals(List.of(), factory.consecutiveSessionPredecessors(requirement, 1, "7A"));
        assertEquals(List.of(new PrecedenceRef("requirement-42-session-1-class-7A",
                PrecedenceRef.Type.FINISH_START, 0, 0, null)),
                factory.consecutiveSessionPredecessors(requirement, 2, "7A"));
        assertEquals(List.of(), factory.consecutiveSessionPredecessors(requirement, 3, "7A"));
    }

    @Test
    void oneConsecutiveSlotDoesNotAddPrecedenceEdges() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(42L);
        requirement.setConsecutiveSlots(1);

        assertEquals(List.of(), factory().consecutiveSessionPredecessors(requirement, 2, "7A"));
    }
}
