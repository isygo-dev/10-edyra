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
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.BudgetService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.filters.FilterBar;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.BudgetDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.CreateBudgetDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.DeleteBudgetDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.UpdateBudgetDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/budget", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion budgétaire")
@PermitAll
public class BudgetView extends ManagementVerticalView {

    private final BudgetService service;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createBtn = new Button(I18n.t("budget.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshBtn = new Button(VaadinIcon.REFRESH.create());

    // Kept as a field because the year list is populated from the fetched
    // data (see AcademicPeriodsPanel.schoolYearFilter for the same pattern).
    private ComboBox<String> yearFilter;

    // ─── Filter state — owned by FilterBar via the listeners below ─
    private IEnumBudgetCategory.Types selectedCategory;
    private IEnumBudgetStatus.Types selectedStatus;
    private String selectedYear;

    // ─── Data ──────────────────────────────────────────────────────
    private List<BudgetDto> allBudgets = new ArrayList<>();
    private List<BudgetDto> currentBudgets = new ArrayList<>();

    @Autowired
    public BudgetView(BudgetService service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("budget-view");

        // ─── Header ─────────────────────────────────────────────────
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

        panel.add(buildFilterBar());
        panel.add(buildToolbar());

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

        createBtn.addClassName("toolbar-add-btn");
        createBtn.addClickListener(e -> new CreateBudgetDialog(this, service, this::loadBudgets).open());

        HorizontalLayout actions = new HorizontalLayout(refreshBtn, createBtn);
        actions.setSpacing(false);
        actions.setPadding(false);
        actions.setAlignItems(Alignment.END);
        actions.addClassName("toolbar-actions");

        HorizontalLayout toolbar = new HorizontalLayout(searchField, actions);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ==================================================================
    // Filter bar — FilterBar component
    // ==================================================================

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::loadBudgets);

        bar.addEnumFilter("budget.filter.category",
                IEnumBudgetCategory.Types.values(),
                cat -> I18n.t("budget.category." + cat.name()),
                v -> {
                    selectedCategory = v;
                    filterBudgets();
                });

        bar.addEnumFilter("budget.filter.status",
                IEnumBudgetStatus.Types.values(),
                status -> I18n.t("budget.status." + status.name()),
                v -> {
                    selectedStatus = v;
                    filterBudgets();
                });

        // Dynamic list — populated from the fetched budgets.
        yearFilter = bar.addObjectFilter(
                "budget.filter.year", "budget.filter.year.all",
                Function.identity(),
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
            allBudgets = service.findAll();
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
        String previous = selectedYear;
        List<String> years = allBudgets.stream()
                .map(BudgetDto::getBudgetYear)
                .filter(y -> y != null && !y.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        yearFilter.setItems(years);
        if (previous == null || !years.contains(previous)) {
            yearFilter.clear(); // fires listener → selectedYear = null
        }
    }

    private void filterBudgets() {
        String search = searchField.getValue();

        currentBudgets = allBudgets.stream()
                .filter(b -> {
                    if (search != null && !search.isEmpty()) {
                        String lower = search.toLowerCase();
                        return b.getName().toLowerCase().contains(lower) ||
                                b.getCode().toLowerCase().contains(lower) ||
                                (b.getDescription() != null && b.getDescription().toLowerCase().contains(lower));
                    }
                    return true;
                })
                .filter(b -> selectedCategory == null || b.getCategory() == selectedCategory)
                .filter(b -> selectedStatus == null || b.getStatus() == selectedStatus)
                .filter(b -> selectedYear == null || selectedYear.equals(b.getBudgetYear()))
                .collect(Collectors.toList());

        renderCards();
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentBudgets.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (BudgetDto dto : currentBudgets) {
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

    public void openBudgetDetails(BudgetDto budget) {
        new BudgetDetailsDialog(service, budget, this::loadBudgets).open();
    }

    public void deleteBudget(BudgetDto dto) {
        new DeleteBudgetDialog(this, service, dto, this::loadBudgets).open();
    }

    public void openUpdateDialog(BudgetDto dto) {
        new UpdateBudgetDialog(this, service, dto, this::loadBudgets).open();
    }
}