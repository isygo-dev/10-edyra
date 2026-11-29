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
import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.filters.StatusFilter;
import eu.isygoit.ui.edyra.studio.views.common.StudioCardTable;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.retentionpolicy.RetentionPolicyCard;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.retentionpolicy.dialog.CreateRetentionPolicyDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class RetentionPolicyPanel extends VerticalLayout {

    private final RetentionPolicyServiceApi service;
    private final Runnable onUpdateStats;

    private final Div cardsContainer = new Div();
    private final StudioCardTable<RetentionPolicyDto> table = new StudioCardTable<>(cardsContainer, RetentionPolicyPanel.class.getName());
    private final TextField searchField = new TextField();
    private final Button addButton = new Button(I18n.t("retention.add.button"), VaadinIcon.PLUS_CIRCLE.create());
    private final ProgressBar loadingBar = new ProgressBar();

    // Kept as a field because its item list is derived from the fetched
    // retention policies on every refresh.
    private ComboBox<String> dataCategoryFilter;

    // ─── Filter state — assigned by the FilterBar listeners ─────────
    private String selectedDataCategory;
    private StatusFilter selectedStatus = StatusFilter.ALL;

    private List<RetentionPolicyDto> allItems = new ArrayList<>();
    private List<RetentionPolicyDto> currentItems = new ArrayList<>();

    public RetentionPolicyPanel(RetentionPolicyServiceApi service, Runnable onUpdateStats) {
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
    // Filter bar — dataCategory (dynamic), active (StatusFilter)
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("search-field");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("retention.search.placeholder"));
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

        // dataCategory is a free-form String on the DTO, so options are
        // derived from the fetched items — same pattern as StaffView's
        // department filter.
        dataCategoryFilter = bar.<String>addObjectFilter(
                "retention.filter.dataCategory", "retention.filter.dataCategory.all",
                s -> s,
                v -> {
                    selectedDataCategory = v;
                    filterItems();
                });

        // active is a real Boolean on the DTO, so the two-state StatusFilter
        // is the correct fit — no enum to expose.
        bar.addStatusFilter("retention.filter.status", v -> selectedStatus = v);

        return bar;
    }

    public void refresh() {
        showLoading(true);
        try {
            allItems = service.findAllListFull().getBody();
            updateDataCategoryOptions();
            filterItems();
            if (onUpdateStats != null) onUpdateStats.run();
        } finally {
            showLoading(false);
        }
    }

    /**
     * Rebuilds the dataCategory filter's item list from the current items
     * and drops the selection if it's gone. {@code combo.clear()} fires the
     * value-change listener, which nulls {@code selectedDataCategory}, so
     * the field stays consistent without touching it here.
     */
    private void updateDataCategoryOptions() {
        String previous = selectedDataCategory;
        List<String> options = allItems.stream()
                .map(RetentionPolicyDto::getDataCategory)
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        dataCategoryFilter.setItems(options);
        if (previous == null || !options.contains(previous)) {
            dataCategoryFilter.clear(); // fires listener → nulls the field
        }
    }

    private void filterItems() {
        String search = searchField.getValue();
        String lower = (search == null || search.isEmpty()) ? null : search.toLowerCase();

        currentItems = allItems.stream()
                .filter(i -> selectedDataCategory == null
                        || selectedDataCategory.equals(i.getDataCategory()))
                .filter(i -> {
                    if (selectedStatus == null || selectedStatus == StatusFilter.ALL) return true;
                    boolean wantActive = selectedStatus == StatusFilter.ACTIVE;
                    return IEnumEnabledBinaryStatus.Types.ENABLED.equals(i.getStatus()) == wantActive;
                })
                .filter(i -> lower == null
                        || contains(i.getName(), lower)
                        || contains(i.getCode(), lower))
                .collect(Collectors.toList());

        renderCards();
    }

    private void renderCards() {
        table.render(currentItems, this::newCard, buildEmptyState());
    }

    private Component newCard(RetentionPolicyDto dto) {
        return new RetentionPolicyCard(this, service, dto, this::refresh);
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
    private boolean configureTable(com.vaadin.flow.component.grid.Grid<RetentionPolicyDto> grid) {
        grid.addColumn(RetentionPolicyDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(RetentionPolicyDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true)
                .setFlexGrow(1).setSortable(true);
        grid.addColumn(RetentionPolicyDto::getDataCategory).setHeader(I18n.t("grid.col.data.category"))
                .setAutoWidth(true);
        grid.addColumn(RetentionPolicyDto::getRetentionYears).setHeader(I18n.t("grid.col.retention.years"))
                .setAutoWidth(true);
        StudioGridColumns.activeColumn(grid, I18n.t("grid.col.status"),
                p -> p.getStatus() == eu.isygoit.enums.IEnumEnabledBinaryStatus.Types.ENABLED);
        table.cardActionsColumn(this::newCard);
        return true;
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.CALENDAR_CLOCK.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("retention.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("retention.empty.description"));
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
        new CreateRetentionPolicyDialog(service, this::refresh).open();
    }
}