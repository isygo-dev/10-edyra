package eu.isygoit.service;

import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import eu.isygoit.model.Room;
import eu.isygoit.model.Staff;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.model.Teacher;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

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
        PdfReader reader = new PdfReader(pdf);
        try {
            assertEquals(PageSize.A4.getHeight(), reader.getPageSizeWithRotation(1).getWidth(), 0.1f);
            assertEquals(PageSize.A4.getWidth(), reader.getPageSizeWithRotation(1).getHeight(), 0.1f);
        } finally {
            reader.close();
        }
        assertTrue(extractText(pdf).contains("Autumn timetable"));
    }

    @Test
    void rendersTeacherAndRoomNamesInsteadOfTheirCodes() throws Exception {
        Teacher teacher = Teacher.builder()
                .code("TEACHER-1")
                .staffRef(Staff.builder().firstName("Amina").lastName("Ben Salah").build())
                .build();
        Room room = Room.builder().code("ROOM-1").name("Room 101").build();
        TimeTable timetable = TimeTable.builder()
                .name("Autumn timetable")
                .slots(List.of(TimeTableSlot.builder()
                        .dayOfWeek(DayOfWeek.MONDAY)
                        .startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(12, 0))
                        .title("Mathematics — First Year (SCL000004)")
                        .teacher("TEACHER-1")
                        .teacherRef(teacher)
                        .owner("TEACHER-1")
                        .room("ROOM-1")
                        .roomRef(room)
                        .location("ROOM-1")
                        .build()))
                .build();

        String text = extractText(generator.generate(timetable, "Class 1"));

        assertTrue(text.contains("Amina Ben Salah"));
        assertTrue(text.contains("Room 101"));
        assertTrue(text.contains("Mathematics"));
        assertFalse(text.contains("First Year"));
        assertFalse(text.contains("TEACHER-1"));
        assertFalse(text.contains("ROOM-1"));
    }

    @Test
    void rendersScheduleAsDaysByTimeMatrixAndCleansGeneratedTitle() throws Exception {
        LocaleContextHolder.setLocale(Locale.FRENCH);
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
                                .title("Mathematics")
                                .subject("Mathematics")
                                .owner("TEACHER-1")
                                .location("Building A")
                                .build(),
                        TimeTableSlot.builder()
                                .dayOfWeek(DayOfWeek.TUESDAY)
                                .startTime(LocalTime.of(9, 0))
                                .endTime(LocalTime.of(10, 0))
                                .title("Physics")
                                .subject("Physics")
                                .teacher("TEACHER-2")
                                .room("ROOM-2")
                                .build(),
                        TimeTableSlot.builder()
                                .dayOfWeek(DayOfWeek.MONDAY)
                                .startTime(LocalTime.of(10, 0))
                                .endTime(LocalTime.of(11, 30))
                                .title("History")
                                .subject("History")
                                .build()))
                .build();

        String text;
        try {
            text = extractText(generator.generate(timetable, "Class 1"));
        } finally {
            LocaleContextHolder.resetLocaleContext();
        }

        assertTrue(text.contains("Emploi du temps - Class 1"));
        assertFalse(text.contains("null-v1793809974248"));
        assertTrue(text.contains("Lundi"));
        assertTrue(text.contains("Mardi"));
        assertTrue(text.contains("Mercredi"));
        assertTrue(text.contains("Jeudi"));
        assertTrue(text.contains("Vendredi"));
        assertTrue(text.contains("Samedi"));
        assertTrue(text.contains("Dimanche"));
        assertTrue(text.contains("7h"));
        assertTrue(text.contains("8:30h"));
        assertTrue(text.contains("20h"));
        assertTrue(text.contains("Mathematics"));
        assertTrue(text.contains("Physics"));
        assertTrue(text.contains("History"));
        assertTrue(text.contains("Building A"));
        assertTrue(text.contains("TEACHER-1"));
        assertTrue(text.contains("ROOM-2"));
        assertTrue(text.contains("TEACHER-2"));
        assertTrue(text.contains("09:00 – 10:00"));
        assertTrue(text.contains("10:00 – 11:30"));
    }

    @Test
    void embedsArabicFontForLocalizedWeekdayLabels() throws Exception {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("ar-SA"));
        try {
            byte[] pdf = generator.generate(
                    TimeTable.builder().name("الجدول الزمني").slots(List.of()).build(), "");
            String rawPdf = new String(pdf, StandardCharsets.ISO_8859_1);
            assertTrue(rawPdf.contains("NotoNaskhArabic"));
        } finally {
            LocaleContextHolder.resetLocaleContext();
        }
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
