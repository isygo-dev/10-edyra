package eu.isygoit.ui.edyra.pilot.views.strategy.budget.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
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
    private final Runnable onRefresh;

    private Grid<BudgetLineItemDto> lineGrid;
    private Grid<BudgetAllocationDto> allocGrid;
    private Div variancePanel;
    private Div forecastPanel;
    private Div summary;

    public BudgetDetailsDialog(BudgetService service, BudgetDto budget, Runnable onRefresh) {
        super(I18n.t("budget.details.title", budget.getCode() + " - " + budget.getName()), null);
        this.service = service;
        this.budget = budget;
        this.onRefresh = onRefresh;
        setWidth("900px");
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
        summary = new Div();
        summary.addClassName("budget-details-summary");
        updateSummary();
        content.add(summary);

        // Tabs
        Tabs tabs = new Tabs();
        Tab lineTab = new Tab(I18n.t("budget.details.tab.lines"));
        Tab allocTab = new Tab(I18n.t("budget.details.tab.allocations"));
        Tab varianceTab = new Tab(I18n.t("budget.details.tab.variance"));
        Tab forecastTab = new Tab(I18n.t("budget.details.tab.forecast"));
        tabs.add(lineTab, allocTab, varianceTab, forecastTab);

        Div tabContent = new Div();
        tabContent.setWidthFull();

        // Lignes
        VerticalLayout lineLayout = buildLineTab();
        // Allocations
        allocGrid = buildAllocationsGrid();
        // Variance
        variancePanel = buildVariancePanel();
        // Prévision
        forecastPanel = buildForecastPanel();

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            if (event.getSelectedTab().equals(lineTab)) {
                tabContent.add(lineLayout);
            } else if (event.getSelectedTab().equals(allocTab)) {
                allocGrid.setItems(service.getAllocationPerClass(budget.getId()));
                tabContent.add(allocGrid);
            } else if (event.getSelectedTab().equals(varianceTab)) {
                tabContent.add(buildVariancePanel()); // refresh
            } else if (event.getSelectedTab().equals(forecastTab)) {
                tabContent.add(forecastPanel);
            }
        });

        // Initially show lines
        tabContent.add(lineLayout);

        content.add(tabs, tabContent);
        add(content);
    }

    private VerticalLayout buildLineTab() {
        lineGrid = buildLineItemsGrid();
        Button addLineBtn = new Button(I18n.t("budget.line.add.button"), VaadinIcon.PLUS_CIRCLE.create());
        addLineBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addLineBtn.addClickListener(e -> {
            new CreateBudgetLineItemDialog(service, budget.getId(), () -> {
                refreshBudget();
                lineGrid.setItems(service.getLineItemsForBudget(budget.getId()));
                updateSummary();
            }).open();
        });

        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        header.add(addLineBtn);

        VerticalLayout layout = new VerticalLayout(header, lineGrid);
        layout.setPadding(false);
        layout.setSpacing(true);
        return layout;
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

        // Bouton suppression avec dialogue sécurisé
        grid.addComponentColumn(item -> {
            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            deleteBtn.addClickListener(e -> {
                new DeleteBudgetLineItemDialog(service, item, () -> {
                    refreshBudget();
                    grid.setItems(service.getLineItemsForBudget(budget.getId()));
                    updateSummary();
                }).open();
            });
            return deleteBtn;
        }).setHeader(I18n.t("common.actions")).setWidth("70px");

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

    private Div buildForecastPanel() {
        Div panel = new Div();
        panel.addClassName("budget-forecast-panel");

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);

        layout.add(new H4(I18n.t("budget.forecast.title")));
        // Input for growth rate
        com.vaadin.flow.component.textfield.NumberField growthField = new com.vaadin.flow.component.textfield.NumberField(I18n.t("budget.field.growthRate"));
        growthField.setMin(0.0);
        growthField.setMax(1.0);
        growthField.setStep(0.05);
        growthField.setValue(0.05); // 5% default
        growthField.setPrefixComponent(new com.vaadin.flow.component.html.Span("%"));
        growthField.setWidth("200px");

        Button simulateBtn = new Button(I18n.t("budget.forecast.simulate"), VaadinIcon.CALC.create());
        simulateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Div resultDiv = new Div();
        resultDiv.setWidthFull();

        simulateBtn.addClickListener(e -> {
            Double rate = growthField.getValue();
            if (rate == null) rate = 0.05;
            Map<String, Object> forecast = service.forecastBudget(budget.getId(), rate);
            if (forecast.isEmpty()) {
                resultDiv.setText(I18n.t("budget.forecast.no.data"));
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(I18n.t("budget.field.planned") + " actuel: ").append(DECIMAL_FORMAT.format(forecast.get("currentPlanned"))).append(" €<br>");
            sb.append(I18n.t("budget.field.actual") + " actuel: ").append(DECIMAL_FORMAT.format(forecast.get("currentActual"))).append(" €<br>");
            sb.append("<strong>").append(I18n.t("budget.forecast.projected")).append("</strong><br>");
            sb.append(I18n.t("budget.field.planned") + ": ").append(DECIMAL_FORMAT.format(forecast.get("forecastPlanned"))).append(" €<br>");
            sb.append(I18n.t("budget.field.actual") + ": ").append(DECIMAL_FORMAT.format(forecast.get("forecastActual"))).append(" €<br>");
            sb.append(I18n.t("budget.field.variance") + ": ").append(DECIMAL_FORMAT.format(forecast.get("variance"))).append(" €<br>");
            resultDiv.getElement().setProperty("innerHTML", sb.toString());
        });

        HorizontalLayout controls = new HorizontalLayout(growthField, simulateBtn);
        controls.setAlignItems(FlexComponent.Alignment.END);
        controls.setSpacing(true);

        layout.add(controls, resultDiv);
        panel.add(layout);
        return panel;
    }

    private void refreshBudget() {
        // Reload budget from service to get updated totals
        service.findById(budget.getId()).ifPresent(updated -> {
            budget.setPlannedAmount(updated.getPlannedAmount());
            budget.setActualAmount(updated.getActualAmount());
            budget.setExecutionRate(updated.getExecutionRate());
            budget.setVariance(updated.getVariance());
            budget.setLineItems(updated.getLineItems());
        });
        if (onRefresh != null) onRefresh.run();
    }

    private void updateSummary() {
        summary.removeAll();
        summary.add(new Span(I18n.t("budget.field.planned") + ": " + DECIMAL_FORMAT.format(budget.getPlannedAmount()) + " €"));
        summary.add(new Span(" | "));
        summary.add(new Span(I18n.t("budget.field.actual") + ": " + DECIMAL_FORMAT.format(budget.getActualAmount()) + " €"));
        summary.add(new Span(" | "));
        summary.add(new Span(I18n.t("budget.field.executionRate") + ": " + String.format("%.1f%%", budget.getExecutionRate())));
        summary.add(new Span(" | "));
        int nbLines = budget.getLineItems() != null ? budget.getLineItems().size() : 0;
        summary.add(new Span(I18n.t("budget.field.lineItems") + ": " + nbLines));
    }

    @Override
    protected boolean onOk() {
        return true;
    }
}