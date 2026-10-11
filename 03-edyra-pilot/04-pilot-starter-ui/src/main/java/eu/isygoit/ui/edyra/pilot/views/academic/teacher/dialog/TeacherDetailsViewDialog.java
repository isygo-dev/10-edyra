package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.common.dialog.DetailHero;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.io.ByteArrayInputStream;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Read-only view of a {@link TeacherDto} and its linked {@link StaffDto}: every
 * field except the {@code id}s (never displayed) is shown, grouped in tabs. The
 * teacher audit is shown in the audit tab.
 *
 * <p>The hero avatar is the linked staff member's, so it is <b>downloaded</b>
 * through {@link StaffFacadeServiceApi} (keyed by the staff id) rather than read
 * from {@link StaffDto#getImagePath()}; the path is only used as a fallback.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class TeacherDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final TeacherDto teacher;
    private final StaffDto staff;
    private final StaffFacadeServiceApi staffService;

    public TeacherDetailsViewDialog(TeacherDto teacher,
                                    TeacherServiceApi teacherService,
                                    StaffFacadeServiceApi staffService) {
        this(resolve(teacher, teacherService, staffService), staffService);
    }

    private TeacherDetailsViewDialog(Resolved resolved,
                                     StaffFacadeServiceApi staffService) {
        super(I18n.t("teacher.dialog.details.title", fullName(resolved.teacher, resolved.staff)));
        this.teacher = resolved.teacher;
        this.staff = resolved.staff;
        this.staffService = staffService;

        applyWidth(PilotDialogLayout.WIDTH_L);
        buildContent();
    }

    /* ------------------------------------------------------------------
     * Content
     * ------------------------------------------------------------------ */

    private void buildContent() {
        addTeacherTab();
        if (staff != null) {
            addStaffIdentityTab();
            addStaffContactTab();
            addStaffProfessionalTab();
            addStaffContractTab();
            addStaffTeachingTab();
            addTab(I18n.t("teacher.tab.files"), buildFilesSection());
        }
        if (teacher != null) {
            addAuditTab(teacher.getCreatedBy(), teacher.getCreateDate(),
                    teacher.getUpdatedBy(), teacher.getUpdateDate());
        }
    }

    private void addTeacherTab() {
        VerticalLayout content = PilotDialogLayout.stack();
        if (teacher == null) {
            content.add(PilotDialogLayout.help(I18n.t("teacher.dialog.details.unavailable")));
            addTab(I18n.t("teacher.tab.teacher"), content);
            return;
        }

        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("teacher.field.code"), dash(teacher.getCode()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("teacher.field.status"),
                teacher.getStatus(), "teacher.status");
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("teacher.field.first.name"), dash(teacher.getFirstName()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("teacher.field.last.name"), dash(teacher.getLastName()));
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("teacher.field.email"), dash(teacher.getEmail()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("teacher.field.phone"), dash(teacher.getPhone()));
        addFieldToGrid(grid, VaadinIcon.CONNECT, I18n.t("teacher.field.staff"), dash(teacher.getStaff()));
        addFieldToGrid(grid, VaadinIcon.ACADEMY_CAP, I18n.t("teacher.field.specialization"),
                dash(teacher.getSpecialization()));
        addFieldToGrid(grid, VaadinIcon.DIPLOMA, I18n.t("teacher.field.qualifications"),
                join(teacher.getQualifications()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("teacher.field.hire.date"),
                dateTime(teacher.getHireDate()));

        content.add(buildHero(), createSection(I18n.t("teacher.section.teacher"), grid));
        if (staff == null) {
            content.add(PilotDialogLayout.help(I18n.t("teacher.files.no.linked.staff")));
        }
        addTab(I18n.t("teacher.tab.teacher"), content);
    }

    private void addStaffIdentityTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("staff.field.code"), dash(staff.getCode()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.title"), dash(staff.getTitle()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.USER_CARD, I18n.t("staff.field.gender"),
                staff.getGender(), "staff.gender");
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.firstName"), dash(staff.getFirstName()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.lastName"), dash(staff.getLastName()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.birthDate"), date(staff.getBirthDate()));
        addFieldToGrid(grid, VaadinIcon.CREDIT_CARD, I18n.t("staff.field.nationalId"), dash(staff.getNationalId()));
        addTab(I18n.t("teacher.tab.identity"), createSection(I18n.t("teacher.tab.identity"), grid));
    }

    private void addStaffContactTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("staff.field.email"), dash(staff.getEmail()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.phone"), dash(staff.getPhone()));
        addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("staff.field.address"), dash(staff.getAddress()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.city"), dash(staff.getCity()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.postalCode"), dash(staff.getPostalCode()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("staff.field.country"), dash(staff.getCountry()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.emergencyContactName"),
                dash(staff.getEmergencyContactName()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.emergencyContactPhone"),
                dash(staff.getEmergencyContactPhone()));
        addTab(I18n.t("teacher.tab.contact"), createSection(I18n.t("teacher.tab.contact"), grid));
    }

    private void addStaffProfessionalTab() {
        Div grid = createDetailGrid();
        PilotEnumTag.addDetailField(grid, VaadinIcon.USER_STAR, I18n.t("staff.field.role"),
                staff.getRole(), "staff.role");
        PilotEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("staff.field.status"),
                staff.getStatus(), "staff.status");
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("staff.field.staffCategory"), dash(staff.getStaffCategory()));
        addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("staff.field.jobTitle"), dash(staff.getJobTitle()));
        addFieldToGrid(grid, VaadinIcon.STAR, I18n.t("staff.field.grade"), dash(staff.getGrade()));
        addFieldToGrid(grid, VaadinIcon.COG, I18n.t("staff.field.service"), dash(staff.getService()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.site"), dash(staff.getSite()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.department"), dash(staff.getDepartment()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.managerId"), dash(staff.getManagerId()));
        addTab(I18n.t("teacher.tab.professional"), createSection(I18n.t("teacher.tab.professional"), grid));
    }

    private void addStaffContractTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.hireDate"), date(staff.getHireDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.probationEndDate"),
                date(staff.getProbationEndDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.contractStartDate"),
                date(staff.getContractStartDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("staff.field.contractEndDate"),
                date(staff.getContractEndDate()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.FILE_TEXT, I18n.t("staff.field.contractType"),
                staff.getContractType(), "staff.contract");
        PilotEnumTag.addDetailField(grid, VaadinIcon.TIME_FORWARD, I18n.t("staff.field.workload"),
                staff.getWorkload(), "staff.workload");
        addFieldToGrid(grid, VaadinIcon.CLOCK, I18n.t("staff.field.weeklyHours"), dash(staff.getWeeklyHours()));
        addFieldToGrid(grid, VaadinIcon.PIE_CHART, I18n.t("staff.field.fte"), dash(staff.getFte()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("staff.field.workSchedule"),
                dash(staff.getWorkSchedule()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_USER, I18n.t("staff.field.remainingLeave"),
                dash(staff.getRemainingLeaveDays()));
        addTab(I18n.t("teacher.tab.contract"), createSection(I18n.t("teacher.tab.contract"), grid));
    }

    private void addStaffTeachingTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.mainSubject"), dash(staff.getMainSubject()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.secondarySubjects"),
                subjects(staff.getSecondarySubjects()));
        addFieldToGrid(grid, VaadinIcon.LEVEL_UP, I18n.t("staff.field.teachingLevels"),
                levels(staff.getTeachingLevels()));

        HorizontalLayout languageTags = new HorizontalLayout();
        languageTags.setSpacing(true);
        if (staff.getLanguages() != null && !staff.getLanguages().isEmpty()) {
            staff.getLanguages().forEach(language -> languageTags.add(PilotEnumTag.of(language, "language")));
        } else {
            languageTags.add(PilotEnumTag.ofLabel("-", "UNKNOWN"));
        }
        grid.add(PilotEnumTag.detailField(VaadinIcon.FLAG, I18n.t("staff.field.languages"), languageTags));

        addFieldToGrid(grid, VaadinIcon.DIPLOMA, I18n.t("staff.field.certifications"),
                join(staff.getCertifications()));
        addFieldToGrid(grid, VaadinIcon.LIGHTBULB, I18n.t("staff.field.skills"), join(staff.getSkills()));
        addFieldToGrid(grid, VaadinIcon.DIPLOMA, I18n.t("staff.field.qualifications"),
                dash(staff.getQualifications()));
        addFieldToGrid(grid, VaadinIcon.ACADEMY_CAP, I18n.t("staff.field.trainings"), join(staff.getTrainings()));
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("staff.field.notes"), dash(staff.getNotes()));
        addTab(I18n.t("teacher.tab.teaching"), createSection(I18n.t("teacher.tab.teaching"), grid));
    }

    /* ------------------------------------------------------------------
     * Hero
     * ------------------------------------------------------------------ */

    private Component buildHero() {
        String name = fullName(teacher, staff);

        List<Component> chips = new ArrayList<>();
        if (teacher.getCode() != null && !teacher.getCode().isBlank()) {
            Span codeChip = new Span(teacher.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            chips.add(codeChip);
        }
        if (teacher.getStatus() != null) {
            chips.add(PilotEnumTag.of(teacher.getStatus(), "teacher.status"));
        }
        if (staff != null && staff.getRole() != null) {
            chips.add(PilotEnumTag.of(staff.getRole(), "staff.role"));
        }

        String email = teacher.getEmail() != null ? teacher.getEmail() : staff == null ? null : staff.getEmail();
        return new DetailHero(downloadStaffAvatar(), staff == null ? null : staff.getImagePath(),
                name, email, chips.toArray(Component[]::new));
    }

    /**
     * Downloads the linked staff member's avatar. Returns {@code null} when
     * there is no staff reference or the download fails, so the hero falls
     * back to {@link StaffDto#getImagePath()}.
     */
    private StreamResource downloadStaffAvatar() {
        if (staffService == null || staff == null || staff.getId() == null) return null;
        try {
            ResponseEntity<Resource> response = staffService.downloadImage(staff.getId());
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                if (bytes != null && bytes.length > 0) {
                    return new StreamResource("staff_" + staff.getId() + ".jpg",
                            () -> new ByteArrayInputStream(bytes));
                }
            }
        } catch (Exception e) {
            log.warn("Failed to download avatar for teacher-linked staff {}", staff.getId(), e);
        }
        return null;
    }

    /* ------------------------------------------------------------------
     * Files (staff)
     * ------------------------------------------------------------------ */

    private Component buildFilesSection() {
        VerticalLayout tab = PilotDialogLayout.stack();

        String primaryName = staff.getOriginalFileName();
        if (primaryName != null && !primaryName.isBlank()) {
            VerticalLayout primary = PilotDialogLayout.section(
                    I18n.t("staff.field.primary.document"), VaadinIcon.FILE_TEXT_O);
            OneFilesManager primaryFile = OneFilesManager.create()
                    .readOnly(true)
                    .downloader((fileId, version) -> staffService.downloadFile(staff.getId(), null))
                    .build();
            primaryFile.setFile(primaryName, staff.getType(), staff.getId());
            primary.add(primaryFile);
            tab.add(primary);
        }

        VerticalLayout multi = PilotDialogLayout.section(
                I18n.t("staff.field.additional.files"), VaadinIcon.FILE);
        AdditionalFilesManager<?> additionalFiles = AdditionalFilesManager.from(staff.getAdditionalFiles())
                .emptyMessage(I18n.t("staff.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> staffService.download(staff.getId(), fileId, version))
                .build();
        multi.add(additionalFiles);
        tab.add(multi);
        return tab;
    }

    /* ------------------------------------------------------------------
     * Data loading
     * ------------------------------------------------------------------ */

    private static Resolved resolve(TeacherDto teacher, TeacherServiceApi teacherService,
                                    StaffFacadeServiceApi staffService) {
        TeacherDto resolvedTeacher = teacher;
        if (teacher != null && (teacher.getStaffRef() == null || teacher.getStaffRef().getId() == null)
                && teacher.getId() != null && teacherService != null) {
            try {
                ResponseEntity<TeacherDto> response = teacherService.findById(teacher.getId());
                if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    resolvedTeacher = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload teacher {}", teacher.getId(), ex);
            }
        }
        StaffDto resolvedStaff = resolvedTeacher == null ? null : resolvedTeacher.getStaffRef();
        if (resolvedStaff != null && resolvedStaff.getId() != null && staffService != null) {
            try {
                ResponseEntity<StaffDto> response = staffService.findById(resolvedStaff.getId());
                if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    resolvedStaff = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload staff {}", resolvedStaff.getId(), ex);
            }
        }
        return new Resolved(resolvedTeacher, resolvedStaff);
    }

    /* ------------------------------------------------------------------
     * Helpers
     * ------------------------------------------------------------------ */

    private static String fullName(TeacherDto teacher, StaffDto staff) {
        String first = teacher != null ? teacher.getFirstName() : null;
        String last = teacher != null ? teacher.getLastName() : null;
        if (first == null && last == null && staff != null) {
            first = staff.getFirstName();
            last = staff.getLastName();
        }
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    private static String date(java.time.LocalDate value) {
        return value == null ? "-" : value.format(DATE_FMT);
    }

    private static String dateTime(TemporalAccessor value) {
        return value == null ? "-" : DATE_TIME_FMT.format(value);
    }

    private static String subjects(List<SubjectDto> values) {
        if (values == null || values.isEmpty()) return "-";
        return values.stream().map(SubjectDto::getCode).filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String levels(List<SchoolLevelDto> values) {
        if (values == null || values.isEmpty()) return "-";
        return values.stream().map(SchoolLevelDto::getCode).filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String join(List<String> values) {
        return values == null || values.isEmpty() ? "-" : String.join(", ", values);
    }

    private record Resolved(TeacherDto teacher, StaffDto staff) {
    }
}