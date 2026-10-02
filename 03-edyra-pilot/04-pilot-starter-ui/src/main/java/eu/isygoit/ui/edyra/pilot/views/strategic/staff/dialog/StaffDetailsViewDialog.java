package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.common.files.OneFilesManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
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
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class StaffDetailsViewDialog extends DetailsViewDialog {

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
        addFieldToGrid(grid, VaadinIcon.USER_CARD, I18n.t("staff.field.gender"),
                dto.getGender() != null ? I18n.t("gender." + dto.getGender().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.birthDate"),
                date(dto.getBirthDate()));
        addFieldToGrid(grid, VaadinIcon.CREDIT_CARD, I18n.t("staff.field.nationalId"),
                nz(dto.getNationalId()));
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
        addFieldToGrid(grid, VaadinIcon.GROUP, I18n.t("staff.field.role"),
                dto.getRole() != null ? I18n.t("staff.role." + dto.getRole().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("staff.field.status"),
                dto.getStatus() != null ? I18n.t("staff.status." + dto.getStatus().name()) : "-");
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
        addFieldToGrid(grid, VaadinIcon.FILE, I18n.t("staff.field.contractType"),
                dto.getContractType() != null ? I18n.t("staff.contract." + dto.getContractType().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CLOCK, I18n.t("staff.field.workload"),
                dto.getWorkload() != null ? I18n.t("staff.workload." + dto.getWorkload().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CLOCK, I18n.t("staff.field.weeklyHours"),
                dto.getWeeklyHours() != null ? String.format("%.1f h/w", dto.getWeeklyHours()) : "-");
        addFieldToGrid(grid, VaadinIcon.BAN, I18n.t("staff.field.fte"),
                dto.getFte() != null ? String.format("%.0f%%", dto.getFte() * 100) : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("staff.field.workSchedule"), nz(dto.getWorkSchedule()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.remainingLeave"),
                dto.getRemainingLeaveDays() != null ? dto.getRemainingLeaveDays() + " days" : "-");
        return grid;
    }

    private static <E extends Enum<E>> String joinEnum(List<E> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream().map(Enum::name).collect(Collectors.joining(", "));
    }

    /* ==================================================================
     * Formatting helpers
     * ================================================================== */

    private static String joinStrings(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();
        content.getStyle().set("gap", "18px");

        content.add(buildHeroSection());
        content.add(createSection(I18n.t("staff.dialog.details.section.identity"), identityGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.contact"), contactGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.professional"), professionalGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.contract"), contractGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.teaching"), teachingGrid()));

        Component singleFile = buildSingleFileSection();
        if (singleFile != null) content.add(singleFile);

        content.add(buildMultiFileSection());

        add(content);
    }

    private Component buildHeroSection() {
        HorizontalLayout hero = new HorizontalLayout();
        hero.setWidthFull();
        hero.setAlignItems(FlexComponent.Alignment.CENTER);
        hero.setSpacing(true);
        hero.getStyle()
                .set("padding", "18px")
                .set("border-radius", "14px")
                .set("background", "linear-gradient(135deg, var(--lumo-primary-color-5pct), var(--lumo-contrast-5pct))")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "20px");

        Div avatarWrap = new Div();
        avatarWrap.getStyle()
                .set("width", "104px")
                .set("height", "104px")
                .set("border-radius", "50%")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("flex-shrink", "0")
                .set("background", "var(--lumo-base-color)")
                .set("border", "3px solid var(--lumo-primary-color-50pct)")
                .set("box-shadow", "0 4px 14px rgba(0,0,0,0.08)");

        if (dto.getImagePath() != null && !dto.getImagePath().isBlank()) {
            Image img = new Image(dto.getImagePath(), "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.getStyle().set("object-fit", "cover");
            avatarWrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER.create();
            icon.setSize("48px");
            icon.getStyle().set("color", "var(--lumo-contrast-40pct)");
            avatarWrap.add(icon);
        }

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "6px");
        info.setWidthFull();

        String fullName = (nz(dto.getFirstName()) + " " + nz(dto.getLastName())).trim();
        Span name = new Span(fullName);
        name.getStyle().set("font-size", "22px").set("font-weight", "600");

        HorizontalLayout chips = new HorizontalLayout();
        chips.setSpacing(true);
        chips.getStyle().set("gap", "8px");

        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            Span codeChip = new Span(dto.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            chips.add(codeChip);
        }
        if (dto.getRole() != null) {
            Span roleChip = new Span(I18n.t("staff.role." + dto.getRole().name()));
            roleChip.addClassName("status-chip");
            roleChip.addClassName("status-chip--info");
            chips.add(roleChip);
        }
        if (dto.getStatus() != null) {
            Span statusChip = new Span(I18n.t("staff.status." + dto.getStatus().name()));
            statusChip.addClassName("status-chip");
            statusChip.addClassName("status-chip--" + dto.getStatus().name().toLowerCase());
            chips.add(statusChip);
        }

        Span email = new Span(dto.getEmail() != null ? dto.getEmail() : "");
        email.getStyle().set("font-size", "13px")
                .set("color", "var(--lumo-secondary-text-color)");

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

        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");
        row.getStyle()
                .set("padding", "10px 14px")
                .set("border-radius", "10px")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "1px solid var(--lumo-contrast-20pct)");

        Icon icon = LinkedFilesSupport.getFileIcon(dto.getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(name);

        Anchor download = new Anchor(buildDownloadResource(), "");
        download.add(VaadinIcon.DOWNLOAD.create());
        download.setTarget("_blank");
        download.addClassName("file-row__download");
        download.getElement().setAttribute("title", I18n.t("files.download.tooltip"));

        OneFilesManager fileManager = OneFilesManager.create()
                .readOnly(true)
                .downloader((fileId, version) -> service.downloadFile(dto.getId(), null))
                .build();
        fileManager.setFile(name, dto.getType(), dto.getId());
        wrap.add(fileManager);
        return wrap;
    }

    private StreamResource buildDownloadResource() {
        String name = dto.getOriginalFileName() != null ? dto.getOriginalFileName() : "file";
        return new StreamResource(name, () -> {
            ResponseEntity<Resource> resp = service.downloadFile(dto.getId(), null);
            if (resp != null && resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                try {
                    return resp.getBody().getInputStream();
                } catch (Exception ex) {
                    log.error("Failed to open stream for staff file {}", dto.getId(), ex);
                    throw new RuntimeException(I18n.t("files.download.failed"));
                }
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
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
        wrap.getStyle()
                .set("padding", "14px 16px")
                .set("border-radius", "12px")
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "10px");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.getStyle().set("color", "var(--lumo-primary-color)");

        Span title = new Span(ic, new Span(" " + titleText));
        title.getStyle()
                .set("font-weight", "600")
                .set("font-size", "14px")
                .set("display", "inline-flex")
                .set("align-items", "center");

        wrap.add(title);
        return wrap;
    }

    private Div teachingGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.mainSubject"), nz(dto.getMainSubject()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.secondarySubjects"),
                subjects(dto.getSecondarySubjects()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.teachingLevels"),
                levels(dto.getTeachingLevels()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("staff.field.languages"),
                joinEnum(dto.getLanguages()));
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