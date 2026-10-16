package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog.*;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * EDYRA Pilot — Gestion des inscriptions (pagination côté serveur).
 * <p>
 * Metadata-driven filter bar. The single enum criterion ({@code status})
 * is resolved through a per-field hint. {@code registrationDate} renders
 * as a DateRangeFilter; {@code isRepeating} as a Boolean combo.
 */
@Slf4j
@RouteScope
@Route(value = "edyra-pilot/enrollments", layout = EdyraPilotMainLayout.class)
@PermitAll
public class EnrollmentView extends AbstractPaginatedView<EnrollmentMinDto> {

    private final EnrollmentServiceApi enrollmentService;
    private final StudentServiceApi studentService;
    private final SchoolClassServiceApi schoolClassServiceApi;
    private final SchoolYearServiceApi schoolYearService;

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
    protected PaginatedResponseDto<? extends EnrollmentMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var r = enrollmentService.findAllFilteredByCriteria(criteria, page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = enrollmentService.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load enrollment criteria metadata", e);
        }
        return Map.of();
    }

    @Override
    protected Component renderItem(EnrollmentMinDto item) {
        return new EnrollmentCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<EnrollmentMinDto> grid) {
        grid.addColumn(EnrollmentMinDto::getRegistrationNumber).setHeader(I18n.t("grid.col.registration"))
                .setAutoWidth(true).setFlexGrow(0).setSortable(true);
        grid.addColumn(EnrollmentMinDto::getStudentName).setHeader(I18n.t("grid.col.student"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        grid.addColumn(EnrollmentMinDto::getSchoolYear).setHeader(I18n.t("grid.col.year")).setAutoWidth(true);
        grid.addColumn(e -> PilotGridColumns.date(e.getRegistrationDate())).setHeader(I18n.t("grid.col.registered"))
                .setAutoWidth(true);
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.status"), EnrollmentMinDto::getStatus, "enrollment.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(EnrollmentMinDto e, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(e.getStudentName(), lower)
                || contains(e.getSchoolYear(), lower)
                || contains(e.getStudent(), lower);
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

    /**
     * Metadata-driven filter bar.
     * <p>
     * {@code status} is the only enum criterion; it is resolved through a
     * per-field hint. All other criteria are handled by the type-name
     * switch: {@code student} and {@code schoolYear} → TextField,
     * {@code registrationDate} → DateRangeFilter, {@code isRepeating}
     * → Boolean combo.
     */
    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of(
                        "status", IEnumEnrollmentStatus.Types.class
                ));
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "enrollment.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "enrollment.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "enrollment.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "enrollment.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "enrollment.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "enrollment.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USERS;
    }

    @Override
    protected String getLoadErrorKey() {
        return "enrollment.view.load.error";
    }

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