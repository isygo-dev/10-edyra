package eu.isygoit.service;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Component
public class TimetablePdfGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final BaseColor PRIMARY_COLOR = new BaseColor(12, 102, 228);
    private static final BaseColor TEXT_COLOR = new BaseColor(23, 43, 77);
    private static final BaseColor TIME_COLOR = new BaseColor(233, 242, 255);
    private static final BaseColor GRID_COLOR = new BaseColor(224, 227, 233);
    private static final BaseColor MUTED_COLOR = new BaseColor(68, 84, 111);

    public byte[] generate(TimeTable timetable, String className) throws DocumentException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 28, 28, 28, 28);
        PdfWriter.getInstance(document, output);
        try {
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 19, TEXT_COLOR);
            Font detailFont = FontFactory.getFont(FontFactory.HELVETICA, 9, MUTED_COLOR);
            Paragraph title = new Paragraph(displayTitle(timetable.getName(), className,
                    timetable.getSchoolClass()), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(5);
            document.add(title);

            String dates = formatDate(timetable.getStartDate()) + " - " + formatDate(timetable.getEndDate());
            Paragraph details = new Paragraph("Class: " + value(className) + " ("
                    + value(timetable.getSchoolClass()) + ")    |    " + dates, detailFont);
            details.setAlignment(Element.ALIGN_CENTER);
            details.setSpacingAfter(16);
            document.add(details);

            List<TimeTableSlot> slots = timetable.getSlots() == null ? List.of() : timetable.getSlots().stream()
                    .filter(Objects::nonNull)
                    .filter(slot -> slot.getDayOfWeek() != null
                            && slot.getStartTime() != null
                            && slot.getEndTime() != null)
                    .toList();
            List<DayOfWeek> days = days(slots);
            List<TimeRange> periods = periods(slots);

            float[] widths = new float[days.size() + 1];
            widths[0] = 1.15f;
            for (int i = 1; i < widths.length; i++) {
                widths[i] = 2.4f;
            }
            PdfPTable table = new PdfPTable(widths);
            table.setWidthPercentage(100);
            table.setHeaderRows(1);
            table.setSplitRows(true);
            table.setSpacingBefore(2);
            table.addCell(headerCell("TIME"));
            for (DayOfWeek day : days) {
                table.addCell(headerCell(day.getDisplayName(TextStyle.FULL, Locale.ENGLISH).toUpperCase(Locale.ROOT)));
            }

            if (periods.isEmpty()) {
                PdfPCell emptyPeriod = new PdfPCell(new Phrase("No scheduled classes",
                        FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, MUTED_COLOR)));
                emptyPeriod.setColspan(days.size() + 1);
                emptyPeriod.setHorizontalAlignment(Element.ALIGN_CENTER);
                emptyPeriod.setPadding(14);
                emptyPeriod.setBorderColor(GRID_COLOR);
                table.addCell(emptyPeriod);
            } else {
                Map<TimeRange, Map<DayOfWeek, List<TimeTableSlot>>> matrix = groupSlots(slots);
                for (TimeRange period : periods) {
                    table.addCell(timeCell(period));
                    Map<DayOfWeek, List<TimeTableSlot>> daySlots = matrix.getOrDefault(period, Map.of());
                    for (DayOfWeek day : days) {
                        table.addCell(scheduleCell(daySlots.getOrDefault(day, List.of())));
                    }
                }
            }
            document.add(table);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        return output.toByteArray();
    }

    private List<DayOfWeek> days(List<TimeTableSlot> slots) {
        List<DayOfWeek> days = slots.stream()
                .map(TimeTableSlot::getDayOfWeek)
                .distinct()
                .sorted()
                .toList();
        return days.isEmpty()
                ? List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
                : days;
    }

    private List<TimeRange> periods(List<TimeTableSlot> slots) {
        return slots.stream()
                .map(slot -> new TimeRange(slot.getStartTime(), slot.getEndTime()))
                .distinct()
                .sorted(Comparator.comparing(TimeRange::start).thenComparing(TimeRange::end))
                .toList();
    }

    private Map<TimeRange, Map<DayOfWeek, List<TimeTableSlot>>> groupSlots(List<TimeTableSlot> slots) {
        Map<TimeRange, Map<DayOfWeek, List<TimeTableSlot>>> matrix = new LinkedHashMap<>();
        for (TimeTableSlot slot : slots) {
            TimeRange period = new TimeRange(slot.getStartTime(), slot.getEndTime());
            matrix.computeIfAbsent(period, ignored -> new EnumMap<>(DayOfWeek.class))
                    .computeIfAbsent(slot.getDayOfWeek(), ignored -> new ArrayList<>())
                    .add(slot);
        }
        return matrix;
    }

    private PdfPCell headerCell(String label) {
        PdfPCell cell = new PdfPCell(new Phrase(label,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, BaseColor.WHITE)));
        cell.setBackgroundColor(PRIMARY_COLOR);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(9);
        cell.setBorderColor(PRIMARY_COLOR);
        return cell;
    }

    private PdfPCell timeCell(TimeRange period) {
        PdfPCell cell = new PdfPCell(new Phrase(TIME_FORMAT.format(period.start()) + " - "
                + TIME_FORMAT.format(period.end()),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, TEXT_COLOR)));
        cell.setBackgroundColor(TIME_COLOR);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(7);
        cell.setBorderColor(GRID_COLOR);
        return cell;
    }

    private PdfPCell scheduleCell(List<TimeTableSlot> slots) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(6);
        cell.setMinimumHeight(36);
        cell.setVerticalAlignment(Element.ALIGN_TOP);
        cell.setBorder(Rectangle.BOX);
        cell.setBorderColor(GRID_COLOR);
        if (slots.isEmpty()) {
            cell.setPhrase(new Phrase(" "));
            return cell;
        }

        Font subjectFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, TEXT_COLOR);
        Font detailFont = FontFactory.getFont(FontFactory.HELVETICA, 7, MUTED_COLOR);
        for (int i = 0; i < slots.size(); i++) {
            TimeTableSlot slot = slots.get(i);
            if (i > 0) {
                cell.addElement(new Paragraph(" "));
            }
            Paragraph entry = new Paragraph();
            entry.setLeading(10);
            entry.add(new Chunk(subjectName(slot), subjectFont));
            String teacher = teacherName(slot);
            String room = roomName(slot);
            if (StringUtils.hasText(teacher)) {
                entry.add(Chunk.NEWLINE);
                entry.add(new Chunk(teacher, detailFont));
            }
            if (StringUtils.hasText(room)) {
                entry.add(Chunk.NEWLINE);
                entry.add(new Chunk(room, detailFont));
            }
            if (StringUtils.hasText(slot.getLocation())) {
                entry.add(Chunk.NEWLINE);
                entry.add(new Chunk(slot.getLocation(), detailFont));
            }
            cell.addElement(entry);
        }
        return cell;
    }

    private String subjectName(TimeTableSlot slot) {
        return slot.getSubjectRef() == null ? value(slot.getSubject()) : value(slot.getSubjectRef().getName());
    }

    private String roomName(TimeTableSlot slot) {
        return slot.getRoomRef() == null ? value(slot.getRoom()) : value(slot.getRoomRef().getName());
    }

    private String teacherName(TimeTableSlot slot) {
        Teacher teacher = slot.getTeacherRef();
        if (teacher == null || teacher.getStaffRef() == null) {
            return value(slot.getTeacher());
        }
        String fullName = (value(teacher.getStaffRef().getFirstName()) + " "
                + value(teacher.getStaffRef().getLastName())).trim();
        return StringUtils.hasText(fullName) ? fullName : value(slot.getTeacher());
    }

    private String formatDate(LocalDate date) {
        return date == null ? "" : DATE_FORMAT.format(date);
    }

    private String displayTitle(String title, String className, String schoolClass) {
        String normalizedClassName = value(className).trim();
        String fallback = StringUtils.hasText(normalizedClassName)
                && !"null".equalsIgnoreCase(normalizedClassName) ? normalizedClassName : value(schoolClass);
        String displayTitle = value(title).trim();
        if (!StringUtils.hasText(displayTitle)) {
            return fallback;
        }
        displayTitle = displayTitle.replaceAll("(?i)\\bnull\\b", fallback);
        displayTitle = displayTitle.replaceFirst("-v\\d{13}$", "").trim();
        return StringUtils.hasText(displayTitle) ? displayTitle : fallback;
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private record TimeRange(java.time.LocalTime start, java.time.LocalTime end) {
    }
}
