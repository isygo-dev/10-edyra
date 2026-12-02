package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.model.Room;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.TeachingRequirement;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoomNarrowingAndSymmetryTest {

    private static Room room(String code, IEnumRoomType.Types type) {
        Room room = new Room();
        room.setCode(code);
        room.setType(type);
        return room;
    }

    private static SchoolClass schoolClass(String homeRoom) {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCode("7A");
        schoolClass.setHomeRoom(homeRoom);
        return schoolClass;
    }

    private static final List<Room> ROOMS = List.of(
            room("R1", IEnumRoomType.Types.CLASSROOM), room("R2", IEnumRoomType.Types.CLASSROOM),
            room("LAB", IEnumRoomType.Types.LABORATORY), room("GYM", IEnumRoomType.Types.GYM));
    private static final List<String> ALL = List.of("room:GYM", "room:LAB", "room:R1", "room:R2");

    @Test
    void uniqueHomeRoomWinsForAnOrdinaryLesson() {
        List<String> result = EligibilityBuilder.narrowRooms(new TeachingRequirement(), schoolClass("r2"),
                ALL, ROOMS, Map.of("r2", 1));
        assertEquals(List.of("room:R2"), result);
    }

    @Test
    void sharedHomeRoomIsIgnoredAndClassroomsAreKept() {
        List<String> result = EligibilityBuilder.narrowRooms(new TeachingRequirement(), schoolClass("R2"),
                ALL, ROOMS, Map.of("r2", 2));
        assertEquals(List.of("room:R1", "room:R2"), result);
    }

    @Test
    void specialisedLessonKeepsEveryEligibleRoom() {
        TeachingRequirement lab = new TeachingRequirement();
        lab.setRequiredRoomType("LABORATORY");
        assertEquals(ALL, EligibilityBuilder.narrowRooms(lab, schoolClass("R1"), ALL, ROOMS, Map.of("r1", 1)));
    }

    @Test
    void noClassroomAmongTheEligibleRoomsLeavesTheListUnchanged() {
        List<String> only = List.of("room:GYM", "room:LAB");
        assertEquals(only, EligibilityBuilder.narrowRooms(new TeachingRequirement(), schoolClass(null),
                only, ROOMS, Map.of()));
    }

    @Test
    void identicalSessionsAreChainedAfterTheConsecutiveBlock() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(7L);
        requirement.setConsecutiveSlots(2);
        // sessions 1-2 form the adjacent block (own edge), 3 is free, 4 follows 3
        assertEquals(List.of(), ConstraintBuilder.symmetryPredecessors(requirement, 1, "7A"));
        assertEquals(List.of(), ConstraintBuilder.symmetryPredecessors(requirement, 2, "7A"));
        assertEquals(List.of(), ConstraintBuilder.symmetryPredecessors(requirement, 3, "7A"));
        assertEquals(List.of(new PrecedenceRef("requirement-7-session-3-class-7A",
                        PrecedenceRef.Type.FINISH_START, 0, null, null)),
                ConstraintBuilder.symmetryPredecessors(requirement, 4, "7A"));
    }

    @Test
    void withoutAConsecutiveBlockEverySessionAfterTheFirstIsChained() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(7L);
        assertEquals(List.of(), ConstraintBuilder.symmetryPredecessors(requirement, 1, "7A"));
        assertEquals(1, ConstraintBuilder.symmetryPredecessors(requirement, 2, "7A").size());
    }
}
