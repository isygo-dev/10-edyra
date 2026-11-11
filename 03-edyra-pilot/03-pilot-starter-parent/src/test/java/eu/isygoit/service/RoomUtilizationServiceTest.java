package eu.isygoit.service;

import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.RoomSchoolYearClosedDate;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolSiteRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoomUtilizationServiceTest {

    private RoomRepository rooms;
    private TimeTableSlotRepository slots;
    private SchoolSiteRepository sites;
    private SchoolYearRepository schoolYears;
    private RoomUtilizationService service;

    @BeforeEach
    void setUp() {
        rooms = mock(RoomRepository.class);
        slots = mock(TimeTableSlotRepository.class);
        sites = mock(SchoolSiteRepository.class);
        schoolYears = mock(SchoolYearRepository.class);
        service = new RoomUtilizationService(rooms, slots, sites, schoolYears);
        SchoolYear year = new SchoolYear();
        year.setCode("YEAR-2026");
        year.setStartDate(LocalDate.of(2026, 1, 1));
        year.setEndDate(LocalDate.of(2026, 12, 31));
        when(schoolYears.findAllByTenant("school-a")).thenReturn(List.of(year));
    }

    @Test
    void countsActiveAndDraftHoursSeparatelyAndCalculatesTimeUtilization() {
        Room room = room("ROOM-1", IEnumRoomType.Types.CLASSROOM);
        room.setAvailabilityPeriods(List.of(availability(DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(12, 0))));
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(room));
        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of(
                slot("ROOM-1", timetable(IEnumTimetableStatus.Types.ACTIVE,
                                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 19)),
                        DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0)),
                slot("ROOM-1", timetable(IEnumTimetableStatus.Types.DRAFT,
                                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 19)),
                        DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(10, 30))));

        var report = service.report("school-a", LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 19), null, null);

        var row = report.getRooms().get(0);
        assertEquals(3, row.getActiveOccurrences());
        assertEquals("3.00", row.getActivePlannedHours().toPlainString());
        assertEquals(3, row.getDraftOccurrences());
        assertEquals("1.50", row.getDraftPlannedHours().toPlainString());
        assertEquals("12.00", row.getAvailableHours().toPlainString());
        assertEquals("25.00", row.getActiveTimeUtilizationPercent().toPlainString());
        assertTrue(row.isAvailabilityAvailable());
        assertTrue(row.isTimeUtilizationAvailable());
        assertFalse(row.isSeatHourUtilizationAvailable());
        assertFalse(report.isSiteFilterAvailable());
    }

    @Test
    void clipsOccurrencesToSelectedPeriodAndAppliesRoomTypeFilter() {
        Room classroom = room("ROOM-1", IEnumRoomType.Types.CLASSROOM);
        Room lab = room("ROOM-2", IEnumRoomType.Types.LABORATORY);
        lab.setAvailabilityPeriods(List.of(availability(DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(12, 0))));
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(classroom, lab));
        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of(
                slot("ROOM-1", timetable(IEnumTimetableStatus.Types.ACTIVE,
                                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 19)),
                        DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0))));

        var report = service.report("school-a", LocalDate.of(2026, 1, 6),
                LocalDate.of(2026, 1, 11), IEnumRoomType.Types.LABORATORY, null);

        assertEquals(1, report.getRooms().size());
        assertEquals("ROOM-2", report.getRooms().get(0).getCode());
        assertEquals(0, report.getRooms().get(0).getActiveOccurrences());
        assertEquals("0.00", report.getRooms().get(0).getActivePlannedHours().toPlainString());
    }

    @Test
    void marksPlannedHoursUnavailableWhenAnActiveSlotHasNoValidDates() {
        Room room = room("ROOM-1", IEnumRoomType.Types.CLASSROOM);
        TimeTable timetable = timetable(IEnumTimetableStatus.Types.ACTIVE, null, null);
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(room));
        when(slots.findAllWithTimetableByTenant("school-a"))
                .thenReturn(List.of(slot("ROOM-1", timetable, DayOfWeek.MONDAY,
                        LocalTime.of(9, 0), LocalTime.of(10, 0))));

        var report = service.report("school-a", LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 11), null, null);

        assertFalse(report.getRooms().get(0).isPlannedHoursAvailable());
        assertEquals(0, report.getRooms().get(0).getActiveOccurrences());
    }

    @Test
    void rejectsInvalidDateRangesAndUnknownSites() {
        assertThrows(ResponseStatusException.class, () -> service.report("school-a",
                LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 1), null, null));
        assertThrows(ResponseStatusException.class, () -> service.report("school-a",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2), null, "MISSING"));
    }

    @Test
    void mergesOverlappingAvailabilityAndExcludesClosedDaysFromDenominator() {
        Room room = room("ROOM-1", IEnumRoomType.Types.CLASSROOM);
        room.setAvailabilityPeriods(List.of(
                availability(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0)),
                availability(DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(14, 0))));
        room.setSchoolYearClosedDates(List.of(
                new RoomSchoolYearClosedDate("YEAR-2026", LocalDate.of(2026, 1, 5))));
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(room));
        TimeTableSlot slot = slot("ROOM-1", timetable(IEnumTimetableStatus.Types.ACTIVE,
                        LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 12)),
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0));
        slot.setExpectedHeadcount(15);
        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of(slot));

        var row = service.report("school-a", LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 12), null, null).getRooms().get(0);

        assertEquals("6.00", row.getAvailableHours().toPlainString());
        assertEquals("33.33", row.getActiveTimeUtilizationPercent().toPlainString());
        assertEquals("16.67", row.getActiveSeatHourUtilizationPercent().toPlainString());
    }

    @Test
    void defaultsToAllDayAvailabilityAndKeepsSeatRateUnavailableWhenHeadcountIsMissing() {
        Room room = room("ROOM-1", IEnumRoomType.Types.CLASSROOM);
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(room));
        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of(
                slot("ROOM-1", timetable(IEnumTimetableStatus.Types.ACTIVE,
                                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 5)),
                        DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0))));

        var row = service.report("school-a", LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 5), null, null).getRooms().get(0);

        assertTrue(row.isAvailabilityAvailable());
        assertTrue(row.isTimeUtilizationAvailable());
        assertFalse(row.isSeatHourUtilizationAvailable());
        assertEquals("24.00", row.getAvailableHours().toPlainString());
        assertEquals("4.17", row.getActiveTimeUtilizationPercent().toPlainString());
        assertEquals(null, row.getActiveSeatHourUtilizationPercent());
    }

    @Test
    void closedDatesReduceAllDayAvailabilityWhenNoWeeklyPeriodsAreConfigured() {
        Room room = room("ROOM-1", IEnumRoomType.Types.CLASSROOM);
        room.setSchoolYearClosedDates(List.of(
                new RoomSchoolYearClosedDate("YEAR-2026", LocalDate.of(2026, 1, 5))));
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(room));
        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of());

        var row = service.report("school-a", LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 6), null, null).getRooms().get(0);

        assertTrue(row.isAvailabilityAvailable());
        assertEquals("24.00", row.getAvailableHours().toPlainString());
    }

    @Test
    void filtersByTenantScopedSiteAndReportsWhetherSiteFilteringIsAvailable() {
        Room north = room("ROOM-N", IEnumRoomType.Types.CLASSROOM);
        north.setSite("SITE-NORTH");
        Room south = room("ROOM-S", IEnumRoomType.Types.CLASSROOM);
        south.setSite("SITE-SOUTH");
        when(sites.countByTenantAndCode("school-a", "SITE-NORTH")).thenReturn(1L);
        when(sites.countByTenant("school-a")).thenReturn(2L);
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(north, south));
        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of());

        var report = service.report("school-a", LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 11), null, "SITE-NORTH");

        assertTrue(report.isSiteFilterAvailable());
        assertEquals(1, report.getRooms().size());
        assertEquals("ROOM-N", report.getRooms().get(0).getCode());
    }

    private Room room(String code, IEnumRoomType.Types type) {
        return Room.builder()
                .id(1L)
                .code(code)
                .name(code)
                .type(type)
                .capacity(30)
                .status(IEnumRoomStatus.Types.AVAILABLE)
                .equipment(List.of("Projector"))
                .availabilityPeriods(List.of())
                .closedDates(List.of())
                .build();
    }

    private RoomAvailabilityPeriod availability(DayOfWeek day, LocalTime start, LocalTime end) {
        return new RoomAvailabilityPeriod(day, start, end, null, null, "YEAR-2026");
    }

    private TimeTable timetable(IEnumTimetableStatus.Types status, LocalDate start, LocalDate end) {
        return TimeTable.builder()
                .status(status)
                .startDate(start)
                .endDate(end)
                .build();
    }

    private TimeTableSlot slot(String roomCode, TimeTable timetable, DayOfWeek day,
                               LocalTime start, LocalTime end) {
        TimeTableSlot slot = new TimeTableSlot();
        slot.setRoom(roomCode);
        slot.setTimeTableRef(timetable);
        slot.setDayOfWeek(day);
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setStatus(IEnumTimeSlotStatus.Types.SCHEDULED);
        return slot;
    }
}
