package eu.isygoit.ui.edyra.pilot.views.strategy.staff.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.i18n.I18n;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Read-only view of a {@link StaffDto}.
 *
 * <p>The teaching section shows <b>names only</b> for subjects and levels —
 * codes are technical identifiers and are never surfaced (see
 * {@link #subject(SubjectDto)} and {@link #levels(List)}).
 *
 * <p>The hero avatar is downloaded through {@link StaffFacadeServiceApi}; the
 * DTO's static {@code imagePath} is only used as a fallback when the download
 * fails.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class StaffDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StaffDto dto;
    private final StaffFacadeServiceApi service;

    public StaffDetailsViewDialog(StaffDto dto,
                                  StaffFacadeServiceApi service) {
        super(I18n.t("staff.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);
        applyWidth(PilotDialogLayout.WIDTH_L);
        buildContent();
    }

    private static StaffDto reloadFullIfNeeded(StaffDto dto, StaffFacadeServiceApi service) {
        if (dto == null || dto.getId() == null || service == null) return dto;
        boolean needsReload = (dto.getAdditionalFiles() == null || dto.getAdditionalFiles().isEmpty())
                && (dto.getImagePath() == null || dto.getImagePath().isBlank());
        if (!needsReload) return dto;
        try {
            ResponseEntity<StaffDto> response = service.findById(dto.getId());
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to reload full staff {}", dto.getId(), ex);
        }
        return dto;
    }

    /* ══════════════════════════════════════════════════════════════
     * Formatting helpers — names only, no codes
     * ══════════════════════════════════════════════════════════════ */

    private static Span statusChip(Span span) {
        span.addClassName("status-chip");
        span.addClassName("status-chip--neutral");
        return span;
    }

    private static String date(LocalDate value) {
        return value == null ? "-" : value.format(DATE_FMT);
    }

    /**
     * Displays the <b>subject name</b>; falls back to the code only if the name
     * is missing (defensive — the picker on the form side never shows the code).
     */
    private static String subject(SubjectDto subject) {
        if (subject == null) return "-";
        if (subject.getName() != null && !subject.getName().isBlank()) {
            return subject.getName();
        }
        return subject.getCode() != null ? subject.getCode() : "-";
    }

    private static String subjects(List<SubjectDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .map(StaffDetailsViewDialog::subject)
                .collect(Collectors.joining(", "));
    }

    /**
     * Displays the <b>level name</b>; falls back to the code only if the name
     * is missing.
     */
    private static String levels(List<SchoolLevelDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .filter(Objects::nonNull)
                .map(l -> {
                    if (l.getName() != null && !l.getName().isBlank()) return l.getName();
                    return l.getCode();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String joinStrings(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }

    /* ══════════════════════════════════════════════════════════════
     * Content
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        addIdentityTab();
        addContactTab();
        addProfessionalTab();
        addContractTab();
        addTeachingTab();

        Component singleFile = buildSingleFileSection();
        if (singleFile != null) {
            addTab(I18n.t("staff.dialog.details.section.primary.document"), singleFile);
        }
        addTab(I18n.t("staff.dialog.details.section.additional.files"), buildMultiFileSection());

        addFileMetadataTab(dto.getFileName(), dto.getOriginalFileName(), dto.getPath(),
                dto.getExtension(), dto.getType(), dto.getCategory());
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private void addIdentityTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("staff.field.code"), dash(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.title"), dash(dto.getTitle()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.firstName"), dash(dto.getFirstName()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.lastName"), dash(dto.getLastName()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.USER_CARD, I18n.t("staff.field.gender"),
                dto.getGender(), "staff.gender");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.birthDate"), date(dto.getBirthDate()));
        addFieldToGrid(grid, VaadinIcon.CREDIT_CARD, I18n.t("staff.field.nationalId"), dash(dto.getNationalId()));

        VerticalLayout identity = PilotDialogLayout.stack();
        identity.add(buildHero(), createSection(I18n.t("staff.dialog.details.section.identity"), grid));
        addTab(I18n.t("staff.dialog.details.section.identity"), identity);
    }

    private void addContactTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("staff.field.email"), dash(dto.getEmail()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.phone"), dash(dto.getPhone()));
        addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("staff.field.address"), dash(dto.getAddress()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.city"), dash(dto.getCity()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.postalCode"), dash(dto.getPostalCode()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("staff.field.country"), dash(dto.getCountry()));
        addFieldToGrid(grid, VaadinIcon.USER_HEART, I18n.t("staff.field.emergencyContactName"),
                dash(dto.getEmergencyContactName()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.emergencyContactPhone"),
                dash(dto.getEmergencyContactPhone()));
        addTab(I18n.t("staff.dialog.details.section.contact"),
                createSection(I18n.t("staff.dialog.details.section.contact"), grid));
    }

    private void addProfessionalTab() {
        Div grid = createDetailGrid();
        PilotEnumTag.addDetailField(grid, VaadinIcon.GROUP, I18n.t("staff.field.role"),
                dto.getRole(), "staff.role");
        PilotEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("staff.field.status"),
                dto.getStatus(), "staff.status");
        addFieldToGrid(grid, VaadinIcon.ARCHIVE, I18n.t("staff.field.staffCategory"), dash(dto.getStaffCategory()));
        addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("staff.field.jobTitle"), dash(dto.getJobTitle()));
        addFieldToGrid(grid, VaadinIcon.STAR, I18n.t("staff.field.grade"), dash(dto.getGrade()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.service"), dash(dto.getService()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.site"), dash(dto.getSite()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.department"), dash(dto.getDepartment()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.managerId"), dash(dto.getManagerId()));
        addTab(I18n.t("staff.dialog.details.section.professional"),
                createSection(I18n.t("staff.dialog.details.section.professional"), grid));
    }

    private void addContractTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.hireDate"), date(dto.getHireDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.probationEndDate"),
                date(dto.getProbationEndDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.contractStartDate"),
                date(dto.getContractStartDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.contractEndDate"),
                date(dto.getContractEndDate()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.FILE, I18n.t("staff.field.contractType"),
                dto.getContractType(), "staff.contract");
        PilotEnumTag.addDetailField(grid, VaadinIcon.CLOCK, I18n.t("staff.field.workload"),
                dto.getWorkload(), "staff.workload");
        addFieldToGrid(grid, VaadinIcon.CLOCK, I18n.t("staff.field.weeklyHours"),
                dto.getWeeklyHours() != null ? String.format("%.1f", dto.getWeeklyHours()) : "-");
        addFieldToGrid(grid, VaadinIcon.BAN, I18n.t("staff.field.fte"),
                dto.getFte() != null ? String.format("%.0f%%", dto.getFte() * 100) : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("staff.field.workSchedule"),
                dash(dto.getWorkSchedule()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.remainingLeave"),
                dash(dto.getRemainingLeaveDays()));
        addTab(I18n.t("staff.dialog.details.section.contract"),
                createSection(I18n.t("staff.dialog.details.section.contract"), grid));
    }

    /**
     * Teaching section. Subject and level names are shown, not codes.
     * <ul>
     *   <li><b>Main subject</b> — resolved from {@code mainSubjectRef} when
     *       present, otherwise from the raw {@code mainSubject} code (only used
     *       as a last resort when the ref is not preloaded).</li>
     *   <li><b>Secondary subjects</b> — names joined with commas.</li>
     *   <li><b>Teaching levels</b> — names joined with commas.</li>
     * </ul>
     */
    private void addTeachingTab() {
        Div grid = createDetailGrid();

        // Main subject — one row, name only (ref preferred; raw code as fallback)
        String mainSubjectDisplay = dto.getMainSubjectRef() != null
                ? subject(dto.getMainSubjectRef())
                : dash(dto.getMainSubject());
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.mainSubject"), mainSubjectDisplay);

        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.secondarySubjects"),
                subjects(dto.getSecondarySubjects()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.teachingLevels"),
                levels(dto.getTeachingLevels()));

        HorizontalLayout languageTags = new HorizontalLayout();
        languageTags.setSpacing(true);
        if (dto.getLanguages() != null && !dto.getLanguages().isEmpty()) {
            dto.getLanguages().forEach(language -> languageTags.add(PilotEnumTag.of(language, "language")));
        } else {
            languageTags.add(PilotEnumTag.ofLabel("-", "UNKNOWN"));
        }
        grid.add(PilotEnumTag.detailField(VaadinIcon.FLAG, I18n.t("staff.field.languages"), languageTags));

        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.certifications"),
                joinStrings(dto.getCertifications()));
        addFieldToGrid(grid, VaadinIcon.TOOLS, I18n.t("staff.field.skills"), joinStrings(dto.getSkills()));
        addFieldToGrid(grid, VaadinIcon.GRAB, I18n.t("staff.field.qualifications"),
                dash(dto.getQualifications()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.trainings"), joinStrings(dto.getTrainings()));
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("staff.field.notes"), dash(dto.getNotes()));
        addTab(I18n.t("staff.dialog.details.section.teaching"),
                createSection(I18n.t("staff.dialog.details.section.teaching"), grid));
    }

    /* ══════════════════════════════════════════════════════════════
     * Hero
     * ══════════════════════════════════════════════════════════════ */

    private Component buildHero() {
        String fullName = (dash(dto.getFirstName()) + " " + dash(dto.getLastName())).trim();
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            fullName = dto.getTitle() + " " + fullName;
        }

        List<Component> chips = new ArrayList<>();
        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            chips.add(statusChip(new Span(dto.getCode())));
        }
        if (dto.getRole() != null) {
            chips.add(PilotEnumTag.of(dto.getRole(), "staff.role"));
        }
        if (dto.getStatus() != null) {
            chips.add(PilotEnumTag.of(dto.getStatus(), "staff.status"));
        }

        return new DetailHero(downloadAvatar(), dto.getImagePath(), fullName, dto.getEmail(),
                chips.toArray(Component[]::new));
    }

    private StreamResource downloadAvatar() {
        if (service == null || dto == null || dto.getId() == null) return null;
        try {
            ResponseEntity<Resource> response = service.downloadImage(dto.getId());
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                if (bytes != null && bytes.length > 0) {
                    return new StreamResource("staff_" + dto.getId() + ".jpg",
                            () -> new ByteArrayInputStream(bytes));
                }
            }
        } catch (Exception e) {
            log.warn("Failed to download avatar for staff {}", dto.getId(), e);
        }
        return null;
    }

    /* ══════════════════════════════════════════════════════════════
     * Files
     * ══════════════════════════════════════════════════════════════ */

    private Component buildSingleFileSection() {
        String name = dto.getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("staff.dialog.details.section.primary.document"), VaadinIcon.FILE_TEXT_O);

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
                I18n.t("staff.dialog.details.section.additional.files"), VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("staff.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();

        section.add(manager);
        return section;
    }
}