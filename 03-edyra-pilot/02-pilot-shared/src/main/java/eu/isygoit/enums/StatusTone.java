package eu.isygoit.enums;

/**
 * Semantic colour of a status for display (tags, chips, pipeline columns). Presentation hint only: the meaning
 * of a status never depends on its tone.
 */
public enum StatusTone {
    /**
     * Not started, neutral or archived.
     */
    NEUTRAL,
    /**
     * In progress, nothing to decide yet.
     */
    INFO,
    /**
     * Healthy, positive outcome.
     */
    SUCCESS,
    /**
     * Needs attention, temporary or reversible problem.
     */
    WARNING,
    /**
     * Negative or irreversible outcome.
     */
    DANGER
}
