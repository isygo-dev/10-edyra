package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.panels;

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
import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.pilot.views.strategic.compliance.riskassessment.RiskAssessmentCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.compliance.riskassessment.dialog.CreateRiskAssessmentDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class RiskAssessmentPanel extends VerticalLayout {

    private final RiskAssessmentServiceApi service;
    private final Runnable onUpdateStats;

    private final Div cardsContainer = new Div();
    private final TextField searchField = new TextField();
    private final Button addButton = new Button(I18n.t("risk.add.button"), VaadinIcon.PLUS_CIRCLE.create());
    private final ProgressBar loadingBar = new ProgressBar();

    // Kept as fields because their item lists are derived from the fetched
    // risk assessments on every refresh.
    private ComboBox<String> categoryFilter;
    private ComboBox<String> responsibleFilter;

    // ─── Filter state — assigned by the FilterBar listeners ─────────
    private IEnumRiskLevel.Types selectedRiskLevel;
    private String selectedCategory;
    private String selectedResponsible;
    private IEnumRiskAssessmentStatus.Types selectedStatus;

    private List<RiskAssessmentDto> allItems = new ArrayList<>();
    private List<RiskAssessmentDto> currentItems = new ArrayList<>();

    public RiskAssessmentPanel(RiskAssessmentServiceApi service, Runnable onUpdateStats) {
        this.service = service;
        this.onUpdateStats = onUpdateStats;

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

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        refresh();
    }

    // ==================================================================
    // Toolbar
    // ==================================================================

    private static boolean contains(String value, String lowerNeedle) {
        return value != null && value.toLowerCase().contains(lowerNeedle);
    }

    // ==================================================================
    // Filter bar — riskLevel, status (enums); category, responsible (dynamic)
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("risk.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterItems());

        addButton.addClassName("toolbar-add-btn");
        addButton.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, addButton);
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

        bar.<IEnumRiskLevel.Types>addEnumFilter("risk.filter.riskLevel",
                IEnumRiskLevel.Types.values(),
                s -> I18n.t("risk.level." + s.name()),
                v -> {
                    selectedRiskLevel = v;
                    filterItems();
                });

        bar.<IEnumRiskAssessmentStatus.Types>addEnumFilter("risk.filter.status",
                IEnumRiskAssessmentStatus.Types.values(),
                s -> I18n.t("risk.status." + s.name()),
                v -> {
                    selectedStatus = v;
                    filterItems();
                });

        // category is a free-form String on the DTO, so its options come
        // from the fetched items — same pattern as StaffView.departmentFilter.
        categoryFilter = bar.<String>addObjectFilter(
                "risk.filter.category", "risk.filter.category.all",
                s -> s,
                v -> {
                    selectedCategory = v;
                    filterItems();
                });

        responsibleFilter = bar.<String>addObjectFilter(
                "risk.filter.responsible", "risk.filter.responsible.all",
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
            updateDynamicOptions();
            filterItems();
            if (onUpdateStats != null) onUpdateStats.run();
        } finally {
            showLoading(false);
        }
    }

    /**
     * Rebuilds the two dynamic filters from the current items and drops any
     * selection that no longer exists. {@code combo.clear()} fires the
     * value-change listener, which nulls the matching field, so the two
     * selected* fields stay consistent without touching them here.
     */
    private void updateDynamicOptions() {
        updateOptions(categoryFilter,
                allItems.stream().map(RiskAssessmentDto::getCategory).collect(Collectors.toList()),
                selectedCategory);
        updateOptions(responsibleFilter,
                allItems.stream().map(RiskAssessmentDto::getResponsible).collect(Collectors.toList()),
                selectedResponsible);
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
                .filter(i -> selectedRiskLevel == null
                        || i.getRiskLevel() == selectedRiskLevel)
                .filter(i -> selectedCategory == null
                        || selectedCategory.equals(i.getCategory()))
                .filter(i -> selectedResponsible == null
                        || selectedResponsible.equals(i.getResponsible()))
                .filter(i -> selectedStatus == null
                        || i.getStatus() == selectedStatus)
                .filter(i -> lower == null
                        || contains(i.getName(), lower)
                        || contains(i.getDescription(), lower))
                .collect(Collectors.toList());

        renderCards();
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentItems.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (RiskAssessmentDto dto : currentItems) {
            cardsContainer.add(new RiskAssessmentCard(this, service, dto, this::refresh));
        }
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.EXCLAMATION_CIRCLE.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("risk.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("risk.empty.description"));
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
        new CreateRiskAssessmentDialog(service, this::refresh).open();
    }
}