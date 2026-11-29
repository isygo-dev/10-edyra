package eu.isygoit.ui.edyra.studio.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.DepartmentServiceApi;
import eu.isygoit.api.ServiceServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.DetailHero;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Read-only view of a {@link TeacherDto} and its linked {@link StaffDto}.
 *
 * <p>Department and service display their resolved name; the stored code is
 * exposed via the native {@code title} attribute (browser tooltip). Subjects
 * and levels show names (code only as a last-resort fallback).
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class TeacherDetailsViewDialog extends StudioDetailsDialog {

    private final TeacherDto teacher;
    private final StaffDto staff;
    private final StaffFacadeServiceApi staffService;
    private final DepartmentServiceApi departmentLookupApi;
    private final ServiceServiceApi serviceLookupApi;

    private Map<String, String> departmentNameByCode = Map.of();
    private Map<String, String> serviceNameByCode = Map.of();
    private boolean lookupsLoaded = false;

    public TeacherDetailsViewDialog(TeacherDto teacher,
                                    TeacherServiceApi teacherService,
                                    StaffFacadeServiceApi staffService,
                                    DepartmentServiceApi departmentLookupApi,
                                    ServiceServiceApi serviceLookupApi) {
        this(resolve(teacher, teacherService, staffService),
                staffService, departmentLookupApi, serviceLookupApi);
    }

    private TeacherDetailsViewDialog(Resolved resolved,
                                     StaffFacadeServiceApi staffService,
                                     DepartmentServiceApi departmentLookupApi,
                                     ServiceServiceApi serviceLookupApi) {
        super(I18n.t("teacher.dialog.details.title", displayName(resolved.teacher, resolved.staff)));
        this.teacher = resolved.teacher;
        this.staff = resolved.staff;
        this.staffService = staffService;
        this.departmentLookupApi = departmentLookupApi;
        this.serviceLookupApi = serviceLookupApi;
        applyWidth(StudioDialogLayout.WIDTH_L);
        buildContent();
    }

    /* ------------------------------------------------------------------
     * Resolution + helpers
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

    private static String displayName(TeacherDto teacher, StaffDto staff) {
        if (staff != null) {
            String base = ((staff.getFirstName() == null ? "" : staff.getFirstName()) + " "
                    + (staff.getLastName() == null ? "" : staff.getLastName())).trim();
            if (!base.isEmpty()) {
                return hasText(staff.getTitle()) ? staff.getTitle().trim() + " " + base : base;
            }
        }
        return teacher != null && teacher.getCode() != null ? teacher.getCode() : "-";
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private static String date(java.time.LocalDate value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private static String subjectNames(List<SubjectDto> values) {
        if (values == null || values.isEmpty()) return "-";
        return values.stream()
                .filter(Objects::nonNull)
                .map(s -> hasText(s.getName()) ? s.getName() : s.getCode())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String levelNames(List<SchoolLevelDto> values) {
        if (values == null || values.isEmpty()) return "-";
        return values.stream()
                .filter(Objects::nonNull)
                .map(l -> hasText(l.getName()) ? l.getName() : l.getCode())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String join(List<String> values) {
        return values == null || values.isEmpty() ? "-" : String.join(", ", values);
    }

    /* ------------------------------------------------------------------
     * Lookup resolution
     * ------------------------------------------------------------------ */

    private void ensureLookups() {
        if (lookupsLoaded) return;
        lookupsLoaded = true;
        try {
            if (departmentLookupApi != null) {
                List<DepartmentMinDto> items = departmentLookupApi.findAllList().getBody();
                if (items != null) {
                    departmentNameByCode = items.stream()
                            .filter(d -> d.getCode() != null && !d.getCode().isBlank())
                            .collect(Collectors.toMap(
                                    DepartmentMinDto::getCode,
                                    d -> hasText(d.getName()) ? d.getName() : d.getCode(),
                                    (a, b) -> a));
                }
            }
        } catch (Exception e) {
            log.warn("Could not load departments for name resolution", e);
        }
        try {
            if (serviceLookupApi != null) {
                List<ServiceMinDto> items = serviceLookupApi.findAllList().getBody();
                if (items != null) {
                    serviceNameByCode = items.stream()
                            .filter(s -> s.getCode() != null && !s.getCode().isBlank())
                            .collect(Collectors.toMap(
                                    ServiceMinDto::getCode,
                                    s -> hasText(s.getName()) ? s.getName() : s.getCode(),
                                    (a, b) -> a));
                }
            }
        } catch (Exception e) {
            log.warn("Could not load services for name resolution", e);
        }
    }

    private String departmentName(String code) {
        if (code == null || code.isBlank()) return null;
        ensureLookups();
        return departmentNameByCode.getOrDefault(code, code);
    }

    private String serviceName(String code) {
        if (code == null || code.isBlank()) return null;
        ensureLookups();
        return serviceNameByCode.getOrDefault(code, code);
    }

    /* ------------------------------------------------------------------
     * Field-with-tooltip helper
     * ------------------------------------------------------------------ */

    private void addFieldWithTooltip(Div grid, VaadinIcon icon, String label,
                                     String display, String tooltip) {
        Span span = new Span(dash(display));
        if (tooltip != null && !tooltip.isBlank()
                && display != null && !display.isBlank()
                && !tooltip.equals(display)) {
            span.getElement().setAttribute("title", tooltip);
            span.addClassName("wams-tooltip-trigger");
        }
        grid.add(StudioEnumTag.detailField(icon, label, span));
    }

    /* ------------------------------------------------------------------
     * Content
     * ------------------------------------------------------------------ */

    private void buildContent() {
        addTeacherTab();
        addTeacherPlanningTab();
        if (staff != null) {
            addStaffIdentityTab();
            addStaffContactTab();
            addStaffProfessionalTab();
            addStaffContractTab();
            addStaffTeachingTab();
            addTab(I18n.t("common.details.section.files"), buildFilesSection());
        }

        if (teacher != null) {
            addAuditTab(teacher.getCreatedBy(), teacher.getCreateDate(),
                    teacher.getUpdatedBy(), teacher.getUpdateDate());
        }
    }

    private void addTeacherPlanningTab() {
        if (teacher == null) {
            return;
        }
        TeacherPlanningProfileEditor editor = new TeacherPlanningProfileEditor(true);
        editor.loadForTeacher(teacher.getCode());
        addTab(I18n.t("teacher.tab.planning"), editor);
    }

    private void addTeacherTab() {
        VerticalLayout content = StudioDialogLayout.stack();
        if (teacher == null) {
            content.add(StudioDialogLayout.help(I18n.t("teacher.dialog.details.unavailable")));
            addTab(I18n.t("teacher.tab.teacher"), content);
            return;
        }

        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("teacher.field.code"), dash(teacher.getCode()));
        StudioEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("teacher.field.status"),
                teacher.getStatus(), "teacher.status");
        addFieldToGrid(grid, VaadinIcon.CONNECT, I18n.t("teacher.field.staff"), dash(teacher.getStaff()));
        addFieldToGrid(grid, VaadinIcon.ACADEMY_CAP, I18n.t("teacher.field.specialization"),
                dash(teacher.getSpecialization()));
        addFieldToGrid(grid, VaadinIcon.DIPLOMA, I18n.t("teacher.field.qualifications"),
                join(teacher.getQualifications()));

        content.add(buildHero(), createSection(I18n.t("teacher.section.teacher"), grid));
        if (staff == null) {
            content.add(StudioDialogLayout.help(I18n.t("teacher.files.no.linked.staff")));
        }
        addTab(I18n.t("teacher.tab.teacher"), content);
    }

    /* ------------------------------------------------------------------
     * Staff tabs
     * ------------------------------------------------------------------ */

    private void addStaffIdentityTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("staff.field.code"), dash(staff.getCode()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.title"), dash(staff.getTitle()));
        StudioEnumTag.addDetailField(grid, VaadinIcon.USER_CARD, I18n.t("staff.field.gender"),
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
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.phone"), dash(PhoneField.forDisplay(staff.getPhone())));
        addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("staff.field.address"), dash(staff.getAddress()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("staff.field.city"), dash(staff.getCity()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.postalCode"), dash(staff.getPostalCode()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("staff.field.country"), dash(staff.getCountry()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.emergencyContactName"),
                dash(staff.getEmergencyContactName()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("staff.field.emergencyContactPhone"),
                dash(PhoneField.forDisplay(staff.getEmergencyContactPhone())));
        addTab(I18n.t("teacher.tab.contact"), createSection(I18n.t("teacher.tab.contact"), grid));
    }

    private void addStaffProfessionalTab() {
        Div grid = createDetailGrid();
        StudioEnumTag.addDetailField(grid, VaadinIcon.USER_STAR, I18n.t("staff.field.role"),
                staff.getRole(), "staff.role");
        StudioEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("staff.field.status"),
                staff.getStatus(), "staff.status");
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("staff.field.staffCategory"), dash(staff.getStaffCategory()));
        addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("staff.field.jobTitle"), dash(staff.getJobTitle()));
        addFieldToGrid(grid, VaadinIcon.STAR, I18n.t("staff.field.grade"), dash(staff.getGrade()));

        // Service + Department — name + code tooltip
        addFieldWithTooltip(grid, VaadinIcon.CUBES, I18n.t("staff.field.service"),
                serviceName(staff.getService()), staff.getService());
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("staff.field.site"), dash(staff.getSite()));
        addFieldWithTooltip(grid, VaadinIcon.BUILDING, I18n.t("staff.field.department"),
                departmentName(staff.getDepartment()), staff.getDepartment());

        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("staff.field.manager"), dash(staff.getManagerId()));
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
        StudioEnumTag.addDetailField(grid, VaadinIcon.FILE_TEXT, I18n.t("staff.field.contractType"),
                staff.getContractType(), "staff.contract");
        StudioEnumTag.addDetailField(grid, VaadinIcon.TIME_FORWARD, I18n.t("staff.field.workload"),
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

        String mainSubjectDisplay = teacher.getMainSubjectRef() != null
                ? subjectNames(List.of(teacher.getMainSubjectRef()))
                : dash(teacher.getMainSubject());
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.mainSubject"), mainSubjectDisplay);
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("staff.field.secondarySubjects"),
                subjectNames(teacher.getSecondarySubjects()));
        addFieldToGrid(grid, VaadinIcon.LEVEL_UP, I18n.t("staff.field.teachingLevels"),
                levelNames(teacher.getTeachingLevels()));

        HorizontalLayout languageTags = new HorizontalLayout();
        languageTags.setSpacing(true);
        if (staff.getLanguages() != null && !staff.getLanguages().isEmpty()) {
            staff.getLanguages().forEach(language -> languageTags.add(StudioEnumTag.of(language, "language")));
        } else {
            languageTags.add(StudioEnumTag.ofLabel("-", "UNKNOWN"));
        }
        grid.add(StudioEnumTag.detailField(VaadinIcon.FLAG, I18n.t("staff.field.languages"), languageTags));

        addFieldToGrid(grid, VaadinIcon.DIPLOMA, I18n.t("staff.field.certifications"),
                join(staff.getCertifications()));
        addFieldToGrid(grid, VaadinIcon.LIGHTBULB, I18n.t("staff.field.skills"), join(staff.getSkills()));
        // qualifications is a String — display it as-is
        addFieldToGrid(grid, VaadinIcon.DIPLOMA, I18n.t("staff.field.qualifications"),
                join(staff.getQualifications()));
        addFieldToGrid(grid, VaadinIcon.ACADEMY_CAP, I18n.t("staff.field.trainings"), join(staff.getTrainings()));
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("staff.field.notes"), dash(staff.getNotes()));
        addTab(I18n.t("teacher.tab.teaching"), createSection(I18n.t("teacher.tab.teaching"), grid));
    }

    /* ------------------------------------------------------------------
     * Hero
     * ------------------------------------------------------------------ */

    private Component buildHero() {
        String name = displayName(teacher, staff);

        List<Component> chips = new ArrayList<>();
        if (teacher.getCode() != null && !teacher.getCode().isBlank()) {
            Span codeChip = new Span(teacher.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            chips.add(codeChip);
        }
        if (teacher.getStatus() != null) {
            chips.add(StudioEnumTag.of(teacher.getStatus(), "teacher.status"));
        }
        if (staff != null && staff.getRole() != null) {
            chips.add(StudioEnumTag.of(staff.getRole(), "staff.role"));
        }

        String email = staff != null ? staff.getEmail() : null;
        return new DetailHero(downloadStaffAvatar(), staff == null ? null : staff.getImagePath(),
                name, email, chips.toArray(Component[]::new));
    }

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
     * Files
     * ------------------------------------------------------------------ */

    private Component buildFilesSection() {
        VerticalLayout tab = StudioDialogLayout.stack();

        String primaryName = staff.getOriginalFileName();
        if (primaryName != null && !primaryName.isBlank()) {
            VerticalLayout primary = StudioDialogLayout.section(
                    I18n.t("staff.field.primary.document"), VaadinIcon.FILE_TEXT_O);
            OneFilesManager singleFileManager = OneFilesManager.create()
                    .readOnly(true)
                    .downloader((fileId, version) -> staffService.downloadFile(staff.getId(), null))
                    .build();
            singleFileManager.setFile(staff);
            primary.add(singleFileManager);
            tab.add(primary);
        }

        VerticalLayout multi = StudioDialogLayout.section(
                I18n.t("staff.field.additional.files"), VaadinIcon.FILE);
        AdditionalFilesManager<?> additionalFilesManager = AdditionalFilesManager.from(staff.getAdditionalFiles())
                .emptyMessage(I18n.t("staff.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> staffService.download(staff.getId(), fileId, version))
                .build();
        multi.add(additionalFilesManager);
        tab.add(multi);
        return tab;
    }

    private record Resolved(TeacherDto teacher, StaffDto staff) {
    }
}