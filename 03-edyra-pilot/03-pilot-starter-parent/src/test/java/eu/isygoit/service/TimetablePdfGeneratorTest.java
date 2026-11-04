package eu.isygoit.service;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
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
        assertTrue(extractText(pdf).contains("Autumn timetable"));
    }

    @Test
    void rendersScheduleAsDaysByTimeMatrixAndCleansGeneratedTitle() throws Exception {
        TimeTable timetable = TimeTable.builder()
                .name("Emploi du temps - null-v1793809974248")
                .schoolClass("CLASS-1")
                .startDate(LocalDate.of(2026, 9, 1))
                .endDate(LocalDate.of(2027, 6, 30))
                .slots(List.of(
                        TimeTableSlot.builder()
                                .dayOfWeek(DayOfWeek.MONDAY)
                                .startTime(LocalTime.of(9, 0))
                                .endTime(LocalTime.of(10, 0))
                                .subject("Mathematics")
                                .teacher("TEACHER-1")
                                .room("ROOM-1")
                                .build(),
                        TimeTableSlot.builder()
                                .dayOfWeek(DayOfWeek.TUESDAY)
                                .startTime(LocalTime.of(9, 0))
                                .endTime(LocalTime.of(10, 0))
                                .subject("Physics")
                                .teacher("TEACHER-2")
                                .room("ROOM-2")
                                .build(),
                        TimeTableSlot.builder()
                                .dayOfWeek(DayOfWeek.MONDAY)
                                .startTime(LocalTime.of(10, 0))
                                .endTime(LocalTime.of(11, 0))
                                .subject("History")
                                .build()))
                .build();

        String text = extractText(generator.generate(timetable, "Class 1"));

        assertTrue(text.contains("Emploi du temps - Class 1"));
        assertFalse(text.contains("null-v1793809974248"));
        assertTrue(text.contains("MONDAY"));
        assertTrue(text.contains("TUESDAY"));
        assertTrue(text.contains("09:00 - 10:00"));
        assertTrue(text.contains("10:00 - 11:00"));
        assertTrue(text.contains("Mathematics"));
        assertTrue(text.contains("Physics"));
        assertTrue(text.contains("History"));
    }

    private String extractText(byte[] pdf) throws IOException {
        PdfReader reader = new PdfReader(pdf);
        try {
            return PdfTextExtractor.getTextFromPage(reader, 1);
        } finally {
            reader.close();
        }
    }
}
