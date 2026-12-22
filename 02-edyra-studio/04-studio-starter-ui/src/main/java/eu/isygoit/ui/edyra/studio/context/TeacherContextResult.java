package eu.isygoit.ui.edyra.studio.context;

import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.enums.IEnumTeacherLinkStatus;

/**
 * Outcome of resolving the signed-in user to a teacher, as the STUDIO screens consume it.
 *
 * <p>Adds {@link Status#UNAVAILABLE} to the Pilot outcomes: the service could not be reached or answered with an
 * error, which is a different thing from "the user is not a teacher" and must never be shown as such.
 *
 * @param status    what happened
 * @param context   Pilot's answer; {@code null} only when {@code UNAVAILABLE}
 * @param reference short support reference logged together with the failure; only when {@code UNAVAILABLE}
 */
public record TeacherContextResult(Status status, TeacherContextDto context, String reference) {

    public static TeacherContextResult of(TeacherContextDto dto) {
        if (dto == null || dto.getStatus() == null) {
            return unavailable("empty-answer");
        }
        return new TeacherContextResult(map(dto.getStatus()), dto, null);
    }

    public static TeacherContextResult unavailable(String reference) {
        return new TeacherContextResult(Status.UNAVAILABLE, null, reference);
    }

    private static Status map(IEnumTeacherLinkStatus.Types pilotStatus) {
        return switch (pilotStatus) {
            case LINKED -> Status.LINKED;
            case INACTIVE -> Status.INACTIVE;
            case NOT_LINKED -> Status.NOT_LINKED;
            case NOT_A_TEACHER -> Status.NOT_A_TEACHER;
            case AMBIGUOUS -> Status.AMBIGUOUS;
        };
    }

    /**
     * True when teacher workflows can be used (the only case where scope data may be loaded).
     */
    public boolean isLinked() {
        return status == Status.LINKED;
    }

    public enum Status {
        LINKED, INACTIVE, NOT_LINKED, NOT_A_TEACHER, AMBIGUOUS, UNAVAILABLE
    }
}
