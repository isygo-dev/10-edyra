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
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.BudgetDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.CreateBudgetDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.DeleteBudgetDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog.UpdateBudgetDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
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
    private final ComboBox<IEnumBudgetCategory.Types> categoryFilter = new ComboBox<>();
    private final ComboBox<IEnumBudgetStatus.Types> statusFilter = new ComboBox<>();
    private final ComboBox<String> yearFilter = new ComboBox<>();

    // ─── Data ──────────────────────────────────────────────────────
    private List<BudgetDto> allBudgets = new ArrayList<>();
    private List<BudgetDto> currentBudgets = new ArrayList<>();

    @Autowired
    public BudgetView(BudgetService service) {
        this.service = service;

        setSizeFull();
        // Chrome, padding and responsive behaviour come from the shared
        // .administration-view rules — do NOT set Vaadin's own padding or
        // spacing, they would fight the container-query-driven CSS.
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("budget-view");

        // ─── Header — same markup as AdministrationView / SettingsView ─
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("budget.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("budget.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell — same structure as BaseAdministrationPanel ──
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
    // Toolbar — search + refresh + add, mirrors BaseAdministrationPanel
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("budget.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterBudgets());

        // Refresh: secondary action, sits next to the primary add button so
        // the whole toolbar keeps the search-left / actions-right contract.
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
    // Filter row — its own full-width row, below the toolbar
    // ==================================================================

    private Component buildFilterBar() {
        categoryFilter.setPlaceholder(I18n.t("budget.filter.category"));
        categoryFilter.setItems(IEnumBudgetCategory.Types.values());
        categoryFilter.setItemLabelGenerator(cat -> I18n.t("budget.category." + cat.name()));
        categoryFilter.setClearButtonVisible(true);
        categoryFilter.addValueChangeListener(e -> filterBudgets());

        statusFilter.setPlaceholder(I18n.t("budget.filter.status"));
        statusFilter.setItems(IEnumBudgetStatus.Types.values());
        statusFilter.setItemLabelGenerator(status -> I18n.t("budget.status." + status.name()));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> filterBudgets());

        yearFilter.setPlaceholder(I18n.t("budget.filter.year"));
        yearFilter.setClearButtonVisible(true);
        yearFilter.addValueChangeListener(e -> filterBudgets());

        HorizontalLayout filters = new HorizontalLayout(categoryFilter, statusFilter, yearFilter);
        filters.setSpacing(false);
        filters.setPadding(false);
        filters.setAlignItems(Alignment.END);
        filters.addClassName("panel__filters");
        return filters;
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
        List<String> years = allBudgets.stream()
                .map(BudgetDto::getBudgetYear)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        yearFilter.setItems(years);
        yearFilter.setValue(null);
    }

    private void filterBudgets() {
        String search = searchField.getValue();
        IEnumBudgetCategory.Types category = categoryFilter.getValue();
        IEnumBudgetStatus.Types status = statusFilter.getValue();
        String year = yearFilter.getValue();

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
                .filter(b -> category == null || b.getCategory() == category)
                .filter(b -> status == null || b.getStatus() == status)
                .filter(b -> year == null || year.equals(b.getBudgetYear()))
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

    /**
     * Same markup contract as BaseAdministrationPanel.buildEmptyState so the
     * .panel__empty rules in components/_panel.scss apply without overrides.
     */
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
        // Dim/disable the grid while loading — same contract as
        // BaseAdministrationPanel.showLoading. Do NOT hide the grid: the
        // .is-loading class handles the visual state.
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