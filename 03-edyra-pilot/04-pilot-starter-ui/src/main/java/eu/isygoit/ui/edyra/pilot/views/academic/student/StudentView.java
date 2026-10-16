package eu.isygoit.ui.edyra.pilot.views.academic.student;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.CreateStudentDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.DeleteStudentDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.StudentDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.StudentParentsDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.UpdateStudentDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.record.StudentRecordView;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * EDYRA Pilot — Gestion des étudiants (pagination côté serveur).
 * <p>
 * Metadata-driven filter bar: fields are read from
 * {@code service.getAnnotatedCriteria()}, and the appropriate control is
 * chosen per field by {@link FilterBar}. The single enum criterion
 * ({@code status}) is resolved through a per-field hint.
 */
@Slf4j
@RouteScope
@Route(value = "edyra-pilot/students", layout = EdyraPilotMainLayout.class)
@PermitAll
public class StudentView extends AbstractPaginatedView<StudentMinDto> {

    private final StudentFacadeServiceApi service;
    private final ParentFacadeServiceApi parentService;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;

    @Autowired
    public StudentView(StudentFacadeServiceApi service,
                       ParentFacadeServiceApi parentService,
                       SchoolLevelServiceApi levelService,
                       SchoolClassServiceApi classService) {
        this.service = service;
        this.parentService = parentService;
        this.levelService = levelService;
        this.classService = classService;

        initPaginatedView();   // ← template method
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract — fetch / render / filter / create
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<StudentMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response != null ? response.getBody() : null;
    }

    /**
     * The backend's {@code /filter} endpoint returns the <em>full</em> DTO
     * ({@code PaginatedResponseDto<StudentDto>}), so we widen the return type
     * to {@code ? extends StudentMinDto}. {@link AbstractPaginatedView#loadPage}
     * copies the content into a {@code List<StudentMinDto>} for rendering.
     */
    @Override
    protected PaginatedResponseDto<? extends StudentMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load student criteria metadata", e);
        }
        return Map.of();
    }

    @Override
    protected Component renderItem(StudentMinDto item) {
        return new StudentCard(this, item, service, this::refresh);
    }

    @Override
    protected boolean matchesSearch(StudentMinDto s, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(s.getFirstName(), lower)
                || contains(s.getLastName(), lower)
                || contains(s.getEmail(), lower)
                || contains(s.getPhone(), lower)
                || contains(s.getCode(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateStudentDialog(this, service, parentService, levelService, classService,
                this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"student-view"};
    }

    /**
     * Metadata-driven filter bar.
     * <p>
     * The single enum criterion ({@code status}, of type
     * {@code IEnumStudentStatus.Types}) is resolved through a per-field
     * hint. The hint-based form is used here for symmetry with
     * {@code ParentView}, where two enums share the same nested simple
     * name {@code "Types"} and per-field hints are the only reliable
     * disambiguation.
     */
    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),                                     // no simple-name registry
                Map.of(                                        // per-field enum hints
                        "status", IEnumStudentStatus.Types.class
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
        return "student.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "student.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "student.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "student.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "student.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "student.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USER;
    }

    @Override
    protected String getLoadErrorKey() {
        return "student.view.load.error";
    }

    // ══════════════════════════════════════════════════════════════
    //  Page title
    // ══════════════════════════════════════════════════════════════

    @Override
    public String getPageTitle() {
        return I18n.t("student.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers (called by StudentCard)
    // ══════════════════════════════════════════════════════════════

    public void deleteStudent(StudentMinDto dto) {
        new DeleteStudentDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(StudentMinDto dto) {
        new StudentDetailsViewDialog(fetchFull(dto), service).open();
    }

    public void openParentsDialog(StudentMinDto dto) {
        new StudentParentsDialog(fetchFull(dto), parentService).open();
    }

    public void openRecord(StudentMinDto dto) {
        UI.getCurrent().navigate(StudentRecordView.class, dto.getId());
    }

    public void openUpdateDialog(StudentMinDto dto) {
        new UpdateStudentDialog(this, service, parentService, levelService, classService,
                fetchFull(dto), this::refresh).open();
    }

    private StudentDto fetchFull(StudentMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load student {} details", dto.getId(), e);
        }
        return StudentDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .status(dto.getStatus())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .imagePath(dto.getImagePath())
                .originalFileName(dto.getOriginalFileName())
                .build();
    }
}