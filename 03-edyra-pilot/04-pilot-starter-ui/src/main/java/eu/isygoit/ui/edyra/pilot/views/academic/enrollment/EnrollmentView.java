package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/enrollments", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des inscriptions")
@PermitAll
public class EnrollmentView extends ManagementVerticalView {

    private final EnrollmentServiceApi enrollmentService;
    private final StudentServiceApi studentService;
    private final SchoolClassServiceApi schoolClassServiceApi;

    private final Div cardsContainer = new Div();
    private final TextField searchField = new TextField();
    private final Button createButton = new Button(I18n.t("enrollment.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();
    private final Stack<String> previousTokens = new Stack<>();

    private List<EnrollmentDto> allEnrollments = new ArrayList<>();
    private List<EnrollmentDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;

    private String currentSearch = "";
    private String currentStatus = null;
    private String currentSchoolYear = null;
    private String currentClassCode = null;
    private String currentStudentCode = null;

    @Autowired
    public EnrollmentView(EnrollmentServiceApi enrollmentService,
                          StudentServiceApi studentService,
                          SchoolClassServiceApi schoolClassServiceApi) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.schoolClassServiceApi = schoolClassServiceApi;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");

        // ─── Header ──────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("enrollment.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("enrollment.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ──────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());
        panel.add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        prevButton.addClickListener(e -> {
            if (!previousTokens.isEmpty()) loadPage(previousTokens.pop());
        });
        nextButton.addClickListener(e -> {
            if (truncated && currentNextToken != null) {
                previousTokens.push(currentToken);
                loadPage(currentNextToken);
            }
        });

        resetPaginationAndLoad();
    }

    void resetPaginationAndLoad() {
        previousTokens.clear();
        currentNextToken = null;
        currentToken = null;
        currentPage = 1;
        loadPage(null);
    }

    private void loadPage(String nextToken) {
        showLoading(true);
        try {
            // IMappedCrudApi.findAllListFull() → ResponseEntity<List<EnrollmentDto>>
            List<EnrollmentDto> body = enrollmentService.findAllListFull().getBody();
            allEnrollments = body != null ? body : new ArrayList<>();

            List<EnrollmentDto> filtered = allEnrollments.stream()
                    .filter(this::matchesFilters)
                    .collect(Collectors.toList());

            totalElements = filtered.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            if (nextToken != null && nextToken.startsWith("page-")) {
                try {
                    currentPage = Integer.parseInt(nextToken.substring(5));
                } catch (NumberFormatException ignored) {
                    currentPage = 1;
                }
            } else {
                currentPage = 1;
            }
            if (currentPage < 1) currentPage = 1;
            if (currentPage > totalPages) currentPage = totalPages;

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);
            if (start >= totalElements && totalElements > 0) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }
            currentPageItems = filtered.subList(start, end);

            truncated = end < totalElements;
            currentNextToken = truncated ? "page-" + (currentPage + 1) : null;
            currentToken = nextToken;

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            log.error("Erreur de chargement des inscriptions", e);
            Notification.show(I18n.t("enrollment.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private boolean matchesFilters(EnrollmentDto e) {
        String search = searchField.getValue();
        if (search != null && !search.isEmpty()) {
            String s = search.toLowerCase();
            boolean matches = containsIgnoreCase(e.getStudentName(), s)
                    || containsIgnoreCase(e.getSchoolYear(), s)
                    || containsIgnoreCase(e.getNotes(), s);
            if (!matches) return false;
        }

        if (currentStatus != null
                && (e.getStatus() == null || !currentStatus.equals(e.getStatus().name()))) return false;
        if (currentSchoolYear != null
                && !currentSchoolYear.equals(e.getSchoolYear())) return false;
        if (currentClassCode != null) {
            boolean hasClass = e.getAssignments() != null && e.getAssignments().stream()
                    .anyMatch(a -> currentClassCode.equals(a.getSchoolClass()) && a.getEndDate() == null);
            if (!hasClass) return false;
        }
        if (currentStudentCode != null
                && !currentStudentCode.equals(e.getStudent())) return false;
        return true;
    }

    private boolean containsIgnoreCase(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.USERS.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("enrollment.view.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("enrollment.view.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }
        for (EnrollmentDto dto : currentPageItems) {
            cardsContainer.add(new EnrollmentCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("enrollment.view.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("enrollment.view.total.count", totalElements));
        prevButton.setEnabled(!previousTokens.isEmpty());
        nextButton.setEnabled(truncated && currentNextToken != null);
    }

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("enrollment.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> resetPaginationAndLoad());

        HorizontalLayout centerGroup = new HorizontalLayout();
        centerGroup.setSpacing(true);
        centerGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        pageSizeSelect.setWidth("100px");
        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        centerGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        createButton.addClassName("toolbar-add-btn");
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout rightGroup = new HorizontalLayout(refreshButton, createButton);
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);

        HorizontalLayout toolbar = new HorizontalLayout(searchField, centerGroup, rightGroup);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::resetPaginationAndLoad);

        bar.<String>addObjectFilter("enrollment.filter.status", "common.filter.all",
                s -> s,
                v -> {
                    currentStatus = v;
                    resetPaginationAndLoad();
                }).setItems("PENDING", "ACTIVE", "INACTIVE", "COMPLETED", "CANCELLED");

        bar.<String>addObjectFilter("enrollment.filter.schoolYear", "common.filter.all",
                s -> s,
                v -> {
                    currentSchoolYear = v;
                    resetPaginationAndLoad();
                });

        try {
            var classesResp = schoolClassServiceApi.findAllListFull();
            if (classesResp.getBody() != null) {
                bar.<SchoolClassDto>addObjectFilter("enrollment.filter.class", "common.filter.all",
                        c -> c.getName() + " (" + c.getCode() + ")",
                        v -> {
                            currentClassCode = v != null ? v.getCode() : null;
                            resetPaginationAndLoad();
                        }).setItems(classesResp.getBody());
            }

            var studentsResp = studentService.findAllListFull();
            if (studentsResp.getBody() != null) {
                bar.<StudentDto>addObjectFilter("enrollment.filter.student", "common.filter.all",
                        s -> s.getFirstName() + " " + s.getLastName(),
                        v -> {
                            currentStudentCode = v != null ? v.getCode() : null;
                            resetPaginationAndLoad();
                        }).setItems(studentsResp.getBody());
            }
        } catch (Exception e) {
            log.error("Error loading filter data for FilterBar", e);
        }

        return bar;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        createButton.setEnabled(!show);
    }

    private void openCreateDialog() {
        new CreateEnrollmentDialog(this, enrollmentService, studentService,
                this::resetPaginationAndLoad).open();
    }

    /* ==================================================================
     * Actions
     * ================================================================== */

    public void deleteEnrollment(EnrollmentDto dto) {
        new DeleteEnrollmentDialog(this, enrollmentService, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(EnrollmentDto dto) {
        new EnrollmentDetailsViewDialog(dto).open();
    }

    public void openUpdateDialog(EnrollmentDto dto) {
        new UpdateEnrollmentDialog(this, enrollmentService, studentService,
                dto, this::resetPaginationAndLoad).open();
    }

    public void openChangeStatusDialog(EnrollmentDto dto) {
        new ChangeEnrollmentStatusDialog(this, enrollmentService, dto, this::resetPaginationAndLoad).open();
    }

    public void openAssignClassDialog(EnrollmentDto dto) {
        new AssignClassDialog(this, enrollmentService, schoolClassServiceApi, dto, this::resetPaginationAndLoad).open();
    }

    public void openAddPaymentDialog(EnrollmentDto dto) {
        new AddPaymentDialog(this, enrollmentService, dto, this::resetPaginationAndLoad).open();
    }
}