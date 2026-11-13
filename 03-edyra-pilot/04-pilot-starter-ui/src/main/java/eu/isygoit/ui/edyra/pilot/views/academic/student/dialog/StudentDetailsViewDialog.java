package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.api.StudentImageServiceApi;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.DetailHero;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Read-only view of a {@link StudentDto}: every DTO field except {@code id}
 * (never displayed) is shown, grouped in tabs. {@code code} is read-only.
 *
 * <p>The hero avatar is <b>downloaded</b> through {@link StudentImageServiceApi};
 * the DTO's static {@code imagePath} is only used as a fallback when the
 * download fails or the service is unavailable.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class StudentDetailsViewDialog extends PilotDetailsDialog {

    private final StudentDto dto;
    private final StudentFacadeServiceApi service;

    public StudentDetailsViewDialog(StudentDto dto,
                                    StudentFacadeServiceApi service) {
        super(I18n.t("student.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);

        applyWidth(PilotDialogLayout.WIDTH_L);
        buildContent();
    }

    private static StudentDto reloadFullIfNeeded(StudentDto dto, StudentFacadeServiceApi service) {
        if (dto == null || dto.getId() == null || service == null) return dto;
        boolean needsReload = (dto.getAdditionalFiles() == null || dto.getAdditionalFiles().isEmpty())
                && (dto.getImagePath() == null || dto.getImagePath().isBlank())
                && (dto.getParents() == null || dto.getParents().isEmpty());
        if (!needsReload) return dto;
        try {
            var response = service.findById(dto.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to reload full student {}", dto.getId(), ex);
        }
        return dto;
    }

    /* ══════════════════════════════════════════════════════════════
     * Content
     * ══════════════════════════════════════════════════════════════ */

    private static Span statusChip(Span span) {
        span.addClassName("status-chip");
        span.addClassName("status-chip--neutral");
        return span;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String date(LocalDate value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private static String yesNo(Boolean value) {
        if (value == null) return "-";
        return Boolean.TRUE.equals(value) ? I18n.t("common.yes") : I18n.t("common.no");
    }

    private static String levels(List<SchoolLevelDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .map(l -> l.getCode() != null ? l.getCode() : l.getName())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    /* ══════════════════════════════════════════════════════════════
     * Hero
     * ══════════════════════════════════════════════════════════════ */

    private static String classes(List<SchoolClassDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .map(SchoolClassDto::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private void buildContent() {
        addIdentityTab();
        addContactTab();
        addAcademicTab();
        addTab(I18n.t("student.dialog.details.section.parents"), buildParentsSection());
        addLearningTab();

        Component singleFile = buildSingleFileSection();
        if (singleFile != null) {
            addTab(I18n.t("student.dialog.details.section.primary.document"), singleFile);
        }
        addTab(I18n.t("student.dialog.details.section.additional.files"), buildMultiFileSection());

        addFileMetadataTab(dto.getFileName(), dto.getOriginalFileName(), dto.getPath(),
                dto.getExtension(), dto.getType(), dto.getCategory());
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private void addIdentityTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("student.field.code"), dash(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("student.field.title"), dash(dto.getTitle()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("student.field.first.name"), dash(dto.getFirstName()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("student.field.last.name"), dash(dto.getLastName()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.USER_CARD, I18n.t("student.field.gender"),
                dto.getGender(), "student.gender");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("student.field.birth.date"), date(dto.getBirthDate()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("student.field.birth.place"), dash(dto.getBirthPlace()));
        addFieldToGrid(grid, VaadinIcon.CREDIT_CARD, I18n.t("student.field.national.id"), dash(dto.getNationalId()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("student.field.nationality"), dash(dto.getNationality()));

        VerticalLayout identity = PilotDialogLayout.stack();
        identity.add(buildHero(), createSection(I18n.t("student.dialog.details.section.identity"), grid));
        addTab(I18n.t("student.dialog.details.section.identity"), identity);
    }

    /* ══════════════════════════════════════════════════════════════
     * Parents — read-only
     * ══════════════════════════════════════════════════════════════ */

    private void addContactTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("student.field.email"), dash(dto.getEmail()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("student.field.phone"), dash(PhoneField.forDisplay(dto.getPhone())));
        addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("student.field.address"), dash(dto.getAddress()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("student.field.city"), dash(dto.getCity()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("student.field.postal.code"), dash(dto.getPostalCode()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("student.field.country"), dash(dto.getCountry()));
        addTab(I18n.t("student.dialog.details.section.contact"),
                createSection(I18n.t("student.dialog.details.section.contact"), grid));
    }

    private void addAcademicTab() {
        Div grid = createDetailGrid();
        String category = dto.getStudentCategory();
        PilotEnumTag.addTagDetailField(grid, VaadinIcon.ARCHIVE, I18n.t("student.field.category"),
                PilotEnumTag.ofValue(category, "student.category"));
        PilotEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("student.field.status"),
                dto.getStatus(), "student.status");
        addFieldToGrid(grid, VaadinIcon.DATE_INPUT, I18n.t("student.field.enrollment.date"),
                date(dto.getEnrollmentDate()));
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("student.field.admission.number"), dash(dto.getAdmissionNumber()));
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("student.field.registration.number"),
                dash(dto.getRegistrationNumber()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("student.field.previous.school"),
                dash(dto.getPreviousSchool()));
        addFieldToGrid(grid, VaadinIcon.GRID, I18n.t("student.field.previous.class"), dash(dto.getPreviousClass()));

        // Schooling: the enrollments with their payments (most recent first) instead of levels and classes
        StudentEnrollmentList enrollments = new StudentEnrollmentList(service, dto.getId(), dto.getCode(), this::close);
        VerticalLayout schooling = PilotDialogLayout.stack();
        schooling.add(createSection(I18n.t("student.dialog.details.section.academic"), grid),
                createSection(I18n.t("student.dialog.details.section.enrollments"), enrollments));
        addTab(I18n.t("student.dialog.details.section.academic"), schooling);
    }

    private void addLearningTab() {
        Div grid = createDetailGrid();
        HorizontalLayout languageTags = new HorizontalLayout();
        languageTags.setSpacing(true);
        if (dto.getLanguages() != null && !dto.getLanguages().isEmpty()) {
            dto.getLanguages().forEach(language -> languageTags.add(PilotEnumTag.of(language, "language")));
        } else {
            languageTags.add(PilotEnumTag.ofLabel("-", "UNKNOWN"));
        }
        grid.add(PilotEnumTag.detailField(VaadinIcon.FLAG, I18n.t("student.field.languages"), languageTags));
        addFieldToGrid(grid, VaadinIcon.INFO_CIRCLE, I18n.t("student.field.has.special.needs"),
                yesNo(dto.getHasSpecialNeeds()));
        addFieldToGrid(grid, VaadinIcon.NOTEBOOK, I18n.t("student.field.special.needs.description"),
                dash(dto.getSpecialNeedsDescription()));
        addFieldToGrid(grid, VaadinIcon.STAR, I18n.t("student.field.has.scholarship"),
                yesNo(dto.getHasScholarship()));
        addFieldToGrid(grid, VaadinIcon.STAR, I18n.t("student.field.scholarship.reference"),
                dash(dto.getScholarshipReference()));
        addFieldToGrid(grid, VaadinIcon.DROP, I18n.t("student.field.blood.type"), dash(dto.getBloodType()));
        addFieldToGrid(grid, VaadinIcon.WARNING, I18n.t("student.field.allergies"), dash(dto.getAllergies()));
        addFieldToGrid(grid, VaadinIcon.NOTEBOOK, I18n.t("student.field.medical.notes"), dash(dto.getMedicalNotes()));
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("student.field.notes"), dash(dto.getNotes()));
        addTab(I18n.t("student.dialog.details.section.learning"),
                createSection(I18n.t("student.dialog.details.section.learning"), grid));
    }

    private Component buildHero() {
        String fullName = (dash(dto.getFirstName()) + " " + dash(dto.getLastName())).trim();
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            fullName = dto.getTitle() + " " + fullName;
        }

        List<Component> chips = new ArrayList<>();
        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            chips.add(statusChip(new Span(dto.getCode())));
        }
        if (dto.getGender() != null) {
            chips.add(PilotEnumTag.of(dto.getGender(), "student.gender"));
        }
        if (dto.getStatus() != null) {
            chips.add(PilotEnumTag.of(dto.getStatus(), "student.status"));
        }

        // Prefer the freshly-downloaded bytes; fall back to the DTO's static
        // path (handled inside DetailHero) when the download didn't yield one.
        StreamResource avatar = downloadAvatar();

        return new DetailHero(avatar, dto.getImagePath(), fullName, dto.getEmail(),
                chips.toArray(Component[]::new));
    }

    /* ══════════════════════════════════════════════════════════════
     * Files
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Downloads the student avatar through {@link StudentFacadeServiceApi}.
     * Returns {@code null} on any failure so the hero can fall back to
     * {@link StudentDto#getImagePath()}.
     */
    private StreamResource downloadAvatar() {
        if (service == null || dto == null || dto.getId() == null) {
            return null;
        }
        try {
            ResponseEntity<Resource> response = service.downloadImage(dto.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                if (bytes != null && bytes.length > 0) {
                    return new StreamResource("student_" + dto.getId() + ".jpg",
                            () -> new ByteArrayInputStream(bytes));
                }
            }
        } catch (Exception e) {
            log.warn("Failed to download avatar for student {}", dto.getId(), e);
        }
        return null;
    }

    private Component buildParentsSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("student.dialog.details.section.parents"), VaadinIcon.USER_HEART);

        List<StudentParentLinkDto> links = dto.getParents();
        if (links == null || links.isEmpty()) {
            Span empty = new Span(I18n.t("student.dialog.details.parents.empty"));
            empty.addClassName("wams-dlg-empty");
            section.add(empty);
            return section;
        }

        links.forEach(link -> section.add(buildFamilyUnitCard(link)));
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private Component buildFamilyUnitCard(StudentParentLinkDto link) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(false);
        card.setSpacing(false);
        card.setWidthFull();
        card.addClassName("wams-dlg-card");

        HorizontalLayout parentsRow = new HorizontalLayout();
        parentsRow.setSpacing(true);
        parentsRow.setAlignItems(FlexComponent.Alignment.CENTER);
        parentsRow.addClassName("wams-dlg-row");
        parentsRow.add(parentChip(link.getFatherRef(), link.getFather(),
                I18n.t("student.parent.role.father"), VaadinIcon.MALE));
        parentsRow.add(parentChip(link.getMotherRef(), link.getMother(),
                I18n.t("student.parent.role.mother"), VaadinIcon.FEMALE));
        if (link.getSituation() != null) {
            parentsRow.add(PilotEnumTag.of(link.getSituation(), "parent.situation"));
        }
        card.add(parentsRow);

        HorizontalLayout responsibilities = new HorizontalLayout();
        responsibilities.setSpacing(true);
        responsibilities.addClassName("wams-dlg-row");
        addSelectionChip(responsibilities, I18n.t("student.parents.primary.contact"), link.getPrimaryContact());
        addSelectionChip(responsibilities, I18n.t("student.parents.financial.responsible"),
                link.getFinancialResponsible());
        addSelectionChip(responsibilities, I18n.t("student.parents.legal.guardian"), link.getLegalGuardian());
        addSelectionChip(responsibilities, I18n.t("student.parents.emergency.contact"), link.getEmergencyContact());
        if (responsibilities.getComponentCount() > 0) card.add(responsibilities);

        if (link.getNotes() != null && !link.getNotes().isBlank()) {
            Span notes = new Span(link.getNotes());
            notes.addClassName("wams-dlg-note");
            card.add(notes);
        }
        return card;
    }

    private Span parentChip(ParentMinDto ref, String code, String role, VaadinIcon icon) {
        String label;
        if (ref != null && (ref.getFirstName() != null || ref.getLastName() != null)) {
            label = (nullToEmpty(ref.getFirstName()) + " " + nullToEmpty(ref.getLastName())).trim()
                    + " (" + role + ")";
        } else if (code != null && !code.isBlank()) {
            label = code + " (" + role + ")";
        } else {
            label = "-";
        }
        Span chip = statusChip(new Span(icon.create(), new Span(" " + label)));
        chip.addClassName("wams-dlg-chip");
        return chip;
    }

    private void addSelectionChip(HorizontalLayout row, String label, IEnumParentSelection.Types value) {
        if (value == null || value == IEnumParentSelection.Types.NONE) return;
        row.add(new Span(label + ":"));
        row.add(PilotEnumTag.of(value, "parent.selection"));
    }

    private Component buildSingleFileSection() {
        String name = dto.getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("student.dialog.details.section.primary.document"), VaadinIcon.FILE_TEXT_O);

        OneFilesManager fileManager = OneFilesManager.create()
                .readOnly(true)
                .downloader((fileId, version) -> service.downloadFile(dto.getId(), null))
                .build();
        fileManager.setFile(name, dto.getType(), dto.getId());
        section.add(fileManager);
        return section;
    }

    private Component buildMultiFileSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("student.dialog.details.section.additional.files"), VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("student.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();

        section.add(manager);
        return section;
    }
}