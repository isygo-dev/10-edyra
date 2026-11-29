package eu.isygoit.ui.edyra.studio.views.strategy.compliance.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.common.StudioCardTable;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.IncidentCard;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.dialog.CreateIncidentDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.dialog.UpdateIncidentDialog;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class IncidentPanel extends VerticalLayout {

    private final IncidentServiceApi service;
    private final AnnexServiceApi annexService;
    private final Runnable onUpdateStats;

    private final Div cardsContainer = new Div();
    private final StudioCardTable<IncidentDto> table = new StudioCardTable<>(cardsContainer, IncidentPanel.class.getName());
    private final TextField searchField = new TextField();
    private final Button addButton = new Button(I18n.t("incident.add.button"), VaadinIcon.PLUS_CIRCLE.create());
    private final ProgressBar loadingBar = new ProgressBar();

    // Kept as fields because their item lists are derived from the fetched
    // incidents on every refresh.
    private ComboBox<String> reportedByFilter;
    private ComboBox<String> assignedToFilter;

    // ─── Filter state — assigned by the FilterBar listeners ─────────
    private IEnumIncidentSeverity.Types selectedSeverity;
    private IEnumIncidentStatus.Types selectedStatus;
    private String selectedReportedBy;
    private String selectedAssignedTo;

    private List<IncidentDto> allItems = new ArrayList<>();
    private List<IncidentDto> currentItems = new ArrayList<>();

    public IncidentPanel(IncidentServiceApi service,
                         AnnexServiceApi annexService,
                         Runnable onUpdateStats) {
        this.service = service;
        this.annexService = annexService;
        this.onUpdateStats = onUpdateStats;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");

        table.configure(this::configureTable, this::renderCards);
        add(buildToolbar());
        add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);
        add(table.grid());

        refresh();
    }

    // ==================================================================
    // Toolbar
    // ==================================================================

    private static boolean contains(String value, String lowerNeedle) {
        return value != null && value.toLowerCase().contains(lowerNeedle);
    }

    // ==================================================================
    // Filter bar — severity, status (enums); reportedBy, assignedTo (dynamic)
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("search-field");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("incident.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterItems());

        addButton.addClassName("toolbar-add-btn");
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, toolbarActions());
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ==================================================================
    // Load / Filter / Render
    // ==================================================================

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        // Client-side filtering: onRefresh re-applies the filter predicates,
        // it does NOT re-fetch.
        bar.setOnRefresh(this::filterItems);

        bar.<IEnumIncidentSeverity.Types>addEnumFilter("incident.filter.severity",
                IEnumIncidentSeverity.Types.values(),
                s -> I18n.t("incident.severity." + s.name()),
                v -> {
                    selectedSeverity = v;
                    filterItems();
                });

        bar.<IEnumIncidentStatus.Types>addEnumFilter("incident.filter.status",
                IEnumIncidentStatus.Types.values(),
                s -> I18n.t("incident.status." + s.name()),
                v -> {
                    selectedStatus = v;
                    filterItems();
                });

        reportedByFilter = bar.<String>addObjectFilter(
                "incident.filter.reportedBy", "incident.filter.reportedBy.all",
                s -> s,
                v -> {
                    selectedReportedBy = v;
                    filterItems();
                });

        assignedToFilter = bar.<String>addObjectFilter(
                "incident.filter.assignedTo", "incident.filter.assignedTo.all",
                s -> s,
                v -> {
                    selectedAssignedTo = v;
                    filterItems();
                });

        return bar;
    }

    public void refresh() {
        showLoading(true);
        try {
            allItems = service.findAllListFull().getBody();
            updateDynamicOptions();
            filterItems();
            if (onUpdateStats != null) onUpdateStats.run();
        } finally {
            showLoading(false);
        }
    }

    public void openBriefIncident(String value) {
        try {
            long id = Long.parseLong(value);
            var response = service.findById(id);
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Incident was not found");
            }
            new UpdateIncidentDialog(service, annexService, response.getBody(), this::refresh).open();
        } catch (Exception exception) {
            log.error("Cannot open daily-brief incident {}", value, exception);
            Notification.show(I18n.t("incident.dialog.update.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    /**
     * Rebuilds the two dynamic filters from the current incidents and drops
     * any selection that no longer exists. {@code combo.clear()} fires the
     * value-change listener, which nulls the matching field, so the two
     * selected* fields stay consistent without touching them here.
     */
    private void updateDynamicOptions() {
        updateOptions(reportedByFilter,
                allItems.stream().map(IncidentDto::getReportedBy).collect(Collectors.toList()),
                selectedReportedBy);
        updateOptions(assignedToFilter,
                allItems.stream().map(IncidentDto::getAssignedTo).collect(Collectors.toList()),
                selectedAssignedTo);
    }

    private void updateOptions(ComboBox<String> combo, List<String> rawValues, String previous) {
        if (combo == null) return;
        List<String> options = rawValues.stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        combo.setItems(options);
        if (previous == null || !options.contains(previous)) {
            combo.clear(); // fires listener → nulls the corresponding field
        }
    }

    private void filterItems() {
        String search = searchField.getValue();
        String lower = (search == null || search.isEmpty()) ? null : search.toLowerCase();

        currentItems = allItems.stream()
                .filter(i -> selectedSeverity == null
                        || i.getSeverity() == selectedSeverity)
                .filter(i -> selectedStatus == null
                        || i.getStatus() == selectedStatus)
                .filter(i -> selectedReportedBy == null
                        || selectedReportedBy.equals(i.getReportedBy()))
                .filter(i -> selectedAssignedTo == null
                        || selectedAssignedTo.equals(i.getAssignedTo()))
                .filter(i -> lower == null
                        || contains(i.getTitle(), lower)
                        || contains(i.getCode(), lower)
                        || contains(i.getDescription(), lower))
                .collect(Collectors.toList());

        renderCards();
    }

    private void renderCards() {
        table.render(currentItems, this::newCard, buildEmptyState());
    }

    private Component newCard(IncidentDto dto) {
        return new IncidentCard(this, service, annexService, dto, this::refresh);
    }

    private Component toolbarActions() {
        HorizontalLayout actions = new HorizontalLayout(table.modeSwitch(), addButton);
        actions.setSpacing(true);
        actions.setPadding(false);
        actions.setAlignItems(Alignment.END);
        return actions;
    }

    /**
     * Table mode: the same items as the cards; the row actions are the card's own.
     */
    private boolean configureTable(com.vaadin.flow.component.grid.Grid<IncidentDto> grid) {
        grid.addColumn(IncidentDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true).setSortable(true);
        grid.addColumn(IncidentDto::getTitle).setHeader(I18n.t("grid.col.title")).setAutoWidth(true).setFlexGrow(1)
                .setSortable(true);
        grid.addColumn(IncidentDto::getIssuer).setHeader(I18n.t("incident.field.issuer")).setAutoWidth(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.severity"), IncidentDto::getSeverity, "incident.severity");
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"), IncidentDto::getStatus, "incident.status");
        grid.addColumn(i -> StudioGridColumns.dateTime(i.getReportedDate())).setHeader(I18n.t("grid.col.reported"))
                .setAutoWidth(true);
        grid.addColumn(IncidentDto::getAssignedTo).setHeader(I18n.t("grid.col.assigned")).setAutoWidth(true);
        table.cardActionsColumn(this::newCard);
        return true;
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.WARNING.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("incident.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("incident.empty.description"));
        description.addClassName("panel__empty__description");

        empty.add(iconWrap, title, description);
        return empty;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setClassName("is-loading", show);
        addButton.setEnabled(!show);
    }

    private void openCreateDialog() {
        new CreateIncidentDialog(service, annexService, this::refresh).open();
    }
}