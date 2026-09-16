package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import eu.isygoit.api.BudgetFacadeService;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BudgetDetailsDialog extends BaseActionDialog {

    private final BudgetFacadeService service;
    private final BudgetDto budget;
    private final Runnable onRefresh;

    private Grid<BudgetLineItemDto> lineGrid;
    private Grid<BudgetAllocationDto> allocGrid;
    private Div summary;

    public BudgetDetailsDialog(BudgetFacadeService service, BudgetDto budget, Runnable onRefresh) {
        super(I18n.t("budget.details.title", budget.getCode() + " - " + budget.getName()), null);
        this.service = service;
        this.budget = budget;
        this.onRefresh = onRefresh;
        setWidth("950px");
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

        summary = new Div();
        summary.addClassName("budget-details-summary");
        updateSummary();
        content.add(summary);

        Tabs tabs = new Tabs();
        Tab lineTab = new Tab(I18n.t("budget.details.tab.lines"));
        Tab allocTab = new Tab(I18n.t("budget.details.tab.allocations"));
        Tab varianceTab = new Tab(I18n.t("budget.details.tab.variance"));
        Tab forecastTab = new Tab(I18n.t("budget.details.tab.forecast"));
        tabs.add(lineTab, allocTab, varianceTab, forecastTab);

        Div tabContent = new Div();
        tabContent.setWidthFull();

        VerticalLayout lineLayout = buildLineTab();
        allocGrid = buildAllocationsGrid();

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            if (event.getSelectedTab().equals(lineTab)) {
                tabContent.add(lineLayout);
            } else if (event.getSelectedTab().equals(allocTab)) {
                allocGrid.setItems(loadAllocations());
                tabContent.add(allocGrid);
            } else if (event.getSelectedTab().equals(varianceTab)) {
                tabContent.add(buildVariancePanel());
            } else if (event.getSelectedTab().equals(forecastTab)) {
                tabContent.add(buildForecastPanel());
            }
        });

        tabContent.add(lineLayout);
        content.add(tabs, tabContent);
        add(content);
    }

    // ==================================================================
    // Lignes
    // ==================================================================

    private VerticalLayout buildLineTab() {
        lineGrid = buildLineItemsGrid();
        Button addLineBtn = new Button(I18n.t("budget.line.add.button"), VaadinIcon.PLUS_CIRCLE.create());
        addLineBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addLineBtn.addClickListener(e ->
                new CreateBudgetLineItemDialog(service, budget.getId(), () -> {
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
            var response = service.findLineItems(budget.getId());
            return response.getBody() != null ? response.getBody() : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private List<BudgetAllocationDto> loadAllocations() {
        try {
            var response = service.findAllocations(budget.getId());
            return response.getBody() != null ? response.getBody() : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private Grid<BudgetLineItemDto> buildLineItemsGrid() {
        Grid<BudgetLineItemDto> grid = new Grid<>();
        grid.setItems(loadLineItems());
        grid.addColumn(BudgetLineItemDto::getName).setHeader(I18n.t("budget.field.name")).setFlexGrow(1);
        grid.addColumn(item -> item.getCategory() != null
                        ? I18n.t("budget.lineCategory." + item.getCategory().name())
                        : "-")
                .setHeader(I18n.t("budget.field.category")).setWidth("160px");
        grid.addColumn(item -> item.getType() != null
                        ? I18n.t("budget.line.type." + item.getType().name())
                        : "-")
                .setHeader(I18n.t("budget.field.type")).setWidth("100px");
        grid.addColumn(item -> formatMoney(item.getPlannedAmount()))
                .setHeader(I18n.t("budget.field.planned")).setWidth("130px");
        grid.addColumn(item -> formatMoney(item.getActualAmount()))
                .setHeader(I18n.t("budget.field.actual")).setWidth("130px");
        grid.addColumn(item -> {
            BigDecimal p = item.getPlannedAmount() != null ? item.getPlannedAmount() : BigDecimal.ZERO;
            BigDecimal a = item.getActualAmount() != null ? item.getActualAmount() : BigDecimal.ZERO;
            return formatMoney(p.subtract(a));
        }).setHeader(I18n.t("budget.field.variance")).setWidth("130px");

        grid.addComponentColumn(item -> {
            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            deleteBtn.addClickListener(e ->
                    new DeleteBudgetLineItemDialog(service, budget.getId(), item, () -> {
                        refreshBudget();
                        grid.setItems(loadLineItems());
                        updateSummary();
                    }).open());
            return deleteBtn;
        }).setHeader(I18n.t("common.actions")).setWidth("70px");

        return grid;
    }

    // ==================================================================
    // Allocations
    // ==================================================================

    private Grid<BudgetAllocationDto> buildAllocationsGrid() {
        Grid<BudgetAllocationDto> grid = new Grid<>();
        grid.setItems(loadAllocations());
        grid.addColumn(BudgetAllocationDto::getTargetName)
                .setHeader(I18n.t("budget.allocation.class")).setFlexGrow(1);
        grid.addColumn(item -> formatMoney(item.getAllocatedAmount()))
                .setHeader(I18n.t("budget.field.allocated")).setWidth("150px");
        grid.addColumn(item -> item.getPercentage() != null
                        ? item.getPercentage().setScale(1, RoundingMode.HALF_UP) + "%"
                        : "-")
                .setHeader(I18n.t("budget.field.percentage")).setWidth("120px");
        return grid;
    }

    // ==================================================================
    // Variance / Forecast
    // ==================================================================

    private Div buildVariancePanel() {
        Div panel = new Div();
        panel.addClassName("budget-variance-panel");
        Map<String, Object> analysis = service.analyzeVariance(budget.getId()).getBody();
        if (analysis == null || analysis.isEmpty()) {
            panel.add(new Span(I18n.t("budget.variance.no.data")));
            return panel;
        }

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);

        layout.add(new H4(I18n.t("budget.variance.summary")));
        layout.add(new Span(I18n.t("budget.field.planned") + ": " + formatMoney(asBD(analysis.get("plannedTotal")))));
        layout.add(new Span(I18n.t("budget.field.actual") + ": " + formatMoney(asBD(analysis.get("actualTotal")))));

        BigDecimal variance = asBD(analysis.get("variance"));
        Span varianceSpan = new Span(I18n.t("budget.field.variance") + ": " + formatMoney(variance));
        varianceSpan.getStyle().set("color",
                variance.signum() >= 0 ? "var(--lumo-success-color)" : "var(--lumo-error-color)");
        layout.add(varianceSpan);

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

        NumberField growthField = new NumberField(I18n.t("budget.field.growthRate"));
        growthField.setMin(0.0);
        growthField.setMax(1.0);
        growthField.setStep(0.05);
        growthField.setValue(0.05);
        growthField.setWidth("200px");

        Button simulateBtn = new Button(I18n.t("budget.forecast.simulate"), VaadinIcon.CALC.create());
        simulateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Div resultDiv = new Div();
        resultDiv.setWidthFull();

        simulateBtn.addClickListener(e -> {
            Double rate = growthField.getValue();
            Map<String, Object> forecast = service.forecastBudget(budget.getId(), rate).getBody();
            if (forecast == null || forecast.isEmpty()) {
                resultDiv.setText(I18n.t("budget.forecast.no.data"));
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(I18n.t("budget.field.planned")).append(": ")
                    .append(formatMoney(asBD(forecast.get("forecastPlanned")))).append("<br>");
            sb.append(I18n.t("budget.field.actual")).append(": ")
                    .append(formatMoney(asBD(forecast.get("forecastActual")))).append("<br>");
            sb.append(I18n.t("budget.field.variance")).append(": ")
                    .append(formatMoney(asBD(forecast.get("variance")))).append("<br>");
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
        var response = service.findById(budget.getId());
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            BudgetDto updated = response.getBody();
            budget.setPlannedAmount(updated.getPlannedAmount());
            budget.setActualAmount(updated.getActualAmount());
            budget.setExecutionRate(updated.getExecutionRate());
            budget.setVariance(updated.getVariance());
            budget.setLineItems(updated.getLineItems());
        }
        if (onRefresh != null) onRefresh.run();
    }

    private void updateSummary() {
        summary.removeAll();
        summary.add(new Span(I18n.t("budget.field.planned") + ": " + formatMoney(budget.getPlannedAmount())));
        summary.add(new Span(" | "));
        summary.add(new Span(I18n.t("budget.field.actual") + ": " + formatMoney(budget.getActualAmount())));
        summary.add(new Span(" | "));
        summary.add(new Span(I18n.t("budget.field.executionRate") + ": "
                + (budget.getExecutionRate() != null
                ? budget.getExecutionRate().setScale(1, RoundingMode.HALF_UP) + "%"
                : "0.0%")));
        summary.add(new Span(" | "));
        int nbLines = budget.getLineItems() != null ? budget.getLineItems().size() : 0;
        summary.add(new Span(I18n.t("budget.field.lineItems") + ": " + nbLines));
    }

    private BigDecimal asBD(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal bd) return bd;
        if (value instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        return BigDecimal.ZERO;
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "-";
        String currency = budget.getCurrency() != null && !budget.getCurrency().isBlank()
                ? budget.getCurrency()
                : "EUR";
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " " + currency;
    }

    @Override
    protected boolean onOk() {
        return true;
    }
}