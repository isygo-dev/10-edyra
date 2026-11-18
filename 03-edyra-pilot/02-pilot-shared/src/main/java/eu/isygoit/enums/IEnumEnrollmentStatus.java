package eu.isygoit.enums;

import java.util.List;
import java.util.Set;

/**
 * Enrollment (yearly registration) status: where a registration stands from the first promise to its end.
 *
 * <pre>
 * PROMISE -> APPLICATION -> UNDER_REVIEW -> ACCEPTED -> PRE_ENROLLED -> CONFIRMED -> ACTIVE -> COMPLETED
 *                              |  ^             |            |             |          |  ^
 *                              v  |             v            v             v          v  |
 *                         WAITING_LIST       DECLINED / EXPIRED / CANCELLED        EXCHANGE
 * </pre>
 * Meaning of the registration stages: {@code ACCEPTED} the school made an offer; {@code PRE_ENROLLED} the seat is
 * reserved, deposit and documents still to come; {@code CONFIRMED} the file is complete and the start is planned;
 * {@code ACTIVE} the student attends.
 *
 * <p>This interface is the single source of the rules (allowed transitions, reasons, phases, capacity, tones) for
 * the server workflow and the screens alike. The server refuses any other change of status.
 */
public interface IEnumEnrollmentStatus {

    int STR_ENUM_SIZE = 15;
    /**
     * Statuses a newly created enrollment may start with (everything else is reached through the workflow).
     */
    List<Types> INITIAL = List.of(Types.PROMISE, Types.APPLICATION);
    /**
     * Seats really taken: the capacity of a class or level counts these.
     */
    Set<Types> CAPACITY_COMMITTED = Set.of(Types.CONFIRMED, Types.ACTIVE, Types.EXCHANGE);
    /**
     * Seats reserved, offered or hoped for: shown next to the committed ones, never counted as full. An accepted
     * enrollment (the school made an offer) holds a seat as much as a pre-enrolled one.
     */
    Set<Types> CAPACITY_PENDING = Set.of(Types.PROMISE, Types.ACCEPTED, Types.PRE_ENROLLED, Types.WAITING_LIST);

    static Phase phase(Types status) {
        if (status == null) {
            return Phase.ADMISSION;
        }
        return switch (status) {
            case PROMISE, APPLICATION, UNDER_REVIEW, WAITING_LIST, ACCEPTED -> Phase.ADMISSION;
            case PRE_ENROLLED, CONFIRMED -> Phase.REGISTRATION;
            case ACTIVE, EXCHANGE -> Phase.ATTENDING;
            case REJECTED, DECLINED, EXPIRED, COMPLETED, TRANSFERRED, WITHDRAWN, EXPELLED, CANCELLED -> Phase.CLOSED;
        };
    }

    static StatusTone.Types tone(Types status) {
        if (status == null) {
            return StatusTone.Types.NEUTRAL;
        }
        return switch (status) {
            case PROMISE -> StatusTone.Types.NEUTRAL;
            case APPLICATION, UNDER_REVIEW, ACCEPTED, PRE_ENROLLED -> StatusTone.Types.INFO;
            case WAITING_LIST, EXCHANGE, EXPIRED -> StatusTone.Types.WARNING;
            case CONFIRMED, ACTIVE, COMPLETED -> StatusTone.Types.SUCCESS;
            case REJECTED, DECLINED, EXPELLED, CANCELLED, WITHDRAWN -> StatusTone.Types.DANGER;
            case TRANSFERRED -> StatusTone.Types.NEUTRAL;
        };
    }

    /**
     * The statuses an enrollment may move to from {@code current}. Empty for a final status.
     */
    static List<Types> nextStatuses(Types current) {
        if (current == null) {
            return INITIAL;
        }
        return switch (current) {
            case PROMISE -> List.of(Types.APPLICATION, Types.EXPIRED, Types.CANCELLED);
            case APPLICATION -> List.of(Types.UNDER_REVIEW, Types.REJECTED, Types.CANCELLED);
            case UNDER_REVIEW -> List.of(Types.ACCEPTED, Types.WAITING_LIST, Types.REJECTED, Types.CANCELLED);
            case WAITING_LIST -> List.of(Types.ACCEPTED, Types.REJECTED, Types.CANCELLED);
            case ACCEPTED -> List.of(Types.PRE_ENROLLED, Types.DECLINED, Types.EXPIRED, Types.CANCELLED);
            case PRE_ENROLLED -> List.of(Types.CONFIRMED, Types.DECLINED, Types.CANCELLED);
            case CONFIRMED -> List.of(Types.ACTIVE, Types.DECLINED, Types.CANCELLED);
            case ACTIVE -> List.of(Types.EXCHANGE, Types.COMPLETED, Types.TRANSFERRED, Types.WITHDRAWN,
                    Types.EXPELLED, Types.CANCELLED);
            case EXCHANGE -> List.of(Types.ACTIVE, Types.COMPLETED, Types.TRANSFERRED, Types.WITHDRAWN);
            case REJECTED, DECLINED, EXPIRED, COMPLETED, TRANSFERRED, WITHDRAWN, EXPELLED, CANCELLED -> List.of();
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
            case REJECTED, DECLINED, CANCELLED, TRANSFERRED, WITHDRAWN, EXPELLED -> true;
            default -> false;
        };
    }

    /**
     * The registration is still going on: admission or registration stage.
     */
    static boolean isOpen(Types status) {
        Phase phase = status == null ? null : phase(status);
        return phase == Phase.ADMISSION || phase == Phase.REGISTRATION;
    }

    /**
     * No further change is possible.
     */
    static boolean isFinal(Types status) {
        return status != null && phase(status) == Phase.CLOSED;
    }

    /**
     * The student attends (or is on an exchange period).
     */
    static boolean isAttending(Types status) {
        return status != null && phase(status) == Phase.ATTENDING;
    }

    /**
     * The school admitted the student: the seat is reserved or taken.
     */
    static boolean isAdmitted(Types status) {
        return status == Types.PRE_ENROLLED || status == Types.CONFIRMED || isAttending(status);
    }

    /**
     * Leaving statuses: the student is gone, assignments must end.
     */
    static boolean endsAttendance(Types status) {
        return status == Types.COMPLETED || status == Types.TRANSFERRED || status == Types.WITHDRAWN
                || status == Types.EXPELLED || status == Types.CANCELLED;
    }

    enum Types implements IEnum {
        /**
         * The family intends to register (re-enrollment promise, pre-registration).
         */
        PROMISE("PROMISE"),
        /**
         * Application file received.
         */
        APPLICATION("APPLICATION"),
        /**
         * File being examined by the admission committee.
         */
        UNDER_REVIEW("UNDER_REVIEW"),
        /**
         * No seat yet: waiting for one to free up.
         */
        WAITING_LIST("WAITING_LIST"),
        /**
         * The school made an offer, waiting for the family.
         */
        ACCEPTED("ACCEPTED"),
        /**
         * The school refused the application.
         */
        REJECTED("REJECTED"),
        /**
         * The family refused the offer or backed out before the start.
         */
        DECLINED("DECLINED"),
        /**
         * The family did not answer before the offer deadline.
         */
        EXPIRED("EXPIRED"),
        /**
         * Seat reserved, deposit and documents pending.
         */
        PRE_ENROLLED("PRE_ENROLLED"),
        /**
         * File complete and start planned.
         */
        CONFIRMED("CONFIRMED"),
        /**
         * The student attends.
         */
        ACTIVE("ACTIVE"),
        /**
         * Exchange period abroad: the enrollment stays open.
         */
        EXCHANGE("EXCHANGE"),
        /**
         * The school year (or cycle) was completed.
         */
        COMPLETED("COMPLETED"),
        /**
         * The student left for another school during the year.
         */
        TRANSFERRED("TRANSFERRED"),
        /**
         * The family withdrew the student during the year.
         */
        WITHDRAWN("WITHDRAWN"),
        /**
         * Permanent disciplinary exclusion.
         */
        EXPELLED("EXPELLED"),
        /**
         * Administrative cancellation (duplicate, mistake, before the start).
         */
        CANCELLED("CANCELLED");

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
     * Coarse grouping used for filters, counters and the pipeline view.
     */
    enum Phase {
        ADMISSION, REGISTRATION, ATTENDING, CLOSED
    }
}
