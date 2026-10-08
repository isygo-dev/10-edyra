package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Read-only details dialog for {@link StaffDto}.
 *
 * <p>Layout: profile photo hero + name + chips, then section cards, then
 * primary document (download only) and additional files (read-only).
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class StaffDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StaffDto dto;
    private final StaffFacadeServiceApi service;

    public StaffDetailsViewDialog(StaffDto dto, StaffFacadeServiceApi service) {
        super(I18n.t("staff.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);
        setWidth("920px");
        setMaxWidth("95%");
        setResizable(true);
        buildContent();
    }

    private static StaffDto reloadFullIfNeeded(StaffDto dto, StaffFacadeServiceApi service) {
        if (dto == null || dto.getId() == null || service == null) return dto;
        boolean needsReload = (dto.getAdditionalFiles() == null || dto.getAdditionalFiles().isEmpty())
                && (dto.getImagePath() == null || dto.getImagePath().isBlank());
        if (!needsReload) return dto;
        try {
            var response = service.findById(dto.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to reload full staff {}", dto.getId(), ex);
        }
        return dto;
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ==================================================================
     * Hero
     * ================================================================== */

    private static String value(Object o) {
        return o == null ? "-" : String.valueOf(o);
    }

    /* ==================================================================
     * Single file — download only
     * ================================================================== */

    private static String date(LocalDate d) {
        return d == null ? "-" : d.format(DATE_FMT);
    }

    private static String dateTime(LocalDateTime value) {
        return value == null ? "-" : value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private static String subject(SubjectDto s) {
        return s == null ? "-"
                : (s.getCode() != null ? s.getCode()
                : (s.getName() != null ? s.getName() : "-"));
    }

    /* ==================================================================
     * Multi-file — read-only
     * ================================================================== */

    private static String subjects(List<SubjectDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream().map(StaffDetailsViewDialog::subject)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    /* ==================================================================
     * Section wrappers + grids
     * ================================================================== */

    private static String levels(List<SchoolLevelDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .map(l -> l.getCode() != null ? l.getCode() : l.getName())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private Div identityGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("staff.field.code"), nz(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.title"), nz(dto.getTitle()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.firstName"), nz(dto.getFirstName()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.lastName"), nz(dto.getLastName()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.USER_CARD, I18n.t("staff.field.gender"),
                dto.getGender(), "staff.gender");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.birthDate"),
                date(dto.getBirthDate()));
        addFieldToGrid(grid, VaadinIcon.CREDIT_CARD, I18n.t("staff.field.nationalId"),
                nz(dto.getNationalId()));
        addFieldToGrid(grid, VaadinIcon.PICTURE, I18n.t("staff.field.imagePath"),
                nz(dto.getImagePath()));
        return grid;
    }

    private Div contactGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("staff.field.email"), nz(dto.getEmail()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.phone"), nz(dto.getPhone()));
        addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("staff.field.address"), nz(dto.getAddress()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.city"), nz(dto.getCity()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.postalCode"), nz(dto.getPostalCode()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("staff.field.country"), nz(dto.getCountry()));
        addFieldToGrid(grid, VaadinIcon.USER_HEART, I18n.t("staff.field.emergencyContactName"),
                nz(dto.getEmergencyContactName()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.emergencyContactPhone"),
                nz(dto.getEmergencyContactPhone()));
        return grid;
    }

    private Div professionalGrid() {
        Div grid = createDetailGrid();
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.GROUP, I18n.t("staff.field.role"),
                dto.getRole(), "staff.role");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("staff.field.status"),
                dto.getStatus(), "staff.status");
        addFieldToGrid(grid, VaadinIcon.ARCHIVE, I18n.t("staff.field.staffCategory"), nz(dto.getStaffCategory()));
        addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("staff.field.jobTitle"), nz(dto.getJobTitle()));
        addFieldToGrid(grid, VaadinIcon.STAR, I18n.t("staff.field.grade"), nz(dto.getGrade()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.service"), nz(dto.getService()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.site"), nz(dto.getSite()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.department"), nz(dto.getDepartment()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.managerId"), value(dto.getManagerId()));
        return grid;
    }

    private Div contractGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.hireDate"), date(dto.getHireDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.contractStartDate"), date(dto.getContractStartDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.contractEndDate"), date(dto.getContractEndDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.probationEndDate"), date(dto.getProbationEndDate()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.FILE, I18n.t("staff.field.contractType"),
                dto.getContractType(), "staff.contract");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.CLOCK, I18n.t("staff.field.workload"),
                dto.getWorkload(), "staff.workload");
        addFieldToGrid(grid, VaadinIcon.CLOCK, I18n.t("staff.field.weeklyHours"),
                dto.getWeeklyHours() != null ? String.format("%.1f h/w", dto.getWeeklyHours()) : "-");
        addFieldToGrid(grid, VaadinIcon.BAN, I18n.t("staff.field.fte"),
                dto.getFte() != null ? String.format("%.0f%%", dto.getFte() * 100) : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("staff.field.workSchedule"), nz(dto.getWorkSchedule()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.remainingLeave"),
                dto.getRemainingLeaveDays() != null ? dto.getRemainingLeaveDays() + " days" : "-");
        return grid;
    }

    /* ==================================================================
     * Formatting helpers
     * ================================================================== */

    private static String joinStrings(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }

    private void buildStaffContent() {
        VerticalLayout identity = new VerticalLayout(
                buildHeroSection(),
                createSection(I18n.t("staff.dialog.details.section.identity"), identityGrid()));
        identity.setPadding(false);
        identity.setSpacing(true);
        addTab(I18n.t("staff.dialog.details.section.identity"), identity);
        addTab(I18n.t("staff.dialog.details.section.contact"),
                createSection(I18n.t("staff.dialog.details.section.contact"), contactGrid()));
        addTab(I18n.t("staff.dialog.details.section.professional"),
                createSection(I18n.t("staff.dialog.details.section.professional"), professionalGrid()));
        addTab(I18n.t("staff.dialog.details.section.contract"),
                createSection(I18n.t("staff.dialog.details.section.contract"), contractGrid()));
        addTab(I18n.t("staff.dialog.details.section.teaching"),
                createSection(I18n.t("staff.dialog.details.section.teaching"), teachingGrid()));

        Component singleFile = buildSingleFileSection();
        if (singleFile != null) {
            addTab(I18n.t("staff.dialog.details.section.primary.document"), singleFile);
        }
        addTab(I18n.t("staff.dialog.details.section.additional.files"), buildMultiFileSection());

        Div metadata = createDetailGrid();
        addFieldToGrid(metadata, VaadinIcon.FOLDER, I18n.t("staff.field.fileCategory"),
                nz(dto.getCategory()));
        addFieldToGrid(metadata, VaadinIcon.FILE, I18n.t("staff.field.fileName"), nz(dto.getFileName()));
        addFieldToGrid(metadata, VaadinIcon.FILE_TEXT, I18n.t("staff.field.originalFileName"),
                nz(dto.getOriginalFileName()));
        addFieldToGrid(metadata, VaadinIcon.LINK, I18n.t("staff.field.path"), nz(dto.getPath()));
        addFieldToGrid(metadata, VaadinIcon.FILE, I18n.t("staff.field.extension"), nz(dto.getExtension()));
        addFieldToGrid(metadata, VaadinIcon.FILE, I18n.t("staff.field.type"), nz(dto.getType()));
        addFieldToGrid(metadata, VaadinIcon.CALENDAR, I18n.t("common.audit.createdAt"),
                dateTime(dto.getCreateDate()));
        addFieldToGrid(metadata, VaadinIcon.USER, I18n.t("common.audit.createdBy"),
                nz(dto.getCreatedBy()));
        addFieldToGrid(metadata, VaadinIcon.CALENDAR_CLOCK, I18n.t("common.audit.updatedAt"),
                dateTime(dto.getUpdateDate()));
        addFieldToGrid(metadata, VaadinIcon.USER, I18n.t("common.audit.updatedBy"),
                nz(dto.getUpdatedBy()));
        String metadataTitle = I18n.t("staff.dialog.details.section.metadata");
        addTab(metadataTitle, createSection(metadataTitle, metadata));
    }

    private void buildContent() {
        buildStaffContent();
    }

    private Component buildHeroSection() {
        HorizontalLayout hero = new HorizontalLayout();
        hero.setWidthFull();
        hero.setAlignItems(FlexComponent.Alignment.CENTER);
        hero.setSpacing(true);
        hero.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-hero-aeb8375");

        Div avatarWrap = new Div();
        avatarWrap.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-avatar-wrap-45ba542");

        if (dto.getImagePath() != null && !dto.getImagePath().isBlank()) {
            Image img = new Image(dto.getImagePath(), "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-img-1e5126a");
            avatarWrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER.create();
            icon.setSize("48px");
            icon.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-icon-1a38f4e");
            avatarWrap.add(icon);
        }

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-info-abaad5e");
        info.setWidthFull();

        String fullName = (nz(dto.getFirstName()) + " " + nz(dto.getLastName())).trim();
        Span name = new Span(fullName);
        name.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-name-a4b1961");

        HorizontalLayout chips = new HorizontalLayout();
        chips.setSpacing(true);
        chips.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-chips-c48d1da");

        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            Span codeChip = new Span(dto.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            chips.add(codeChip);
        }
        if (dto.getRole() != null) {
            chips.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(dto.getRole(), "staff.role"));
        }
        if (dto.getStatus() != null) {
            chips.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(dto.getStatus(), "staff.status"));
        }

        Span email = new Span(dto.getEmail() != null ? dto.getEmail() : "");
        email.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-email-c40a8b5");

        info.add(name, chips, email);

        hero.add(avatarWrap, info);
        hero.expand(info);
        return hero;
    }

    private Component buildSingleFileSection() {
        String name = dto.getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout wrap = sectionWrapper(I18n.t("staff.dialog.details.section.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        OneFilesManager fileManager = OneFilesManager.create()
                .readOnly(true)
                .downloader((fileId, version) -> service.downloadFile(dto.getId(), null))
                .build();
        fileManager.setFile(name, dto.getType(), dto.getId());
        wrap.add(fileManager);
        return wrap;
    }

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("staff.dialog.details.section.additional.files"),
                VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("staff.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();

        wrap.add(manager);
        return wrap;
    }

    private VerticalLayout sectionWrapper(String titleText, VaadinIcon icon) {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-wrap-3937e57");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-ic-c457bbe");

        Span title = new Span(ic, new Span(" " + titleText));
        title.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-title-59a595b");

        wrap.add(title);
        return wrap;
    }

    private Div teachingGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.mainSubject"), nz(dto.getMainSubject()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.mainSubjectRef"),
                subject(dto.getMainSubjectRef()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.secondarySubjects"),
                subjects(dto.getSecondarySubjects()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.teachingLevels"),
                levels(dto.getTeachingLevels()));
        HorizontalLayout languageTags = new HorizontalLayout();
        languageTags.setSpacing(true);
        if (dto.getLanguages() != null && !dto.getLanguages().isEmpty()) {
            dto.getLanguages().forEach(language -> languageTags.add(
                    eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(language, "language")));
        } else {
            languageTags.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN"));
        }
        grid.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.detailField(
                VaadinIcon.FLAG, I18n.t("staff.field.languages"), languageTags));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.certifications"),
                joinStrings(dto.getCertifications()));
        addFieldToGrid(grid, VaadinIcon.TOOLS, I18n.t("staff.field.skills"),
                joinStrings(dto.getSkills()));
        addFieldToGrid(grid, VaadinIcon.GRAB, I18n.t("staff.field.qualifications"), nz(dto.getQualifications()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.trainings"),
                joinStrings(dto.getTrainings()));
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("staff.field.notes"), nz(dto.getNotes()));
        return grid;
    }
}