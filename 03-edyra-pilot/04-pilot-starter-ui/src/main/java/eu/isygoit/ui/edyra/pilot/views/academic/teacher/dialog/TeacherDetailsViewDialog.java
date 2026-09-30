package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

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
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Read-only details dialog for a {@link TeacherDto}.
 *
 * <p>Design mirrors {@code StaffDetailsViewDialog}: profile photo hero, then
 * section cards for the teacher's own fields and the backing staff's data.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class TeacherDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TeacherDto dto;
    private final StaffFacadeServiceApi staffService;

    public TeacherDetailsViewDialog(TeacherDto dto) {
        this(dto, null);
    }

    public TeacherDetailsViewDialog(TeacherDto dto, StaffFacadeServiceApi staffService) {
        super(I18n.t("teacher.dialog.details.title", dto.getFullName()));
        this.dto = dto;
        this.staffService = staffService;
        setWidth("920px");
        setMaxWidth("95%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();
        content.getStyle().set("gap", "18px");

        content.add(buildHeroSection());

        /* Teacher-specific section */
        Div teacherGrid = createDetailGrid();
        addFieldToGrid(teacherGrid, VaadinIcon.SPECIALIST, I18n.t("teacher.field.specialization"),
                nz(dto.getSpecialization()));
        if (dto.getQualifications() != null && !dto.getQualifications().isEmpty()) {
            addFieldToGrid(teacherGrid, VaadinIcon.TASKS, I18n.t("teacher.field.qualifications"),
                    String.join(", ", dto.getQualifications()));
        }
        if (dto.getHireDate() != null) {
            addFieldToGrid(teacherGrid, VaadinIcon.CALENDAR, I18n.t("teacher.field.hire.date"),
                    dto.getHireDate().toLocalDate().format(DATE_FMT));
        }
        addFieldToGrid(teacherGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("teacher.field.status"),
                dto.getStatus() != null
                        ? I18n.t("teacher.status." + dto.getStatus().name().toLowerCase())
                        : "-");
        content.add(createSection(I18n.t("teacher.dialog.details.section.teacher"), teacherGrid));

        /* Staff sections (when staffRef is available) */
        StaffDto staff = dto.getStaffRef();
        if (staff != null) {
            content.add(createSection(I18n.t("staff.dialog.details.section.identity"), staffIdentityGrid(staff)));
            content.add(createSection(I18n.t("staff.dialog.details.section.contact"), staffContactGrid(staff)));
            content.add(createSection(I18n.t("staff.dialog.details.section.professional"), staffProfessionalGrid(staff)));
            content.add(createSection(I18n.t("staff.dialog.details.section.contract"), staffContractGrid(staff)));
            content.add(createSection(I18n.t("staff.dialog.details.section.teaching"), staffTeachingGrid(staff)));

            Component singleFile = buildStaffSingleFileSection(staff);
            if (singleFile != null) content.add(singleFile);

            content.add(buildStaffMultiFileSection(staff));
        } else if (dto.getStaff() != null && !dto.getStaff().isBlank()) {
            Div staffGrid = createDetailGrid();
            addFieldToGrid(staffGrid, VaadinIcon.LINK, I18n.t("teacher.field.staff"), dto.getStaff());
            content.add(createSection(I18n.t("teacher.dialog.details.section.staff"), staffGrid));
        }

        add(content);
    }

    /* ==================================================================
     * Hero
     * ================================================================== */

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

        // Prefer staff image
        String imagePath = dto.getStaffRef() != null ? dto.getStaffRef().getImagePath() : null;
        if (imagePath != null && !imagePath.isBlank()) {
            Image img = new Image(imagePath, "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.getStyle().set("object-fit", "cover");
            avatarWrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER_STAR.create();
            icon.setSize("48px");
            icon.getStyle().set("color", "var(--lumo-contrast-40pct)");
            avatarWrap.add(icon);
        }

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "6px");
        info.setWidthFull();

        Span name = new Span(nz(dto.getFullName()));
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
        if (dto.getStatus() != null) {
            String s = dto.getStatus().name();
            Span sc = new Span(I18n.t("teacher.status." + s.toLowerCase()));
            sc.addClassName("status-chip");
            sc.addClassName("status-chip--" + s.toLowerCase());
            chips.add(sc);
        }
        if (dto.getStaff() != null && !dto.getStaff().isBlank()) {
            Span staffChip = new Span(I18n.t("teacher.card.staff") + " " + dto.getStaff());
            staffChip.addClassName("status-chip");
            staffChip.addClassName("status-chip--info");
            chips.add(staffChip);
        }

        Span email = new Span(dto.getEmail() != null ? dto.getEmail() : "");
        email.getStyle().set("font-size", "13px").set("color", "var(--lumo-secondary-text-color)");

        info.add(name, chips, email);

        hero.add(avatarWrap, info);
        hero.expand(info);
        return hero;
    }

    /* ==================================================================
     * Staff section grids
     * ================================================================== */

    private Div staffIdentityGrid(StaffDto s) {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("staff.field.code"), nz(s.getCode()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.title"), nz(s.getTitle()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.firstName"), nz(s.getFirstName()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.lastName"), nz(s.getLastName()));
        addFieldToGrid(grid, VaadinIcon.USER_CARD, I18n.t("staff.field.gender"),
                s.getGender() != null ? I18n.t("gender." + s.getGender().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.birthDate"), date(s.getBirthDate()));
        addFieldToGrid(grid, VaadinIcon.CREDIT_CARD, I18n.t("staff.field.nationalId"), nz(s.getNationalId()));
        return grid;
    }

    private Div staffContactGrid(StaffDto s) {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("staff.field.email"), nz(s.getEmail()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.phone"), nz(s.getPhone()));
        addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("staff.field.address"), nz(s.getAddress()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.city"), nz(s.getCity()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.postalCode"), nz(s.getPostalCode()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("staff.field.country"), nz(s.getCountry()));
        addFieldToGrid(grid, VaadinIcon.USER_HEART, I18n.t("staff.field.emergencyContactName"), nz(s.getEmergencyContactName()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.emergencyContactPhone"), nz(s.getEmergencyContactPhone()));
        return grid;
    }

    private Div staffProfessionalGrid(StaffDto s) {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.GROUP, I18n.t("staff.field.role"),
                s.getRole() != null ? I18n.t("staff.role." + s.getRole().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("staff.field.status"),
                s.getStatus() != null ? I18n.t("staff.status." + s.getStatus().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.ARCHIVE, I18n.t("staff.field.staffCategory"), nz(s.getStaffCategory()));
        addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("staff.field.jobTitle"), nz(s.getJobTitle()));
        addFieldToGrid(grid, VaadinIcon.STAR, I18n.t("staff.field.grade"), nz(s.getGrade()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.service"), nz(s.getService()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.site"), nz(s.getSite()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.department"), nz(s.getDepartment()));
        return grid;
    }

    private Div staffContractGrid(StaffDto s) {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.hireDate"), date(s.getHireDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.contractStartDate"), date(s.getContractStartDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.contractEndDate"), date(s.getContractEndDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.probationEndDate"), date(s.getProbationEndDate()));
        addFieldToGrid(grid, VaadinIcon.FILE, I18n.t("staff.field.contractType"),
                s.getContractType() != null ? I18n.t("staff.contract." + s.getContractType().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CLOCK, I18n.t("staff.field.workload"),
                s.getWorkload() != null ? I18n.t("staff.workload." + s.getWorkload().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CLOCK, I18n.t("staff.field.weeklyHours"),
                s.getWeeklyHours() != null ? String.format("%.1f h/w", s.getWeeklyHours()) : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("staff.field.workSchedule"), nz(s.getWorkSchedule()));
        return grid;
    }

    private Div staffTeachingGrid(StaffDto s) {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.mainSubject"), nz(s.getMainSubject()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.secondarySubjects"), subjects(s.getSecondarySubjects()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.teachingLevels"), levels(s.getTeachingLevels()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("staff.field.languages"), joinEnum(s.getLanguages()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.certifications"), joinStrings(s.getCertifications()));
        addFieldToGrid(grid, VaadinIcon.TOOLS, I18n.t("staff.field.skills"), joinStrings(s.getSkills()));
        addFieldToGrid(grid, VaadinIcon.GRAB, I18n.t("staff.field.qualifications"), nz(s.getQualifications()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.trainings"), joinStrings(s.getTrainings()));
        return grid;
    }

    /* ==================================================================
     * Files
     * ================================================================== */

    private Component buildStaffSingleFileSection(StaffDto staff) {
        String name = staff.getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout wrap = sectionWrapper(
                I18n.t("staff.dialog.details.section.primary.document"), VaadinIcon.FILE_TEXT_O);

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

        Icon icon = LinkedFilesSupport.getFileIcon(staff.getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");

        if (staffService != null) {
            Anchor download = new Anchor(buildDownloadResource(staff), "");
            download.add(VaadinIcon.DOWNLOAD.create());
            download.setTarget("_blank");
            download.addClassName("file-row__download");
            row.add(icon, fileName, download);
        } else {
            row.add(icon, fileName);
        }
        row.expand(fileName);
        wrap.add(row);
        return wrap;
    }

    private StreamResource buildDownloadResource(StaffDto staff) {
        String name = staff.getOriginalFileName() != null ? staff.getOriginalFileName() : "file";
        return new StreamResource(name, () -> {
            ResponseEntity<Resource> resp = staffService.downloadFile(staff.getId(), null);
            if (resp != null && resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                try { return resp.getBody().getInputStream(); }
                catch (Exception ex) {
                    throw new RuntimeException(I18n.t("files.download.failed"));
                }
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
    }

    private Component buildStaffMultiFileSection(StaffDto staff) {
        VerticalLayout wrap = sectionWrapper(
                I18n.t("staff.dialog.details.section.additional.files"), VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(staff.getAdditionalFiles())
                .emptyMessage(I18n.t("staff.dialog.details.files.empty"))
                .readOnly(true)
                .downloader(staffService != null
                        ? (fileId, version) -> staffService.download(staff.getId(), fileId, version)
                        : (fileId, version) -> null)
                .build();

        wrap.add(manager);
        return wrap;
    }

    /* ==================================================================
     * Helpers
     * ================================================================== */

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

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String date(LocalDate d) {
        return d == null ? "-" : d.format(DATE_FMT);
    }

    private static String subject(SubjectDto s) {
        return s == null ? "-"
                : (s.getCode() != null ? s.getCode()
                : (s.getName() != null ? s.getName() : "-"));
    }

    private static String subjects(List<SubjectDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream().map(TeacherDetailsViewDialog::subject)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String levels(List<SchoolLevelDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .map(l -> l.getCode() != null ? l.getCode() : l.getName())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static <E extends Enum<E>> String joinEnum(List<E> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream().map(Enum::name).collect(Collectors.joining(", "));
    }

    private static String joinStrings(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }
}