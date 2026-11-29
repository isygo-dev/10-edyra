package eu.isygoit.ui.edyra.studio.views.strategy.compliance.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.enums.IEnumComplianceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.common.StudioCardTable;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.compliance.ComplianceCard;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.compliance.dialog.CreateComplianceDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ComplianceListPanel extends VerticalLayout {

    private final ComplianceServiceApi service;
    private final Runnable onUpdateStats;

    private final Div cardsContainer = new Div();
    private final StudioCardTable<ComplianceDto> table = new StudioCardTable<>(cardsContainer, ComplianceListPanel.class.getName());
    private final TextField searchField = new TextField();
    private final Button addButton = new Button(I18n.t("compliance.add.button"), VaadinIcon.PLUS_CIRCLE.create());
    private final ProgressBar loadingBar = new ProgressBar();

    // Kept as a field because the responsible list is populated from the
    // fetched items, not from a fixed enum.
    private ComboBox<String> responsibleFilter;

    // Filter state — assigned by the FilterBar listeners.
    private String selectedName;
    private IEnumComplianceStatus.Types selectedStatus;
    private String selectedResponsible;

    private List<ComplianceDto> allItems = new ArrayList<>();
    private List<ComplianceDto> currentItems = new ArrayList<>();

    public ComplianceListPanel(ComplianceServiceApi service, Runnable onUpdateStats) {
        this.service = service;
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
    // Filter bar — name (dynamic), status (enum), responsible (dynamic)
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("search-field");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("compliance.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterItems());

        addButton.addClassName("toolbar-add-btn");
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

        // Name — dynamic list, derived from the fetched items.
        ComboBox<String> nameFilter = bar.<String>addObjectFilter(
                "compliance.filter.name", "compliance.filter.name.all",
                s -> s,
                v -> {
                    selectedName = v;
                    filterItems();
                });

        // Status — enum-backed, one entry per IEnumComplianceStatus.Types.
        bar.<IEnumComplianceStatus.Types>addEnumFilter("compliance.filter.status",
                IEnumComplianceStatus.Types.values(),
                s -> I18n.t("compliance.status." + s.name()),
                v -> {
                    selectedStatus = v;
                    filterItems();
                });

        // Responsible — dynamic list, same pattern as name.
        responsibleFilter = bar.<String>addObjectFilter(
                "compliance.filter.responsible", "compliance.filter.responsible.all",
                s -> s,
                v -> {
                    selectedResponsible = v;
                    filterItems();
                });

        return bar;
    }

    public void refresh() {
        showLoading(true);
        try {
            allItems = service.findAllListFull().getBody();
            updateResponsibleOptions();
            filterItems();
            if (onUpdateStats != null) onUpdateStats.run();
        } finally {
            showLoading(false);
        }
    }

    /**
     * Rebuilds the responsible filter's item list from the current items and
     * drops the selection if it's gone. {@code combo.clear()} fires the
     * value-change listener, which nulls {@code selectedResponsible} — so
     * the field stays consistent without touching it here.
     */
    private void updateResponsibleOptions() {
        String previous = selectedResponsible;
        List<String> options = allItems.stream()
                .map(ComplianceDto::getResponsible)
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        responsibleFilter.setItems(options);
        if (previous == null || !options.contains(previous)) {
            responsibleFilter.clear(); // fires listener → nulls the field
        }
    }

    private void filterItems() {
        String search = searchField.getValue();
        String lower = (search == null || search.isEmpty()) ? null : search.toLowerCase();

        currentItems = allItems.stream()
                .filter(item -> selectedName == null
                        || selectedName.equals(item.getName()))
                .filter(item -> selectedStatus == null
                        || item.getStatus() == selectedStatus)
                .filter(item -> selectedResponsible == null
                        || selectedResponsible.equals(item.getResponsible()))
                .filter(item -> lower == null
                        || contains(item.getName(), lower)
                        || contains(item.getCode(), lower))
                .collect(Collectors.toList());

        renderCards();
    }

    private void renderCards() {
        table.render(currentItems, this::newCard, buildEmptyState());
    }

    private Component newCard(ComplianceDto dto) {
        return new ComplianceCard(this, service, dto, this::refresh);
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
    private boolean configureTable(com.vaadin.flow.component.grid.Grid<ComplianceDto> grid) {
        grid.addColumn(ComplianceDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true).setSortable(true);
        grid.addColumn(ComplianceDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true).setFlexGrow(1)
                .setSortable(true);
        grid.addColumn(ComplianceDto::getResponsible).setHeader(I18n.t("grid.col.responsible")).setAutoWidth(true);
        grid.addColumn(c -> StudioGridColumns.date(c.getAssessmentDate())).setHeader(I18n.t("grid.col.assessed"))
                .setAutoWidth(true);
        grid.addColumn(c -> StudioGridColumns.date(c.getNextAssessmentDate())).setHeader(I18n.t("grid.col.next"))
                .setAutoWidth(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"), ComplianceDto::getStatus, "compliance.status");
        table.cardActionsColumn(this::newCard);
        return true;
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.SHIELD.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("compliance.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("compliance.empty.description"));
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
        new CreateComplianceDialog(service, this::refresh).open();
    }
}