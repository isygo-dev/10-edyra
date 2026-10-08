package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.api.AuditLogServiceApi;
import eu.isygoit.dto.data.AuditLogDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import eu.isygoit.ui.common.filters.FilterBar;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Panel displaying audit logs in a grid, with a filter bar for the
 * three commonly-filtered dimensions: user, action, and target.
 * <p>
 * Filter options are derived from the fetched logs (distinct, non-blank,
 * sorted) and refreshed on every reload, exactly like the dynamic filters
 * in {@code BudgetView} / {@code StaffView}. Filtering itself is entirely
 * client-side: {@code FilterBar.onRefresh} points at {@link #applyFilters()},
 * not {@link #refresh()}, so a combo change never triggers a round-trip.
 */
public class AuditLogPanel extends VerticalLayout {

    private final AuditLogServiceApi service;
    private final Grid<AuditLogDto> grid = new Grid<>();
    private final TextField searchField = new TextField();
    private final ProgressBar loadingBar = new ProgressBar();

    // Kept as fields because the item lists are populated from the fetched
    // logs on every refresh.
    private ComboBox<String> userNameFilter;
    private ComboBox<String> actionFilter;
    private ComboBox<String> targetFilter;

    // Filter state — assigned by the FilterBar listeners. Read back in
    // applyFilters() so a programmatic clear() (from FilterBar.clearAll)
    // nulls the corresponding field via the same listener path.
    private String selectedUserName;
    private String selectedAction;
    private String selectedTarget;

    private List<AuditLogDto> allItems = new ArrayList<>();

    public AuditLogPanel(AuditLogServiceApi service) {
        this.service = service;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");

        add(buildToolbar());
        add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        add(loadingBar);

        grid.setWidthFull();
        grid.setHeight("500px");
        grid.addClassName("admin-grid");
        grid.addColumn(AuditLogDto::getTimestamp)
                .setHeader(I18n.t("audit.field.timestamp"))
                .setWidth("180px")
                .setSortable(true);
        grid.addColumn(AuditLogDto::getUserName)
                .setHeader(I18n.t("audit.field.user"))
                .setWidth("150px");
        grid.addColumn(AuditLogDto::getAction)
                .setHeader(I18n.t("audit.field.action"))
                .setWidth("180px");
        grid.addColumn(AuditLogDto::getTarget)
                .setHeader(I18n.t("audit.field.target"))
                .setFlexGrow(1);
        grid.addComponentColumn(log -> log.getResult() != null
                        ? PilotEnumTag.of(log.getResult(), "audit.result")
                        : PilotEnumTag.ofLabel("-", "UNKNOWN"))
                .setHeader(I18n.t("audit.field.result"))
                .setWidth("100px");
        grid.addColumn(AuditLogDto::getDetails)
                .setHeader(I18n.t("audit.field.details"))
                .setFlexGrow(1);

        add(grid);

        refresh();
    }

    // ==================================================================
    // Toolbar
    // ==================================================================

    private static boolean contains(String value, String lowerNeedle) {
        return value != null && value.toLowerCase().contains(lowerNeedle);
    }

    // ==================================================================
    // Filter bar — three object filters populated from the fetched logs
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("audit.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> applyFilters());

        HorizontalLayout toolbar = new HorizontalLayout(searchField);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(Alignment.END);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ==================================================================
    // Load / Filter / Render
    // ==================================================================

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        // Client-side filtering: onRefresh re-applies the predicates, it
        // does NOT re-fetch. refresh() (full reload) only runs from the
        // constructor and from ComplianceView on tab select.
        bar.setOnRefresh(this::applyFilters);

        userNameFilter = bar.<String>addObjectFilter(
                "audit.filter.user", "audit.filter.user.all",
                s -> s,
                v -> {
                    selectedUserName = v;
                    applyFilters();
                });

        actionFilter = bar.<String>addObjectFilter(
                "audit.filter.action", "audit.filter.action.all",
                s -> s,
                v -> {
                    selectedAction = v;
                    applyFilters();
                });

        targetFilter = bar.<String>addObjectFilter(
                "audit.filter.target", "audit.filter.target.all",
                s -> s,
                v -> {
                    selectedTarget = v;
                    applyFilters();
                });

        return bar;
    }

    public void refresh() {
        showLoading(true);
        try {
            allItems = service.findAllListFull().getBody();
            updateFilterOptions();
            applyFilters();
        } finally {
            showLoading(false);
        }
    }

    /**
     * Rebuilds each filter's item list from the current logs and drops any
     * selection that no longer exists. {@code combo.clear()} fires the
     * value-change listener, which nulls the corresponding field — so the
     * three selected* fields stay consistent without touching them here.
     */
    private void updateFilterOptions() {
        updateOptions(userNameFilter,
                allItems.stream().map(AuditLogDto::getUserName),
                selectedUserName);
        updateOptions(actionFilter,
                allItems.stream().map(AuditLogDto::getAction),
                selectedAction);
        updateOptions(targetFilter,
                allItems.stream().map(AuditLogDto::getTarget),
                selectedTarget);
    }

    private void updateOptions(ComboBox<String> combo, Stream<String> values, String previous) {
        if (combo == null) return;
        List<String> options = values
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

    private void applyFilters() {
        String search = searchField.getValue();
        String lower = (search == null || search.isEmpty()) ? null : search.toLowerCase();

        List<AuditLogDto> filtered = allItems.stream()
                .filter(log -> selectedUserName == null
                        || selectedUserName.equals(log.getUserName()))
                .filter(log -> selectedAction == null
                        || selectedAction.equals(log.getAction()))
                .filter(log -> selectedTarget == null
                        || selectedTarget.equals(log.getTarget()))
                .filter(log -> lower == null
                        || contains(log.getUserName(), lower)
                        || contains(log.getAction(), lower)
                        || contains(log.getTarget(), lower)
                        || contains(log.getDetails(), lower))
                .collect(Collectors.toList());

        grid.setItems(filtered);
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        // Disable the grid while loading — the audit grid has no
        // .is-loading class to dim it, so disabling is the equivalent
        // signal, and it prevents sorting / clicking mid-fetch.
        grid.setEnabled(!show);
    }
}