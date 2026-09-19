package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Read-only details view of a staff member, organised in six sections.
 * <p>
 * {@code mainSubject} is rendered as a plain business-code String after the
 * DTO refactor.
 */
public class StaffDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StaffDto dto;

    public StaffDetailsViewDialog(StaffDto dto) {
        super(I18n.t("staff.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.dto = dto;
        setWidth("900px");
        setMaxWidth("95%");
        setResizable(true);
        buildContent();
    }

    /* ==================================================================
     * Formatting helpers
     * ================================================================== */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String value(Object o) {
        return o == null ? "-" : String.valueOf(o);
    }

    private static String date(java.time.LocalDate d) {
        return d == null ? "-" : d.format(DATE_FMT);
    }

    private static String subject(SubjectDto s) {
        return s == null ? "-" : (s.getCode() != null ? s.getCode() : (s.getName() != null ? s.getName() : "-"));
    }

    private static String subjects(List<SubjectDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream().map(StaffDetailsViewDialog::subject)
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

    /* ==================================================================
     * Content
     * ================================================================== */

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        content.add(createSection(I18n.t("staff.dialog.details.section.identity"), identityGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.contact"), contactGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.professional"), professionalGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.contract"), contractGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.teaching"), teachingGrid()));
        content.add(createSection(I18n.t("staff.dialog.details.section.communication"), communicationGrid()));

        add(content);
    }

    private Div identityGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("staff.field.id"),
                value(dto.getId()));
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
        addFieldToGrid(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("staff.field.active"),
                Boolean.TRUE.equals(dto.getActive()) ? "✔" : "✘");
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

    private Div teachingGrid() {
        Div grid = createDetailGrid();
        // mainSubject is a business-code String after the DTO refactor
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.mainSubject"),
                nz(dto.getMainSubject()));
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

    private Div communicationGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.PICTURE, I18n.t("staff.field.imagePath"), nz(dto.getImagePath()));
        addFieldToGrid(grid, VaadinIcon.FILE, I18n.t("staff.field.fileName"),
                nz(dto.getOriginalFileName()));
        addFieldToGrid(grid, VaadinIcon.PAPERCLIP, I18n.t("staff.field.additionalFiles"),
                dto.getAdditionalFiles() == null || dto.getAdditionalFiles().isEmpty()
                        ? "-"
                        : String.valueOf(dto.getAdditionalFiles().size()));
        return grid;
    }
}