package eu.isygoit.enums;

import java.util.Locale;
import java.util.Set;

/**
 * Status of a timetable Plan run. The first ten values are exactly the statuses sent by the Plan service
 * (its {@code IEnumJobStatusCode.Types}); {@link #APPLY_FAILED} is the only one Pilot adds, when a finished Plan result
 * could not be turned into timetables. A test keeps this list aligned with Plan.
 */
public enum PlanRunStatus {
    CREATED(false, true),
    ACCEPTED(false, true),
    VALIDATING(false, true),
    NORMALIZING(false, true),
    SOLVING(false, true),
    STOPPING(false, true),
    SUCCEEDED(true, false),
    INFEASIBLE(true, false),
    FAILED(true, false),
    CANCELLED(true, false),
    APPLY_FAILED(true, false);

    /**
     * Statuses of runs that are finished (Plan will not change them any more).
     */
    public static final Set<String> TERMINAL = Set.of(
            "SUCCEEDED", "INFEASIBLE", "FAILED", "CANCELLED", "APPLY_FAILED");

    private final boolean terminal;
    private final boolean resumable;

    PlanRunStatus(boolean terminal, boolean resumable) {
        this.terminal = terminal;
        this.resumable = resumable;
    }

    public static PlanRunStatus parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            return null;
        }
    }

    public static boolean isTerminal(String value) {
        PlanRunStatus status = parse(value);
        return status != null && status.terminal;
    }

    /**
     * True while the run is still being computed by Plan, so its status can be fetched again ("resume").
     */
    public static boolean isResumable(String value) {
        PlanRunStatus status = parse(value);
        return status != null && status.resumable;
    }

    /**
     * True while Plan is working on the job (validating, normalizing, solving or stopping): it can no longer simply be
     * cancelled, only stopped.
     */
    public static boolean isRunning(String value) {
        PlanRunStatus status = parse(value);
        return status == VALIDATING || status == NORMALIZING || status == SOLVING || status == STOPPING;
    }

    /**
     * Key suffix of the i18n label of the status ({@code timetable.planning.generation.state.<suffix>}).
     */
    public String stateKey() {
        return switch (this) {
            case CREATED, ACCEPTED -> "queued";
            case VALIDATING, NORMALIZING, SOLVING -> "running";
            case STOPPING -> "stopping";
            case SUCCEEDED -> "completed";
            case INFEASIBLE -> "infeasible";
            case FAILED -> "failed";
            case CANCELLED -> "cancelled";
            case APPLY_FAILED -> "applyFailed";
        };
    }
}
