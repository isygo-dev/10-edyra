package eu.isygoit.ui.edyra.pilot.views.strategy.budget.dialog;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.BudgetService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;

public class BudgetDetailsDialog extends BaseActionDialog {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.00");

    private final BudgetService service;
    private final BudgetDto budget;

    public BudgetDetailsDialog(BudgetService service, BudgetDto budget) {
        super(I18n.t("budget.details.title", budget.getCode() + " - " + budget.getName()), null);
        this.service = service;
        this.budget = budget;
        setWidth("800px");
        setMaxWidth("95%");
        setResizable(true);
        enableOkButton(false);
        setCancelButtonText(I18n.t("common.close"));
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);

        // Summary
        Div summary = new Div();
        summary.addClassName("budget-details-summary");
        summary.add(new Span(I18n.t("budget.field.planned") + ": " + DECIMAL_FORMAT.format(budget.getPlannedAmount()) + " €"));
        summary.add(new Span(" | "));
        summary.add(new Span(I18n.t("budget.field.actual") + ": " + DECIMAL_FORMAT.format(budget.getActualAmount()) + " €"));
        summary.add(new Span(" | "));
        summary.add(new Span(I18n.t("budget.field.executionRate") + ": " + String.format("%.1f%%", budget.getExecutionRate())));
        content.add(summary);

        // Tabs
        Tabs tabs = new Tabs();
        Tab lineTab = new Tab(I18n.t("budget.details.tab.lines"));
        Tab allocTab = new Tab(I18n.t("budget.details.tab.allocations"));
        Tab varianceTab = new Tab(I18n.t("budget.details.tab.variance"));
        tabs.add(lineTab, allocTab, varianceTab);

        Div tabContent = new Div();
        tabContent.setWidthFull();

        Grid<BudgetLineItemDto> lineGrid = buildLineItemsGrid();
        Grid<BudgetAllocationDto> allocGrid = buildAllocationsGrid();
        Div variancePanel = buildVariancePanel();

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            if (event.getSelectedTab().equals(lineTab)) {
                tabContent.add(lineGrid);
            } else if (event.getSelectedTab().equals(allocTab)) {
                tabContent.add(allocGrid);
            } else if (event.getSelectedTab().equals(varianceTab)) {
                tabContent.add(variancePanel);
            }
        });
        // Initially show lines
        tabContent.add(lineGrid);

        content.add(tabs, tabContent);
        add(content);
    }

    private Grid<BudgetLineItemDto> buildLineItemsGrid() {
        Grid<BudgetLineItemDto> grid = new Grid<>();
        grid.setItems(budget.getLineItems() != null ? budget.getLineItems() : List.of());
        grid.addColumn(BudgetLineItemDto::getCode).setHeader(I18n.t("budget.field.code")).setWidth("100px");
        grid.addColumn(BudgetLineItemDto::getName).setHeader(I18n.t("budget.field.name")).setFlexGrow(1);
        grid.addColumn(item -> I18n.t("budget.line.type." + item.getType().name())).setHeader(I18n.t("budget.field.type")).setWidth("100px");
        grid.addColumn(item -> DECIMAL_FORMAT.format(item.getPlannedAmount()) + " €").setHeader(I18n.t("budget.field.planned")).setWidth("120px");
        grid.addColumn(item -> DECIMAL_FORMAT.format(item.getActualAmount()) + " €").setHeader(I18n.t("budget.field.actual")).setWidth("120px");
        grid.addColumn(item -> {
            double diff = item.getPlannedAmount() - item.getActualAmount();
            return (diff >= 0 ? "+" : "") + DECIMAL_FORMAT.format(diff) + " €";
        }).setHeader(I18n.t("budget.field.variance")).setWidth("120px");
        return grid;
    }

    private Grid<BudgetAllocationDto> buildAllocationsGrid() {
        Grid<BudgetAllocationDto> grid = new Grid<>();
        List<BudgetAllocationDto> allocations = service.getAllocationPerClass(budget.getId());
        grid.setItems(allocations);
        grid.addColumn(BudgetAllocationDto::getTargetName).setHeader(I18n.t("budget.allocation.class")).setFlexGrow(1);
        grid.addColumn(item -> DECIMAL_FORMAT.format(item.getAllocatedAmount()) + " €").setHeader(I18n.t("budget.field.allocated")).setWidth("150px");
        grid.addColumn(item -> String.format("%.1f%%", item.getPercentage())).setHeader(I18n.t("budget.field.percentage")).setWidth("120px");
        return grid;
    }

    private Div buildVariancePanel() {
        Div panel = new Div();
        panel.addClassName("budget-variance-panel");
        Map<String, Object> analysis = service.analyzeVariance(budget.getId());
        if (analysis.isEmpty()) {
            panel.add(new Span(I18n.t("budget.variance.no.data")));
            return panel;
        }

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);

        layout.add(new H4(I18n.t("budget.variance.summary")));
        layout.add(new Span(I18n.t("budget.field.planned") + ": " + DECIMAL_FORMAT.format(analysis.get("plannedTotal")) + " €"));
        layout.add(new Span(I18n.t("budget.field.actual") + ": " + DECIMAL_FORMAT.format(analysis.get("actualTotal")) + " €"));
        double variance = (double) analysis.get("variance");
        String varianceColor = variance >= 0 ? "var(--lumo-success-color)" : "var(--lumo-error-color)";
        Span varianceSpan = new Span(I18n.t("budget.field.variance") + ": " + DECIMAL_FORMAT.format(variance) + " €");
        varianceSpan.getStyle().set("color", varianceColor);
        layout.add(varianceSpan);

        if (analysis.containsKey("categoryVariance")) {
            layout.add(new H4(I18n.t("budget.variance.by.category")));
            Map<String, Map<String, Double>> catVariance = (Map<String, Map<String, Double>>) analysis.get("categoryVariance");
            for (Map.Entry<String, Map<String, Double>> entry : catVariance.entrySet()) {
                String cat = entry.getKey();
                Map<String, Double> vals = entry.getValue();
                Span line = new Span(cat + " : " +
                        "Planned " + DECIMAL_FORMAT.format(vals.get("planned")) + " €, " +
                        "Actual " + DECIMAL_FORMAT.format(vals.get("actual")) + " €, " +
                        "Variance " + DECIMAL_FORMAT.format(vals.get("variance")) + " €");
                line.getStyle().set("font-size", "var(--lumo-font-size-s)");
                layout.add(line);
            }
        }

        panel.add(layout);
        return panel;
    }

    @Override
    protected boolean onOk() {
        return true;
    }
}