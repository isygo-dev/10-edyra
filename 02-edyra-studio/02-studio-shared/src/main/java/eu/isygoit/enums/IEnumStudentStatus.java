package eu.isygoit.enums;

import java.util.List;
import java.util.Set;

/**
 * Student lifecycle status: the relationship of the person with the school <em>today</em>.
 *
 * <p>The yearly registration is a different thing, tracked by {@link IEnumEnrollmentStatus}. Most student
 * statuses follow from the enrollments (a student becomes {@code ENROLLED} when an enrollment starts, leaves when
 * it is withdrawn or transferred); the others are decided by the school ({@code ON_LEAVE}, {@code SUSPENDED},
 * {@code BLOCKED}, {@code EXPELLED}, {@code DECEASED}, {@code ALUMNI}). The detailed reason of a change is not part
 * of the status: it is recorded with the change ({@link IEnumStatusChangeReason}).
 *
 * <p>This interface is the single source of the rules (allowed transitions, reasons, phases, tones) for the
 * server workflow and the screens alike.
 */
public interface IEnumStudentStatus {

    int STR_ENUM_SIZE = 16;
    /**
     * Statuses a newly created student may start with (everything else is reached through the workflow).
     */
    List<Types> INITIAL = List.of(Types.PROSPECT, Types.CANDIDATE);
    /**
     * Statuses set by the school that enrollment events must never override.
     */
    Set<Types> MANUAL_HOLDS = Set.of(Types.ON_LEAVE, Types.SUSPENDED, Types.BLOCKED, Types.EXPELLED, Types.DECEASED);

    static Phase phase(Types status) {
        if (status == null) {
            return Phase.PRE_ADMISSION;
        }
        return switch (status) {
            case PROSPECT, CANDIDATE -> Phase.PRE_ADMISSION;
            case ENROLLED -> Phase.ACTIVE;
            case ON_LEAVE, SUSPENDED -> Phase.AWAY;
            case WITHDRAWN, TRANSFERRED_OUT, EXPELLED, DECEASED -> Phase.LEFT;
            case ALUMNI -> Phase.ALUMNI;
            case BLOCKED -> Phase.ON_HOLD;
        };
    }

    static StatusTone.Types tone(Types status) {
        if (status == null) {
            return StatusTone.Types.NEUTRAL;
        }
        return switch (status) {
            case PROSPECT -> StatusTone.Types.NEUTRAL;
            case CANDIDATE -> StatusTone.Types.INFO;
            case ENROLLED -> StatusTone.Types.SUCCESS;
            case ON_LEAVE, SUSPENDED, BLOCKED -> StatusTone.Types.WARNING;
            case WITHDRAWN, TRANSFERRED_OUT -> StatusTone.Types.NEUTRAL;
            case EXPELLED, DECEASED -> StatusTone.Types.DANGER;
            case ALUMNI -> StatusTone.Types.INFO;
        };
    }

    /**
     * The statuses the school may move a student to from {@code current}. Empty for a terminal status.
     */
    static List<Types> nextStatuses(Types current) {
        if (current == null) {
            return INITIAL;
        }
        return switch (current) {
            case PROSPECT -> List.of(Types.CANDIDATE, Types.WITHDRAWN);
            case CANDIDATE -> List.of(Types.ENROLLED, Types.WITHDRAWN);
            case ENROLLED -> List.of(Types.ON_LEAVE, Types.SUSPENDED, Types.BLOCKED, Types.ALUMNI,
                    Types.WITHDRAWN, Types.TRANSFERRED_OUT, Types.EXPELLED, Types.DECEASED);
            case ON_LEAVE -> List.of(Types.ENROLLED, Types.WITHDRAWN, Types.TRANSFERRED_OUT, Types.DECEASED);
            case SUSPENDED -> List.of(Types.ENROLLED, Types.EXPELLED, Types.WITHDRAWN, Types.TRANSFERRED_OUT,
                    Types.DECEASED);
            case BLOCKED -> List.of(Types.ENROLLED, Types.WITHDRAWN);
            case WITHDRAWN, TRANSFERRED_OUT, ALUMNI -> List.of(Types.CANDIDATE);
            case EXPELLED, DECEASED -> List.of();
        };
    }

    static boolean canTransition(Types from, Types to) {
        return to != null && nextStatuses(from).contains(to);
    }

    /**
     * A change to this status must say why.
     */
    static boolean requiresReason(Types target) {
        return target != null && switch (target) {
            case ON_LEAVE, SUSPENDED, BLOCKED, WITHDRAWN, TRANSFERRED_OUT, EXPELLED, DECEASED -> true;
            default -> false;
        };
    }

    /**
     * Same as {@link #phase} {@code == ACTIVE}: attending the school.
     */
    static boolean isActive(Types status) {
        return status == Types.ENROLLED;
    }

    /**
     * The student is no longer (or never again) at the school without a new application.
     */
    static boolean isTerminal(Types status) {
        return status == Types.EXPELLED || status == Types.DECEASED || status == Types.ALUMNI
                || status == Types.WITHDRAWN || status == Types.TRANSFERRED_OUT;
    }

    static boolean isPreEnrollment(Types status) {
        return status == Types.PROSPECT || status == Types.CANDIDATE;
    }

    enum Types implements IEnum {
        /**
         * Contact or inquiry, no application yet.
         */
        PROSPECT("PROSPECT"),
        /**
         * Applying: at least one open enrollment in the admission process.
         */
        CANDIDATE("CANDIDATE"),
        /**
         * Attending: has a started enrollment.
         */
        ENROLLED("ENROLLED"),
        /**
         * Authorised absence for a period (medical leave, family leave). Enrollment stays open.
         */
        ON_LEAVE("ON_LEAVE"),
        /**
         * Temporarily excluded for disciplinary reasons.
         */
        SUSPENDED("SUSPENDED"),
        /**
         * Left the school: withdrawn by the family or dropped out.
         */
        WITHDRAWN("WITHDRAWN"),
        /**
         * Left for another school.
         */
        TRANSFERRED_OUT("TRANSFERRED_OUT"),
        /**
         * Permanently excluded.
         */
        EXPELLED("EXPELLED"),
        /**
         * Deceased.
         */
        DECEASED("DECEASED"),
        /**
         * Completed the cursus and left.
         */
        ALUMNI("ALUMNI"),
        /**
         * Administrative hold (unpaid fees, missing documents): enrollment and services are frozen until cleared.
         */
        BLOCKED("BLOCKED");

        private final String meaning;

        Types(String meaning) {
            this.meaning = meaning;
        }

        @Override
        public String meaning() {
            return meaning;
        }
    }

    /**
     * Coarse grouping used for filters and counters.
     */
    enum Phase {
        PRE_ADMISSION, ACTIVE, AWAY, LEFT, ALUMNI, ON_HOLD
    }
}
