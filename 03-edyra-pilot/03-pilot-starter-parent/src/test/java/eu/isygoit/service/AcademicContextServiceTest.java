package eu.isygoit.service;

import eu.isygoit.dto.data.AcademicContextDto;
import eu.isygoit.enums.IEnumAcademicDefaultReason;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.model.SchoolYear;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AcademicContextServiceTest {

    private static final SchoolYear Y2526 = year("SY2025", "2025-09-01", "2026-06-30");
    private static final SchoolYear Y2425 = year("SY2024", "2024-09-01", "2025-06-30");
    private static final List<AcademicPeriod> TERMS = List.of(
            period("T1", "SY2025", "2025-09-01", "2025-12-19", IEnumAcademicPeriodType.Types.TRIMESTER),
            period("T2", "SY2025", "2026-01-05", "2026-03-27", IEnumAcademicPeriodType.Types.TRIMESTER),
            period("T3", "SY2025", "2026-04-13", "2026-06-30", IEnumAcademicPeriodType.Types.TRIMESTER));

    @Test
    void periodContainingTodayIsCurrent() {
        AcademicContextDto dto = AcademicContextService.build(List.of(Y2425, Y2526), TERMS, date("2026-02-10"));

        assertEquals("SY2025", dto.getDefaultYearCode());
        assertEquals("T2", dto.getDefaultPeriodCode());
        assertEquals(IEnumAcademicDefaultReason.Types.CURRENT, dto.getDefaultReason());
    }

    @Test
    void gapBetweenPeriodsProposesTheNextOneAndFlagsIt() {
        AcademicContextDto dto = AcademicContextService.build(List.of(Y2526), TERMS, date("2025-12-24"));

        assertEquals("T2", dto.getDefaultPeriodCode());
        assertEquals(IEnumAcademicDefaultReason.Types.UPCOMING, dto.getDefaultReason());
    }

    @Test
    void afterTheLastPeriodProposesTheLastPastOne() {
        AcademicContextDto dto = AcademicContextService.build(List.of(Y2526), TERMS, date("2026-07-20"));

        assertEquals("T3", dto.getDefaultPeriodCode());
        assertEquals(IEnumAcademicDefaultReason.Types.LAST_PAST, dto.getDefaultReason());
    }

    @Test
    void overlappingPeriodsPickTheOneThatStartedLast() {
        List<AcademicPeriod> periods = List.of(
                period("S1", "SY2025", "2025-09-01", "2026-01-31", IEnumAcademicPeriodType.Types.SEMESTER),
                period("M3", "SY2025", "2026-01-12", "2026-02-20", IEnumAcademicPeriodType.Types.MODULE));

        assertEquals("M3", AcademicContextService.build(List.of(Y2526), periods, date("2026-01-20")).getDefaultPeriodCode());
    }

    @Test
    void fullYearPeriodIsNotListedAndWholeYearIsProposedWhenNothingElseExists() {
        List<AcademicPeriod> periods = List.of(
                period("FY", "SY2025", "2025-09-01", "2026-06-30", IEnumAcademicPeriodType.Types.YEAR));

        AcademicContextDto dto = AcademicContextService.build(List.of(Y2526), periods, date("2026-02-10"));

        assertEquals(0, dto.getYears().get(0).getPeriods().size());
        assertEquals("SY2025", dto.getDefaultYearCode());
        assertNull(dto.getDefaultPeriodCode());
        assertEquals(IEnumAcademicDefaultReason.Types.CURRENT, dto.getDefaultReason());
    }

    @Test
    void yearsAreListedMostRecentFirstAndPeriodsChronologically() {
        AcademicContextDto dto = AcademicContextService.build(List.of(Y2425, Y2526), TERMS, date("2026-02-10"));

        assertEquals(List.of("SY2025", "SY2024"), dto.getYears().stream().map(y -> y.getCode()).toList());
        assertEquals(List.of("T1", "T2", "T3"),
                dto.getYears().get(0).getPeriods().stream().map(p -> p.getCode()).toList());
    }

    @Test
    void periodsOfUnknownYearOrWithoutDatesAreIgnored() {
        List<AcademicPeriod> periods = List.of(
                period("X1", "SY-UNKNOWN", "2026-01-01", "2026-03-01", IEnumAcademicPeriodType.Types.TRIMESTER),
                period("X2", "SY2025", null, null, IEnumAcademicPeriodType.Types.TRIMESTER));

        AcademicContextDto dto = AcademicContextService.build(List.of(Y2526), periods, date("2026-02-10"));

        assertEquals(0, dto.getYears().get(0).getPeriods().size());
        assertNull(dto.getDefaultPeriodCode());
        assertEquals("SY2025", dto.getDefaultYearCode());
    }

    @Test
    void nothingConfiguredGivesNone() {
        AcademicContextDto dto = AcademicContextService.build(List.of(), List.of(), date("2026-02-10"));

        assertEquals(IEnumAcademicDefaultReason.Types.NONE, dto.getDefaultReason());
        assertNull(dto.getDefaultYearCode());
        assertEquals(0, dto.getYears().size());
    }

    private static SchoolYear year(String code, String start, String end) {
        SchoolYear year = new SchoolYear();
        year.setCode(code);
        year.setName(code);
        year.setStartDate(date(start));
        year.setEndDate(date(end));
        return year;
    }

    private static AcademicPeriod period(String code, String yearCode, String start, String end,
                                         IEnumAcademicPeriodType.Types type) {
        AcademicPeriod period = new AcademicPeriod();
        period.setCode(code);
        period.setName(code);
        period.setSchoolYear(yearCode);
        period.setType(type);
        period.setStartDate(start == null ? null : date(start));
        period.setEndDate(end == null ? null : date(end));
        return period;
    }

    private static LocalDate date(String iso) {
        return LocalDate.parse(iso);
    }
}
