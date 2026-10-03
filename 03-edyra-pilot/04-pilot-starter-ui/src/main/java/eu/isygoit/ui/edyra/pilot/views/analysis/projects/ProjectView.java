package eu.isygoit.ui.edyra.pilot.views.analysis.projects;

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
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.dto.data.ProjectMinDto;
import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog.CreateProjectDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog.DeleteProjectDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog.ProjectDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog.UpdateProjectDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/projects", layout = EdyraPilotMainLayout.class)
@PermitAll
public class ProjectView extends ManagementVerticalView implements HasDynamicTitle {

    private final ProjectServiceApi service;

    private final Div cardsContainer = new Div();
    private final TextField searchField = new TextField();
    private ComboBox<String> responsibleFilter;
    private final Button createButton = new Button(I18n.t("project.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();
    private final Stack<String> previousTokens = new Stack<>();

    // Stats row
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    // Data
    private List<ProjectMinDto> allProjects = new ArrayList<>();
    private List<ProjectMinDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;

    // Filter state — enum-typed status
    private IEnumProjectStatus.Types currentStatus = null;
    private String currentResponsible = null;
    private LocalDate currentFrom = null;
    private LocalDate currentTo = null;

    @Autowired
    public ProjectView(ProjectServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");

        // ─── Header ──────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("project.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("project.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ──────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        buildStatsRow();
        panel.add(statsContainer);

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

    /* ==================================================================
     * Stats — computed client-side, enum-aware
     * ================================================================== */

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
    }

    private void updateStats() {
        statsRow.removeAll();
        long total = allProjects.size();
        double totalBudget = allProjects.stream()
                .map(ProjectMinDto::getBudget)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();
        double avgProgress = allProjects.stream()
                .map(ProjectMinDto::getProgress)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average().orElse(0);
        long completed = allProjects.stream()
                .filter(p -> p.getStatus() == IEnumProjectStatus.Types.COMPLETED)
                .count();
        long inProgress = allProjects.stream()
                .filter(p -> p.getStatus() == IEnumProjectStatus.Types.IN_PROGRESS)
                .count();

        statsRow.add(createStatCard(I18n.t("project.stats.total"), String.valueOf(total), VaadinIcon.FOLDER, "primary"));
        statsRow.add(createStatCard(I18n.t("project.stats.budget"), String.format("%.0f €", totalBudget), VaadinIcon.MONEY, "contrast"));
        statsRow.add(createStatCard(I18n.t("project.stats.avgProgress"), String.format("%.0f%%", avgProgress), VaadinIcon.CHART_LINE, "success"));
        statsRow.add(createStatCard(I18n.t("project.stats.completed"), String.valueOf(completed), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("project.stats.inProgress"), String.valueOf(inProgress), VaadinIcon.SPINNER, "warning"));
    }

    private Div createStatCard(String label, String value, VaadinIcon icon, String theme) {
        Div card = new Div();
        card.addClassName("stat-card");
        if (theme != null) card.addClassName("stat-card-" + theme);

        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");

        Div valueDiv = new Div(value);
        valueDiv.addClassName("stat-card__value");

        Div labelDiv = new Div(label);
        labelDiv.addClassName("stat-card__label");

        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(Alignment.START);
        card.add(layout);
        return card;
    }

    /* ==================================================================
     * Toolbar
     * ================================================================== */

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("project.search.placeholder"));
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

        bar.<IEnumProjectStatus.Types>addEnumFilter("project.filter.status",
                IEnumProjectStatus.Types.values(),
                s -> I18n.t("project.status." + s.name()),
                v -> {
                    currentStatus = v;
                    resetPaginationAndLoad();
                });

        responsibleFilter = bar.<String>addObjectFilter("project.filter.responsible", "common.filter.all",
                s -> s,
                v -> {
                    currentResponsible = v;
                    resetPaginationAndLoad();
                });

        return bar;
    }

    /* ==================================================================
     * Load / Filter / Paginate
     * ================================================================== */

    private void resetPaginationAndLoad() {
        previousTokens.clear();
        currentNextToken = null;
        currentToken = null;
        currentPage = 1;
        loadPage(null);
    }

    private void loadPage(String nextToken) {
        showLoading(true);
        try {
            List<ProjectMinDto> body = service.findAllList().getBody();
            allProjects = body != null ? body : new ArrayList<>();

            refreshFilterItems();

            List<ProjectMinDto> filtered = allProjects.stream()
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
            updateStats();

        } catch (Exception e) {
            log.error("Error loading projects", e);
            Notification.show(I18n.t("project.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /** Enum-aware filter — direct enum comparison. */
    private boolean matchesFilters(ProjectMinDto p) {
        String search = searchField.getValue();
        if (search != null && !search.isBlank()) {
            String lower = search.toLowerCase();
            boolean matches = (p.getName() != null && p.getName().toLowerCase().contains(lower))
                    || (p.getCode() != null && p.getCode().toLowerCase().contains(lower));
            if (!matches) return false;
        }

        if (currentStatus != null && p.getStatus() != currentStatus) return false;
        if (currentResponsible != null && !currentResponsible.equals(p.getResponsible())) return false;
        if (currentFrom != null && p.getStartDate() != null && p.getStartDate().isBefore(currentFrom)) return false;
        if (currentTo != null && p.getEndDate() != null && p.getEndDate().isAfter(currentTo)) return false;
        return true;
    }

    private void refreshFilterItems() {
        // Responsible dropdown is still a free-text field on the DTO — derived from loaded data.
        Set<String> responsibles = allProjects.stream()
                .map(ProjectMinDto::getResponsible)
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toCollection(TreeSet::new));
        String previous = responsibleFilter.getValue();
        responsibleFilter.setItems(responsibles);
        if (previous != null && !responsibles.contains(previous)) {
            responsibleFilter.clear();
        }
    }

    /* ==================================================================
     * Rendering
     * ================================================================== */

    private void renderCards() {
        cardsContainer.removeAll();

        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.FOLDER.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("project.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("project.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (ProjectMinDto dto : currentPageItems) {
            cardsContainer.add(new ProjectCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("project.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("project.total.count", totalElements));
        prevButton.setEnabled(!previousTokens.isEmpty());
        nextButton.setEnabled(truncated && currentNextToken != null);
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
        new CreateProjectDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void deleteProject(ProjectMinDto dto) {
        new DeleteProjectDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(ProjectMinDto dto) {
        new ProjectDetailsDialog(fetchFull(dto)).open();
    }

    public void updateProject(ProjectMinDto dto) {
        new UpdateProjectDialog(this, service, fetchFull(dto), this::resetPaginationAndLoad).open();
    }

    /** Back-compat alias used by {@link ProjectCard}. */
    public void openUpdateDialog(ProjectMinDto dto) {
        updateProject(dto);
    }

    private ProjectDto fetchFull(ProjectMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load project {} details", dto.getId(), e);
        }
        return null;
    }

    @Override
    public String getPageTitle() {
        return I18n.t("project.view.title");
    }
}