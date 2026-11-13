package eu.isygoit.service;

import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumStudentStatus;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integrity of the status rules shared by the server workflow and the screens: the transition graphs are
 * consistent, every status can be reached and left as intended, and exits always ask for a reason.
 */
class StatusRulesTest {

    @Test
    void enrollmentGraphHasNoSelfLoopAndFinalStatusesHaveNoWayOut() {
        for (IEnumEnrollmentStatus.Types status : IEnumEnrollmentStatus.Types.values()) {
            assertFalse(IEnumEnrollmentStatus.nextStatuses(status).contains(status), status + " loops on itself");
            assertEquals(IEnumEnrollmentStatus.isFinal(status), IEnumEnrollmentStatus.nextStatuses(status).isEmpty(),
                    status + ": final statuses (and only they) have no next status");
        }
    }

    @Test
    void everyEnrollmentStatusIsReachableFromAStartingStatus() {
        Set<IEnumEnrollmentStatus.Types> seen = EnumSet.noneOf(IEnumEnrollmentStatus.Types.class);
        Deque<IEnumEnrollmentStatus.Types> todo = new ArrayDeque<>(IEnumEnrollmentStatus.INITIAL);
        while (!todo.isEmpty()) {
            IEnumEnrollmentStatus.Types status = todo.pop();
            if (seen.add(status)) {
                todo.addAll(IEnumEnrollmentStatus.nextStatuses(status));
            }
        }
        assertEquals(EnumSet.allOf(IEnumEnrollmentStatus.Types.class), seen);
    }

    @Test
    void everyEnrollmentStatusCanReachAFinalOne() {
        for (IEnumEnrollmentStatus.Types start : IEnumEnrollmentStatus.Types.values()) {
            Set<IEnumEnrollmentStatus.Types> seen = EnumSet.noneOf(IEnumEnrollmentStatus.Types.class);
            Deque<IEnumEnrollmentStatus.Types> todo = new ArrayDeque<>();
            todo.add(start);
            boolean reachesFinal = false;
            while (!todo.isEmpty() && !reachesFinal) {
                IEnumEnrollmentStatus.Types status = todo.pop();
                if (seen.add(status)) {
                    reachesFinal = IEnumEnrollmentStatus.isFinal(status);
                    todo.addAll(IEnumEnrollmentStatus.nextStatuses(status));
                }
            }
            assertTrue(reachesFinal, start + " is a dead end");
        }
    }

    @Test
    void exitsOfAnEnrollmentAskForAReasonAndAdmissionStepsDoNot() {
        for (IEnumEnrollmentStatus.Types status : new IEnumEnrollmentStatus.Types[]{
                IEnumEnrollmentStatus.Types.REJECTED, IEnumEnrollmentStatus.Types.DECLINED,
                IEnumEnrollmentStatus.Types.CANCELLED, IEnumEnrollmentStatus.Types.TRANSFERRED,
                IEnumEnrollmentStatus.Types.WITHDRAWN, IEnumEnrollmentStatus.Types.EXPELLED}) {
            assertTrue(IEnumEnrollmentStatus.requiresReason(status), status + " must be justified");
        }
        for (IEnumEnrollmentStatus.Types status : new IEnumEnrollmentStatus.Types[]{
                IEnumEnrollmentStatus.Types.APPLICATION, IEnumEnrollmentStatus.Types.UNDER_REVIEW,
                IEnumEnrollmentStatus.Types.ACCEPTED, IEnumEnrollmentStatus.Types.PRE_ENROLLED,
                IEnumEnrollmentStatus.Types.CONFIRMED, IEnumEnrollmentStatus.Types.ACTIVE,
                IEnumEnrollmentStatus.Types.COMPLETED}) {
            assertFalse(IEnumEnrollmentStatus.requiresReason(status), status + " needs no reason");
        }
    }

    @Test
    void enrollmentHappyPathAndTheScenariosOfTheDirectionAreAllowed() {
        assertTrue(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.PROMISE, IEnumEnrollmentStatus.Types.APPLICATION));
        assertTrue(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.UNDER_REVIEW, IEnumEnrollmentStatus.Types.WAITING_LIST));
        assertTrue(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.ACCEPTED, IEnumEnrollmentStatus.Types.DECLINED));
        assertTrue(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.ACCEPTED, IEnumEnrollmentStatus.Types.EXPIRED));
        assertTrue(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.ACTIVE, IEnumEnrollmentStatus.Types.WITHDRAWN));
        assertTrue(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.ACTIVE, IEnumEnrollmentStatus.Types.EXPELLED));
        assertTrue(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.EXCHANGE, IEnumEnrollmentStatus.Types.ACTIVE));
        assertFalse(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.PROMISE, IEnumEnrollmentStatus.Types.ACTIVE), "no shortcut to attending");
        assertFalse(IEnumEnrollmentStatus.canTransition(
                IEnumEnrollmentStatus.Types.COMPLETED, IEnumEnrollmentStatus.Types.ACTIVE), "closed is closed");
    }

    @Test
    void enrollmentPhasesAndCapacityAreConsistent() {
        for (IEnumEnrollmentStatus.Types status : IEnumEnrollmentStatus.Types.values()) {
            boolean open = IEnumEnrollmentStatus.isOpen(status);
            boolean attending = IEnumEnrollmentStatus.isAttending(status);
            boolean closed = IEnumEnrollmentStatus.isFinal(status);
            assertEquals(1, (open ? 1 : 0) + (attending ? 1 : 0) + (closed ? 1 : 0),
                    status + " must be exactly one of open, attending, closed");
        }
        assertTrue(IEnumEnrollmentStatus.CAPACITY_COMMITTED.stream().noneMatch(IEnumEnrollmentStatus.CAPACITY_PENDING::contains));
        assertTrue(IEnumEnrollmentStatus.CAPACITY_COMMITTED.stream().noneMatch(IEnumEnrollmentStatus::isFinal));
        assertTrue(IEnumEnrollmentStatus.endsAttendance(IEnumEnrollmentStatus.Types.WITHDRAWN));
        assertFalse(IEnumEnrollmentStatus.endsAttendance(IEnumEnrollmentStatus.Types.EXCHANGE));
    }

    @Test
    void studentGraphHasNoSelfLoopAndOnlyDeadEndsAreTerminalLeaves() {
        for (IEnumStudentStatus.Types status : IEnumStudentStatus.Types.values()) {
            assertFalse(IEnumStudentStatus.nextStatuses(status).contains(status), status + " loops on itself");
        }
        assertTrue(IEnumStudentStatus.nextStatuses(IEnumStudentStatus.Types.EXPELLED).isEmpty());
        assertTrue(IEnumStudentStatus.nextStatuses(IEnumStudentStatus.Types.DECEASED).isEmpty());
        // a student who left, or graduated, can apply again
        for (IEnumStudentStatus.Types status : new IEnumStudentStatus.Types[]{
                IEnumStudentStatus.Types.WITHDRAWN, IEnumStudentStatus.Types.TRANSFERRED_OUT,
                IEnumStudentStatus.Types.ALUMNI}) {
            assertTrue(IEnumStudentStatus.canTransition(status, IEnumStudentStatus.Types.CANDIDATE), status.name());
        }
    }

    @Test
    void everyStudentStatusIsReachableFromAStartingStatus() {
        Set<IEnumStudentStatus.Types> seen = EnumSet.noneOf(IEnumStudentStatus.Types.class);
        Deque<IEnumStudentStatus.Types> todo = new ArrayDeque<>(IEnumStudentStatus.INITIAL);
        while (!todo.isEmpty()) {
            IEnumStudentStatus.Types status = todo.pop();
            if (seen.add(status)) {
                todo.addAll(IEnumStudentStatus.nextStatuses(status));
            }
        }
        assertEquals(EnumSet.allOf(IEnumStudentStatus.Types.class), seen);
    }

    @Test
    void studentChangesThatAreNotRoutineAskForAReason() {
        for (IEnumStudentStatus.Types status : new IEnumStudentStatus.Types[]{
                IEnumStudentStatus.Types.ON_LEAVE, IEnumStudentStatus.Types.SUSPENDED,
                IEnumStudentStatus.Types.BLOCKED, IEnumStudentStatus.Types.WITHDRAWN,
                IEnumStudentStatus.Types.TRANSFERRED_OUT, IEnumStudentStatus.Types.EXPELLED,
                IEnumStudentStatus.Types.DECEASED}) {
            assertTrue(IEnumStudentStatus.requiresReason(status), status + " must be justified");
        }
        assertFalse(IEnumStudentStatus.requiresReason(IEnumStudentStatus.Types.ENROLLED));
        assertFalse(IEnumStudentStatus.requiresReason(IEnumStudentStatus.Types.ALUMNI));
    }

    @Test
    void newRecordsStartBeforeTheAdmission() {
        assertEquals(java.util.List.of(IEnumStudentStatus.Types.PROSPECT, IEnumStudentStatus.Types.CANDIDATE),
                IEnumStudentStatus.INITIAL);
        assertEquals(java.util.List.of(IEnumEnrollmentStatus.Types.PROMISE, IEnumEnrollmentStatus.Types.APPLICATION),
                IEnumEnrollmentStatus.INITIAL);
    }

    @Test
    void statusNamesFitTheirColumns() {
        for (IEnumStudentStatus.Types status : IEnumStudentStatus.Types.values()) {
            assertTrue(status.name().length() <= IEnumStudentStatus.STR_ENUM_SIZE, status.name());
        }
        for (IEnumEnrollmentStatus.Types status : IEnumEnrollmentStatus.Types.values()) {
            assertTrue(status.name().length() <= IEnumEnrollmentStatus.STR_ENUM_SIZE, status.name());
        }
    }
}
