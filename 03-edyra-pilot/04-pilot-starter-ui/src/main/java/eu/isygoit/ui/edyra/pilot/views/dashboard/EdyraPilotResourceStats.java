package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.storedobject.chart.*;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.FinanceStatsDto;
import eu.isygoit.dto.data.StaffStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

/**
 * Resources and staff statistics section.
 * Displays resource KPIs and a planned-versus-actual budget chart.
 */
public class EdyraPilotResourceStats extends AbstractStatSection {

    private final Div budgetChartContainer = new Div();
    private StatCard budgetCard;
    private StatCard staffCard;
    private StatCard revenueCard;
    private StatCard actualBudgetCard;
    private final Div revenueComparison = new Div();

    public EdyraPilotResourceStats() {
        super("edyra.pilot.stats.section.resources");
        EdyraPilotDashboardStyles.applySectionHeader(this, VaadinIcon.INSTITUTION);
        HorizontalLayout kpis = (HorizontalLayout) getComponentAt(1);
        kpis.addClassName("dashboard-kpis");
        kpis.getStyle().set("display", "grid");
        kpis.getStyle().set("grid-template-columns", "repeat(auto-fit, minmax(240px, 1fr))");
        kpis.getStyle().set("gap", "var(--lumo-space-l)");
        kpis.getStyle().set("padding", "var(--lumo-space-l)");
        kpis.setWidthFull();

        budgetCard = addCard(VaadinIcon.CASH, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.budget", null);
        staffCard = addCard(VaadinIcon.USERS, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.staff", null);
        revenueCard = addCard(VaadinIcon.CASH, StatCard.Variant.WARNING,
                "edyra.pilot.stats.revenue", null);
        actualBudgetCard = addCard(VaadinIcon.BAR_CHART, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.actual.budget", null);

        revenueComparison.addClassName("edyra-dashboard-finance-comparison");
        revenueComparison.setVisible(false);
        add(revenueComparison);

        budgetChartContainer.setWidthFull();
        budgetChartContainer.addClassName("dashboard-chart-container");
        budgetChartContainer.getStyle().set("padding", "0 var(--lumo-space-l) var(--lumo-space-l) var(--lumo-space-l)");
        add(budgetChartContainer);
    }

    @Override
    public void loadStatistics() {
        // Now loaded via parent panel
    }

    public void loadFinanceStatistics(FinanceStatsDto stats) {
        setCardValue(budgetCard, stats.getBudgetUsedPercentage() == null ? "—"
                : String.format(Locale.getDefault(), "%.1f%%", stats.getBudgetUsedPercentage()));
        setCardValue(revenueCard, formatAmount(stats.getTotalRevenue()));
        setCardValue(actualBudgetCard, formatAmount(stats.getActualBudget()));
        String change = stats.getRevenueChangePercentage() == null
                ? I18n.t("edyra.pilot.dashboard.comparison.unavailable")
                : String.format(Locale.getDefault(), "%+.1f%%", stats.getRevenueChangePercentage());
        revenueComparison.setText(I18n.t("edyra.pilot.dashboard.comparison.summary",
                formatRange(stats.getPreviousPeriodStart(), stats.getPreviousPeriodEnd()),
                formatAmount(stats.getPreviousPeriodRevenue()),
                formatRange(stats.getPeriodStart(), stats.getPeriodEnd()),
                formatAmount(stats.getTotalRevenue()),
                change));
        revenueComparison.setVisible(true);
        revenueCard.getElement().setAttribute("title", I18n.t("edyra.pilot.stats.revenue.change.tooltip") + " "
                + change + " "
                + I18n.t("edyra.pilot.dashboard.comparison.periods",
                formatRange(stats.getPreviousPeriodStart(), stats.getPreviousPeriodEnd()),
                formatRange(stats.getPeriodStart(), stats.getPeriodEnd())));
        renderBudgetTrend(stats.getBudgetTrends());
    }

    public void loadStaffStatistics(StaffStatsDto stats) {
        setCardValue(staffCard, formatCount(stats.getTotalStaff()));
    }

    private void renderBudgetTrend(List<FinanceStatsDto.BudgetTrend> trends) {
        budgetChartContainer.removeAll();
        H5 chartTitle = new H5(I18n.t("edyra.pilot.stats.budget.trend.title"));
        chartTitle.addClassName("dashboard-card__subtitle");
        budgetChartContainer.add(chartTitle);
        if (trends == null || trends.isEmpty()) {
            budgetChartContainer.add(EdyraPilotDashboardStyles.emptyState(
                    VaadinIcon.CHART, I18n.t("edyra.pilot.stats.budget.trend.empty")));
            return;
        }

        SOChart chart = new SOChart();
        chart.setWidthFull();
        chart.setHeight(EdyraPilotDashboardStyles.DEFAULT_CHART_HEIGHT);
        chart.addClassName("dashboard-chart");
        chart.getElement().setAttribute("aria-label", I18n.t("edyra.pilot.stats.budget.trend.title"));
        chart.disableDefaultLegend();
        chart.getDefaultTooltip().setType(Tooltip.Type.Axis);

        CategoryData years = new CategoryData(trends.stream()
                .map(trend -> Integer.toString(trend.getYear())).toArray(String[]::new));
        XAxis xAxis = new XAxis(years);
        EdyraPilotDashboardStyles.styleAxis(
                xAxis, I18n.t("edyra.pilot.stats.budget.trend.year"), false);
        EdyraPilotDashboardStyles.crosshair(xAxis);
        YAxis yAxis = new YAxis(DataType.NUMBER);
        EdyraPilotDashboardStyles.styleAxis(yAxis, "EUR", true);
        yAxis.setMin(0);
        RectangularCoordinate coordinate = new RectangularCoordinate(xAxis, yAxis);

        BarChart plannedSeries = new BarChart(years, new Data(trends.stream()
                .map(trend -> amountValue(trend.getPlannedAmount())).toArray(Double[]::new)));
        plannedSeries.setName(I18n.t("edyra.pilot.stats.budget.planned"));
        plannedSeries.setColors(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-info-color)"));
        EdyraPilotDashboardStyles.roundBars(plannedSeries, 4);
        plannedSeries.plotOn(coordinate);

        BarChart actualSeries = new BarChart(years, new Data(trends.stream()
                .map(trend -> amountValue(trend.getActualAmount())).toArray(Double[]::new)));
        actualSeries.setName(I18n.t("edyra.pilot.stats.budget.actual"));
        actualSeries.setColors(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-warning-text-color)"));
        EdyraPilotDashboardStyles.roundBars(actualSeries, 4);
        actualSeries.plotOn(coordinate);

        chart.add(coordinate, plannedSeries, actualSeries);

        FinanceStatsDto.BudgetTrend latest = trends.get(trends.size() - 1);
        VerticalLayout legend = new VerticalLayout();
        legend.setPadding(false);
        legend.setSpacing(false);
        legend.addClassName("dashboard-chart-legend");
        legend.addClassName("dashboard-chart-legend--inline");
        legend.add(EdyraPilotDashboardStyles.chartLegendRow(
                I18n.t("edyra.pilot.stats.budget.planned"), formatAmount(latest.getPlannedAmount()), 4));
        legend.add(EdyraPilotDashboardStyles.chartLegendRow(
                I18n.t("edyra.pilot.stats.budget.actual"), formatAmount(latest.getActualAmount()), 0));

        VerticalLayout chartWithLegend = new VerticalLayout(chart, legend);
        chartWithLegend.setPadding(false);
        chartWithLegend.setSpacing(true);
        chartWithLegend.setWidthFull();
        budgetChartContainer.add(chartWithLegend);
    }

    private String formatCount(long value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }

    private String formatAmount(BigDecimal value) {
        if (value == null) {
            return "—";
        }
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.getDefault());
        format.setCurrency(Currency.getInstance("EUR"));
        return format.format(value);
    }

    private Double amountValue(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }

    private String formatRange(java.time.LocalDate start, java.time.LocalDate end) {
        return start == null || end == null ? "—" : start + " – " + end;
    }
}