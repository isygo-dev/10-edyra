package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.ChartType;
import com.vaadin.flow.component.charts.model.Configuration;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.charts.model.Tooltip;
import com.vaadin.flow.component.charts.model.XAxis;
import com.vaadin.flow.component.charts.model.YAxis;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.DashboardStatsMockService;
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

    private final DashboardStatsMockService dashboardStatsService;

    private StatCard budgetCard;
    private StatCard staffCard;
    private StatCard resourcesCard;
    private StatCard complianceCard;
    private final Div budgetChartContainer = new Div();

    public EdyraPilotResourceStats(DashboardStatsMockService dashboardStatsService) {
        super("edyra.pilot.stats.section.resources");
        this.dashboardStatsService = dashboardStatsService;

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
        add(budgetChartContainer);
    }

    @Override
    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getDashboardStats());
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
            Div emptyState = new Div();
            emptyState.setText(I18n.t("edyra.pilot.stats.budget.trend.empty"));
            budgetChartContainer.add(emptyState);
            return;
        }

        Chart chart = new Chart(ChartType.COLUMN);
        chart.setWidthFull();
        chart.setHeight("320px");

        Configuration configuration = chart.getConfiguration();
        configuration.setTitle(I18n.t("edyra.pilot.stats.budget.trend.title"));

        XAxis xAxis = new XAxis();
        xAxis.setTitle(I18n.t("edyra.pilot.stats.budget.trend.year"));
        configuration.addxAxis(xAxis);

        YAxis yAxis = new YAxis();
        yAxis.setTitle("EUR");
        configuration.addyAxis(yAxis);

        DataSeries plannedSeries = new DataSeries(I18n.t("edyra.pilot.stats.budget.planned"));
        DataSeries actualSeries = new DataSeries(I18n.t("edyra.pilot.stats.budget.actual"));
        trends.forEach(trend -> {
            plannedSeries.add(new DataSeriesItem(trend.getYear(), trend.getPlannedAmount().doubleValue()));
            actualSeries.add(new DataSeriesItem(trend.getYear(), trend.getActualAmount().doubleValue()));
        });
        configuration.addSeries(plannedSeries);
        configuration.addSeries(actualSeries);

        Tooltip tooltip = new Tooltip();
        tooltip.setShared(true);
        configuration.setTooltip(tooltip);
        budgetChartContainer.add(chart);
    }

    private String formatCount(long value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }
}