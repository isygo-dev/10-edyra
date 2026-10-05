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
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.DashboardStatsMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.List;
import java.util.Locale;

/**
 * Performance statistics section.
 * Displays headline metrics, historical performance, and current-versus-target KPI comparisons.
 */
public class EdyraPilotPerformanceStats extends AbstractStatSection {

    private final DashboardStatsMockService dashboardStatsService;

    private StatCard avgGradeCard;
    private StatCard successRateCard;
    private StatCard projectsCard;
    private StatCard kpiCard;
    private final Div trendChartContainer = new Div();
    private final Div targetComparisonContainer = new Div();

    public EdyraPilotPerformanceStats(DashboardStatsMockService dashboardStatsService) {
        super("edyra.pilot.stats.section.performance");
        this.dashboardStatsService = dashboardStatsService;

        avgGradeCard = addCard(VaadinIcon.CHART, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.avg.grade", null);
        successRateCard = addCard(VaadinIcon.CHART_LINE, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.success.rate", null);
        projectsCard = addCard(VaadinIcon.ROCKET, StatCard.Variant.WARNING,
                "edyra.pilot.stats.projects", null);
        kpiCard = addCard(VaadinIcon.CALC, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.kpi", null);

        trendChartContainer.setWidth("calc(62% - var(--lumo-space-xs))");
        trendChartContainer.addClassName("edyra-dashboard-performance-stats-trend-chart-container-b90bc98");
        trendChartContainer.addClassName("edyra-dashboard-performance-stats-trend-chart-container-6d5fff0");

        targetComparisonContainer.setWidth("calc(38% - var(--lumo-space-xs))");
        targetComparisonContainer.addClassName(

                "edyra-dashboard-performance-stats-target-comparison-container-b238b6d");
        HorizontalLayout performanceDetails = new HorizontalLayout(
                trendChartContainer, targetComparisonContainer);
        performanceDetails.addClassName("edyra-dashboard-performance-details");
        performanceDetails.setWidthFull();
        performanceDetails.setSpacing(true);
        performanceDetails.addClassName("edyra-dashboard-performance-stats-performance-details-f0298ab");
        add(performanceDetails);
    }

    @Override
    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getPerformanceStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        List<DashboardStatsDto.PerformanceTrend> trends = stats.getPerformanceTrends();
        setCardValue(avgGradeCard, String.format(Locale.getDefault(), "%.1f/20", stats.getAverageGrade()));
        setCardValue(successRateCard, String.format(Locale.getDefault(), "%.1f%%", stats.getAverageSuccessRate()));
        setCardValue(projectsCard, String.valueOf(stats.getActiveProjects()));
        setCardValue(kpiCard, String.valueOf(stats.getActiveKpis()));

        if (trends.size() > 1) {
            DashboardStatsDto.PerformanceTrend previous = trends.get(trends.size() - 2);
            DashboardStatsDto.PerformanceTrend current = trends.get(trends.size() - 1);
            setDelta(avgGradeCard, current.getAverageGrade() - previous.getAverageGrade(), " pts");
            setDelta(successRateCard, current.getSuccessRate() - previous.getSuccessRate(), " pp");
        } else {
            setCardTrend(avgGradeCard, null, StatCard.Trend.NONE);
            setCardTrend(successRateCard, null, StatCard.Trend.NONE);
        }

        renderPerformanceTrend(trends);
        renderKpiTargets(stats.getKpiTargets());
    }

    private void setDelta(StatCard card, double delta, String suffix) {
        StatCard.Trend trend = delta > 0 ? StatCard.Trend.UP
                : delta < 0 ? StatCard.Trend.DOWN : StatCard.Trend.NONE;
        setCardTrend(card, String.format(Locale.getDefault(), "%+.1f%s", delta, suffix), trend);
    }

    private void renderPerformanceTrend(List<DashboardStatsDto.PerformanceTrend> trends) {
        trendChartContainer.removeAll();
        if (trends.isEmpty()) {
            Div emptyState = new Div();
            emptyState.setText(I18n.t("performance.chart.noData"));
            trendChartContainer.add(emptyState);
            return;
        }

        Chart chart = new Chart(ChartType.SPLINE);
        chart.setWidthFull();
        chart.setHeight("320px");

        Configuration configuration = chart.getConfiguration();
        configuration.setTitle(I18n.t("performance.trend.title"));

        XAxis xAxis = new XAxis();
        xAxis.setTitle(I18n.t("performance.trend.year"));
        configuration.addxAxis(xAxis);

        YAxis yAxis = new YAxis();
        yAxis.setTitle(I18n.t("performance.trend.score"));
        configuration.addyAxis(yAxis);

        DataSeries averageSeries = new DataSeries(I18n.t("performance.trend.average"));
        DataSeries benchmarkSeries = new DataSeries(I18n.t("performance.trend.benchmark"));
        trends.forEach(trend -> {
            averageSeries.add(new DataSeriesItem(trend.getYear(), trend.getAverageGrade()));
            benchmarkSeries.add(new DataSeriesItem(trend.getYear(), trend.getBenchmark()));
        });
        configuration.addSeries(averageSeries);
        configuration.addSeries(benchmarkSeries);

        Tooltip tooltip = new Tooltip();
        tooltip.setShared(true);
        configuration.setTooltip(tooltip);
        trendChartContainer.add(chart);
    }

    private void renderKpiTargets(List<DashboardStatsDto.KpiTarget> targets) {
        targetComparisonContainer.removeAll();
        targetComparisonContainer.add(new H5(I18n.t("edyra.pilot.stats.kpi.targets.title")));
        if (targets.isEmpty()) {
            Div emptyState = new Div();
            emptyState.setText(I18n.t("edyra.pilot.stats.kpi.targets.empty"));
            targetComparisonContainer.add(emptyState);
            return;
        }

        VerticalLayout targetList = new VerticalLayout();
        targetList.setWidthFull();
        targetList.setPadding(false);
        targetList.setSpacing(true);
        for (DashboardStatsDto.KpiTarget target : targets) {
            double scale = Math.max(Math.abs(target.getCurrentValue()), Math.abs(target.getTargetValue()));
            VerticalLayout row = new VerticalLayout();
            row.setWidthFull();
            row.setPadding(false);
            row.setSpacing(false);
            row.addClassName("edyra-dashboard-performance-stats-row-dc38b51");

            Span name = new Span(target.getName());
            name.addClassName("edyra-dashboard-performance-stats-name-16b55a8");

            HorizontalLayout comparison = new HorizontalLayout(
                    comparisonColumn(I18n.t("edyra.pilot.stats.kpi.current"),
                            target.getCurrentValue(), target.getUnit(), scale, "primary"),
                    comparisonColumn(I18n.t("edyra.pilot.stats.kpi.target"),
                            target.getTargetValue(), target.getUnit(), scale, "contrast"));
            comparison.setWidthFull();
            comparison.setSpacing(false);

            row.add(name, comparison);
            targetList.add(row);
        }
        targetComparisonContainer.add(targetList);
    }

    private VerticalLayout comparisonColumn(String label, double value, String unit,
                                           double scale, String theme) {
        VerticalLayout column = new VerticalLayout();
        column.setWidth("50%");
        column.setPadding(false);
        column.setSpacing(false);

        Span valueLabel = new Span(label + ": " + formatMetric(value, unit));
        ProgressBar progress = new ProgressBar();
        progress.setMin(0);
        progress.setMax(1);
        progress.setValue(scale == 0 ? 0 : Math.min(1, Math.abs(value) / scale));
        progress.setWidthFull();
        progress.getElement().setAttribute("theme", theme);
        progress.getElement().setAttribute("aria-label", valueLabel.getText());

        column.add(valueLabel, progress);
        return column;
    }

    private String formatMetric(double value, String unit) {
        String formatted = String.format(Locale.getDefault(), "%.1f", value);
        return unit == null || unit.isBlank() ? formatted : formatted + " " + unit;
    }
}