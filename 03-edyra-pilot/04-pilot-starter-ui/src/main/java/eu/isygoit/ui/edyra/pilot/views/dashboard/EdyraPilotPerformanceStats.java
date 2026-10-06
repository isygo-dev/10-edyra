package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.*;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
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

    private final DashboardStatsServiceApi dashboardStatsService;

    private StatCard avgGradeCard;
    private StatCard successRateCard;
    private StatCard projectsCard;
    private StatCard kpiCard;
    private final Div trendChartContainer = new Div();
    private final Div targetComparisonContainer = new Div();

    public EdyraPilotPerformanceStats(DashboardStatsServiceApi dashboardStatsService) {
        super("edyra.pilot.stats.section.performance");
        this.dashboardStatsService = dashboardStatsService;
        EdyraPilotDashboardStyles.applySectionHeader(this, VaadinIcon.CHART_LINE);
        ((HorizontalLayout) getComponentAt(1)).addClassName("dashboard-kpis");

        avgGradeCard = addCard(VaadinIcon.CHART, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.avg.grade", null);
        successRateCard = addCard(VaadinIcon.CHART_LINE, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.success.rate", null);
        projectsCard = addCard(VaadinIcon.ROCKET, StatCard.Variant.WARNING,
                "edyra.pilot.stats.projects", null);
        kpiCard = addCard(VaadinIcon.CALC, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.kpi", null);

        trendChartContainer.addClassName("edyra-dashboard-performance-stats-trend-chart-container-b90bc98");
        trendChartContainer.addClassName("edyra-dashboard-performance-stats-trend-chart-container-6d5fff0");
        trendChartContainer.addClassName("dashboard-chart-container");

        targetComparisonContainer.addClassName(
                "edyra-dashboard-performance-stats-target-comparison-container-b238b6d");
        targetComparisonContainer.addClassName("dashboard-target-panel");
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
            trendChartContainer.add(EdyraPilotDashboardStyles.emptyState(
                    VaadinIcon.CHART_LINE, I18n.t("performance.chart.noData")));
            return;
        }

        Chart chart = new Chart(ChartType.SPLINE);
        chart.setWidthFull();
        chart.setHeight("260px");
        chart.addClassName("dashboard-chart");
        chart.getElement().setAttribute("aria-label", I18n.t("performance.trend.title"));

        Configuration configuration = chart.getConfiguration();
        configuration.setTitle(I18n.t("performance.trend.title"));
        configuration.getTitle().setStyle(
                EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-header-text-color)"));

        XAxis xAxis = new XAxis();
        AxisTitle xTitle = new AxisTitle(I18n.t("performance.trend.year"));
        xTitle.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-secondary-text-color)"));
        xAxis.setTitle(xTitle);
        xAxis.setLineColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        xAxis.setTickColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        Labels xLabels = new Labels();
        xLabels.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-secondary-text-color)"));
        xAxis.setLabels(xLabels);
        configuration.addxAxis(xAxis);

        YAxis yAxis = new YAxis();
        AxisTitle yTitle = new AxisTitle(I18n.t("performance.trend.score"));
        yTitle.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-secondary-text-color)"));
        yAxis.setTitle(yTitle);
        yAxis.setLineColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        yAxis.setTickColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        yAxis.setGridLineColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-10pct)"));
        Labels yLabels = new Labels();
        yLabels.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-secondary-text-color)"));
        yAxis.setLabels(yLabels);
        configuration.addyAxis(yAxis);

        DataSeries averageSeries = new DataSeries(I18n.t("performance.trend.average"));
        DataSeries benchmarkSeries = new DataSeries(I18n.t("performance.trend.benchmark"));
        trends.forEach(trend -> {
            DataSeriesItem average = new DataSeriesItem(trend.getYear(), trend.getAverageGrade());
            average.setColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-warning-text-color)"));
            averageSeries.add(average);

            DataSeriesItem benchmark = new DataSeriesItem(trend.getYear(), trend.getBenchmark());
            benchmark.setColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-40pct)"));
            benchmarkSeries.add(benchmark);
        });
        configuration.addSeries(averageSeries);
        configuration.addSeries(benchmarkSeries);

        Tooltip tooltip = new Tooltip();
        tooltip.setShared(true);
        tooltip.setBackgroundColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-base-color)"));
        tooltip.setBorderColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-20pct)"));
        tooltip.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-body-text-color)"));
        configuration.setTooltip(tooltip);
        trendChartContainer.add(chart);
    }

    private void renderKpiTargets(List<DashboardStatsDto.KpiTarget> targets) {
        targetComparisonContainer.removeAll();
        targetComparisonContainer.add(EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.CALC, I18n.t("edyra.pilot.stats.kpi.targets.title")));
        if (targets.isEmpty()) {
            targetComparisonContainer.add(EdyraPilotDashboardStyles.emptyState(
                    VaadinIcon.CALC, I18n.t("edyra.pilot.stats.kpi.targets.empty")));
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
            row.addClassName("dashboard-row");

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