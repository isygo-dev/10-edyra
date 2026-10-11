package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * EDYRA Pilot — Gestion des inscriptions (pagination côté serveur).
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/enrollments", layout = EdyraPilotMainLayout.class)
@PermitAll
public class EnrollmentView extends AbstractPaginatedView<EnrollmentMinDto> {

    private final EnrollmentServiceApi enrollmentService;
    private final StudentServiceApi studentService;
    private final SchoolClassServiceApi schoolClassServiceApi;
    private final SchoolYearServiceApi schoolYearService;

    // ─── Additional filter state (page‑local) ──────────────────────
    private String currentStatus;
    private String currentSchoolYear;
    private String currentStudentCode;

    @Autowired
    public EnrollmentView(EnrollmentServiceApi enrollmentService,
                          StudentServiceApi studentService,
                          SchoolClassServiceApi schoolClassServiceApi,
                          SchoolYearServiceApi schoolYearService) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.schoolClassServiceApi = schoolClassServiceApi;
        this.schoolYearService = schoolYearService;

        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<EnrollmentMinDto> fetchPage(int page, int size) {
        var r = enrollmentService.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(EnrollmentMinDto item) {
        return new EnrollmentCard(this, item, this::refresh);
    }

    @Override
    protected boolean matchesSearch(EnrollmentMinDto e, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(e.getStudentName(), lower)
                || contains(e.getSchoolYear(), lower)
                || contains(e.getStudent(), lower);
    }

    @Override
    protected boolean matchesAdditionalFilters(EnrollmentMinDto e) {
        if (currentStatus != null
                && (e.getStatus() == null || !currentStatus.equals(e.getStatus().name()))) {
            return false;
        }
        if (currentSchoolYear != null && !currentSchoolYear.equals(e.getSchoolYear())) {
            return false;
        }
        if (currentStudentCode != null && !currentStudentCode.equals(e.getStudent())) {
            return false;
        }
        return true;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateEnrollmentDialog(this, enrollmentService, studentService, schoolYearService,
                this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"enrollment-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.<String>addObjectFilter("enrollment.filter.status", "common.filter.all",
                        status -> I18n.t("enrollment.filter.status." + status),
                        v -> { currentStatus = v; applyLocalFilter(); })
                .setItems("PENDING", "ACTIVE", "INACTIVE", "COMPLETED", "CANCELLED");

        bar.<String>addObjectFilter("enrollment.filter.schoolYear", "common.filter.all",
                s -> s,
                v -> { currentSchoolYear = v; applyLocalFilter(); });

        try {
            var studentsResp = studentService.findAllList();
            if (studentsResp != null && studentsResp.getBody() != null) {
                bar.<StudentMinDto>addObjectFilter("enrollment.filter.student", "common.filter.all",
                                s -> s.getFirstName() + " " + s.getLastName(),
                                v -> { currentStudentCode = v != null ? v.getCode() : null; applyLocalFilter(); })
                        .setItems(studentsResp.getBody());
            }
        } catch (Exception e) {
            log.error("Error loading filter data for FilterBar", e);
        }

        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override protected String getTitleKey()             { return "enrollment.view.title"; }
    @Override protected String getSubtitleKey()          { return "enrollment.view.subtitle"; }
    @Override protected String getCreateButtonKey()      { return "enrollment.view.create.button"; }
    @Override protected String getSearchPlaceholderKey() { return "enrollment.search.placeholder"; }
    @Override protected String getEmptyTitleKey()        { return "enrollment.view.empty.title"; }
    @Override protected String getEmptyDescriptionKey()  { return "enrollment.view.empty.description"; }
    @Override protected VaadinIcon getEmptyIcon()        { return VaadinIcon.USERS; }

    @Override protected String getLoadErrorKey()         { return "enrollment.view.load.error"; }

    @Override
    public String getPageTitle() {
        return I18n.t("enrollment.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteEnrollment(EnrollmentMinDto dto) {
        new DeleteEnrollmentDialog(this, enrollmentService, dto, this::refresh).open();
    }

    public void openDetailsDialog(EnrollmentMinDto dto) {
        new EnrollmentDetailsViewDialog(fetchFull(dto)).open();
    }

    public void openUpdateDialog(EnrollmentMinDto dto) {
        new UpdateEnrollmentDialog(this, enrollmentService, studentService, schoolYearService,
                fetchFull(dto), this::refresh).open();
    }

    public void openChangeStatusDialog(EnrollmentMinDto dto) {
        new ChangeEnrollmentStatusDialog(this, enrollmentService, fetchFull(dto),
                this::refresh).open();
    }

    public void openAssignClassDialog(EnrollmentMinDto dto) {
        new AssignClassDialog(this, enrollmentService, schoolClassServiceApi,
                fetchFull(dto), this::refresh).open();
    }

    public void openAddPaymentDialog(EnrollmentMinDto dto) {
        new AddPaymentDialog(this, enrollmentService, fetchFull(dto), this::refresh).open();
    }

    private EnrollmentDto fetchFull(EnrollmentMinDto dto) {
        try {
            var response = enrollmentService.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load enrollment {} details", dto.getId(), e);
        }
        return EnrollmentDto.builder()
                .id(dto.getId())
                .student(dto.getStudent())
                .studentName(dto.getStudentName())
                .schoolYear(dto.getSchoolYear())
                .registrationDate(dto.getRegistrationDate())
                .status(dto.getStatus())
                .build();
    }
}