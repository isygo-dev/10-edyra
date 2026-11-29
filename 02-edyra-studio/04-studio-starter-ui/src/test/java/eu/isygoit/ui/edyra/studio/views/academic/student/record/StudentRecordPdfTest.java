package eu.isygoit.ui.edyra.studio.views.academic.student.record;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import eu.isygoit.dto.data.StudentDto;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Content and pagination checks of the student record PDF. The I18n helper works without a Spring context (keys
 * are returned as they are), so the assertions look at data values and the keys of the fixed labels.
 */
class StudentRecordPdfTest {

    private static final String CODE = "STU-2024-00451";
    private static final String QR_URL = "https://edyra.test/edyra-studio/student-record/451";

    private static StudentDto student(String notes) {
        return StudentDto.builder()
                .id(451L)
                .code(CODE)
                .firstName("Yasmine")
                .lastName("Trabelsi")
                .email("yasmine.trabelsi@student.test")
                .phone("+216 55 123 456")
                .city("Tunis")
                .nationality("Tunisia")
                .previousSchool("Lycee Carnot")
                .bloodType("A+")
                .allergies(Arrays.asList("Peanuts"))
                .notes(notes)
                .build();
    }

    private static String text(byte[] pdf, int page) throws Exception {
        return PdfTextExtractor.getTextFromPage(new PdfReader(pdf), page).replaceAll("\\s+", " ");
    }

    private static byte[] build(StudentDto s) throws Exception {
        return StudentRecordPdf.build(s, null, StudentRecordModel.all(s), List.of(), QR_URL);
    }

    @Test
    void keepsEveryBusinessValue() throws Exception {
        byte[] pdf = build(student("Short note"));
        PdfReader reader = new PdfReader(pdf);
        StringBuilder all = new StringBuilder();
        for (int page = 1; page <= reader.getNumberOfPages(); page++) {
            all.append(text(pdf, page)).append(' ');
        }
        String content = all.toString();

        for (String expected : List.of("Yasmine Trabelsi", CODE, "yasmine.trabelsi@student.test", "+216 55 123 456",
                "Tunis", "Tunisia", "Lycee Carnot", "A+", "Peanuts", "Short note", QR_URL)) {
            assertTrue(content.contains(expected), "missing in the PDF: " + expected);
        }
    }

    @Test
    void longContentFlowsOverSeveralPagesAndEveryPageIsFooted() throws Exception {
        String paragraph = "Observation de suivi pedagogique et medical a conserver dans le dossier de l'eleve. ";
        byte[] pdf = build(student(paragraph.repeat(400)));

        int pages = new PdfReader(pdf).getNumberOfPages();
        assertTrue(pages >= 2, "a long note must overflow onto another page, got " + pages);

        for (int page = 1; page <= pages; page++) {
            String content = text(pdf, page);
            assertTrue(content.contains("DOS-" + CODE), "page " + page + " has no document reference in its footer");
            assertTrue(content.contains("Yasmine Trabelsi"), "page " + page + " has no student name in its footer");
        }
    }

    @Test
    void firstPageCarriesTheHeaderAndTheOtherPagesDoNot() throws Exception {
        byte[] pdf = build(student("Observation. ".repeat(900)));
        int pages = new PdfReader(pdf).getNumberOfPages();
        assertTrue(pages >= 2);

        assertTrue(text(pdf, 1).toLowerCase().contains("record.pdf.heading"), "the title block belongs to the first page");
        assertEquals(false, text(pdf, pages).toLowerCase().contains("record.pdf.heading"),
                "the title block must not be repeated on later pages");
    }

    @Test
    void worksWithoutOptionalData() throws Exception {
        StudentDto minimal = StudentDto.builder().id(1L).firstName("A").lastName("B").build();
        byte[] pdf = StudentRecordPdf.build(minimal, null, StudentRecordModel.all(minimal), List.of(), null);
        assertTrue(new PdfReader(pdf).getNumberOfPages() >= 1);
    }
}
