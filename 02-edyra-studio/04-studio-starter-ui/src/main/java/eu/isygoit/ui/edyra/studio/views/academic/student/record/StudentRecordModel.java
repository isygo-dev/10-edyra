package eu.isygoit.ui.edyra.studio.views.academic.student.record;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.academic.student.dialog.StudentAcademicPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Presentation model of the student record: the sections and the label/value entries shown by both the record view
 * and the printed PDF, so the two always carry the same data.
 */
final class StudentRecordModel {

    static final String IDENTITY = "identity";
    static final String CONTACT = "contact";
    static final String ACADEMIC = "academic";
    static final String FAMILY = "family";
    static final String LEARNING = "learning";
    static final String NOTES = "notes";
    static final String DOCUMENTS = "documents";

    static final List<String> SECTION_IDS =
            List.of(IDENTITY, CONTACT, ACADEMIC, FAMILY, LEARNING, NOTES, DOCUMENTS);

    private StudentRecordModel() {
    }

    static List<Section> all(StudentDto s) {
        return SECTION_IDS.stream().map(id -> section(s, id)).toList();
    }

    static Section section(StudentDto s, String id) {
        return new Section(id, icon(id), title(id), entries(s, id));
    }

    static VaadinIcon icon(String id) {
        return switch (id) {
            case IDENTITY -> VaadinIcon.USER_CARD;
            case CONTACT -> VaadinIcon.PHONE;
            case ACADEMIC -> VaadinIcon.ACADEMY_CAP;
            case FAMILY -> VaadinIcon.USER_HEART;
            case LEARNING -> VaadinIcon.HEART;
            case NOTES -> VaadinIcon.EDIT;
            default -> VaadinIcon.FILE_TEXT_O;
        };
    }

    static String title(String id) {
        return I18n.t(switch (id) {
            case IDENTITY -> "student.section.identity";
            case CONTACT -> "student.section.contact";
            case ACADEMIC -> "student.section.academic";
            case FAMILY -> "student.section.parents";
            case LEARNING -> "student.section.learning.medical";
            case NOTES -> "record.section.notes";
            default -> "record.section.documents";
        });
    }

    static List<Entry> entries(StudentDto s, String id) {
        return switch (id) {
            case IDENTITY -> identity(s);
            case CONTACT -> contact(s);
            case ACADEMIC -> academic(s);
            case FAMILY -> family(s);
            case LEARNING -> learning(s);
            case NOTES -> List.of(Entry.wide("student.field.notes", s.getNotes()));
            default -> documents(s);
        };
    }

    private static List<Entry> identity(StudentDto s) {
        return List.of(
                Entry.of("student.field.code", s.getCode()),
                Entry.of("student.field.title", s.getTitle()),
                Entry.of("student.field.first.name", s.getFirstName()),
                Entry.of("student.field.last.name", s.getLastName()),
                Entry.of("student.field.gender", s.getGender() == null ? null
                        : StudioEnumTag.label(s.getGender(), "student.gender")),
                Entry.ltr("student.field.birth.date", birthDate(s.getBirthDate())),
                Entry.of("student.field.birth.place", s.getBirthPlace()),
                Entry.of("student.field.national.id", s.getNationalId()),
                Entry.of("student.field.nationality", s.getNationality()));
    }

    private static List<Entry> contact(StudentDto s) {
        return List.of(
                Entry.of("student.field.email", s.getEmail()),
                Entry.phone("student.field.phone", s.getPhone()),
                Entry.wide("student.field.address", s.getAddress()),
                Entry.of("student.field.city", s.getCity()),
                Entry.of("student.field.postal.code", s.getPostalCode()),
                Entry.of("student.field.country", s.getCountry()));
    }

    /* ══════════════════════════════════════════════════════════════
     * Sections
     * ══════════════════════════════════════════════════════════════ */

    private static List<Entry> academic(StudentDto s) {
        List<String> levels = s.getLevels() == null ? List.of() : s.getLevels().stream()
                .map(l -> label(l.getCode(), l.getName())).toList();
        List<String> classes = s.getClasses() == null ? List.of() : s.getClasses().stream()
                .map(c -> label(c.getCode(), c.getName())).toList();
        return List.of(
                Entry.of("student.field.category", StringUtils.hasText(s.getStudentCategory())
                        ? StudentAcademicPickers.categoryLabel(s.getStudentCategory()) : null),
                Entry.of("student.field.status", s.getStatus() == null ? null
                        : StudioEnumTag.label(s.getStatus(), "student.status")),
                Entry.ltr("student.field.enrollment.date", date(s.getEnrollmentDate())),
                Entry.of("student.field.admission.number", s.getAdmissionNumber()),
                Entry.of("student.field.registration.number", s.getRegistrationNumber()),
                Entry.of("student.field.previous.school", s.getPreviousSchool()),
                Entry.of("student.field.previous.class", s.getPreviousClass()),
                Entry.chips("student.field.levels", levels),
                Entry.chips("student.field.classes", classes));
    }

    private static List<Entry> family(StudentDto s) {
        List<StudentParentLinkDto> links = s.getParents();
        if (links == null || links.isEmpty()) {
            return List.of(Entry.message(I18n.t("student.dialog.details.parents.empty")));
        }
        List<Entry> out = new ArrayList<>();
        for (int i = 0; i < links.size(); i++) {
            StudentParentLinkDto link = links.get(i);
            if (links.size() > 1) {
                out.add(Entry.heading(I18n.t("student.parents.unit") + " " + (i + 1)));
            }
            // father and mother (photo + every detail) are rendered as cards by StudentRecordFamily
            out.add(Entry.of("student.parents.situation", link.getSituation() == null ? null
                    : StudioEnumTag.label(link.getSituation(), "parent.situation")));
            out.add(Entry.of("student.parents.primary.contact", selection(link.getPrimaryContact())));
            out.add(Entry.of("student.parents.financial.responsible", selection(link.getFinancialResponsible())));
            out.add(Entry.of("student.parents.legal.guardian", selection(link.getLegalGuardian())));
            out.add(Entry.of("student.parents.emergency.contact", selection(link.getEmergencyContact())));
            if (StringUtils.hasText(link.getNotes())) {
                out.add(Entry.wide("student.parents.notes", link.getNotes()));
            }
        }
        return out;
    }

    private static List<Entry> learning(StudentDto s) {
        List<String> languages = s.getLanguages() == null ? List.of() : s.getLanguages().stream()
                .map(l -> I18n.t("language." + l.name())).toList();
        return List.of(
                Entry.chips("student.field.languages", languages),
                Entry.of("student.field.has.special.needs", yesNo(s.getHasSpecialNeeds())),
                Entry.of("student.field.has.scholarship", yesNo(s.getHasScholarship())),
                Entry.wide("student.field.special.needs.description", s.getSpecialNeedsDescription()),
                Entry.wide("student.field.scholarship.reference", s.getScholarshipReference()),
                Entry.of("student.field.blood.type", s.getBloodType()),
                Entry.of("student.field.allergies", s.joinAllergies()),
                Entry.wide("student.field.medical.notes", s.getMedicalNotes()));
    }

    private static List<Entry> documents(StudentDto s) {
        List<String> files = s.getAdditionalFiles() == null ? List.of() : s.getAdditionalFiles().stream()
                .map(StudentLinkedFileDto::getOriginalFileName)
                .filter(StringUtils::hasText)
                .toList();
        return List.of(
                Entry.wide("student.field.primary.document", s.getOriginalFileName()),
                Entry.chips("student.field.additional.files", files));
    }

    static String fullName(StudentDto s) {
        String name = Stream.of(s.getFirstName(), s.getLastName())
                .filter(StringUtils::hasText).reduce((a, b) -> a + " " + b).orElse("");
        if (StringUtils.hasText(s.getTitle()) && !name.isEmpty()) {
            name = s.getTitle().trim() + " " + name;
        }
        return name.isEmpty() ? (StringUtils.hasText(s.getCode()) ? s.getCode() : "-") : name;
    }

    static String date(LocalDate date) {
        return LocaleAwareDateFormat.format(date);
    }

    /* ══════════════════════════════════════════════════════════════
     * Formatting helpers
     * ══════════════════════════════════════════════════════════════ */

    private static String birthDate(LocalDate birth) {
        if (birth == null) {
            return null;
        }
        int years = Period.between(birth, LocalDate.now()).getYears();
        return date(birth) + " (" + I18n.t("record.age", years) + ")";
    }

    private static String person(ParentMinDto ref, String code) {
        if (ref == null) {
            return StringUtils.hasText(code) ? code : null;
        }
        String name = Stream.of(ref.getFirstName(), ref.getLastName())
                .filter(StringUtils::hasText).reduce((a, b) -> a + " " + b).orElse("");
        return Stream.of(name.isEmpty() ? ref.getCode() : name, ref.getPhone(), ref.getEmail())
                .filter(StringUtils::hasText).reduce((a, b) -> a + "  •  " + b).orElse(null);
    }

    private static String selection(IEnumParentSelection.Types value) {
        return value == null ? null : StudioEnumTag.label(value, "parent.selection");
    }

    private static String yesNo(Boolean value) {
        return value == null ? null : I18n.t(value ? "record.yes" : "record.no");
    }

    private static String label(String code, String name) {
        if (!StringUtils.hasText(code)) {
            return name == null ? "" : name;
        }
        return StringUtils.hasText(name) ? code + " - " + name : code;
    }

    /**
     * One displayed value. {@code label == null} makes a plain message, {@code heading} a sub-title inside a section,
     * {@code wide} a value that takes the full width, {@code chips} a list rendered as tags, {@code forceLtr} a value
     * (e.g. a phone number) that must never be bidi-reordered regardless of document/page direction.
     */
    record Entry(String label, String value, List<String> chips, boolean wide, boolean heading, boolean forceLtr) {

        static Entry of(String labelKey, String value) {
            return new Entry(I18n.t(labelKey), value, List.of(), false, false, false);
        }

        /**
         * A value with no strong-direction character of its own (a phone number, a date):
         * must never be bidi-reordered, in a Vaadin screen or the shared PDF alike.
         */
        static Entry ltr(String labelKey, String value) {
            return new Entry(I18n.t(labelKey), value, List.of(), false, false, true);
        }

        static Entry phone(String labelKey, String value) {
            return ltr(labelKey, value);
        }

        static Entry wide(String labelKey, String value) {
            return new Entry(I18n.t(labelKey), value, List.of(), true, false, false);
        }

        static Entry chips(String labelKey, List<String> chips) {
            return new Entry(I18n.t(labelKey), null, chips, true, false, false);
        }

        static Entry heading(String text) {
            return new Entry(text, null, List.of(), true, true, false);
        }

        static Entry message(String text) {
            return new Entry(null, text, List.of(), true, false, false);
        }
    }

    record Section(String id, VaadinIcon icon, String title, List<Entry> entries) {
    }
}
