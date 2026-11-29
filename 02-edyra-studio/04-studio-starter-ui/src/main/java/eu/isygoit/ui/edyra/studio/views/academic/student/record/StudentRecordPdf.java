package eu.isygoit.ui.edyra.studio.views.academic.student.record;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.qrcode.EncodeHintType;
import com.itextpdf.text.pdf.qrcode.ErrorCorrectionLevel;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Builds the printable student record (A4 PDF): a coloured header with the photo and the main identifiers, then the
 * same sections as the record view as label/value tables, a signature block, and a footer with the date and the page
 * numbers.
 *
 * <p>The default PDF fonts only cover Latin text. For Arabic a system Unicode font (Arial, DejaVu Sans...) is
 * embedded when one is found and the tables run right-to-left; without such a font the Latin fallback is used.
 */
@Slf4j
final class StudentRecordPdf {

    private static final BaseColor BRAND = new BaseColor(37, 99, 235);
    private static final BaseColor BRAND_SOFT = new BaseColor(239, 244, 255);
    private static final BaseColor INK = new BaseColor(17, 24, 39);
    private static final BaseColor MUTED = new BaseColor(107, 114, 128);
    private static final BaseColor LINE = new BaseColor(226, 232, 240);
    private static final BaseColor ZEBRA = new BaseColor(248, 250, 253);
    private static final int KEEP_TOGETHER_MAX_ENTRIES = 14;
    private static final float TOTAL_WIDTH = 24f;
    private static final String EMPTY = "\u2014";

    /**
     * Bundled Arabic-capable font (SIL OFL); system fonts below are only a fallback.
     */
    private static final String BUNDLED_FONT = "/fonts/NotoNaskhArabic-Regular.ttf";

    private static final String[] UNICODE_FONTS = {
            "C:/Windows/Fonts/arial.ttf",
            "C:/Windows/Fonts/tahoma.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
            "/usr/share/fonts/dejavu/DejaVuSans.ttf",
            "/usr/share/fonts/TTF/DejaVuSans.ttf",
            "/System/Library/Fonts/Supplemental/Arial.ttf",
            "/Library/Fonts/Arial Unicode.ttf"
    };
    private static final BaseColor BRAND_DARK = new BaseColor(30, 64, 175);
    private static final BaseColor ACCENT = new BaseColor(245, 158, 11);
    private final boolean rtl;
    private final BaseFont base;
    private final BaseFont latin;
    private final Font titleFont;
    private final Font subtitleFont;
    private final Font chipFont;
    private final Font sectionFont;
    private final Font labelFont;
    private final Font valueFont;
    private final Font smallFont;
    private String url;
    private String reference;

    private StudentRecordPdf(Locale locale) throws DocumentException, java.io.IOException {
        this.rtl = "ar".equalsIgnoreCase(locale.getLanguage());
        this.base = loadBase(rtl);
        this.latin = rtl ? BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED) : null;
        titleFont = new Font(base, 20, Font.BOLD, BaseColor.WHITE);
        subtitleFont = new Font(base, 9, Font.NORMAL, new BaseColor(219, 234, 254));
        chipFont = new Font(base, 9, Font.BOLD, BaseColor.WHITE);
        sectionFont = new Font(base, 12, Font.BOLD, BRAND);
        labelFont = new Font(base, 7.5f, Font.BOLD, MUTED);
        valueFont = new Font(base, 10, Font.NORMAL, INK);
        smallFont = new Font(base, 8, Font.NORMAL, MUTED);
    }

    /* ══════════════════════════════════════════════════════════════
     * Document
     * ══════════════════════════════════════════════════════════════ */

    /**
     * @param photo the profile photo bytes, or {@code null}
     * @return the PDF bytes
     */
    static byte[] build(StudentDto student, byte[] photo, List<StudentRecordModel.Section> sections,
                        List<StudentRecordFamily.Unit> family, String url)
            throws DocumentException, java.io.IOException {
        StudentRecordPdf pdf = new StudentRecordPdf(I18n.getCurrentLocale());
        pdf.url = url;
        return pdf.render(student, photo, sections, family);
    }

    private static BaseFont loadBase(boolean unicode) throws DocumentException, java.io.IOException {
        if (unicode) {
            try (java.io.InputStream in = StudentRecordPdf.class.getResourceAsStream(BUNDLED_FONT)) {
                if (in != null) {
                    return BaseFont.createFont("bundled-arabic.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                            true, in.readAllBytes(), null);
                }
            } catch (Exception ex) {
                log.warn("Cannot use the bundled font {}", BUNDLED_FONT, ex);
            }
            for (String path : UNICODE_FONTS) {
                if (new File(path).isFile()) {
                    try {
                        return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                    } catch (Exception ex) {
                        log.warn("Cannot use font {} for the student record PDF", path, ex);
                    }
                }
            }
            log.warn("No Unicode font found: the Arabic student record PDF falls back to Latin glyphs");
        }
        return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
    }

    private static void addChip(List<String> labels, List<Boolean> primary, String label, boolean main) {
        if (StringUtils.hasText(label)) {
            labels.add(label);
            primary.add(main);
        }
    }

    private static void addFact(List<Fact> facts, String labelKey, String value) {
        addFact(facts, labelKey, value, false);
    }

    private static void addFact(List<Fact> facts, String labelKey, String value, boolean forceLtr) {
        if (StringUtils.hasText(value)) {
            facts.add(new Fact(I18n.t(labelKey), value, forceLtr));
        }
    }

    private static String initialsOf(String name) {
        String[] parts = name == null ? new String[0] : name.trim().split("\\s+");
        String first = parts.length > 0 && !parts[0].isEmpty() ? parts[0].substring(0, 1) : "";
        String last = parts.length > 1 && !parts[parts.length - 1].isEmpty()
                ? parts[parts.length - 1].substring(0, 1) : "";
        String initials = (first + last).toUpperCase();
        return initials.isEmpty() ? "?" : initials;
    }

    private static Image image(byte[] photo) {
        if (photo == null || photo.length == 0) {
            return null;
        }
        try {
            return Image.getInstance(photo);
        } catch (Exception ex) {
            log.warn("The student photo cannot be embedded in the PDF", ex);
            return null;
        }
    }

    private static String initials(StudentDto student) {
        String first = StringUtils.hasText(student.getFirstName()) ? student.getFirstName().substring(0, 1) : "";
        String last = StringUtils.hasText(student.getLastName()) ? student.getLastName().substring(0, 1) : "";
        String initials = (first + last).toUpperCase();
        return initials.isEmpty() ? "?" : initials;
    }

    private static void append(StringBuilder line, String part) {
        if (StringUtils.hasText(part)) {
            if (!line.isEmpty()) {
                line.append("   \u2022   ");
            }
            line.append(part);
        }
    }

    private static String text(String value) {
        return StringUtils.hasText(value) ? value : EMPTY;
    }

    private byte[] render(StudentDto student, byte[] photo, List<StudentRecordModel.Section> sections,
                          List<StudentRecordFamily.Unit> family)
            throws DocumentException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 56);
        PdfWriter writer = PdfWriter.getInstance(document, out);
        reference = "DOS-" + (StringUtils.hasText(student.getCode()) ? student.getCode() : String.valueOf(student.getId()));
        writer.setPageEvent(new Footer(StudentRecordModel.fullName(student), reference));
        document.addTitle(I18n.t("record.pdf.title", StudentRecordModel.fullName(student)));
        document.addCreator("EDYRA");
        document.addAuthor("EDYRA");
        document.addSubject(reference);
        document.addKeywords(reference);

        document.open();
        document.add(header(student, photo));
        for (StudentRecordModel.Section section : sections) {
            document.add(spacer(10));
            document.add(sectionTable(section));
            if (StudentRecordModel.FAMILY.equals(section.id())) {
                for (StudentRecordFamily.Unit unit : family) {
                    document.add(spacer(6));
                    document.add(parentsTable(unit));
                }
            }
        }
        document.add(spacer(18));
        document.add(signatures());
        if (StringUtils.hasText(url)) {
            document.add(spacer(8));
            document.add(urlLine());
        }
        document.close();
        return out.toByteArray();
    }

    /**
     * Header: a brand band (framed photo, caption, large name, rounded chips), an accent stripe and a strip of the
     * key contact facts of the student.
     */
    private PdfPTable header(StudentDto student, byte[] photo) throws DocumentException {
        PdfPTable wrapper = new PdfPTable(1);
        wrapper.setWidthPercentage(100);
        wrapper.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);

        PdfPCell band = cell(BRAND, 0);
        band.addElement(band(student, photo));
        wrapper.addCell(band);

        PdfPCell stripe = cell(ACCENT, 0);
        stripe.setFixedHeight(4);
        wrapper.addCell(stripe);

        PdfPTable facts = facts(student);
        if (facts != null) {
            PdfPCell strip = cell(BRAND_SOFT, 0);
            strip.addElement(facts);
            wrapper.addCell(strip);
        }
        return wrapper;
    }

    private PdfPTable band(StudentDto student, byte[] photo) throws DocumentException {
        PdfPTable table = new PdfPTable(w(StringUtils.hasText(url) ? new float[]{1.1f, 4, 1.1f} : new float[]{1.1f, 4}));
        table.setWidthPercentage(100);
        table.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);

        // photo in a white frame (initials on a darker tile when there is none)
        PdfPCell photoCell = cell(BRAND, 16);
        photoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        PdfPTable frame = new PdfPTable(1);
        frame.setWidthPercentage(100);
        PdfPCell framed = new PdfPCell();
        framed.setBorder(Rectangle.NO_BORDER);
        framed.setPadding(3);
        framed.setBackgroundColor(BaseColor.WHITE);
        Image image = image(photo);
        if (image != null) {
            image.scaleToFit(84, 84);
            image.setAlignment(Image.MIDDLE);
            framed.addElement(image);
        } else {
            framed.setBackgroundColor(BRAND_DARK);
            framed.setFixedHeight(90);
            framed.setHorizontalAlignment(Element.ALIGN_CENTER);
            framed.setVerticalAlignment(Element.ALIGN_MIDDLE);
            Paragraph initials = new Paragraph(ph(initials(student), new Font(base, 30, Font.BOLD, BaseColor.WHITE)));
            initials.setAlignment(Element.ALIGN_CENTER);
            framed.addElement(initials);
        }
        frame.addCell(framed);
        photoCell.addElement(frame);
        table.addCell(photoCell);

        PdfPCell text = cell(BRAND, 16);
        text.setVerticalAlignment(Element.ALIGN_MIDDLE);
        text.addElement(paragraph(I18n.t("record.pdf.heading").toUpperCase(I18n.getCurrentLocale()), subtitleFont));
        Paragraph name = paragraph(StudentRecordModel.fullName(student), titleFont);
        name.setSpacingAfter(8);
        text.addElement(name);
        PdfPTable chips = chips(student);
        if (chips != null) {
            text.addElement(chips);
        }
        table.addCell(text);
        if (StringUtils.hasText(url)) {
            table.addCell(qrCell());
        }
        return table;
    }

    /**
     * QR code of the record URL in a white frame, with a caption: scanning it opens the student record in the app.
     */
    private PdfPCell qrCell() {
        PdfPCell cell = cell(BRAND, 16);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        try {
            java.util.Map<EncodeHintType, Object> hints = new java.util.HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            Image qr = new BarcodeQRCode(url, 1, 1, hints).getImage();
            qr.scaleToFit(80, 80);
            qr.setAlignment(Image.MIDDLE);

            PdfPTable frame = new PdfPTable(1);
            frame.setWidthPercentage(100);
            PdfPCell framed = new PdfPCell();
            framed.setBorder(Rectangle.NO_BORDER);
            framed.setPadding(4);
            framed.setBackgroundColor(BaseColor.WHITE);
            framed.addElement(qr);
            frame.addCell(framed);
            cell.addElement(frame);

            Paragraph caption = paragraph(I18n.t("record.pdf.qr.caption"), subtitleFont);
            caption.setAlignment(Element.ALIGN_CENTER);
            caption.setSpacingBefore(3);
            cell.addElement(caption);
        } catch (Exception ex) {
            log.warn("The QR code cannot be generated for {}", url, ex);
        }
        return cell;
    }

    /**
     * Rounded chips (code on white, the others on a darker blue), as wide as their text.
     */
    private PdfPTable chips(StudentDto student) {
        List<String> labels = new java.util.ArrayList<>();
        List<Boolean> primary = new java.util.ArrayList<>();
        addChip(labels, primary, student.getCode(), true);
        addChip(labels, primary, student.getStatus() == null ? null
                : StudioEnumTag.label(student.getStatus(), "student.status"), false);
        addChip(labels, primary, student.getGender() == null ? null
                : StudioEnumTag.label(student.getGender(), "student.gender"), false);
        addChip(labels, primary, StringUtils.hasText(student.getAdmissionNumber())
                ? I18n.t("student.field.admission.number") + " " + student.getAdmissionNumber() : null, false);
        if (labels.isEmpty()) {
            return null;
        }

        Font dark = new Font(base, 8.5f, Font.BOLD, BRAND);
        Font light = new Font(base, 8.5f, Font.BOLD, BaseColor.WHITE);
        int columns = labels.size() * 2 - 1;
        float[] widths = new float[columns];
        for (int i = 0; i < labels.size(); i++) {
            widths[i * 2] = textWidth(labels.get(i), 8.5f) + 18;
            if (i < labels.size() - 1) {
                widths[i * 2 + 1] = 5;
            }
        }
        PdfPTable table = new PdfPTable(columns);
        try {
            table.setTotalWidth(w(widths));
        } catch (DocumentException ex) {
            throw new IllegalStateException(ex);
        }
        table.setLockedWidth(true);
        table.setHorizontalAlignment(rtl ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        table.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        for (int i = 0; i < labels.size(); i++) {
            boolean main = primary.get(i);
            PdfPCell chip = new PdfPCell(ph(labels.get(i), main ? dark : light));
            chip.setBorder(Rectangle.NO_BORDER);
            chip.setHorizontalAlignment(Element.ALIGN_CENTER);
            chip.setPaddingTop(3);
            chip.setPaddingBottom(5);
            chip.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
            BaseColor fill = main ? BaseColor.WHITE : BRAND_DARK;
            chip.setCellEvent((c, position, canvases) -> {
                PdfContentByte cb = canvases[PdfPTable.BACKGROUNDCANVAS];
                cb.saveState();
                cb.setColorFill(fill);
                cb.roundRectangle(position.getLeft(), position.getBottom(), position.getWidth(),
                        position.getHeight(), position.getHeight() / 2);
                cb.fill();
                cb.restoreState();
            });
            table.addCell(chip);
            if (i < labels.size() - 1) {
                PdfPCell gap = new PdfPCell();
                gap.setBorder(Rectangle.NO_BORDER);
                table.addCell(gap);
            }
        }
        return table;
    }

    /**
     * Light strip under the band with the key contact facts (email, phone, enrolment date, classes).
     */
    private PdfPTable facts(StudentDto student) {
        List<Fact> facts = new java.util.ArrayList<>();
        addFact(facts, "record.pdf.reference", reference);
        addFact(facts, "student.field.email", student.getEmail());
        addFact(facts, "student.field.phone", student.getPhone(), true);
        addFact(facts, "student.field.enrollment.date", StudentRecordModel.date(student.getEnrollmentDate()), true);
        if (student.getClasses() != null) {
            addFact(facts, "student.field.classes", student.getClasses().stream()
                    .map(c -> StringUtils.hasText(c.getName()) ? c.getName() : c.getCode())
                    .filter(StringUtils::hasText).reduce((a, b) -> a + ", " + b).orElse(null));
        }
        if (facts.isEmpty()) {
            return null;
        }
        PdfPTable table = new PdfPTable(facts.size());
        table.setWidthPercentage(100);
        table.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        Font valueFont = new Font(base, 9.5f, Font.NORMAL, INK);
        for (Fact fact : facts) {
            PdfPCell cell = cell(BRAND_SOFT, 8);
            cell.setPaddingLeft(14);
            cell.setPaddingRight(14);
            cell.addElement(paragraph(fact.label().toUpperCase(I18n.getCurrentLocale()), labelFont));
            if (fact.forceLtr() && rtl) {
                cell.addElement(ltrValue(fact.value(), valueFont));
            } else {
                cell.addElement(paragraph(fact.value(), valueFont));
            }
            table.addCell(cell);
        }
        return table;
    }

    private PdfPTable sectionTable(StudentRecordModel.Section section) throws DocumentException {
        PdfPTable table = new PdfPTable(4);
        table.setWidths(w(1.2f, 2f, 1.2f, 2f));
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        // a row is never cut across two pages; short sections stay whole so a heading is never left alone at the
        // bottom of a page (long ones split between rows and repeat their heading)
        table.setSplitLate(true);
        table.setKeepTogether(section.entries().size() <= KEEP_TOGETHER_MAX_ENTRIES);
        table.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);

        PdfPCell title = new PdfPCell(ph(section.title(), sectionFont));
        title.setColspan(4);
        title.setBackgroundColor(BRAND_SOFT);
        // accent bar on the leading edge, hairline under the heading
        title.setBorder(Rectangle.BOTTOM | (rtl ? Rectangle.RIGHT : Rectangle.LEFT));
        title.setBorderColorBottom(LINE);
        title.setBorderWidthBottom(0.6f);
        title.setBorderColorLeft(BRAND);
        title.setBorderColorRight(BRAND);
        title.setBorderWidthLeft(3f);
        title.setBorderWidthRight(3f);
        title.setPadding(6);
        title.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        table.addCell(title);

        int pending = 0;   // half-width entries waiting in the current row (0 or 1)
        int row = 0;       // visual row, for the zebra striping
        BaseColor bg = BaseColor.WHITE;
        for (StudentRecordModel.Entry entry : section.entries()) {
            if (entry.heading()) {
                if (pending == 1) {
                    completeRow(table, pending, bg);
                    pending = 0;
                }
                table.addCell(span(ph(entry.label(), new Font(base, 9, Font.BOLD, INK)), 4, BaseColor.WHITE));
                continue;
            }
            boolean fullRow = entry.label() == null || entry.wide() || !entry.chips().isEmpty();
            if (fullRow && pending == 1) {
                pending = completeRow(table, pending, bg);   // close the half-filled row first
            }
            if (pending == 0) {
                bg = row++ % 2 == 0 ? BaseColor.WHITE : ZEBRA;
            }
            if (entry.label() == null) {
                table.addCell(span(ph(text(entry.value()), valueFont), 4, bg));
            } else if (fullRow) {
                table.addCell(labelCell(entry.label(), bg));
                table.addCell(valueCell(entry, 3, bg));
            } else {
                table.addCell(labelCell(entry.label(), bg));
                table.addCell(valueCell(entry, 1, bg));
                pending = (pending + 1) % 2;
            }
        }
        completeRow(table, pending, bg);
        return table;
    }

    /**
     * Pads a half-filled row so the next entry starts on a new row.
     */
    private int completeRow(PdfPTable table, int pending, BaseColor background) {
        if (pending == 1) {
            PdfPCell blank = span(ph(" ", valueFont), 2, background);
            table.addCell(blank);
        }
        return 0;
    }

    private PdfPCell labelCell(String label, BaseColor background) {
        PdfPCell cell = span(ph(label, labelFont), 1, background);
        cell.setPaddingTop(7);
        return cell;
    }

    private PdfPCell valueCell(StudentRecordModel.Entry entry, int colspan, BaseColor background) {
        String value = entry.chips().isEmpty() ? text(entry.value()) : String.join("   \u2022   ", entry.chips());
        return entry.forceLtr() ? ltrSpan(ph(value, valueFont), colspan, background)
                : span(ph(value, valueFont), colspan, background);
    }

    private PdfPCell span(Phrase phrase, int colspan, BaseColor background) {
        PdfPCell cell = new PdfPCell(phrase);
        cell.setColspan(colspan);
        cell.setBackgroundColor(background);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(LINE);
        cell.setPadding(5);
        cell.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        return cell;
    }

    /**
     * Same as {@link #span(Phrase, int, BaseColor)} but always left-to-right, for a value
     * (e.g. a phone number) that must never be bidi-reordered regardless of document direction.
     */
    private PdfPCell ltrSpan(Phrase phrase, int colspan, BaseColor background) {
        PdfPCell cell = new PdfPCell(phrase);
        cell.setColspan(colspan);
        cell.setBackgroundColor(background);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(LINE);
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setRunDirection(PdfWriter.RUN_DIRECTION_LTR);
        return cell;
    }

    /**
     * Father and mother side by side, one card each. In Arabic the cards, their text and their columns run right to
     * left and the text is right-aligned; in the other languages they run left to right.
     */
    private PdfPTable parentsTable(StudentRecordFamily.Unit unit) {
        PdfPTable table = new PdfPTable(w(1f, 0.06f, 1f));
        table.setWidthPercentage(100);
        table.setKeepTogether(true);
        table.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        if (unit.title() != null) {
            PdfPCell title = new PdfPCell(ph(unit.title(), new Font(base, 9, Font.BOLD, INK)));
            title.setColspan(3);
            title.setBorder(Rectangle.NO_BORDER);
            title.setPaddingBottom(4);
            title.setHorizontalAlignment(start());
            title.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
            table.addCell(title);
        }
        table.addCell(parentCard(unit.father()));
        PdfPCell gap = new PdfPCell();
        gap.setBorder(Rectangle.NO_BORDER);
        table.addCell(gap);
        table.addCell(parentCard(unit.mother()));
        return table;
    }

    /**
     * A value that must stay left-to-right even inside a right-to-left (Arabic) cell —
     * a phone number, say: a one-cell table carrying its own {@code RUN_DIRECTION_LTR},
     * nested inside the surrounding cell, the same trick {@link #urlLine()} uses for the
     * signature line. Unlike {@link #paragraph(String, Font)} this never follows {@link #rtl}.
     */
    private PdfPTable ltrValue(String text, Font font) {
        PdfPTable value = new PdfPTable(1);
        value.setWidthPercentage(100);
        value.setRunDirection(PdfWriter.RUN_DIRECTION_LTR);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(0);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setRunDirection(PdfWriter.RUN_DIRECTION_LTR);
        value.addCell(cell);
        return value;
    }

    /**
     * The online address under the signatures. A bare paragraph added to the document has no right-to-left engine
     * (Arabic comes out reversed and unjoined), so the line sits in a one-cell table that carries the direction.
     */
    private PdfPTable urlLine() {
        PdfPTable line = new PdfPTable(1);
        line.setWidthPercentage(100);
        line.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        PdfPCell cell = new PdfPCell(ph(I18n.t("record.pdf.qr.url") + " " + url, smallFont));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(0);
        cell.setHorizontalAlignment(start());
        cell.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        line.addCell(cell);
        return line;
    }

    private int start() {
        return rtl ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT;
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    /**
     * One parent card: a tinted role header with an accent bar, then the photo (or rounded initials) beside the
     * name and code, then every detail as a label / value row, then the files (primary document + additional
     * files) as further label / value rows.
     */
    private PdfPCell parentCard(StudentRecordFamily.Parent parent) {
        PdfPTable card = new PdfPTable(w(1.15f, 2.6f));
        card.setWidthPercentage(100);
        card.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);

        // role header
        PdfPCell role = new PdfPCell(ph(parent.role(), new Font(base, 9.5f, Font.BOLD, BRAND)));
        role.setColspan(2);
        role.setBackgroundColor(BRAND_SOFT);
        role.setBorder(Rectangle.BOTTOM | (rtl ? Rectangle.RIGHT : Rectangle.LEFT));
        role.setBorderColorBottom(LINE);
        role.setBorderWidthBottom(0.6f);
        role.setBorderColorLeft(BRAND);
        role.setBorderColorRight(BRAND);
        role.setBorderWidthLeft(3f);
        role.setBorderWidthRight(3f);
        role.setPadding(6);
        role.setHorizontalAlignment(start());
        role.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        card.addCell(role);

        // photo / initials
        PdfPCell photo = new PdfPCell();
        photo.setBorder(Rectangle.NO_BORDER);
        photo.setPadding(8);
        photo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        photo.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        Image image = image(parent.photo());
        if (image != null && !parent.missing()) {
            image.scaleToFit(62, 62);
            image.setAlignment(Image.MIDDLE);
            image.setBorder(Rectangle.BOX);
            image.setBorderColor(LINE);
            image.setBorderWidth(1f);
            photo.addElement(image);
        } else {
            photo.setFixedHeight(62);
            photo.setHorizontalAlignment(Element.ALIGN_CENTER);
            Paragraph initials = new Paragraph(ph(parent.missing() ? "?" : initialsOf(parent.name()),
                    new Font(base, 20, Font.BOLD, BRAND)));
            initials.setAlignment(Element.ALIGN_CENTER);
            photo.addElement(initials);
            photo.setCellEvent((c, position, canvases) -> {
                PdfContentByte cb = canvases[PdfPTable.BACKGROUNDCANVAS];
                cb.saveState();
                cb.setColorFill(BRAND_SOFT);
                float size = Math.min(position.getWidth(), position.getHeight()) - 12;
                cb.roundRectangle(position.getLeft() + (position.getWidth() - size) / 2,
                        position.getBottom() + (position.getHeight() - size) / 2, size, size, 10);
                cb.fill();
                cb.restoreState();
            });
        }
        card.addCell(photo);

        // name + code
        PdfPCell identity = new PdfPCell();
        identity.setBorder(Rectangle.NO_BORDER);
        identity.setPadding(8);
        identity.setVerticalAlignment(Element.ALIGN_MIDDLE);
        identity.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        Paragraph name = paragraph(parent.name(), new Font(base, 11.5f, Font.BOLD, parent.missing() ? MUTED : INK));
        name.setSpacingAfter(3);
        identity.addElement(name);
        if (StringUtils.hasText(parent.code())) {
            identity.addElement(paragraph(parent.code(), new Font(base, 8.5f, Font.BOLD, BRAND)));
        }
        card.addCell(identity);

        // details
        BaseColor bg = BaseColor.WHITE;
        for (StudentRecordFamily.Detail detail : parent.details()) {
            card.addCell(detailCell(detail.label(), labelFont, bg));
            card.addCell(detailCell(detail.value(), new Font(base, 9, Font.NORMAL, INK), bg, detail.forceLtr()));
            bg = bg == BaseColor.WHITE ? ZEBRA : BaseColor.WHITE;
        }

        // ── Files (primary document + additional files) ──
        if (parent.files() != null && !parent.missing() && parent.files().hasAny()) {
            StudentRecordFamily.Files files = parent.files();

            // divider
            PdfPCell divider = span(ph(I18n.t("record.section.documents"), new Font(base, 8.5f, Font.BOLD, BRAND)),
                    2, BRAND_SOFT);
            divider.setPadding(5);
            card.addCell(divider);

            if (StringUtils.hasText(files.primaryFileName())) {
                card.addCell(detailCell(I18n.t("student.field.primary.document"), labelFont, bg));
                card.addCell(detailCell(files.primaryFileName(),
                        new Font(base, 9, Font.NORMAL, INK), bg, false));
                bg = bg == BaseColor.WHITE ? ZEBRA : BaseColor.WHITE;
            }
            if (files.additional() != null) {
                for (StudentRecordFamily.FileEntry file : files.additional()) {
                    card.addCell(detailCell(I18n.t("student.field.additional.files"), labelFont, bg));
                    card.addCell(detailCell(file.name(),
                            new Font(base, 9, Font.NORMAL, INK), bg, false));
                    bg = bg == BaseColor.WHITE ? ZEBRA : BaseColor.WHITE;
                }
            }
        }

        PdfPCell frame = new PdfPCell();
        frame.setPadding(0);
        frame.setBorderColor(LINE);
        frame.setBorderWidth(0.8f);
        frame.addElement(card);
        return frame;
    }

    private PdfPCell detailCell(String text, Font font, BaseColor background) {
        return detailCell(text, font, background, false);
    }

    /**
     * {@code forceLtr} is for a value (e.g. a phone number) that must stay left-to-right and
     * left-aligned regardless of document direction — see {@link #ltrValue(String, Font)}.
     */
    private PdfPCell detailCell(String text, Font font, BaseColor background, boolean forceLtr) {
        PdfPCell cell = new PdfPCell(ph(text, font));
        cell.setBackgroundColor(background);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(LINE);
        cell.setBorderWidthBottom(0.4f);
        cell.setPadding(5);
        cell.setHorizontalAlignment(forceLtr ? Element.ALIGN_LEFT : start());
        cell.setRunDirection(forceLtr ? PdfWriter.RUN_DIRECTION_LTR
                : (rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR));
        return cell;
    }

    private PdfPTable signatures() throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setKeepTogether(true);
        for (String key : new String[]{"record.pdf.sign.parents", "record.pdf.sign.school"}) {
            PdfPCell cell = new PdfPCell(ph(I18n.t(key), labelFont));
            cell.setFixedHeight(70);
            cell.setPadding(8);
            cell.setBorderColor(LINE);
            cell.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
            table.addCell(cell);
        }
        return table;
    }

    private PdfPCell cell(BaseColor background, float padding) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(background);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(padding);
        cell.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        return cell;
    }

    /**
     * Text in the given font; with the Arabic font each character the font lacks (Latin letters of names, French or
     * English labels) falls back to Helvetica, so mixed text prints completely.
     */
    private Phrase ph(String text, Font font) {
        if (!rtl || latin == null) {
            return new Phrase(text, font);
        }
        FontSelector selector = new FontSelector();
        selector.addFont(font);
        selector.addFont(new Font(latin, font.getSize(), font.getStyle(), font.getColor()));
        return selector.process(text);
    }

    private Paragraph paragraph(String text, Font font) {
        Paragraph paragraph = new Paragraph(ph(text, font));
        paragraph.setAlignment(rtl ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        paragraph.setSpacingAfter(2);
        return paragraph;
    }

    private Paragraph spacer(float height) {
        Paragraph spacer = new Paragraph(" ", new Font(base, 1));
        spacer.setLeading(height);
        return spacer;
    }

    /**
     * Column widths in the order the columns are laid out on the page. iText applies the widths of a right-to-left
     * table from the left edge, so they are reversed for Arabic to keep the same column getting the same share.
     */
    private float[] w(float... widths) {
        if (!rtl) {
            return widths;
        }
        float[] reversed = new float[widths.length];
        for (int i = 0; i < widths.length; i++) {
            reversed[i] = widths[widths.length - 1 - i];
        }
        return reversed;
    }

    /**
     * Width of a text as it is drawn: shaped and reordered for Arabic, plain font metrics otherwise.
     */
    private float textWidth(String text, float size) {
        Font font = new Font(base, size, Font.BOLD);
        return rtl
                ? ColumnText.getWidth(ph(text, font), PdfWriter.RUN_DIRECTION_RTL, 0)
                : base.getWidthPoint(text, size);
    }

    /**
     * One label/value row of the facts strip. {@code forceLtr} is for values that must never
     * be bidi-reordered regardless of document direction (e.g. a phone number) — see
     * {@link #ltrValue(String, Font)}.
     */
    private record Fact(String label, String value, boolean forceLtr) {
    }

    /**
     * Footer: the student name and the generation date on one side, "Page n / total" on the other. The total is
     * filled in when the document closes.
     */
    private final class Footer extends PdfPageEventHelper {

        private final String name;
        private final String reference;
        private PdfTemplate total;

        Footer(String name, String reference) {
            this.name = name;
            this.reference = reference;
        }

        @Override
        public void onOpenDocument(PdfWriter writer, Document document) {
            total = writer.getDirectContent().createTemplate(TOTAL_WIDTH, 12);
        }

        /**
         * English: document line on the left, "Page n / N" on the right. Arabic: the mirror image, with the text
         * run through the right-to-left engine so the letters are joined and the numbers keep their order.
         */
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            float y = document.bottom() - 22;
            cb.setColorStroke(LINE);
            cb.moveTo(document.left(), y + 14);
            cb.lineTo(document.right(), y + 14);
            cb.stroke();

            int direction = rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR;
            Phrase line = ph(reference + "   \u2022   " + name + "   \u2022   "
                    + I18n.t("record.pdf.generated", StudentRecordModel.date(LocalDate.now())), smallFont);
            Phrase page = ph(I18n.t("record.pdf.page") + " " + writer.getPageNumber() + " /", smallFont);

            if (rtl) {
                // line on the right edge; "N / n <label>" on the left edge, the total filling the template
                ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT, line, document.right(), y, 0, direction, 0);
                cb.addTemplate(total, document.left(), y);
                ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, page, document.left() + TOTAL_WIDTH, y, 0,
                        direction, 0);
            } else {
                ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, line, document.left(), y, 0, direction, 0);
                float width = textWidth(I18n.t("record.pdf.page") + " " + writer.getPageNumber() + " /", 8) + 4;
                float x = document.right() - width - TOTAL_WIDTH;
                ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, page, x, y, 0, direction, 0);
                cb.addTemplate(total, x + width, y);
            }
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            // the template is as wide as the total: right-aligned next to the slash in Arabic, left-aligned after it
            ColumnText.showTextAligned(total, rtl ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT,
                    ph(String.valueOf(writer.getPageNumber() - 1), smallFont), rtl ? TOTAL_WIDTH - 2 : 0, 0, 0);
        }
    }
}
