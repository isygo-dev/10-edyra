package eu.isygoit.ui.edyra.studio.views.academic.student;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.*;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.enums.IncidentOwnerType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.academic.student.dialog.*;
import eu.isygoit.ui.edyra.studio.views.academic.student.record.StudentRecordView;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.dialog.CreateIncidentDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EDYRA Studio — Gestion des étudiants (pagination côté serveur).
 * <p>
 * Metadata-driven filter bar: fields are read from
 * {@code service.getAnnotatedCriteria()}, and the appropriate control is
 * chosen per field by {@link FilterBar}. The single enum criterion
 * ({@code status}) is resolved through a per-field hint.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/students", layout = EdyraStudioMainLayout.class)
@PermitAll
public class StudentView extends AbstractPaginatedView<StudentMinDto> {

    private final java.util.Map<Long, byte[]> photoCache = StudioGridColumns.newPhotoCache();
    private final StudentFacadeServiceApi service;
    private final ParentFacadeServiceApi parentService;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;
    private final IncidentServiceApi incidentService;
    private final AnnexServiceApi annexService;

    @Autowired
    public StudentView(StudentFacadeServiceApi service,
                       ParentFacadeServiceApi parentService,
                       SchoolLevelServiceApi levelService,
                       SchoolClassServiceApi classService,
                       IncidentServiceApi incidentService,
                       AnnexServiceApi annexService) {
        this.service = service;
        this.parentService = parentService;
        this.levelService = levelService;
        this.classService = classService;
        this.incidentService = incidentService;
        this.annexService = annexService;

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

    /**
     * Loads the criteria metadata (field name → field type) used by the
     * metadata-driven {@link FilterBar}.
     *
     * <p><b>Ordering.</b> The backend returns the metadata as an ordered JSON
     * array (see {@code IMappedCrudFetchApi.getAnnotatedCriteria} and
     * {@code CriteriaHelper.getCriteriaData}). A JSON array's element order is
     * fixed by RFC 8259, so it survives any {@code ObjectMapper} configuration
     * (including {@code ORDER_MAP_ENTRIES_BY_KEYS}) and any Feign decoder.
     * The list is rebuilt here into a {@link LinkedHashMap} so {@link FilterBar}
     * — which expects a {@code Map} — iterates it in the exact order the backend
     * declared, with no risk of the order being silently lost on a re-wrap.
     *
     * @return ordered map of field name → field type simple name
     */
    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                LinkedHashMap<String, String> ordered = new LinkedHashMap<>(response.getBody().size());
                for (CriteriaFieldDto field : response.getBody()) {
                    ordered.put(field.name(), field.type());
                }
                return ordered;
            }
        } catch (Exception e) {
            log.warn("Cannot load criteria metadata", e);
        }
        return new LinkedHashMap<>();
    }

    @Override
    protected Component renderItem(StudentMinDto item) {
        return new StudentCard(this, item, service, this::refresh);
    }

    /**
     * Table mode: the same page as the cards, one row per student, row actions in a menu.
     */
    @Override
    protected boolean configureGrid(Grid<StudentMinDto> grid) {
        StudioGridColumns.photoColumn(grid, StudentMinDto::getFullName, StudentMinDto::getId, this::downloadPhoto, photoCache);
        grid.addColumn(StudentMinDto::getCode).setHeader(I18n.t("student.field.code"))
                .setAutoWidth(true).setFlexGrow(0).setSortable(true);
        grid.addColumn(s -> s.getFirstName() + " " + s.getLastName()).setHeader(I18n.t("student.field.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        grid.addColumn(StudentMinDto::getEmail).setHeader(I18n.t("student.field.email")).setAutoWidth(true);
        grid.addColumn(s -> PhoneField.forDisplay(s.getPhone())).setHeader(I18n.t("student.field.phone")).setAutoWidth(true);
        grid.addComponentColumn(s -> s.getGender() == null ? new com.vaadin.flow.component.html.Span()
                        : StudioEnumTag.of(s.getGender(), "student.gender"))
                .setHeader(I18n.t("student.field.gender")).setAutoWidth(true).setFlexGrow(0);
        grid.addComponentColumn(s -> s.getStatus() == null ? new com.vaadin.flow.component.html.Span()
                        : StudioEnumTag.of(s.getStatus(), "student.status"))
                .setHeader(I18n.t("student.field.status")).setAutoWidth(true).setFlexGrow(0);
        StudioGridColumns.actionsColumn(grid, List.of(
                StudioGridColumns.RowAction.<StudentMinDto>of(VaadinIcon.EYE, I18n.t("student.card.view.tooltip"),
                        this::openDetailsDialog),
                StudioGridColumns.RowAction.<StudentMinDto>of(VaadinIcon.EDIT, I18n.t("student.card.edit.tooltip"),
                        this::openUpdateDialog),
                StudioGridColumns.RowAction.<StudentMinDto>of(VaadinIcon.USER_HEART,
                        I18n.t("student.card.parents.tooltip"), this::openParentsDialog),
                StudioGridColumns.RowAction.<StudentMinDto>of(VaadinIcon.FILE_TEXT_O,
                        I18n.t("student.card.record.tooltip"), this::openRecord),
                StudioGridColumns.RowAction.<StudentMinDto>of(VaadinIcon.WARNING,
                        I18n.t("student.card.incident.tooltip"), this::openCreateIncident),
                StudioGridColumns.RowAction.<StudentMinDto>of(VaadinIcon.EXCHANGE,
                        I18n.t("student.card.status.tooltip"), this::openChangeStatusDialog),
                StudioGridColumns.RowAction.<StudentMinDto>danger(VaadinIcon.TRASH,
                        I18n.t("student.card.delete.tooltip"), this::deleteStudent)));
        return true;
    }

    private byte[] downloadPhoto(Long id) {
        try {
            var response = service.downloadImage(id);
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getContentAsByteArray();
            }
        } catch (Exception e) {
            log.debug("No photo for student {}", id, e);
        }
        return null;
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
        bar.setEnumLabelPrefix("status", "student.status");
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

    public void openChangeStatusDialog(StudentMinDto dto) {
        new eu.isygoit.ui.edyra.studio.views.academic.student.dialog.ChangeStudentStatusDialog(this, service, dto,
                this::refresh).open();
    }

    public void openHistoryDialog(StudentMinDto dto) {
        java.util.List<eu.isygoit.dto.data.StatusChangeDto> changes;
        try {
            changes = service.history(dto.getId());
        } catch (Exception failure) {
            changes = java.util.List.of();
        }
        new eu.isygoit.ui.edyra.studio.views.common.StatusHistoryDialog(
                I18n.t("student.dialog.history.title"), "student.status.", changes).open();
    }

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

    public void openCreateIncident(StudentMinDto dto) {
        new CreateIncidentDialog(incidentService, annexService, this::refresh,
                IncidentOwnerType.Types.STUDENT, dto.getId()).open();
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