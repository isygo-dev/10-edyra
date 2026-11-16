package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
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
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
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
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/enrollments", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN"})
public class EnrollmentView extends AbstractPaginatedView<EnrollmentMinDto> {

    private final EnrollmentServiceApi service;
    private final StudentServiceApi studentService;
    private final SchoolClassServiceApi schoolClassServiceApi;
    private final SchoolYearServiceApi schoolYearService;
    private final eu.isygoit.api.PaymentServiceApi paymentService;
    private EnrollmentBoard board;

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════
    private boolean boardActive;

    @Autowired
    public EnrollmentView(EnrollmentServiceApi enrollmentService,
                          StudentServiceApi studentService,
                          SchoolClassServiceApi schoolClassServiceApi,
                          SchoolYearServiceApi schoolYearService,
                          eu.isygoit.api.PaymentServiceApi paymentService) {
        this.paymentService = paymentService;
        this.service = enrollmentService;
        this.studentService = studentService;
        this.schoolClassServiceApi = schoolClassServiceApi;
        this.schoolYearService = schoolYearService;

        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<EnrollmentMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends EnrollmentMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var r = service.findAllFilteredByCriteria(criteria, page, size);
        return r != null ? r.getBody() : null;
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
        openCreateDialog(null);
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    private void openCreateDialog(String studentCode) {
        CreateEnrollmentDialog dialog = new CreateEnrollmentDialog(this, service, studentService, schoolYearService,
                this::refresh);
        dialog.preselectStudent(studentCode);
        dialog.open();
    }

    /**
     * {@code ?student=<code>} (from "create and enroll") opens the enrollment form for that student.
     */
    @Override
    protected void onAttach(com.vaadin.flow.component.AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        var parameters = attachEvent.getUI().getInternals().getActiveViewLocation().getQueryParameters();
        parameters.getSingleParameter("student").ifPresent(this::openCreateDialog);
        // ?edit=<id> (from a student's schooling list) opens the edit form of that enrollment
        parameters.getSingleParameter("edit").ifPresent(id -> {
            try {
                EnrollmentMinDto target = new EnrollmentMinDto();
                target.setId(Long.valueOf(id));
                openUpdateDialog(target);
            } catch (NumberFormatException ignored) {
                // not an id: nothing to open
            }
        });
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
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
        bar.setEnumLabelPrefix("status", "enrollment.status");
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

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

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getLoadErrorKey() {
        return "enrollment.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("enrollment.view.title");
    }

    public void deleteEnrollment(EnrollmentMinDto dto) {
        new DeleteEnrollmentDialog(this, service, dto, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Board mode (Kanban): one column per status, drag & drop to change the status
    // ══════════════════════════════════════════════════════════════

    public void openDetailsDialog(EnrollmentMinDto dto) {
        new EnrollmentDetailsViewDialog(fetchFull(dto)).open();
    }

    public void openUpdateDialog(EnrollmentMinDto dto) {
        new UpdateEnrollmentDialog(this, service, studentService, schoolYearService,
                fetchFull(dto), this::refresh).open();
    }

    @Override
    protected void configureViewModes(eu.isygoit.ui.common.component.ManagementViewModeSwitch switchBar) {
        switchBar.addMode("board", VaadinIcon.TASKS, "common.view.board", this::toggleBoard);
    }

    private void toggleBoard(boolean on) {
        boardActive = on;
        customModeActive = on;
        if (on) {
            showBoard();
        } else {
            if (board != null) {
                board.setVisible(false);
            }
            applyLocalFilter();
            paginationBar.update(currentPage, totalPages, totalElements, pageSize);
        }
    }

    private void showBoard() {
        if (board == null) {
            board = new EnrollmentBoard(this::requestMove, this::openDetailsDialog, this::openChangeStatusDialog);
        }
        if (board.getParent().isEmpty()) {
            // right after the cards, inside the same panel
            cardsContainer.getParent().ifPresent(parent -> {
                var element = parent.getElement();
                element.insertChild(element.indexOfChild(cardsContainer.getElement()) + 1, board.getElement());
            });
        }
        cardsContainer.setVisible(false);
        grid.setVisible(false);
        paginationBar.setVisible(false);
        board.setVisible(true);
        loadBoard();
    }

    /**
     * The board shows every enrollment (not one page), narrowed by the search field.
     */
    private void loadBoard() {
        try {
            var response = service.findAllList();
            List<EnrollmentMinDto> all = response == null || response.getBody() == null
                    ? List.of() : response.getBody();
            String search = searchField.getValue();
            board.setEnrollments(all.stream().filter(item -> matchesSearch(item, search)).toList());
        } catch (Exception failure) {
            log.warn("Cannot load the enrollment board", failure);
            eu.isygoit.ui.common.notification.AppNotifications.error(I18n.t(getLoadErrorKey(),
                    extractErrorMessage(failure)));
        }
    }

    /**
     * A card was dropped on another column: ask for that change through the usual status dialog.
     */
    private void requestMove(EnrollmentMinDto dto, IEnumEnrollmentStatus.Types target) {
        new ChangeEnrollmentStatusDialog(this, service, fetchFull(dto), this::refresh, target.name()).open();
    }

    @Override
    protected void onPageLoaded() {
        if (boardActive) {
            showBoard();
        }
    }

    @Override
    protected void onSearchChanged() {
        if (boardActive && board != null) {
            loadBoard();
        } else {
            super.onSearchChanged();
        }
    }

    public void openHistoryDialog(EnrollmentMinDto dto) {
        java.util.List<eu.isygoit.dto.data.StatusChangeDto> changes;
        try {
            changes = service.history(dto.getId());
        } catch (Exception failure) {
            changes = java.util.List.of();
        }
        new eu.isygoit.ui.edyra.pilot.views.common.StatusHistoryDialog(
                I18n.t("enrollment.dialog.history.title"), "enrollment.status.", changes).open();
    }

    /**
     * Toolbar: end of school year, completes every attending enrollment of a year.
     */
    @Override
    protected List<Component> buildToolbarActions() {
        com.vaadin.flow.component.button.Button completeYear = new com.vaadin.flow.component.button.Button(
                I18n.t("enrollment.toolbar.completeYear"), VaadinIcon.CHECK_SQUARE_O.create());
        completeYear.addClickListener(e -> new CompleteYearDialog(service, schoolYearService, this::refresh).open());
        return List.of(completeYear);
    }

    public void openChangeStatusDialog(EnrollmentMinDto dto) {
        new ChangeEnrollmentStatusDialog(this, service, fetchFull(dto),
                this::refresh).open();
    }

    public void openAssignClassDialog(EnrollmentMinDto dto) {
        new AssignClassDialog(this, service, schoolClassServiceApi,
                fetchFull(dto), this::refresh).open();
    }

    public void openAddPaymentDialog(EnrollmentMinDto dto) {
        new AddPaymentDialog(this, service, paymentService, fetchFull(dto), this::refresh).open();
    }

    private EnrollmentDto fetchFull(EnrollmentMinDto dto) {
        try {
            var response = service.findById(dto.getId());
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