package eu.isygoit.ui.edyra.studio.context;

import eu.isygoit.api.AcademicContextServiceApi;
import eu.isygoit.async.AsyncTestSupport;
import eu.isygoit.dto.data.AcademicContextDto;
import eu.isygoit.dto.data.AcademicPeriodContextDto;
import eu.isygoit.dto.data.AcademicYearContextDto;
import eu.isygoit.enums.IEnumAcademicDefaultReason;
import eu.isygoit.enums.IEnumAcademicPeriodStatus;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AcademicContextHolderTest {

    private final AtomicInteger calls = new AtomicInteger();
    private AcademicContextDto answer;
    private RuntimeException failure;
    private AcademicContextHolder holder;

    @BeforeEach
    void setUp() {
        AsyncTestSupport.useDirectExecutor();
        AcademicContextServiceApi api = () -> {
            calls.incrementAndGet();
            if (failure != null) {
                throw failure;
            }
            return ResponseEntity.ok(answer);
        };
        holder = new AcademicContextHolder(api);
        answer = context("T2");
    }

    @Test
    void firstLoadSelectsPilotsDefaultAndNotifiesOnce() {
        List<AcademicSelection> seen = new ArrayList<>();
        holder.addSelectionListener(seen::add);

        AcademicContextResult result = holder.load().join();

        assertTrue(result.isReady());
        assertEquals("SY2025", holder.selection().yearCode());
        assertEquals("T2", holder.selection().periodCode());
        assertEquals(1, seen.size());
        assertEquals(AcademicSelection.Timing.CURRENT, holder.selection().timing(holder.today()));
    }

    @Test
    void loadIsCachedAndFailureIsNot() {
        holder.load().join();
        holder.load().join();
        assertEquals(1, calls.get());

        AcademicContextHolder fresh = new AcademicContextHolder(() -> {
            throw new IllegalStateException("down");
        });
        AcademicContextResult down = fresh.load().join();
        assertEquals(AcademicContextResult.Status.UNAVAILABLE, down.status());
        assertNotNull(down.reference());
        assertNull(fresh.current());
        assertNull(fresh.selection());
    }

    @Test
    void noSchoolYearIsAnEmptyStateNotAnError() {
        answer = AcademicContextDto.builder().today(LocalDate.parse("2026-02-10")).years(List.of())
                .defaultReason(IEnumAcademicDefaultReason.Types.NONE).build();

        AcademicContextResult result = holder.load().join();

        assertEquals(AcademicContextResult.Status.EMPTY, result.status());
        assertNull(holder.selection());
    }

    @Test
    void selectingAnotherPeriodNotifiesAndPastPeriodIsFlagged() {
        holder.load().join();
        List<AcademicSelection> seen = new ArrayList<>();
        holder.addSelectionListener(seen::add);

        holder.select("SY2025", "T1");

        assertEquals("T1", holder.selection().periodCode());
        assertEquals(AcademicSelection.Timing.PAST, holder.selection().timing(holder.today()));
        assertTrue(holder.selection().isClosed(), "T1 is CLOSED in the fixture");
        assertEquals(1, seen.size());

        holder.select("SY2025", "T1");
        assertEquals(1, seen.size(), "selecting the same thing again is not a change");
    }

    @Test
    void wholeYearSelectionHasNoPeriodCode() {
        holder.load().join();

        holder.select("SY2025", null);

        assertTrue(holder.selection().isWholeYear());
        assertNull(holder.selection().periodCode());
        assertEquals("School year 2025", holder.selection().label());
    }

    @Test
    void changingYearProposesThatYearsCurrentOrNearestPeriod() {
        holder.load().join();

        holder.selectYear("SY2024");

        assertEquals("SY2024", holder.selection().yearCode());
        assertEquals("P3", holder.selection().periodCode(), "no period contains today in SY2024: the last past one");
    }

    @Test
    void unknownYearOrPeriodIsRejectedAndSelectionUnchanged() {
        holder.load().join();

        assertThrows(IllegalArgumentException.class, () -> holder.select("NOPE", null));
        assertThrows(IllegalArgumentException.class, () -> holder.select("SY2025", "NOPE"));
        assertThrows(IllegalArgumentException.class, () -> holder.selectYear("NOPE"));
        assertEquals("T2", holder.selection().periodCode());
    }

    @Test
    void selectBeforeLoadIsAnIllegalState() {
        assertThrows(IllegalStateException.class, () -> holder.select("SY2025", "T1"));
    }

    @Test
    void refreshKeepsTheTeachersChoiceWhenItStillExists() {
        holder.load().join();
        holder.select("SY2025", "T1");

        holder.refresh().join();

        assertEquals("T1", holder.selection().periodCode());
        assertEquals(2, calls.get());
    }

    @Test
    void refreshFallsBackToTheDefaultWhenTheChoiceDisappeared() {
        holder.load().join();
        holder.select("SY2025", "T1");
        answer = AcademicContextDto.builder().today(LocalDate.parse("2026-02-10"))
                .years(List.of(year("SY2025", "School year 2025", "2025-09-01", "2026-06-30",
                        period("T2", "2026-01-05", "2026-03-27", IEnumAcademicPeriodStatus.Types.OPEN))))
                .defaultYearCode("SY2025").defaultPeriodCode("T2")
                .defaultReason(IEnumAcademicDefaultReason.Types.CURRENT).build();

        holder.refresh().join();

        assertEquals("T2", holder.selection().periodCode());
    }

    @Test
    void upcomingAndWholeYearTimingAndClosedStatus() {
        holder.load().join();
        LocalDate today = holder.today();

        assertEquals(AcademicSelection.Timing.FUTURE, holder.selection().timing(LocalDate.parse("2025-10-01").minusYears(1)));
        holder.select("SY2025", "T3");
        assertEquals(AcademicSelection.Timing.FUTURE, holder.selection().timing(today));
        assertFalse(holder.selection().isClosed());
    }

    // ---------------------------------------------------------------- fixtures

    private static AcademicContextDto context(String defaultPeriod) {
        return AcademicContextDto.builder()
                .today(LocalDate.parse("2026-02-10"))
                .years(List.of(
                        year("SY2025", "School year 2025", "2025-09-01", "2026-06-30",
                                period("T1", "2025-09-01", "2025-12-19", IEnumAcademicPeriodStatus.Types.CLOSED),
                                period("T2", "2026-01-05", "2026-03-27", IEnumAcademicPeriodStatus.Types.OPEN),
                                period("T3", "2026-04-13", "2026-06-30", IEnumAcademicPeriodStatus.Types.PLANNED)),
                        year("SY2024", "School year 2024", "2024-09-01", "2025-06-30",
                                period("P1", "2024-09-01", "2024-12-20", IEnumAcademicPeriodStatus.Types.CLOSED),
                                period("P3", "2025-04-14", "2025-06-30", IEnumAcademicPeriodStatus.Types.CLOSED))))
                .defaultYearCode("SY2025")
                .defaultPeriodCode(defaultPeriod)
                .defaultReason(IEnumAcademicDefaultReason.Types.CURRENT)
                .build();
    }

    private static AcademicYearContextDto year(String code, String name, String start, String end,
                                               AcademicPeriodContextDto... periods) {
        return AcademicYearContextDto.builder().code(code).name(name)
                .startDate(LocalDate.parse(start)).endDate(LocalDate.parse(end))
                .status(IEnumSchoolYearStatus.Type.OPEN).periods(List.of(periods)).build();
    }

    private static AcademicPeriodContextDto period(String code, String start, String end,
                                                   IEnumAcademicPeriodStatus.Types status) {
        return AcademicPeriodContextDto.builder().code(code).name(code)
                .type(IEnumAcademicPeriodType.Types.TRIMESTER)
                .startDate(LocalDate.parse(start)).endDate(LocalDate.parse(end)).status(status).build();
    }
}
