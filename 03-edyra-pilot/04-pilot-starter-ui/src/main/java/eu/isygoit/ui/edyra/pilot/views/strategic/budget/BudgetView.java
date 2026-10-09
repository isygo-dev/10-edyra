package eu.isygoit.ui.edyra.pilot.views.strategic.budget;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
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
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.BudgetDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.CreateBudgetDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.DeleteBudgetDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.UpdateBudgetDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Budget.
 *
 * <p>Dépend des trois facades exposées par la couche service :
 * <ul>
 *     <li>{@link BudgetFacadeServiceApi} — CRUD + fichiers sur l'agrégat racine</li>
 *     <li>{@link BudgetLineFacadeServiceApi} — CRUD + fichiers sur les lignes</li>
 *     <li>{@link BudgetAllocationFacadeServiceApi} — CRUD + fichiers sur les allocations</li>
 * </ul>
 * Les lignes et allocations sont adressées via leur propre facade et filtrées
 * par {@code budgetId} — il n'existe pas de méthode « sub-resource » sur la
 * facade Budget, conformément au contrat {@code IMappedCrudApi}.</p>
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/budget", layout = EdyraPilotMainLayout.class)
@PermitAll
public class BudgetView extends ManagementVerticalView implements HasDynamicTitle {

    private final BudgetFacadeServiceApi budgetService;
    private final BudgetLineFacadeServiceApi lineService;
    private final BudgetAllocationFacadeServiceApi allocationService;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createBtn = new Button(I18n.t("budget.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshBtn = new Button(VaadinIcon.REFRESH.create());

    /**
     * Filtre année — Integer, aligné sur BudgetDto.budgetYear.
     */
    private ComboBox<Integer> yearFilter;

    // ─── Filter state ──────────────────────────────────────────────
    private IEnumBudgetCategory.Types selectedCategory;
    private IEnumBudgetStatus.Types selectedStatus;
    private Integer selectedYear;

    // ─── Data ──────────────────────────────────────────────────────
    private List<BudgetMinDto> allBudgets = new ArrayList<>();
    private List<BudgetMinDto> currentBudgets = new ArrayList<>();

    @Autowired
    public BudgetView(BudgetFacadeServiceApi budgetService,
                      BudgetLineFacadeServiceApi lineService,
                      BudgetAllocationFacadeServiceApi allocationService) {
        this.budgetService = budgetService;
        this.lineService = lineService;
        this.allocationService = allocationService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("budget-view");

        // ─── Header — identique à SettingsView ──────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("budget.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("budget.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ────────────────────────────────────────────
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

        loadBudgets();
    }

    // ==================================================================
    // Toolbar
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("budget.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterBudgets());

        refreshBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshBtn.addClassName("toolbar-refresh-btn");
        refreshBtn.addClickListener(e -> loadBudgets());

        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createBtn.addClassName("toolbar-add-btn");
        createBtn.addClickListener(e -> new CreateBudgetDialog(this, budgetService, this::loadBudgets).open());

        HorizontalLayout actions = new HorizontalLayout(refreshBtn, createBtn);
        actions.setSpacing(false);
        actions.setPadding(false);
        actions.setAlignItems(FlexComponent.Alignment.END);
        actions.addClassName("toolbar-actions");

        HorizontalLayout toolbar = new HorizontalLayout(searchField, actions);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ==================================================================
    // Filter bar — FilterBar partagée
    // ==================================================================

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::loadBudgets);

        bar.<IEnumBudgetCategory.Types>addEnumFilter("budget.filter.category",
                IEnumBudgetCategory.Types.values(),
                cat -> I18n.t("budget.category." + cat.name()),
                v -> {
                    selectedCategory = v;
                    filterBudgets();
                });

        bar.<IEnumBudgetStatus.Types>addEnumFilter("budget.filter.status",
                IEnumBudgetStatus.Types.values(),
                status -> I18n.t("budget.status." + status.name()),
                v -> {
                    selectedStatus = v;
                    filterBudgets();
                });

        // Integer filter — label generator (T → String) via String::valueOf
        yearFilter = bar.<Integer>addObjectFilter(
                "budget.filter.year", "budget.filter.year.all",
                String::valueOf,
                v -> {
                    selectedYear = v;
                    filterBudgets();
                });

        return bar;
    }

    // ==================================================================
    // Load / Filter / Render
    // ==================================================================

    private void loadBudgets() {
        showLoading(true);
        try {
            var response = budgetService.findAllList();
            allBudgets = response.getBody() != null ? response.getBody() : new ArrayList<>();
            updateYearFilter();
            filterBudgets();
        } catch (Exception e) {
            log.error("Erreur chargement budgets", e);
            Notification.show(I18n.t("budget.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void updateYearFilter() {
        Integer previous = selectedYear;
        List<Integer> years = allBudgets.stream()
                .map(BudgetMinDto::getBudgetYear)
                .filter(y -> y != null)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        yearFilter.setItems(years);
        if (previous == null || !years.contains(previous)) {
            yearFilter.clear();
        }
    }

    private void filterBudgets() {
        String search = searchField.getValue();

        currentBudgets = allBudgets.stream()
                .filter(b -> matchesSearch(b, search))
                .filter(b -> selectedCategory == null || b.getCategory() == selectedCategory)
                .filter(b -> selectedStatus == null || b.getStatus() == selectedStatus)
                .filter(b -> selectedYear == null || selectedYear.equals(b.getBudgetYear()))
                .collect(Collectors.toList());

        renderCards();
    }

    private boolean matchesSearch(BudgetMinDto b, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(b.getName(), lower)
                || contains(b.getCode(), lower)
                || contains(b.getProject(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentBudgets.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (BudgetMinDto dto : currentBudgets) {
            cardsContainer.add(new BudgetCard(this, dto, this::loadBudgets));
        }
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.MONEY.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("budget.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("budget.empty.description"));
        description.addClassName("panel__empty__description");

        empty.add(iconWrap, title, description);
        return empty;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setClassName("is-loading", show);
        createBtn.setEnabled(!show);
        refreshBtn.setEnabled(!show);
    }

    // ==================================================================
    // Actions
    // ==================================================================

    public void openBudgetDetails(BudgetMinDto budget) {
        BudgetDto full = fetchFull(budget);
        if (full != null) {
            new BudgetDetailsViewDialog(budgetService, lineService, allocationService, full, this::loadBudgets).open();
        }
    }

    public void deleteBudget(BudgetMinDto dto) {
        new DeleteBudgetDialog(this, budgetService, dto, this::loadBudgets).open();
    }

    public void openUpdateDialog(BudgetMinDto dto) {
        BudgetDto full = fetchFull(dto);
        if (full != null) {
            new UpdateBudgetDialog(this, budgetService, full, this::loadBudgets).open();
        }
    }

    private BudgetDto fetchFull(BudgetMinDto dto) {
        try {
            var response = budgetService.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load budget {} details", dto.getId(), e);
        }
        return null;
    }

    @Override
    public String getPageTitle() {
        return I18n.t("budget.view.title");
    }
}