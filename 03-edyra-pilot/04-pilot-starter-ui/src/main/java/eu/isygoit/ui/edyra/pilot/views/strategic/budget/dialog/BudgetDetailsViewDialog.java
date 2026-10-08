package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.NumberField;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Détail d'un budget.
 *
 * <p>Utilise les trois facades Budget / BudgetLine / BudgetAllocation
 * — il n'y a pas de méthode « sub-resource » sur {@code BudgetFacadeService}.
 * Les variances et prévisions sont calculées côté client à partir des
 * données du DTO, sans appel à un service dédié.</p>
 *
 * <p>Onglets :</p>
 * <ul>
 *     <li><b>Lignes</b> — grille des lignes, actions Voir / Modifier / Supprimer,
 *         bouton Ajouter</li>
 *     <li><b>Allocations</b> — grille des allocations, mêmes actions</li>
 *     <li><b>Variance</b> — analyse prévu / réalisé par catégorie</li>
 *     <li><b>Prévision</b> — simulation d'impact d'un taux de croissance</li>
 *     <li><b>Pièces jointes</b> — fichiers du budget, gérés par
 *         {@link AdditionalFilesManager} en lecture seule (téléchargement
 *         uniquement)</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class BudgetDetailsViewDialog extends PilotActionDialog {

    // ==================================================================
    // Collaborators
    // ==================================================================

    private final BudgetFacadeServiceApi budgetService;
    private final BudgetLineFacadeServiceApi lineService;
    private final BudgetAllocationFacadeServiceApi allocationService;

    private final BudgetDto budget;
    private final Runnable onRefresh;

    // ==================================================================
    // UI state
    // ==================================================================

    private Div summary;
    private Grid<BudgetLineItemDto> lineGrid;
    private Grid<BudgetAllocationDto> allocGrid;
    private VerticalLayout lineLayout;
    private VerticalLayout allocLayout;

    // ==================================================================
    // Lifecycle
    // ==================================================================

    public BudgetDetailsViewDialog(BudgetFacadeServiceApi budgetService,
                                   BudgetLineFacadeServiceApi lineService,
                                   BudgetAllocationFacadeServiceApi allocationService,
                                   BudgetDto budget,
                                   Runnable onRefresh) {
        super(I18n.t("budget.details.title",
                budget.getCode() + " - " + budget.getName()), null);
        this.budgetService = budgetService;
        this.lineService = lineService;
        this.allocationService = allocationService;
        this.budget = budget;
        this.onRefresh = onRefresh;

        setWidth("1000px");
        setMaxWidth("95%");
        setResizable(true);
        enableOkButton(false);
        setCancelButtonText(I18n.t("common.close"));

        buildContent();
    }

    // ==================================================================
    // Content
    // ==================================================================

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        summary = new Div();
        summary.addClassName("budget-details-summary");
        updateSummary();
        content.add(summary);

        Tabs tabs = new Tabs();
        Tab lineTab = new Tab(I18n.t("budget.details.tab.lines"));
        Tab allocTab = new Tab(I18n.t("budget.details.tab.allocations"));
        Tab varianceTab = new Tab(I18n.t("budget.details.tab.variance"));
        Tab forecastTab = new Tab(I18n.t("budget.details.tab.forecast"));
        Tab filesTab = new Tab(I18n.t("budget.details.tab.files"));
        Tab detailsTab = new Tab("Details");
        tabs.add(lineTab, allocTab, varianceTab, forecastTab, filesTab, detailsTab);

        Div tabContent = new Div();
        tabContent.setWidthFull();

        lineLayout = buildLineTab();
        allocLayout = buildAllocationTab();

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            if (event.getSelectedTab().equals(lineTab)) {
                lineGrid.setItems(loadLineItems());
                tabContent.add(lineLayout);
            } else if (event.getSelectedTab().equals(allocTab)) {
                allocGrid.setItems(loadAllocations());
                tabContent.add(allocLayout);
            } else if (event.getSelectedTab().equals(varianceTab)) {
                tabContent.add(buildVariancePanel());
            } else if (event.getSelectedTab().equals(forecastTab)) {
                tabContent.add(buildForecastPanel());
            } else if (event.getSelectedTab().equals(filesTab)) {
                tabContent.add(buildFilesPanel());
            } else if (event.getSelectedTab().equals(detailsTab)) {
                tabContent.add(buildBudgetDetailsPanel());
            }
        });

        tabContent.add(lineLayout);
        content.add(tabs, tabContent);
        add(content);
    }

    private Component buildBudgetDetailsPanel() {
        Div grid = new Div();
        grid.addClassName("budget-details-fields");
        addBudgetField(grid, I18n.t("budget.field.code"), budget.getCode());
        addBudgetField(grid, I18n.t("budget.field.name"), budget.getName());
        addBudgetField(grid, I18n.t("budget.field.category"), enumValue(budget.getCategory(), "budget.category."));
        addBudgetField(grid, I18n.t("budget.field.status"), enumValue(budget.getStatus(), "budget.status."));
        addBudgetField(grid, I18n.t("budget.field.year"), text(budget.getBudgetYear()));
        addBudgetField(grid, I18n.t("budget.field.currency"), budget.getCurrency());
        addBudgetField(grid, I18n.t("budget.field.planned"), formatMoney(budget.getPlannedAmount()));
        addBudgetField(grid, I18n.t("budget.field.actual"), formatMoney(budget.getActualAmount()));
        addBudgetField(grid, I18n.t("budget.field.variance"), formatMoney(budget.getVariance()));
        addBudgetField(grid, "Execution Rate", budget.getExecutionRate() != null
                ? budget.getExecutionRate().toPlainString() + "%" : "-");
        addBudgetField(grid, I18n.t("budget.field.project"), budget.getProject());
        addBudgetField(grid, I18n.t("budget.field.description"), budget.getDescription());
        addBudgetField(grid, I18n.t("budget.field.startDate"), formatDate(budget.getStartDate()));
        addBudgetField(grid, I18n.t("budget.field.endDate"), formatDate(budget.getEndDate()));
        addBudgetField(grid, I18n.t("budget.field.department"), text(budget.getDepartmentId()));
        addBudgetField(grid, I18n.t("budget.field.responsible"), text(budget.getResponsibleId()));
        addBudgetField(grid, I18n.t("budget.field.accountCode"), budget.getAccountCode());
        addBudgetField(grid, I18n.t("budget.field.notes"), budget.getNotes());
        addBudgetField(grid, "Resolved Project Name", budget.getProjectName());
        addBudgetField(grid, "Submitted By", text(budget.getSubmittedById()));
        addBudgetField(grid, "Submitted At", text(budget.getSubmittedAt()));
        addBudgetField(grid, "Approved By", text(budget.getApprovedById()));
        addBudgetField(grid, "Approved At", text(budget.getApprovedAt()));
        addBudgetField(grid, "Rejection Reason", budget.getRejectionReason());
        addBudgetField(grid, "Line Items", text(budget.getLineItems() != null
                ? budget.getLineItems().size() : 0));
        addBudgetField(grid, "Allocations", text(budget.getAllocations() != null
                ? budget.getAllocations().size() : 0));

        addBudgetField(grid, "Created At", text(budget.getCreateDate()));
        addBudgetField(grid, "Created By", budget.getCreatedBy());
        addBudgetField(grid, "Updated At", text(budget.getUpdateDate()));
        addBudgetField(grid, "Updated By", budget.getUpdatedBy());
        return grid;
    }

    private void addBudgetField(Div grid, String label, String value) {
        HorizontalLayout row = new HorizontalLayout(new Span(label), new Span(value(value)));
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.addClassName("budget-details-field");
        grid.add(row);
    }

    private String enumValue(Enum<?> value, String prefix) {
        return value != null ? I18n.t(prefix + value.name()) : "-";
    }

    private String formatDate(LocalDate date) {
        return date != null ? date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }

    private String text(Object value) {
        return value != null ? String.valueOf(value) : "-";
    }

    private String value(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    // ==================================================================
    // Pièces jointes — onglet dédié (lecture seule)
    // ==================================================================

    /**
     * Additional files live in their own tab. The manager is rebuilt on
     * every tab activation so it always reflects the freshest
     * {@code budget.getAdditionalFiles()} (which may have been updated
     * after a download / sub-dialog refresh).
     */
    private Component buildFilesPanel() {
        return AdditionalFilesManager.from(budget.getAdditionalFiles())
                .title(I18n.t("budget.field.additional.files"))
                .emptyMessage(I18n.t("budget.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) ->
                        budgetService.download(budget.getId(), fileId, version))
                .build();
    }

    // ==================================================================
    // Lignes — onglet + grille + actions
    // ==================================================================

    private VerticalLayout buildLineTab() {
        lineGrid = buildLineItemsGrid();

        Button addLineBtn = new Button(I18n.t("budget.line.add.button"),
                VaadinIcon.PLUS_CIRCLE.create());
        addLineBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addLineBtn.addClickListener(e ->
                new CreateBudgetLineItemDialog(lineService, budget.getCode(), () -> {
                    refreshBudget();
                    lineGrid.setItems(loadLineItems());
                    updateSummary();
                }).open());

        HorizontalLayout header = new HorizontalLayout(addLineBtn);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        VerticalLayout layout = new VerticalLayout(header, lineGrid);
        layout.setPadding(false);
        layout.setSpacing(true);
        return layout;
    }

    private List<BudgetLineItemDto> loadLineItems() {
        try {
            var response = lineService.findAllListFull();
            List<BudgetLineItemDto> all = response.getBody() != null
                    ? response.getBody() : new ArrayList<>();
            List<BudgetLineItemDto> filtered = all.stream()
                    .filter(l -> Objects.equals(l.getBudget(), budget.getCode()))
                    .sorted(Comparator.comparing(BudgetLineItemDto::getPosition,
                            Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList());
            if (filtered.isEmpty() && !all.isEmpty()) {
                log.warn("Budget {} — {} lines in store, none matching budgetCode={}",
                        budget.getId(), all.size(), budget.getCode());
            }
            return filtered;
        } catch (Exception e) {
            log.error("Failed to load line items for budget {}", budget.getId(), e);
            return new ArrayList<>();
        }
    }

    private Grid<BudgetLineItemDto> buildLineItemsGrid() {
        Grid<BudgetLineItemDto> grid = new Grid<>();
        grid.setItems(loadLineItems());
        grid.setWidthFull();

        grid.addColumn(BudgetLineItemDto::getName)
                .setHeader(I18n.t("budget.field.name"))
                .setFlexGrow(1);

        grid.addComponentColumn(item -> item.getCategory() != null
                        ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                                item.getCategory(), "budget.lineCategory")
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN"))
                .setHeader(I18n.t("budget.field.category"))
                .setWidth("160px");

        grid.addComponentColumn(item -> item.getType() != null
                        ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                                item.getType(), "budget.line.type")
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN"))
                .setHeader(I18n.t("budget.field.type"))
                .setWidth("100px");

        grid.addColumn(item -> formatMoney(item.getPlannedAmount()))
                .setHeader(I18n.t("budget.field.planned"))
                .setWidth("130px");

        grid.addColumn(item -> formatMoney(item.getActualAmount()))
                .setHeader(I18n.t("budget.field.actual"))
                .setWidth("130px");

        grid.addColumn(item -> {
            BigDecimal p = item.getPlannedAmount() != null
                    ? item.getPlannedAmount() : BigDecimal.ZERO;
            BigDecimal a = item.getActualAmount() != null
                    ? item.getActualAmount() : BigDecimal.ZERO;
            return formatMoney(p.subtract(a));
        }).setHeader(I18n.t("budget.field.variance")).setWidth("130px");

        grid.addComponentColumn(this::buildLineActions)
                .setHeader(I18n.t("common.actions"))
                .setWidth("130px");

        return grid;
    }

    private HorizontalLayout buildLineActions(BudgetLineItemDto item) {
        Button viewBtn = new Button(VaadinIcon.EYE.create());
        viewBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        viewBtn.setTooltipText(I18n.t("budget.line.details.tooltip"));
        viewBtn.addClickListener(e ->
                new BudgetLineItemDetailsViewDialog(item, lineService).open());

        Button editBtn = new Button(VaadinIcon.EDIT.create());
        editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        editBtn.setTooltipText(I18n.t("budget.line.edit.tooltip"));
        editBtn.addClickListener(e ->
                new UpdateBudgetLineItemDialog(lineService, item, () -> {
                    refreshBudget();
                    lineGrid.setItems(loadLineItems());
                    updateSummary();
                }).open());

        Button deleteBtn = new Button(VaadinIcon.TRASH.create());
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        deleteBtn.setTooltipText(I18n.t("budget.line.delete.tooltip"));
        deleteBtn.addClickListener(e ->
                new DeleteBudgetLineItemDialog(lineService, item, () -> {
                    refreshBudget();
                    lineGrid.setItems(loadLineItems());
                    updateSummary();
                }).open());

        HorizontalLayout actions = new HorizontalLayout(viewBtn, editBtn, deleteBtn);
        actions.setSpacing(false);
        actions.setPadding(false);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        return actions;
    }

    // ==================================================================
    // Allocations — onglet + grille + actions
    // ==================================================================

    private VerticalLayout buildAllocationTab() {
        allocGrid = buildAllocationsGrid();

        Button addAllocBtn = new Button(I18n.t("budget.allocation.add.button"),
                VaadinIcon.PLUS_CIRCLE.create());
        addAllocBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addAllocBtn.addClickListener(e ->
                new CreateBudgetAllocationDialog(allocationService, budget.getCode(), () -> {
                    allocGrid.setItems(loadAllocations());
                    updateSummary();
                }).open());

        HorizontalLayout header = new HorizontalLayout(addAllocBtn);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        VerticalLayout layout = new VerticalLayout(header, allocGrid);
        layout.setPadding(false);
        layout.setSpacing(true);
        return layout;
    }

    private List<BudgetAllocationDto> loadAllocations() {
        try {
            var response = allocationService.findAllListFull();
            List<BudgetAllocationDto> all = response.getBody() != null
                    ? response.getBody() : new ArrayList<>();
            List<BudgetAllocationDto> filtered = all.stream()
                    .filter(a -> Objects.equals(a.getBudget(), budget.getCode()))
                    .collect(Collectors.toList());
            if (filtered.isEmpty() && !all.isEmpty()) {
                log.warn("Budget {} — {} allocations in store, none matching budgetCode={}",
                        budget.getId(), all.size(), budget.getCode());
            }
            return filtered;
        } catch (Exception e) {
            log.error("Failed to load allocations for budget {}", budget.getId(), e);
            return new ArrayList<>();
        }
    }

    private Grid<BudgetAllocationDto> buildAllocationsGrid() {
        Grid<BudgetAllocationDto> grid = new Grid<>();
        grid.setItems(loadAllocations());
        grid.setWidthFull();

        grid.addComponentColumn(a -> a.getAllocationType() != null
                        ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                                a.getAllocationType(), "budget.allocation.type")
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN"))
                .setHeader(I18n.t("budget.allocation.field.type"))
                .setWidth("110px");

        grid.addColumn(BudgetAllocationDto::getTargetName)
                .setHeader(I18n.t("budget.allocation.field.target"))
                .setFlexGrow(1);

        grid.addColumn(item -> formatMoney(item.getAllocatedAmount()))
                .setHeader(I18n.t("budget.field.allocated"))
                .setWidth("150px");

        grid.addColumn(item -> item.getPercentage() != null
                        ? item.getPercentage().setScale(1, RoundingMode.HALF_UP) + "%"
                        : "-")
                .setHeader(I18n.t("budget.field.percentage"))
                .setWidth("110px");

        grid.addColumn(item -> item.getAllocatedAt() != null
                        ? item.getAllocatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : "-")
                .setHeader(I18n.t("budget.allocation.field.allocatedAt"))
                .setWidth("120px");

        grid.addComponentColumn(this::buildAllocationActions)
                .setHeader(I18n.t("common.actions"))
                .setWidth("130px");

        return grid;
    }

    private HorizontalLayout buildAllocationActions(BudgetAllocationDto item) {
        Button viewBtn = new Button(VaadinIcon.EYE.create());
        viewBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        viewBtn.setTooltipText(I18n.t("budget.allocation.details.tooltip"));
        viewBtn.addClickListener(e ->
                new BudgetAllocationDetailsViewDialog(item, allocationService).open());

        Button editBtn = new Button(VaadinIcon.EDIT.create());
        editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        editBtn.setTooltipText(I18n.t("budget.allocation.edit.tooltip"));
        editBtn.addClickListener(e ->
                new UpdateBudgetAllocationDialog(allocationService, item, () -> {
                    allocGrid.setItems(loadAllocations());
                    updateSummary();
                }).open());

        Button deleteBtn = new Button(VaadinIcon.TRASH.create());
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        deleteBtn.setTooltipText(I18n.t("budget.allocation.delete.tooltip"));
        deleteBtn.addClickListener(e ->
                new DeleteBudgetAllocationDialog(allocationService, item, () -> {
                    allocGrid.setItems(loadAllocations());
                    updateSummary();
                }).open());

        HorizontalLayout actions = new HorizontalLayout(viewBtn, editBtn, deleteBtn);
        actions.setSpacing(false);
        actions.setPadding(false);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        return actions;
    }

    // ==================================================================
    // Variance — calculée côté client
    // ==================================================================

    private Div buildVariancePanel() {
        Div panel = new Div();
        panel.addClassName("budget-variance-panel");

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);
        layout.add(new H4(I18n.t("budget.variance.summary")));

        BigDecimal planned = budget.getPlannedAmount() != null
                ? budget.getPlannedAmount() : BigDecimal.ZERO;
        BigDecimal actual = budget.getActualAmount() != null
                ? budget.getActualAmount() : BigDecimal.ZERO;
        BigDecimal variance = planned.subtract(actual);

        layout.add(new Span(I18n.t("budget.field.planned") + ": " + formatMoney(planned)));
        layout.add(new Span(I18n.t("budget.field.actual") + ": " + formatMoney(actual)));

        Span varianceSpan = new Span(I18n.t("budget.field.variance") + ": " + formatMoney(variance));
        varianceSpan.addClassName(variance.signum() >= 0
                ? "budget-variance-positive"
                : "budget-variance-negative");
        layout.add(varianceSpan);

        // Breakdown par catégorie de ligne
        Map<IEnumBudgetLineCategory.Types, BigDecimal[]> byCat = new LinkedHashMap<>();
        for (BudgetLineItemDto l : loadLineItems()) {
            if (l.getCategory() == null) continue;
            BigDecimal[] bucket = byCat.computeIfAbsent(l.getCategory(),
                    k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (l.getPlannedAmount() != null) bucket[0] = bucket[0].add(l.getPlannedAmount());
            if (l.getActualAmount() != null) bucket[1] = bucket[1].add(l.getActualAmount());
        }
        if (!byCat.isEmpty()) {
            layout.add(new H4(I18n.t("budget.variance.by.category")));
            byCat.forEach((cat, vals) -> {
                BigDecimal v = vals[0].subtract(vals[1]);
                HorizontalLayout line = new HorizontalLayout(
                        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(cat, "budget.lineCategory"),
                        new Span("— "
                                + I18n.t("budget.field.planned") + " " + formatMoney(vals[0]) + ", "
                                + I18n.t("budget.field.actual") + " " + formatMoney(vals[1]) + ", "
                                + I18n.t("budget.field.variance") + " " + formatMoney(v)));
                line.setAlignItems(FlexComponent.Alignment.CENTER);
                line.setSpacing(true);
                line.addClassName("edyra-strategic-budget-dialog-budget-details-view-dialog-line-6bd0759");
                layout.add(line);
            });
        }

        panel.add(layout);
        return panel;
    }

    // ==================================================================
    // Prévision — calculée côté client
    // ==================================================================

    private Div buildForecastPanel() {
        Div panel = new Div();
        panel.addClassName("budget-forecast-panel");

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);
        layout.add(new H4(I18n.t("budget.forecast.title")));

        NumberField growthField = new NumberField(I18n.t("budget.field.growthRate"));
        growthField.setMin(0.0);
        growthField.setMax(1.0);
        growthField.setStep(0.05);
        growthField.setValue(0.05);
        growthField.setWidth("200px");

        Button simulateBtn = new Button(I18n.t("budget.forecast.simulate"),
                VaadinIcon.CALC.create());
        simulateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Div resultDiv = new Div();
        resultDiv.setWidthFull();

        simulateBtn.addClickListener(e -> {
            double rate = growthField.getValue() != null ? growthField.getValue() : 0.0;
            BigDecimal factor = BigDecimal.valueOf(1 + rate);

            BigDecimal planned = budget.getPlannedAmount() != null
                    ? budget.getPlannedAmount() : BigDecimal.ZERO;
            BigDecimal actual = budget.getActualAmount() != null
                    ? budget.getActualAmount() : BigDecimal.ZERO;
            BigDecimal fp = planned.multiply(factor).setScale(2, RoundingMode.HALF_UP);
            BigDecimal fa = actual.multiply(factor).setScale(2, RoundingMode.HALF_UP);

            StringBuilder sb = new StringBuilder();
            sb.append(I18n.t("budget.field.planned")).append(": ").append(formatMoney(fp)).append("<br>");
            sb.append(I18n.t("budget.field.actual")).append(": ").append(formatMoney(fa)).append("<br>");
            sb.append(I18n.t("budget.field.variance")).append(": ")
                    .append(formatMoney(fp.subtract(fa))).append("<br>");
            resultDiv.getElement().setProperty("innerHTML", sb.toString());
        });

        HorizontalLayout controls = new HorizontalLayout(growthField, simulateBtn);
        controls.setAlignItems(FlexComponent.Alignment.END);
        controls.setSpacing(true);

        layout.add(controls, resultDiv);
        panel.add(layout);
        return panel;
    }

    // ==================================================================
    // Refresh / Summary
    // ==================================================================

    private void refreshBudget() {
        var response = budgetService.findById(budget.getId());
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            BudgetDto updated = response.getBody();
            budget.setPlannedAmount(updated.getPlannedAmount());
            budget.setActualAmount(updated.getActualAmount());
            budget.setExecutionRate(updated.getExecutionRate());
            budget.setVariance(updated.getVariance());
            budget.setLineItems(updated.getLineItems());
            budget.setAllocations(updated.getAllocations());
            budget.setAdditionalFiles(updated.getAdditionalFiles());
        }
        if (onRefresh != null) onRefresh.run();
    }

    private void updateSummary() {
        summary.removeAll();
        summary.add(new Span(I18n.t("budget.field.planned")
                + ": " + formatMoney(budget.getPlannedAmount())));
        summary.add(new Span(" | "));
        summary.add(new Span(I18n.t("budget.field.actual")
                + ": " + formatMoney(budget.getActualAmount())));
        summary.add(new Span(" | "));
        summary.add(new Span(I18n.t("budget.field.executionRate") + ": "
                + (budget.getExecutionRate() != null
                ? budget.getExecutionRate().setScale(1, RoundingMode.HALF_UP) + "%"
                : "0.0%")));
        summary.add(new Span(" | "));
        int nbLines = budget.getLineItems() != null ? budget.getLineItems().size() : 0;
        summary.add(new Span(I18n.t("budget.field.lineItems") + ": " + nbLines));
        summary.add(new Span(" | "));
        int nbAllocs = budget.getAllocations() != null ? budget.getAllocations().size() : 0;
        summary.add(new Span(I18n.t("budget.details.allocations") + ": " + nbAllocs));
        summary.add(new Span(" | "));
        int nbFiles = budget.getAdditionalFiles() != null ? budget.getAdditionalFiles().size() : 0;
        summary.add(new Span(I18n.t("budget.details.files") + ": " + nbFiles));
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "-";
        String currency = budget.getCurrency() != null && !budget.getCurrency().isBlank()
                ? budget.getCurrency()
                : "EUR";
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " " + currency;
    }

    @Override
    protected boolean onOk() {
        // Details dialog is read-only; the OK button is disabled in the constructor.
        return true;
    }
}