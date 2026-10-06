package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.*;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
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
        if (trends.isEmpty()) {
            budgetChartContainer.add(EdyraPilotDashboardStyles.emptyState(
                    VaadinIcon.CHART, I18n.t("edyra.pilot.stats.budget.trend.empty")));
            return;
        }

        Chart chart = new Chart(ChartType.COLUMN);
        chart.setWidthFull();
        chart.setHeight("260px");
        chart.addClassName("dashboard-chart");
        chart.getElement().setAttribute("aria-label", I18n.t("edyra.pilot.stats.budget.trend.title"));

        Configuration configuration = chart.getConfiguration();
        configuration.setTitle(I18n.t("edyra.pilot.stats.budget.trend.title"));
        configuration.getTitle().setStyle(
                EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-header-text-color)"));

        XAxis xAxis = new XAxis();
        AxisTitle xTitle = new AxisTitle(I18n.t("edyra.pilot.stats.budget.trend.year"));
        xTitle.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-secondary-text-color)"));
        xAxis.setTitle(xTitle);
        xAxis.setLineColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        xAxis.setTickColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        Labels xLabels = new Labels();
        xLabels.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-secondary-text-color)"));
        xAxis.setLabels(xLabels);
        configuration.addxAxis(xAxis);

        YAxis yAxis = new YAxis();
        AxisTitle yTitle = new AxisTitle("EUR");
        yTitle.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-secondary-text-color)"));
        yAxis.setTitle(yTitle);
        yAxis.setLineColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        yAxis.setTickColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        yAxis.setGridLineColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        Labels yLabels = new Labels();
        yLabels.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-secondary-text-color)"));
        yAxis.setLabels(yLabels);
        configuration.addyAxis(yAxis);

        DataSeries plannedSeries = new DataSeries(I18n.t("edyra.pilot.stats.budget.planned"));
        DataSeries actualSeries = new DataSeries(I18n.t("edyra.pilot.stats.budget.actual"));
        trends.forEach(trend -> {
            DataSeriesItem planned = new DataSeriesItem(trend.getYear(), trend.getPlannedAmount().doubleValue());
            planned.setColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-info-color)"));
            plannedSeries.add(planned);

            DataSeriesItem actual = new DataSeriesItem(trend.getYear(), trend.getActualAmount().doubleValue());
            actual.setColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-warning-text-color)"));
            actualSeries.add(actual);
        });
        configuration.addSeries(plannedSeries);
        configuration.addSeries(actualSeries);

        Tooltip tooltip = new Tooltip();
        tooltip.setShared(true);
        tooltip.setBackgroundColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-base-color)"));
        tooltip.setBorderColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-20pct)"));
        tooltip.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-body-text-color)"));
        configuration.setTooltip(tooltip);
        budgetChartContainer.add(chart);
    }

    private String formatCount(long value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }
}