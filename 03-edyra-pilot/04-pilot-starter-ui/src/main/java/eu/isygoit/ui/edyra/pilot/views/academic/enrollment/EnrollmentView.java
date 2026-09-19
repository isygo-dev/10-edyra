package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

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
    private final Button createButton = new Button(I18n.t("enrollment.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ComboBox<String> schoolYearFilter = new ComboBox<>();
    private final ComboBox<SchoolClassDto> classFilter = new ComboBox<>();
    private final ComboBox<StudentDto> studentFilter = new ComboBox<>();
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
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("enrollment.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        add(buildToolbar());

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        searchField.setPlaceholder(I18n.t("enrollment.view.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue() != null ? e.getValue() : "";
            resetPaginationAndLoad();
        });

        statusFilter.setItems("Tous", "PROMISE", "PRE_ENROLLED", "CONFIRMED",
                "PARTIALLY_PAID", "PAID", "CANCELLED", "WAITING_LIST", "REJECTED");
        statusFilter.setValue("Tous");
        statusFilter.addValueChangeListener(e -> {
            currentStatus = "Tous".equals(e.getValue()) ? null : e.getValue();
            resetPaginationAndLoad();
        });

        schoolYearFilter.setItems("Toutes", "2024-2025", "2025-2026", "2026-2027");
        schoolYearFilter.setValue("Toutes");
        schoolYearFilter.addValueChangeListener(e -> {
            currentSchoolYear = "Toutes".equals(e.getValue()) ? null : e.getValue();
            resetPaginationAndLoad();
        });

        classFilter.setPlaceholder(I18n.t("enrollment.view.filter.class"));
        // IMappedCrudApi.findAllListFull() → ResponseEntity<List<SchoolClassDto>>
        List<SchoolClassDto> classChoices = schoolClassServiceApi.findAllListFull().getBody();
        classFilter.setItems(classChoices != null ? classChoices : Collections.emptyList());
        classFilter.setItemLabelGenerator(SchoolClassDto::getName);
        classFilter.addValueChangeListener(e -> {
            currentClassCode = e.getValue() != null ? e.getValue().getCode() : null;
            resetPaginationAndLoad();
        });

        List<StudentDto> studentChoices = studentService.findAllListFull().getBody();
        if (studentChoices == null) studentChoices = Collections.emptyList();

        studentFilter.setPlaceholder(I18n.t("enrollment.view.filter.student"));
        studentFilter.setItems(studentChoices);
        studentFilter.setItemLabelGenerator(StudentDto::getFullName);
        studentFilter.addValueChangeListener(e -> {
            currentStudentCode = e.getValue() != null ? e.getValue().getCode() : null;
            resetPaginationAndLoad();
        });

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
        if (currentSearch != null && !currentSearch.isEmpty()) {
            String s = currentSearch.toLowerCase();
            return containsIgnoreCase(e.getStudentName(), s)
                    || containsIgnoreCase(e.getSchoolYear(), s)
                    || containsIgnoreCase(e.getNotes(), s);
        }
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

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("enrollment-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        searchField.setWidth("200px");
        statusFilter.setPlaceholder(I18n.t("enrollment.view.filter.status"));
        statusFilter.setWidth("160px");
        schoolYearFilter.setPlaceholder(I18n.t("enrollment.view.filter.school.year"));
        schoolYearFilter.setWidth("140px");
        classFilter.setWidth("160px");
        studentFilter.setWidth("180px");

        leftGroup.add(searchField, statusFilter, schoolYearFilter, classFilter, studentFilter);

        HorizontalLayout centerGroup = new HorizontalLayout();
        centerGroup.setSpacing(true);
        centerGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        pageSizeSelect.setWidth("120px");
        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        centerGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(refreshButton, createButton);

        toolbar.add(leftGroup, centerGroup, rightGroup);
        return toolbar;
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