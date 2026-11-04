package eu.isygoit.service;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Component
public class TimetablePdfGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final BaseColor HEADER_COLOR = new BaseColor(23, 43, 77);

    public byte[] generate(TimeTable timetable, String className) throws DocumentException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 32, 32, 32, 32);
        PdfWriter.getInstance(document, output);
        try {
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, HEADER_COLOR);
            Font detailFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new BaseColor(68, 84, 111));
            Paragraph title = new Paragraph(value(timetable.getName()), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(6);
            document.add(title);

            String dates = formatDate(timetable.getStartDate()) + " - " + formatDate(timetable.getEndDate());
            Paragraph details = new Paragraph("Class: " + value(className) + " ("
                    + value(timetable.getSchoolClass()) + ")    |    " + dates, detailFont);
            details.setAlignment(Element.ALIGN_CENTER);
            details.setSpacingAfter(18);
            document.add(details);

            PdfPTable table = new PdfPTable(new float[]{1.1f, 0.75f, 0.75f, 1.4f, 1.4f, 1.1f, 1.5f});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);
            for (String heading : List.of("Day", "Start", "End", "Subject", "Teacher", "Room", "Location")) {
                PdfPCell cell = new PdfPCell(new Phrase(heading,
                        FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE)));
                cell.setBackgroundColor(HEADER_COLOR);
                cell.setPadding(8);
                table.addCell(cell);
            }

            List<TimeTableSlot> slots = timetable.getSlots() == null ? List.of() : timetable.getSlots();
            slots.stream()
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(TimeTableSlot::getDayOfWeek,
                                    Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(TimeTableSlot::getStartTime,
                                    Comparator.nullsLast(Comparator.naturalOrder())))
                    .forEach(slot -> addSlot(table, slot));
            document.add(table);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        return output.toByteArray();
    }

    private void addSlot(PdfPTable table, TimeTableSlot slot) {
        String day = slot.getDayOfWeek() == null
                ? "" : slot.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        addCell(table, day);
        addCell(table, slot.getStartTime() == null ? "" : TIME_FORMAT.format(slot.getStartTime()));
        addCell(table, slot.getEndTime() == null ? "" : TIME_FORMAT.format(slot.getEndTime()));
        addCell(table, slot.getSubjectRef() == null ? slot.getSubject() : slot.getSubjectRef().getName());
        addCell(table, teacherName(slot));
        addCell(table, slot.getRoomRef() == null ? slot.getRoom() : slot.getRoomRef().getName());
        addCell(table, slot.getLocation());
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

    private void addCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(value(text), FontFactory.getFont(FontFactory.HELVETICA, 9)));
        cell.setPadding(7);
        table.addCell(cell);
    }

    private String formatDate(LocalDate date) {
        return date == null ? "" : DATE_FORMAT.format(date);
    }

    private String value(String text) {
        return text == null ? "" : text;
    }
}
