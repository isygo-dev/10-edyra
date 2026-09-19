package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass;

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
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.CreateSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.DeleteSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.SchoolClassDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.UpdateSchoolClassDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Stack;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/school-classes", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des classes")
@PermitAll
public class SchoolClassView extends ManagementVerticalView {

    private final SchoolClassServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolYearServiceApi yearService;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("school.class.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final TextField searchField = new TextField();
    private final ComboBox<String> levelFilter = new ComboBox<>();
    private final ComboBox<String> schoolYearFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();
    private final Stack<String> previousTokens = new Stack<>();

    private List<SchoolClassDto> allClasses = new ArrayList<>();
    private List<SchoolClassDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;

    private String currentSearch = "";
    private String currentLevel = null;
    private String currentSchoolYear = null;
    private String currentStatus = null;

    @Autowired
    public SchoolClassView(SchoolClassServiceApi service,
                           SchoolLevelServiceApi levelService,
                           SchoolYearServiceApi yearService) {
        this.service = service;
        this.levelService = levelService;
        this.yearService = yearService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("school.class.view.title"));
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

        // Actions
        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        searchField.setPlaceholder(I18n.t("school.class.view.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue() != null ? e.getValue() : "";
            resetPaginationAndLoad();
        });

        // Level filter — populated from the level service
        levelFilter.setPlaceholder(I18n.t("school.class.view.filter.level"));
        levelFilter.setClearButtonVisible(true);
        levelFilter.addValueChangeListener(e -> {
            currentLevel = e.getValue();
            resetPaginationAndLoad();
        });

        // School-year filter — populated from the year service
        schoolYearFilter.setPlaceholder(I18n.t("school.class.view.filter.school.year"));
        schoolYearFilter.setClearButtonVisible(true);
        schoolYearFilter.addValueChangeListener(e -> {
            currentSchoolYear = e.getValue();
            resetPaginationAndLoad();
        });

        statusFilter.setItems("Tous", "ACTIVE", "ARCHIVED", "GRADUATED");
        statusFilter.setValue("Tous");
        statusFilter.addValueChangeListener(e -> {
            currentStatus = "Tous".equals(e.getValue()) ? null : e.getValue();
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

        // Populate filter choices once, from the level / year services.
        initFilterChoices();

        resetPaginationAndLoad();
    }

    /* ==================================================================
     * Filter choices (level / year) from the shared registries
     * ================================================================== */

    private void initFilterChoices() {
        try {
            List<SchoolLevelDto> levels = levelService.findAllListFull().getBody();
            if (levels == null) levels = Collections.emptyList();
            List<String> levelNames = levels.stream()
                    .map(SchoolLevelDto::getName)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            levelFilter.setItems(levelNames);
        } catch (Exception e) {
            log.warn("Could not load levels for filter: {}", e.getMessage());
        }

        try {
            List<SchoolYearDto> years = yearService.findAllListFull().getBody();
            if (years == null) years = Collections.emptyList();
            List<String> yearNames = years.stream()
                    .map(SchoolYearDto::getName)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            schoolYearFilter.setItems(yearNames);
        } catch (Exception e) {
            log.warn("Could not load years for filter: {}", e.getMessage());
        }
    }

    /* ==================================================================
     * Load / Filter / Paginate
     * ================================================================== */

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
            // IMappedCrudApi.findAllListFull() → ResponseEntity<List<SchoolClassDto>>
            List<SchoolClassDto> body = service.findAllListFull().getBody();
            allClasses = body != null ? body : new ArrayList<>();

            List<SchoolClassDto> filtered = allClasses.stream()
                    .filter(this::matchesFilters)
                    .collect(Collectors.toList());

            totalElements = filtered.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            if (nextToken != null && nextToken.startsWith("next-")) {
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
            currentNextToken = truncated ? "next-" + (currentPage + 1) : null;
            currentToken = nextToken;

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            log.error("Erreur de chargement des classes", e);
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /** Null-safe filter — works on the write-side codes and the DTO's own fields. */
    private boolean matchesFilters(SchoolClassDto c) {
        if (currentLevel != null) {
            String levelName = levelDisplayName(c);
            if (!currentLevel.equals(levelName)) return false;
        }
        if (currentSchoolYear != null) {
            String yearName = yearDisplayName(c);
            if (!currentSchoolYear.equals(yearName)) return false;
        }
        if (currentStatus != null) {
            if (c.getStatus() == null || !currentStatus.equals(c.getStatus().name())) return false;
        }
        if (currentSearch != null && !currentSearch.isEmpty()) {
            String searchLower = currentSearch.toLowerCase();
            return containsIgnoreCase(c.getName(), searchLower)
                    || containsIgnoreCase(levelDisplayName(c), searchLower)
                    || containsIgnoreCase(c.getSection(), searchLower);
        }
        return true;
    }

    private boolean containsIgnoreCase(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    /** Resolved display name of the level — falls back to the business code. */
    static String levelDisplayName(SchoolClassDto c) {
        if (c.getSchoolLevelRef() != null && c.getSchoolLevelRef().getName() != null) {
            return c.getSchoolLevelRef().getName();
        }
        return c.getSchoolLevel() != null ? c.getSchoolLevel() : "-";
    }

    /** Resolved display name of the school year — falls back to the business code. */
    static String yearDisplayName(SchoolClassDto c) {
        if (c.getSchoolYearRef() != null && c.getSchoolYearRef().getName() != null) {
            return c.getSchoolYearRef().getName();
        }
        return c.getSchoolYear() != null ? c.getSchoolYear() : "-";
    }

    private void renderCards() {
        cardsContainer.removeAll();

        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.INSTITUTION.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("school.class.view.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("school.class.view.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (SchoolClassDto dto : currentPageItems) {
            cardsContainer.add(new SchoolClassCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("school.class.view.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("school.class.view.total.count", totalElements));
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
        toolbar.addClassName("school-class-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        searchField.setWidth("200px");
        levelFilter.setWidth("140px");
        schoolYearFilter.setWidth("160px");
        statusFilter.setWidth("140px");

        leftGroup.add(searchField, levelFilter, schoolYearFilter, statusFilter);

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

    /* ==================================================================
     * Actions
     * ================================================================== */

    private void openCreateDialog() {
        new CreateSchoolClassDialog(this, service, levelService, yearService,
                this::resetPaginationAndLoad).open();
    }

    public void deleteClass(SchoolClassDto dto) {
        new DeleteSchoolClassDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    /** Archive = update the class with {@code status = ARCHIVED}. */
    public void archiveClass(SchoolClassDto dto) {
        changeStatusAndReload(dto, IEnumClassStatus.Types.ARCHIVED,
                I18n.t("school.class.archive.success", dto.getName()));
    }

    /** Restore = update the class with {@code status = ACTIVE}. */
    public void restoreClass(SchoolClassDto dto) {
        changeStatusAndReload(dto, IEnumClassStatus.Types.ACTIVE,
                I18n.t("school.class.restore.success", dto.getName()));
    }

    private void changeStatusAndReload(SchoolClassDto dto, IEnumClassStatus.Types newStatus, String successMsg) {
        showLoading(true);
        try {
            dto.setStatus(newStatus);
            var response = service.update(dto.getId(), dto);
            if (!response.getStatusCode().is2xxSuccessful()) {
                Notification.show(I18n.t("school.class.view.load.error",
                                        "HTTP " + response.getStatusCode().value()),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            resetPaginationAndLoad();
            Notification.show(successMsg, 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /** Duplicate = create a new class with a suffixed code and cleared enrolment. */
    public void duplicateClass(SchoolClassDto dto) {
        showLoading(true);
        try {
            SchoolClassDto copy = SchoolClassDto.builder()
                    .code(buildDuplicatedCode(dto.getCode()))
                    .name((dto.getName() != null ? dto.getName() : "") + " (copie)")
                    .section(dto.getSection())
                    .description(dto.getDescription())
                    .maxStudents(dto.getMaxStudents())
                    // write-side business codes
                    .schoolLevel(dto.getSchoolLevel())
                    .schoolYear(dto.getSchoolYear())
                    // reset
                    .status(IEnumClassStatus.Types.ACTIVE)
                    .studentCount(0)
                    .build();

            var response = service.create(copy);
            if (!response.getStatusCode().is2xxSuccessful()) {
                Notification.show(I18n.t("school.class.view.load.error",
                                        "HTTP " + response.getStatusCode().value()),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            resetPaginationAndLoad();
            Notification.show(I18n.t("school.class.duplicate.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private String buildDuplicatedCode(String original) {
        String base = (original != null && !original.isBlank()) ? original : "CLS";
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String candidate = base + "-" + suffix;
        if (candidate.length() > 20) {
            candidate = candidate.substring(candidate.length() - 20);
        }
        return candidate;
    }

    public void openDetailsDialog(SchoolClassDto dto) {
        new SchoolClassDetailsViewDialog(dto).open();
    }

    public void updateClass(SchoolClassDto dto) {
        new UpdateSchoolClassDialog(this, service, levelService, yearService, dto,
                this::resetPaginationAndLoad).open();
    }

    /** Back-compat alias used by {@link SchoolClassCard}. */
    public void openUpdateDialog(SchoolClassDto dto) {
        updateClass(dto);
    }
}