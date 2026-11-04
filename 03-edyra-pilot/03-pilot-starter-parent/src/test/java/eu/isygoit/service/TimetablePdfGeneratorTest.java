package eu.isygoit.service;

import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TimetablePdfGeneratorTest {

    private final TimetablePdfGenerator generator = new TimetablePdfGenerator();

    @Test
    void rendersTimetableAsPdf() throws Exception {
        TimeTable timetable = TimeTable.builder()
                .name("Autumn timetable")
                .schoolClass("CLASS-1")
                .startDate(LocalDate.of(2026, 9, 1))
                .endDate(LocalDate.of(2027, 6, 30))
                .slots(List.of(TimeTableSlot.builder()
                        .dayOfWeek(DayOfWeek.MONDAY)
                        .startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(10, 0))
                        .subject("MATH")
                        .teacher("TEACHER-1")
                        .room("ROOM-1")
                        .location("Building A")
                        .build()))
                .build();

        byte[] pdf = generator.generate(timetable, "Class 1");

        assertTrue(new String(pdf, StandardCharsets.ISO_8859_1).startsWith("%PDF-"));
    }
}
