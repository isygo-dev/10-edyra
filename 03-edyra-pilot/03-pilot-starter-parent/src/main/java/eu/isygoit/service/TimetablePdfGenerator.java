package eu.isygoit.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfWriter;
import eu.isygoit.model.Room;
import eu.isygoit.model.Staff;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.model.Teacher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

@Component
public class TimetablePdfGenerator {

    private static final int START_HOUR = 7;
    private static final int END_HOUR = 20;
    private static final int STEP_MINUTES = 30;
    private static final float PAGE_FRAME_MARGIN = 12;
    private static final float PAGE_MARGIN = 34;
    private static final float TIME_COLUMN_WIDTH = 52;
    private static final float HEADER_HEIGHT = 24;
    private static final float TITLE_HEIGHT = 32;
    private static final float DETAILS_HEIGHT = 18;
    private static final String ARABIC_FONT_RESOURCE = "/fonts/NotoNaskhArabic-Regular.ttf";

    private static final BaseColor TEXT = new BaseColor(23, 43, 77);
    private static final BaseColor MUTED = new BaseColor(68, 84, 111);
    private static final BaseColor GRID = new BaseColor(224, 227, 233);
    private static final BaseColor HALF_HOUR_GRID = new BaseColor(235, 237, 241);
    private static final BaseColor DAY_SEPARATOR = new BaseColor(244, 245, 247);
    private static final BaseColor PAGE_FRAME = new BaseColor(211, 214, 220);
    private static final List<SlotColor> SLOT_COLORS = List.of(
            new SlotColor("#E9F2FF", "#0c66e4"),
            new SlotColor("#F3E5F5", "#8E24AA"),
            new SlotColor("#E8F5E9", "#2E7D32"),
            new SlotColor("#FFF3E0", "#EF6C00"),
            new SlotColor("#FCE4EC", "#C2185B"),
            new SlotColor("#E0F7FA", "#00838F"),
            new SlotColor("#FFF8E1", "#F9A825"),
            new SlotColor("#EDE7F6", "#5E35B1"));

    public byte[] generate(TimeTable timetable, String className) throws DocumentException, IOException {
        Objects.requireNonNull(timetable, "timetable");
        Locale locale = LocaleContextHolder.getLocale();
        boolean rightToLeft = "ar".equals(locale.getLanguage());
        BaseFont font = loadFont(rightToLeft);
        int runDirection = rightToLeft ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR;

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Rectangle pageSize = PageSize.A4.rotate();
        Document document = new Document(pageSize, PAGE_MARGIN, PAGE_MARGIN, PAGE_MARGIN, PAGE_MARGIN);
        PdfWriter writer = PdfWriter.getInstance(document, output);
        try {
            document.open();
            drawPageFrame(writer.getDirectContent(), pageSize);
            drawSchedule(writer.getDirectContent(), pageSize, timetable, className,
                    locale, font, runDirection);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        return output.toByteArray();
    }

    private void drawPageFrame(PdfContentByte canvas, Rectangle pageSize) {
        canvas.saveState();
        canvas.setColorStroke(PAGE_FRAME);
        canvas.setLineWidth(0.8f);
        canvas.roundRectangle(
                PAGE_FRAME_MARGIN,
                PAGE_FRAME_MARGIN,
                pageSize.getWidth() - PAGE_FRAME_MARGIN * 2,
                pageSize.getHeight() - PAGE_FRAME_MARGIN * 2,
                5);
        canvas.stroke();
        canvas.restoreState();
    }

    private void drawSchedule(PdfContentByte canvas, Rectangle pageSize, TimeTable timetable,
                              String className, Locale locale, BaseFont font, int runDirection)
            throws DocumentException {
        float pageWidth = pageSize.getWidth();
        float pageHeight = pageSize.getHeight();
        float left = PAGE_MARGIN;
        float right = pageWidth - PAGE_MARGIN;
        float titleTop = pageHeight - PAGE_MARGIN;
        float titleBottom = titleTop - TITLE_HEIGHT;
        float detailsBottom = titleBottom - DETAILS_HEIGHT;
        float headerTop = detailsBottom - 6;
        float headerBottom = headerTop - HEADER_HEIGHT;
        float gridBottom = PAGE_MARGIN + 4;
        float gridHeight = headerBottom - gridBottom;
        float gridLeft = left + TIME_COLUMN_WIDTH;
        float dayWidth = (right - gridLeft) / 7f;

        String title = displayTitle(timetable.getName(), className, timetable.getSchoolClass());
        drawText(canvas, title, font, 21, Font.BOLD, TEXT,
                left, titleBottom, right, titleTop, Element.ALIGN_CENTER, runDirection);

        String details = details(timetable, className, locale);
        drawText(canvas, details, font, 10, Font.NORMAL, MUTED,
                left, detailsBottom, right, titleBottom, Element.ALIGN_CENTER, runDirection);

        List<TimeTableSlot> slots = timetable.getSlots() == null
                ? List.of()
                : timetable.getSlots().stream()
                .filter(Objects::nonNull)
                .filter(slot -> slot.getDayOfWeek() != null
                        && slot.getStartTime() != null
                        && slot.getEndTime() != null)
                .toList();

        drawDayHeaders(canvas, font, locale, runDirection, left, gridLeft, headerTop,
                headerBottom, dayWidth);
        drawGrid(canvas, font, locale, runDirection, slots, left, gridLeft, right,
                headerBottom, gridBottom, gridHeight, dayWidth);
    }

    private void drawDayHeaders(PdfContentByte canvas, BaseFont font, Locale locale, int runDirection,
                                float left, float gridLeft, float headerTop, float headerBottom,
                                float dayWidth) throws DocumentException {
        canvas.saveState();
        canvas.setLineWidth(0.7f);
        canvas.setColorStroke(GRID);
        canvas.moveTo(left, headerBottom);
        canvas.lineTo(rightOfGrid(gridLeft, dayWidth), headerBottom);
        canvas.stroke();

        for (DayOfWeek day : DayOfWeek.values()) {
            int index = day.getValue() - 1;
            float dayLeft = gridLeft + index * dayWidth;
            float dayRight = dayLeft + dayWidth;

            canvas.setColorStroke(GRID);
            canvas.setLineWidth(0.7f);
            canvas.moveTo(dayLeft, headerBottom);
            canvas.lineTo(dayRight, headerBottom);
            canvas.stroke();

            String label = capitalize(day.getDisplayName(TextStyle.FULL, locale), locale);
            drawText(canvas, label, font, 11, Font.BOLD, MUTED,
                    dayLeft + 2, headerBottom + 2, dayRight - 2, headerTop - 2,
                    Element.ALIGN_CENTER, runDirection);
        }
        canvas.restoreState();
    }

    private void drawGrid(PdfContentByte canvas, BaseFont font, Locale locale, int runDirection,
                          List<TimeTableSlot> slots, float left, float gridLeft, float right,
                          float gridTop, float gridBottom, float gridHeight, float dayWidth)
            throws DocumentException {
        float hourHeight = gridHeight / (END_HOUR - START_HOUR);
        float timeColumnRight = gridLeft;
        float gridRight = right;

        canvas.saveState();
        canvas.setLineWidth(0.6f);
        canvas.setColorStroke(DAY_SEPARATOR);
        for (int day = 0; day <= 7; day++) {
            float x = gridLeft + day * dayWidth;
            canvas.moveTo(x, gridBottom);
            canvas.lineTo(x, gridTop);
        }
        canvas.stroke();

        for (int minute = START_HOUR * 60; minute <= END_HOUR * 60; minute += STEP_MINUTES) {
            float y = gridTop - (minute - START_HOUR * 60) / 60f * hourHeight;
            boolean fullHour = minute % 60 == 0;
            canvas.setColorStroke(fullHour ? GRID : HALF_HOUR_GRID);
            canvas.setLineWidth(fullHour ? 0.8f : 0.55f);
            canvas.moveTo(gridLeft, y);
            canvas.lineTo(gridRight, y);
            canvas.stroke();
            drawText(canvas, formatTimeLabel(minute), font, 9, Font.NORMAL, MUTED,
                    left, y - 5, timeColumnRight - 5, y + 5,
                    Element.ALIGN_RIGHT, PdfWriter.RUN_DIRECTION_LTR);
        }

        if (slots.isEmpty()) {
            drawText(canvas, emptyMessage(locale), font, 12, Font.NORMAL, MUTED,
                    gridLeft + 12, gridBottom + gridHeight / 2f - 10,
                    gridRight - 12, gridBottom + gridHeight / 2f + 10,
                    Element.ALIGN_CENTER, runDirection);
        } else {
            drawSlots(canvas, font, runDirection, slots, gridLeft, gridTop,
                    dayWidth, hourHeight);
        }

        canvas.setColorStroke(GRID);
        canvas.setLineWidth(0.8f);
        canvas.rectangle(gridLeft, gridBottom, gridRight - gridLeft, gridTop - gridBottom);
        canvas.stroke();
        canvas.restoreState();
    }

    private void drawSlots(PdfContentByte canvas, BaseFont font, int runDirection,
                           List<TimeTableSlot> slots, float gridLeft, float gridTop,
                           float dayWidth, float hourHeight)
            throws DocumentException {
        Map<TimeTableSlot, Placement> placements = computePlacements(slots);
        for (TimeTableSlot slot : slots) {
            int startMinutes = minutes(slot.getStartTime());
            if (startMinutes < START_HOUR * 60 || startMinutes >= END_HOUR * 60) {
                continue;
            }

            int visibleEnd = Math.min(END_HOUR * 60,
                    Math.max(startMinutes + 1, minutes(slot.getEndTime())));
            float top = gridTop - (startMinutes - START_HOUR * 60) / 60f * hourHeight;
            float bottom = gridTop - (visibleEnd - START_HOUR * 60) / 60f * hourHeight;

            Placement placement = placements.getOrDefault(slot, new Placement(0, 1));
            int dayIndex = slot.getDayOfWeek().getValue() - 1;
            float laneWidth = dayWidth / placement.laneCount();
            float x = gridLeft + dayIndex * dayWidth + laneWidth * placement.laneIndex();
            drawSlot(canvas, font, runDirection, slot, x, bottom, laneWidth, top - bottom);
        }
    }

    private void drawSlot(PdfContentByte canvas, BaseFont font, int runDirection, TimeTableSlot slot,
                          float x, float y, float width, float height) throws DocumentException {
        SlotColor color = colorFor(slot);
        float inset = 1.2f;
        float cardX = x + inset;
        float cardY = y + inset;
        float cardWidth = Math.max(0, width - inset * 2);
        float cardHeight = Math.max(0, height - inset * 2);
        if (cardWidth <= 0 || cardHeight <= 0) {
            return;
        }

        canvas.setColorFill(color(color.background()));
        canvas.roundRectangle(cardX, cardY, cardWidth, cardHeight, 3);
        canvas.fill();
        canvas.setColorFill(color(color.accent()));
        canvas.rectangle(cardX, cardY, Math.min(2.5f, cardWidth), cardHeight);
        canvas.fill();

        String title = subjectTitle(slot);
        String location = roomName(slot);
        String teacher = teacherName(slot);
        Phrase content = new Phrase();
        Font titleFont = new Font(font, 9, Font.BOLD, color(color.accent()));
        Font metaFont = new Font(font, 8, Font.NORMAL, MUTED);
        Font timeFont = new Font(font, 7, Font.NORMAL, MUTED);
        content.add(new Chunk(title, titleFont));

        String meta = joinNonBlank(location, teacher);
        if (StringUtils.hasText(meta)) {
            content.add(Chunk.NEWLINE);
            content.add(new Chunk(meta, metaFont));
        }
        if (slot.getStartTime() != null && slot.getEndTime() != null) {
            content.add(Chunk.NEWLINE);
            content.add(new Chunk(slot.getStartTime() + " – " + slot.getEndTime(), timeFont));
        }

        canvas.saveState();
        canvas.rectangle(cardX + 4, cardY + 1, Math.max(0, cardWidth - 6), Math.max(0, cardHeight - 2));
        canvas.clip();
        canvas.newPath();
        ColumnText column = new ColumnText(canvas);
        column.setRunDirection(runDirection);
        column.setArabicOptions(ColumnText.AR_LIG);
        column.setSimpleColumn(content, cardX + 4, cardY + 1,
                cardX + cardWidth - 2, cardY + cardHeight - 1, 10, Element.ALIGN_LEFT);
        column.go();
        canvas.restoreState();
    }

    private String roomName(TimeTableSlot slot) {
        Room room = slot.getRoomRef();
        if (room != null && StringUtils.hasText(room.getName())) {
            return room.getName();
        }
        String location = slot.getLocation();
        if (StringUtils.hasText(location) && !sameCode(location, slot.getRoom())) {
            return location;
        }
        return firstNonBlank(slot.getRoom(), location);
    }

    private String subjectTitle(TimeTableSlot slot) {
        String title = firstNonBlank(slot.getTitle(), slot.getSubject());
        int detailsSeparator = title.indexOf('—');
        return (detailsSeparator < 0 ? title : title.substring(0, detailsSeparator)).trim();
    }

    private String teacherName(TimeTableSlot slot) {
        Teacher teacher = slot.getTeacherRef();
        if (teacher != null) {
            Staff staff = teacher.getStaffRef();
            if (staff != null) {
                String name = Arrays.stream(new String[]{staff.getFirstName(), staff.getLastName()})
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .collect(java.util.stream.Collectors.joining(" "));
                if (StringUtils.hasText(name)) {
                    return name;
                }
            }
        }
        String owner = slot.getOwner();
        if (StringUtils.hasText(owner) && !sameCode(owner, slot.getTeacher())) {
            return owner;
        }
        return firstNonBlank(slot.getTeacher(), owner);
    }

    private boolean sameCode(String value, String code) {
        return StringUtils.hasText(value) && StringUtils.hasText(code)
                && value.trim().equalsIgnoreCase(code.trim());
    }

    private Map<TimeTableSlot, Placement> computePlacements(List<TimeTableSlot> slots) {
        Map<TimeTableSlot, Placement> placements = new IdentityHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            List<TimeTableSlot> daySlots = slots.stream()
                    .filter(slot -> slot.getDayOfWeek() == day)
                    .sorted(Comparator.comparing(TimeTableSlot::getStartTime)
                            .thenComparing(TimeTableSlot::getEndTime, Comparator.reverseOrder()))
                    .toList();

            int first = 0;
            while (first < daySlots.size()) {
                int last = first + 1;
                LocalTime clusterEnd = daySlots.get(first).getEndTime();
                while (last < daySlots.size()
                        && daySlots.get(last).getStartTime().isBefore(clusterEnd)) {
                    if (daySlots.get(last).getEndTime().isAfter(clusterEnd)) {
                        clusterEnd = daySlots.get(last).getEndTime();
                    }
                    last++;
                }

                List<List<TimeTableSlot>> lanes = new ArrayList<>();
                for (TimeTableSlot slot : daySlots.subList(first, last)) {
                    int laneIndex = findAvailableLane(lanes, slot);
                    if (laneIndex == lanes.size()) {
                        lanes.add(new ArrayList<>());
                    }
                    lanes.get(laneIndex).add(slot);
                    placements.put(slot, new Placement(laneIndex, 0));
                }
                int laneCount = lanes.size();
                for (TimeTableSlot slot : daySlots.subList(first, last)) {
                    Placement placement = placements.get(slot);
                    placements.put(slot, new Placement(placement.laneIndex(), laneCount));
                }
                first = last;
            }
        }
        return placements;
    }

    private int findAvailableLane(List<List<TimeTableSlot>> lanes, TimeTableSlot slot) {
        for (int lane = 0; lane < lanes.size(); lane++) {
            boolean overlaps = lanes.get(lane).stream().anyMatch(existing ->
                    existing.getStartTime().isBefore(slot.getEndTime())
                            && existing.getEndTime().isAfter(slot.getStartTime()));
            if (!overlaps) {
                return lane;
            }
        }
        return lanes.size();
    }

    private SlotColor colorFor(TimeTableSlot slot) {
        String category = slot.getSubject() != null ? slot.getSubject() : slot.getDescription();
        int index = category == null ? 0 : Math.floorMod(category.hashCode(), SLOT_COLORS.size());
        return SLOT_COLORS.get(index);
    }

    private BaseColor color(String hex) {
        return new BaseColor(
                Integer.parseInt(hex.substring(1, 3), 16),
                Integer.parseInt(hex.substring(3, 5), 16),
                Integer.parseInt(hex.substring(5, 7), 16));
    }

    private int minutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    private void drawText(PdfContentByte canvas, String text, BaseFont font, float fontSize,
                          int style, BaseColor color, float left, float bottom,
                          float right, float top, int alignment, int runDirection)
            throws DocumentException {
        if (!StringUtils.hasText(text)) {
            return;
        }
        Phrase phrase = new Phrase(text, new Font(font, fontSize, style, color));
        ColumnText column = new ColumnText(canvas);
        column.setRunDirection(runDirection);
        column.setArabicOptions(ColumnText.AR_LIG);
        column.setSimpleColumn(phrase, left, bottom, right, top, fontSize + 1, alignment);
        column.go();
    }

    private BaseFont loadFont(boolean rightToLeft) throws DocumentException, IOException {
        if (!rightToLeft) {
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
        }
        try (InputStream fontStream = TimetablePdfGenerator.class.getResourceAsStream(ARABIC_FONT_RESOURCE)) {
            if (fontStream == null) {
                throw new IOException("Missing bundled Arabic PDF font: " + ARABIC_FONT_RESOURCE);
            }
            return BaseFont.createFont("NotoNaskhArabic-Regular.ttf", BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED, true, fontStream.readAllBytes(), null);
        }
    }

    private String details(TimeTable timetable, String className, Locale locale) {
        List<String> parts = new ArrayList<>();
        String normalizedClassName = value(className).trim();
        if (!StringUtils.hasText(normalizedClassName) || "null".equalsIgnoreCase(normalizedClassName)) {
            normalizedClassName = value(timetable.getSchoolClass()).trim();
        }
        String schoolClass = value(timetable.getSchoolClass()).trim();
        if (StringUtils.hasText(normalizedClassName)) {
            parts.add(normalizedClassName + (StringUtils.hasText(schoolClass)
                    ? " (" + schoolClass + ")" : ""));
        }
        String dates = formatDate(timetable.getStartDate(), locale)
                + (timetable.getEndDate() == null ? "" : " – " + formatDate(timetable.getEndDate(), locale));
        if (StringUtils.hasText(dates)) {
            parts.add(dates);
        }
        return String.join(" · ", parts);
    }

    private String formatDate(LocalDate date, Locale locale) {
        return date == null ? "" : date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(locale));
    }

    private String formatTimeLabel(int minuteOfDay) {
        int hour = minuteOfDay / 60;
        int minute = minuteOfDay % 60;
        return minute == 0 ? hour + "h" : hour + ":" + String.format(Locale.ROOT, "%02d", minute) + "h";
    }

    private String emptyMessage(Locale locale) {
        return switch (locale.getLanguage()) {
            case "fr" -> "Aucun événement cette semaine";
            case "de" -> "Keine Termine diese Woche";
            case "es" -> "No hay eventos esta semana";
            case "it" -> "Nessun evento questa settimana";
            case "ar" -> "لا توجد أحداث لهذا الأسبوع";
            default -> "No events for this week";
        };
    }

    private String capitalize(String text, Locale locale) {
        if (!StringUtils.hasText(text)) {
            return text;
        }
        int firstCodePointEnd = text.offsetByCodePoints(0, 1);
        return text.substring(0, firstCodePointEnd).toUpperCase(locale) + text.substring(firstCodePointEnd);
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

    private String firstNonBlank(String preferred, String fallback) {
        return StringUtils.hasText(preferred) ? preferred : Objects.toString(fallback, "");
    }

    private String joinNonBlank(String... values) {
        StringJoiner joined = new StringJoiner(" · ");
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                joined.add(value);
            }
        }
        return joined.toString();
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private float rightOfGrid(float gridLeft, float dayWidth) {
        return gridLeft + 7 * dayWidth;
    }

    private record Placement(int laneIndex, int laneCount) {
    }

    private record SlotColor(String background, String accent) {
    }
}
