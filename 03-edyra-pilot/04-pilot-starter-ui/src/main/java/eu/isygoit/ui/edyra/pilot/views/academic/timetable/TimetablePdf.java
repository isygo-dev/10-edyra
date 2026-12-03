package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

/**
 * Builds the printable weekly timetable (A4 landscape): title, subtitle, then a Time × Day table
 * with one row per distinct time range.
 */
final class TimetablePdf {

    private static final BaseColor BRAND = new BaseColor(37, 99, 235);
    private static final BaseColor INK = new BaseColor(17, 24, 39);
    private static final BaseColor MUTED = new BaseColor(107, 114, 128);
    private static final BaseColor LINE = new BaseColor(226, 232, 240);
    private static final BaseColor SLOT = new BaseColor(219, 234, 254);
    private static final String BUNDLED_FONT = "/fonts/NotoNaskhArabic-Regular.ttf";

    private TimetablePdf() {
    }

    static byte[] build(String title, String subtitle, List<TimetableSlotDto> slots)
            throws DocumentException, IOException {
        boolean rtl = "ar".equalsIgnoreCase(I18n.getCurrentLocale().getLanguage());
        BaseFont base = loadBase(rtl);
        Font titleFont = new Font(base, 18, Font.BOLD, BRAND);
        Font subtitleFont = new Font(base, 10, Font.NORMAL, MUTED);
        Font headFont = new Font(base, 10, Font.BOLD, BaseColor.WHITE);
        Font timeFont = new Font(base, 9, Font.BOLD, INK);
        Font slotFont = new Font(base, 9, Font.BOLD, INK);
        Font metaFont = new Font(base, 7.5f, Font.NORMAL, MUTED);

        Document doc = new Document(PageSize.A4.rotate(), 28, 28, 28, 28);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(doc, out);
        doc.open();

        Paragraph t = new Paragraph(title, titleFont);
        t.setSpacingAfter(2);
        doc.add(t);
        Paragraph s = new Paragraph(subtitle, subtitleFont);
        s.setSpacingAfter(12);
        doc.add(s);

        // Days: Monday–Friday always, weekend only when used.
        List<DayOfWeek> days = new ArrayList<>(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY));
        for (DayOfWeek weekend : List.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)) {
            if (slots.stream().anyMatch(x -> x.getDayOfWeek() == weekend)) days.add(weekend);
        }

        // Rows: distinct [start, end] ranges.
        TreeSet<String> rowKeys = new TreeSet<>();
        Map<String, LocalTime[]> ranges = new HashMap<>();
        for (TimetableSlotDto sl : slots) {
            if (sl.getStartTime() == null || sl.getEndTime() == null || sl.getDayOfWeek() == null) continue;
            String key = sl.getStartTime() + "-" + sl.getEndTime();
            rowKeys.add(key);
            ranges.put(key, new LocalTime[]{sl.getStartTime(), sl.getEndTime()});
        }

        float[] widths = new float[days.size() + 1];
        widths[0] = 1.1f;
        Arrays.fill(widths, 1, widths.length, 2f);
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        if (rtl) table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        table.addCell(headCell(I18n.t("timetable.pdf.time"), headFont));
        for (DayOfWeek d : days) {
            table.addCell(headCell(I18n.t("timetable.day." + d.name()), headFont));
        }

        for (String key : rowKeys) {
            LocalTime[] r = ranges.get(key);
            PdfPCell time = new PdfPCell(new Phrase(r[0] + " – " + r[1], timeFont));
            style(time, null);
            table.addCell(time);
            for (DayOfWeek d : days) {
                PdfPCell cell = new PdfPCell();
                List<TimetableSlotDto> here = slots.stream()
                        .filter(x -> x.getDayOfWeek() == d
                                && x.getStartTime() != null && x.getEndTime() != null
                                && key.equals(x.getStartTime() + "-" + x.getEndTime()))
                        .toList();
                for (TimetableSlotDto sl : here) {
                    cell.addElement(new Paragraph(TimetableSlotDisplay.subjectTitle(sl), slotFont));
                    String meta = joinNonBlank(
                            firstNonBlank(sl.getLocation(), sl.getRoom()),
                            firstNonBlank(sl.getOwner(), sl.getTeacher()));
                    if (!meta.isBlank()) {
                        cell.addElement(new Paragraph(meta, metaFont));
                    }
                    if (sl.getStartTime() != null && sl.getEndTime() != null) {
                        cell.addElement(new Paragraph(sl.getStartTime() + " – " + sl.getEndTime(), metaFont));
                    }
                }
                style(cell, here.isEmpty() ? null : SLOT);
                table.addCell(cell);
            }
        }
        doc.add(table);
        doc.close();
        return out.toByteArray();
    }

    private static PdfPCell headCell(String text, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBackgroundColor(BRAND);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(6);
        c.setBorderColor(BRAND);
        return c;
    }

    private static void style(PdfPCell c, BaseColor bg) {
        c.setPadding(5);
        c.setMinimumHeight(30);
        c.setBorder(Rectangle.BOX);
        c.setBorderColor(LINE);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (bg != null) c.setBackgroundColor(bg);
    }

    private static String firstNonBlank(String preferred, String fallback) {
        return preferred != null && !preferred.isBlank() ? preferred : Objects.toString(fallback, "");
    }

    private static String joinNonBlank(String... values) {
        StringJoiner joined = new StringJoiner(" · ");
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                joined.add(value);
            }
        }
        return joined.toString();
    }

    private static BaseFont loadBase(boolean unicode) throws DocumentException, IOException {
        if (unicode) {
            try (InputStream in = TimetablePdf.class.getResourceAsStream(BUNDLED_FONT)) {
                if (in != null) {
                    return BaseFont.createFont("bundled-arabic.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                            true, in.readAllBytes(), null);
                }
            }
        }
        return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
    }
}
