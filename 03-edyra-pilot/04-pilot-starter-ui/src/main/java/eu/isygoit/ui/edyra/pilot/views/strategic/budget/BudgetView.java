package eu.isygoit.ui.edyra.pilot.views.strategic.budget;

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
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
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

    private final Div cardsContainer = new Div();
    private final Button createBtn = new Button(I18n.t("budget.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshBtn = new Button(VaadinIcon.REFRESH.create());
    private final TextField searchField = new TextField();
    private final ComboBox<IEnumBudgetCategory.Types> categoryFilter = new ComboBox<>();
    private final ComboBox<IEnumBudgetStatus.Types> statusFilter = new ComboBox<>();
    private final ComboBox<String> yearFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    private List<BudgetDto> allBudgets = new ArrayList<>();
    private List<BudgetDto> currentBudgets = new ArrayList<>();

    @Autowired
    public BudgetView(BudgetService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("budget.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        // Listeners
        createBtn.addClickListener(e -> new CreateBudgetDialog(this, service, this::loadBudgets).open());
        refreshBtn.addClickListener(e -> loadBudgets());

        searchField.setPlaceholder(I18n.t("budget.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterBudgets());

        categoryFilter.setPlaceholder(I18n.t("budget.filter.category"));
        categoryFilter.setItems(IEnumBudgetCategory.Types.values());
        categoryFilter.setItemLabelGenerator(cat -> I18n.t("budget.category." + cat.name()));
        categoryFilter.addValueChangeListener(e -> filterBudgets());

        statusFilter.setPlaceholder(I18n.t("budget.filter.status"));
        statusFilter.setItems(IEnumBudgetStatus.Types.values());
        statusFilter.setItemLabelGenerator(status -> I18n.t("budget.status." + status.name()));
        statusFilter.addValueChangeListener(e -> filterBudgets());

        yearFilter.setPlaceholder(I18n.t("budget.filter.year"));
        yearFilter.addValueChangeListener(e -> filterBudgets());

        loadBudgets();
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("budget-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(Alignment.END);
        searchField.setWidth("200px");
        categoryFilter.setWidth("160px");
        statusFilter.setWidth("140px");
        yearFilter.setWidth("120px");
        leftGroup.add(searchField, categoryFilter, statusFilter, yearFilter);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(Alignment.END);
        refreshBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(refreshBtn, createBtn);

        toolbar.add(leftGroup, rightGroup);
        return toolbar;
    }

    private void loadBudgets() {
        showLoading(true);
        try {
            allBudgets = service.findAll();
            updateYearFilter();
            filterBudgets();
        } catch (Exception e) {
            log.error("Erreur chargement budgets", e);
            Notification.show(I18n.t("budget.load.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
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
            Div empty = new Div();
            empty.addClassName(LumoUtility.TextAlignment.CENTER);
            empty.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.MONEY.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("budget.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("budget.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            empty.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(empty);
            return;
        }
        for (BudgetDto dto : currentBudgets) {
            BudgetCard card = new BudgetCard(this, dto, this::loadBudgets);
            cardsContainer.add(card);
        }
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        createBtn.setEnabled(!show);
        refreshBtn.setEnabled(!show);
    }

    // ─── Actions ─────────────────────────────────────────────────────────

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