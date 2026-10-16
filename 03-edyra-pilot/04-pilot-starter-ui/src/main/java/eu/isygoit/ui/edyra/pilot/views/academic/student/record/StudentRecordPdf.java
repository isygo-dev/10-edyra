package eu.isygoit.ui.edyra.pilot.views.academic.student.record;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.FontSelector;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfTemplate;
import com.itextpdf.text.pdf.BarcodeQRCode;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.qrcode.EncodeHintType;
import com.itextpdf.text.pdf.qrcode.ErrorCorrectionLevel;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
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
    private static final String EMPTY = "\u2014";

    /** Bundled Arabic-capable font (SIL OFL); system fonts below are only a fallback. */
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

    private final boolean rtl;
    private String url;
    private String reference;
    private final BaseFont base;
    private final BaseFont latin;
    private final Font titleFont;
    private final Font subtitleFont;
    private final Font chipFont;
    private final Font sectionFont;
    private final Font labelFont;
    private final Font valueFont;
    private final Font smallFont;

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

    /* ══════════════════════════════════════════════════════════════
     * Document
     * ══════════════════════════════════════════════════════════════ */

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
            document.add(paragraph(I18n.t("record.pdf.qr.url") + " " + url, smallFont));
        }
        document.close();
        return out.toByteArray();
    }

    private static final BaseColor BRAND_DARK = new BaseColor(30, 64, 175);
    private static final BaseColor ACCENT = new BaseColor(245, 158, 11);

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
        PdfPTable table = new PdfPTable(StringUtils.hasText(url) ? new float[]{1.1f, 4, 1.1f} : new float[]{1.1f, 4});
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
                : PilotEnumTag.label(student.getStatus(), "student.status"), false);
        addChip(labels, primary, student.getGender() == null ? null
                : PilotEnumTag.label(student.getGender(), "student.gender"), false);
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
            widths[i * 2] = base.getWidthPoint(labels.get(i), 8.5f) + 18;
            if (i < labels.size() - 1) {
                widths[i * 2 + 1] = 5;
            }
        }
        PdfPTable table = new PdfPTable(columns);
        try {
            table.setTotalWidth(widths);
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

    private static void addChip(List<String> labels, List<Boolean> primary, String label, boolean main) {
        if (StringUtils.hasText(label)) {
            labels.add(label);
            primary.add(main);
        }
    }

    /**
     * Light strip under the band with the key contact facts (email, phone, enrolment date, classes).
     */
    private PdfPTable facts(StudentDto student) {
        List<String[]> facts = new java.util.ArrayList<>();
        addFact(facts, "record.pdf.reference", reference);
        addFact(facts, "student.field.email", student.getEmail());
        addFact(facts, "student.field.phone", student.getPhone());
        addFact(facts, "student.field.enrollment.date", StudentRecordModel.date(student.getEnrollmentDate()));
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
        for (String[] fact : facts) {
            PdfPCell cell = cell(BRAND_SOFT, 8);
            cell.setPaddingLeft(14);
            cell.setPaddingRight(14);
            cell.addElement(paragraph(fact[0].toUpperCase(I18n.getCurrentLocale()), labelFont));
            cell.addElement(paragraph(fact[1], new Font(base, 9.5f, Font.NORMAL, INK)));
            table.addCell(cell);
        }
        return table;
    }

    private static void addFact(List<String[]> facts, String labelKey, String value) {
        if (StringUtils.hasText(value)) {
            facts.add(new String[]{I18n.t(labelKey), value});
        }
    }


    private PdfPTable sectionTable(StudentRecordModel.Section section) throws DocumentException {
        PdfPTable table = new PdfPTable(4);
        table.setWidths(new float[]{1.2f, 2f, 1.2f, 2f});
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
        return span(ph(value, valueFont), colspan, background);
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
     * Father and mother side by side: role, photo, name, code and every detail.
     */
    private PdfPTable parentsTable(StudentRecordFamily.Unit unit) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setKeepTogether(true);
        table.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);
        if (unit.title() != null) {
            PdfPCell title = span(ph(unit.title(), new Font(base, 9, Font.BOLD, INK)), 2, BaseColor.WHITE);
            table.addCell(title);
        }
        table.addCell(parentCell(unit.father()));
        table.addCell(parentCell(unit.mother()));
        return table;
    }

    private PdfPCell parentCell(StudentRecordFamily.Parent parent) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(8);
        cell.setBorderColor(LINE);
        cell.setBackgroundColor(BaseColor.WHITE);
        cell.setRunDirection(rtl ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR);

        cell.addElement(paragraph(parent.role().toUpperCase(I18n.getCurrentLocale()),
                new Font(base, 7.5f, Font.BOLD, BRAND)));
        Image image = image(parent.photo());
        if (image != null) {
            image.scaleToFit(76, 76);
            image.setAlignment(rtl ? Image.RIGHT : Image.LEFT);
            image.setSpacingAfter(4);
            cell.addElement(image);
        }
        cell.addElement(paragraph(parent.name(), new Font(base, 11, Font.BOLD, INK)));
        if (StringUtils.hasText(parent.code())) {
            cell.addElement(paragraph(parent.code(), smallFont));
        }
        Font detail = new Font(base, 8.5f, Font.NORMAL, INK);
        for (String[] d : parent.details()) {
            cell.addElement(paragraph(d[0] + ": " + d[1], detail));
        }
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

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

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
            total = writer.getDirectContent().createTemplate(30, 12);
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            float y = document.bottom() - 22;
            cb.setColorStroke(LINE);
            cb.moveTo(document.left(), y + 14);
            cb.lineTo(document.right(), y + 14);
            cb.stroke();

            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    ph(reference + "   \u2022   " + name + "   \u2022   "
                            + I18n.t("record.pdf.generated", StudentRecordModel.date(LocalDate.now())), smallFont),
                    document.left(), y, 0);

            String page = I18n.t("record.pdf.page") + " " + writer.getPageNumber() + " / ";
            float width = base.getWidthPoint(page, 8);
            float x = document.right() - width - 14;
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, ph(page, smallFont), x, y, 0);
            cb.addTemplate(total, x + width, y);
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            ColumnText.showTextAligned(total, Element.ALIGN_LEFT,
                    ph(String.valueOf(writer.getPageNumber() - 1), smallFont), 0, 0, 0);
        }
    }
}
