package eu.isygoit.ui.edyra.pilot.views.analysis.projects;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.MilestoneServiceApi;
import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.dto.data.ProjectMinDto;
import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog.CreateProjectDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog.DeleteProjectDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog.ProjectDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog.UpdateProjectDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Projets (pagination côté serveur).
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/projects", layout = EdyraPilotMainLayout.class)
@PermitAll
public class ProjectView extends AbstractPaginatedView<ProjectMinDto> implements AfterNavigationObserver {

    private final ProjectServiceApi service;
    private final MilestoneServiceApi milestoneService;

    // ─── Stats ─────────────────────────────────────────────────────
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();
    private final Button refreshButton = new Button(VaadinIcon.REFRESH.create());
    // ─── Filter state (page‑local) ─────────────────────────────────
    private IEnumProjectStatus.Types currentStatus;
    private String currentResponsible;
    private LocalDate currentFrom;
    private LocalDate currentTo;
    // ─── Filter handle owned by the FilterBar ──────────────────────
    private ComboBox<String> responsibleFilter;

    @Autowired
    public ProjectView(ProjectServiceApi service, MilestoneServiceApi milestoneService) {
        this.service = service;
        this.milestoneService = milestoneService;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<ProjectMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(ProjectMinDto item) {
        return new ProjectCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<ProjectMinDto> grid) {
        grid.addColumn(ProjectMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(ProjectMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true).setFlexGrow(1)
                .setSortable(true);
        grid.addColumn(ProjectMinDto::getResponsible).setHeader(I18n.t("grid.col.responsible")).setAutoWidth(true);
        grid.addColumn(p -> PilotGridColumns.date(p.getStartDate())).setHeader(I18n.t("grid.col.start"))
                .setAutoWidth(true);
        grid.addColumn(p -> PilotGridColumns.date(p.getEndDate())).setHeader(I18n.t("grid.col.end"))
                .setAutoWidth(true);
        grid.addColumn(p -> p.getProgress() == null ? "-" : p.getProgress() + " %")
                .setHeader(I18n.t("grid.col.progress")).setAutoWidth(true);
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.status"), ProjectMinDto::getStatus, "project.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(ProjectMinDto p, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return (p.getName() != null && p.getName().toLowerCase().contains(lower))
                || (p.getCode() != null && p.getCode().toLowerCase().contains(lower));
    }

    @Override
    protected boolean matchesAdditionalFilters(ProjectMinDto p) {
        if (currentStatus != null && p.getStatus() != currentStatus) return false;
        if (currentResponsible != null && !currentResponsible.equals(p.getResponsible())) return false;
        if (currentFrom != null && p.getStartDate() != null
                && p.getStartDate().isBefore(currentFrom)) return false;
        if (currentTo != null && p.getEndDate() != null
                && p.getEndDate().isAfter(currentTo)) return false;
        return true;
    }

    @Override
    protected void openCreateDialog() {
        new CreateProjectDialog(this, service, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"project-view"};
    }

    @Override
    protected Component buildPreToolbarContent() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
        return statsContainer;
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.<IEnumProjectStatus.Types>addEnumFilter("project.filter.status",
                IEnumProjectStatus.Types.values(),
                s -> I18n.t("project.status." + s.name()),
                v -> {
                    currentStatus = v;
                    applyLocalFilter();
                });

        responsibleFilter = bar.<String>addObjectFilter(
                "project.filter.responsible", "common.filter.all",
                s -> s,
                v -> {
                    currentResponsible = v;
                    applyLocalFilter();
                });

        return bar;
    }

    @Override
    protected List<Component> buildToolbarActions() {
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshButton.setTooltipText(I18n.t("project.view.refresh.tooltip"));
        refreshButton.addClickListener(e -> refresh());
        return List.of(refreshButton);
    }

    @Override
    protected void onPageLoaded() {
        refreshFilterItems();
        updateStats();
    }

    // ══════════════════════════════════════════════════════════════
    //  Stats — page‑level. Replace with a real /stats endpoint if needed.
    // ══════════════════════════════════════════════════════════════

    private void updateStats() {
        statsRow.removeAll();

        long total = currentItems.size();
        double totalBudget = currentItems.stream()
                .map(ProjectMinDto::getBudget)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();
        double avgProgress = currentItems.stream()
                .map(ProjectMinDto::getProgress)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average().orElse(0);
        long completed = currentItems.stream()
                .filter(p -> p.getStatus() == IEnumProjectStatus.Types.COMPLETED).count();
        long inProgress = currentItems.stream()
                .filter(p -> p.getStatus() == IEnumProjectStatus.Types.IN_PROGRESS).count();

        statsRow.add(createStatCard(I18n.t("project.stats.total"),
                String.valueOf(total), VaadinIcon.FOLDER, "primary"));
        statsRow.add(createStatCard(I18n.t("project.stats.budget"),
                String.format("%.0f €", totalBudget), VaadinIcon.MONEY, "contrast"));
        statsRow.add(createStatCard(I18n.t("project.stats.avgProgress"),
                String.format("%.0f%%", avgProgress), VaadinIcon.CHART_LINE, "success"));
        statsRow.add(createStatCard(I18n.t("project.stats.completed"),
                String.valueOf(completed), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("project.stats.inProgress"),
                String.valueOf(inProgress), VaadinIcon.SPINNER, "warning"));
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
        layout.setAlignItems(FlexComponent.Alignment.START);
        card.add(layout);
        return card;
    }

    /**
     * Responsible dropdown is derived from the current page — replace with a
     * dedicated endpoint if a full distinct list is required.
     */
    private void refreshFilterItems() {
        if (responsibleFilter == null) return;
        Set<String> responsibles = currentItems.stream()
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

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "project.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "project.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "project.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "project.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "project.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "project.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.FOLDER;
    }

    @Override
    protected String getLoadErrorKey() {
        return "project.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("project.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteProject(ProjectMinDto dto) {
        new DeleteProjectDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(ProjectMinDto dto) {
        new ProjectDetailsDialog(fetchFull(dto)).open();
    }

    public void updateProject(ProjectMinDto dto) {
        new UpdateProjectDialog(this, service, fetchFull(dto), this::refresh).open();
    }

    /**
     * Back‑compat alias used by {@link ProjectCard}.
     */
    public void openUpdateDialog(ProjectMinDto dto) {
        updateProject(dto);
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("briefId")
                .ifPresent(value -> openBriefMilestone(value));
    }

    private void openBriefMilestone(String value) {
        try {
            long id = Long.parseLong(value);
            var milestoneResponse = milestoneService.findById(id);
            if (milestoneResponse == null || milestoneResponse.getBody() == null) {
                throw new IllegalStateException("Milestone was not found");
            }
            String projectCode = milestoneResponse.getBody().getProject();
            var projectsResponse = service.findAllList();
            if (projectsResponse == null || projectsResponse.getBody() == null) {
                throw new IllegalStateException("Projects could not be loaded");
            }
            ProjectMinDto project = projectsResponse.getBody().stream()
                    .filter(item -> projectCode != null && projectCode.equals(item.getCode()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Milestone project was not found"));
            updateProject(project);
        } catch (Exception exception) {
            log.error("Cannot open daily-brief milestone {}", value, exception);
            Notification.show(I18n.t("project.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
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
}