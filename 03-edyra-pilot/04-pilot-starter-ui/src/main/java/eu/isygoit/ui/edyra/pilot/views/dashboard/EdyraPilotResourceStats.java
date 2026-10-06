package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.storedobject.chart.BarChart;
import com.storedobject.chart.CategoryData;
import com.storedobject.chart.Data;
import com.storedobject.chart.DataType;
import com.storedobject.chart.RectangularCoordinate;
import com.storedobject.chart.SOChart;
import com.storedobject.chart.Tooltip;
import com.storedobject.chart.XAxis;
import com.storedobject.chart.YAxis;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Resources and staff statistics section.
 * Displays resource KPIs and a planned-versus-actual budget chart.
 */
public class EdyraPilotResourceStats extends AbstractStatSection {

    private final DashboardStatsServiceApi dashboardStatsService;

    private StatCard budgetCard;
    private StatCard staffCard;
    private StatCard resourcesCard;
    private StatCard complianceCard;
    private final Div budgetChartContainer = new Div();

    public EdyraPilotResourceStats(DashboardStatsServiceApi dashboardStatsService) {
        super("edyra.pilot.stats.section.resources");
        this.dashboardStatsService = dashboardStatsService;
        EdyraPilotDashboardStyles.applySectionHeader(this, VaadinIcon.CUBE);
        ((HorizontalLayout) getComponentAt(1)).addClassName("dashboard-kpis");

        budgetCard = addCard(VaadinIcon.MONEY, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.budget", null);
        staffCard = addCard(VaadinIcon.USERS, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.staff", null);
        resourcesCard = addCard(VaadinIcon.CUBE, StatCard.Variant.WARNING,
                "edyra.pilot.stats.resources", null);
        complianceCard = addCard(VaadinIcon.SHIELD, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.compliance", null);

        budgetChartContainer.setWidthFull();
        budgetChartContainer.addClassName("edyra-dashboard-resource-stats-budget-chart-container-6d5fff0");
        budgetChartContainer.addClassName("dashboard-chart-container");
        add(budgetChartContainer);
    }

    @Override
    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getResourceStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        setCardValue(budgetCard, String.format(Locale.getDefault(), "%.1f%%", stats.getBudgetUsedPercentage()));
        setCardValue(staffCard, formatCount(stats.getTotalStaff()));
        setCardValue(resourcesCard, formatCount(stats.getTotalResources()));
        setCardValue(complianceCard, String.format(Locale.getDefault(), "%.1f%%", stats.getComplianceRate()));
        renderBudgetTrend(stats.getBudgetTrends());
    }

    private void renderBudgetTrend(List<DashboardStatsDto.BudgetTrend> trends) {
        budgetChartContainer.removeAll();
        H5 chartTitle = new H5(I18n.t("edyra.pilot.stats.budget.trend.title"));
        chartTitle.addClassName("dashboard-card__subtitle");
        budgetChartContainer.add(chartTitle);
        if (trends.isEmpty()) {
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
                .map(trend -> trend.getPlannedAmount().doubleValue()).toArray(Double[]::new)));
        plannedSeries.setName(I18n.t("edyra.pilot.stats.budget.planned"));
        plannedSeries.setColors(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-info-color)"));
        EdyraPilotDashboardStyles.roundBars(plannedSeries, 4);
        plannedSeries.plotOn(coordinate);

        BarChart actualSeries = new BarChart(years, new Data(trends.stream()
                .map(trend -> trend.getActualAmount().doubleValue()).toArray(Double[]::new)));
        actualSeries.setName(I18n.t("edyra.pilot.stats.budget.actual"));
        actualSeries.setColors(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-warning-text-color)"));
        EdyraPilotDashboardStyles.roundBars(actualSeries, 4);
        actualSeries.plotOn(coordinate);

        chart.add(coordinate, plannedSeries, actualSeries);

        DashboardStatsDto.BudgetTrend latest = trends.get(trends.size() - 1);
        VerticalLayout legend = new VerticalLayout();
        legend.setPadding(false);
        legend.setSpacing(false);
        legend.addClassName("dashboard-chart-legend");
        legend.addClassName("dashboard-chart-legend--inline");
        legend.add(EdyraPilotDashboardStyles.chartLegendRow(
                I18n.t("edyra.pilot.stats.budget.planned"), formatAmount(latest.getPlannedAmount().doubleValue()), 4));
        legend.add(EdyraPilotDashboardStyles.chartLegendRow(
                I18n.t("edyra.pilot.stats.budget.actual"), formatAmount(latest.getActualAmount().doubleValue()), 0));

        VerticalLayout chartWithLegend = new VerticalLayout(chart, legend);
        chartWithLegend.setPadding(false);
        chartWithLegend.setSpacing(true);
        chartWithLegend.setWidthFull();
        budgetChartContainer.add(chartWithLegend);
    }

    private String formatCount(long value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }

    private String formatAmount(double value) {
        return NumberFormat.getNumberInstance(Locale.getDefault()).format(value) + " EUR";
    }
}