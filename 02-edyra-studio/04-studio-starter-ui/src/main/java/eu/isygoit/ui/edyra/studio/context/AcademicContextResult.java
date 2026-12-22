package eu.isygoit.ui.edyra.studio.context;

import eu.isygoit.dto.data.AcademicContextDto;

/**
 * Outcome of loading the school years and periods, as the STUDIO screens consume it.
 *
 * @param status    what happened
 * @param context   PILOT's answer; {@code null} only when {@code UNAVAILABLE}
 * @param reference short support reference logged together with the failure; only when {@code UNAVAILABLE}
 */
public record AcademicContextResult(Status status, AcademicContextDto context, String reference) {

    public static AcademicContextResult of(AcademicContextDto dto) {
        if (dto == null || dto.getYears() == null) {
            return unavailable("empty-answer");
        }
        return new AcademicContextResult(dto.getYears().isEmpty() ? Status.EMPTY : Status.READY, dto, null);
    }

    public static AcademicContextResult unavailable(String reference) {
        return new AcademicContextResult(Status.UNAVAILABLE, null, reference);
    }

    public boolean isReady() {
        return status == Status.READY;
    }

    public enum Status {
        /**
         * At least one school year exists and a selection is available.
         */
        READY,
        /**
         * PILOT answered but no school year is configured: a legitimate empty state, not an error.
         */
        EMPTY,
        /**
         * PILOT could not be reached or answered with an error: never shown as empty.
         */
        UNAVAILABLE
    }
}
