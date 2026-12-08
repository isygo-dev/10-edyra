package eu.isygoit.ui.edyra.studio.context;

import eu.isygoit.dto.data.AcademicPeriodContextDto;
import eu.isygoit.dto.data.AcademicYearContextDto;
import eu.isygoit.enums.IEnumAcademicPeriodStatus;
import eu.isygoit.enums.IEnumSchoolYearStatus;

import java.time.LocalDate;

/**
 * The school year and period the teacher is working in. {@code period} is {@code null} for "whole year".
 *
 * <p>Everything a screen needs to scope its queries ({@link #yearCode()}, {@link #periodCode()}) and to tell the
 * teacher what they are looking at ({@link #timing}, {@link #isClosed()}) lives here, so that no screen re-derives it.
 */
public record AcademicSelection(AcademicYearContextDto year, AcademicPeriodContextDto period) {

    public enum Timing {PAST, CURRENT, FUTURE}

    public String yearCode() {
        return year.getCode();
    }

    /**
     * Code of the selected period, or {@code null} for the whole year.
     */
    public String periodCode() {
        return period == null ? null : period.getCode();
    }

    public boolean isWholeYear() {
        return period == null;
    }

    /**
     * Display name: the period's name, or the year's name for the whole year.
     */
    public String label() {
        return period == null ? year.getName() : period.getName();
    }

    public LocalDate startDate() {
        return period == null ? year.getStartDate() : period.getStartDate();
    }

    public LocalDate endDate() {
        return period == null ? year.getEndDate() : period.getEndDate();
    }

    /**
     * Where the selection stands relative to {@code today}. Unknown dates count as current: nothing is claimed.
     */
    public Timing timing(LocalDate today) {
        LocalDate start = startDate();
        LocalDate end = endDate();
        if (today == null || start == null || end == null) {
            return Timing.CURRENT;
        }
        if (end.isBefore(today)) {
            return Timing.PAST;
        }
        return start.isAfter(today) ? Timing.FUTURE : Timing.CURRENT;
    }

    /**
     * True when PILOT locks this period (or this school year for a whole-year selection): screens must be read-only.
     */
    public boolean isClosed() {
        return period == null
                ? year.getStatus() == IEnumSchoolYearStatus.Type.CLOSED
                : period.getStatus() == IEnumAcademicPeriodStatus.Types.CLOSED
                || year.getStatus() == IEnumSchoolYearStatus.Type.CLOSED;
    }

    /**
     * Same year and same period (codes), whatever the objects' identity.
     */
    public boolean sameAs(AcademicSelection other) {
        return other != null
                && yearCode().equalsIgnoreCase(other.yearCode())
                && java.util.Objects.equals(periodCode(), other.periodCode());
    }
}
