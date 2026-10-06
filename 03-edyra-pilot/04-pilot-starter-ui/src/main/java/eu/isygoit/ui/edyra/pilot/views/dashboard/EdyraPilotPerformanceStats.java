package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.storedobject.chart.Data;
import com.storedobject.chart.DataType;
import com.storedobject.chart.LineChart;
import com.storedobject.chart.RectangularCoordinate;
import com.storedobject.chart.SOChart;
import com.storedobject.chart.Tooltip;
import com.storedobject.chart.XAxis;
import com.storedobject.chart.YAxis;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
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
        H5 chartTitle = new H5(I18n.t("performance.trend.title"));
        chartTitle.addClassName("dashboard-card__subtitle");
        trendChartContainer.add(chartTitle);
        if (trends.isEmpty()) {
            trendChartContainer.add(EdyraPilotDashboardStyles.emptyState(
                    VaadinIcon.CHART_LINE, I18n.t("performance.chart.noData")));
            return;
        }

        SOChart chart = new SOChart();
        chart.setWidthFull();
        chart.setHeight(EdyraPilotDashboardStyles.DEFAULT_CHART_HEIGHT);
        chart.addClassName("dashboard-chart");
        chart.getElement().setAttribute("aria-label", I18n.t("performance.trend.title"));
        chart.disableDefaultLegend();
        chart.getDefaultTooltip().setType(Tooltip.Type.Axis);

        Number[] years = trends.stream().map(trend -> (Number) trend.getYear()).toArray(Number[]::new);
        Data yearData = new Data(years);
        XAxis xAxis = new XAxis(yearData);
        EdyraPilotDashboardStyles.styleAxis(
                xAxis, I18n.t("performance.trend.year"), false);
        EdyraPilotDashboardStyles.crosshair(xAxis);
        YAxis yAxis = new YAxis(DataType.NUMBER);
        EdyraPilotDashboardStyles.styleAxis(
                yAxis, I18n.t("performance.trend.score"), true);
        yAxis.setMin(0);
        RectangularCoordinate coordinate = new RectangularCoordinate(xAxis, yAxis);

        LineChart averageSeries = new LineChart(yearData, new Data(
                trends.stream().map(trend -> trend.getAverageGrade()).toArray(Double[]::new)));
        averageSeries.setName(I18n.t("performance.trend.average"));
        averageSeries.setSmoothness(true);
        averageSeries.setColors(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-warning-text-color)"));
        averageSeries.plotOn(coordinate);

        LineChart benchmarkSeries = new LineChart(yearData, new Data(
                trends.stream().map(trend -> trend.getBenchmark()).toArray(Double[]::new)));
        benchmarkSeries.setName(I18n.t("performance.trend.benchmark"));
        benchmarkSeries.setSmoothness(true);
        benchmarkSeries.setColors(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-40pct)"));
        benchmarkSeries.plotOn(coordinate);

        chart.add(coordinate, averageSeries, benchmarkSeries);

        DashboardStatsDto.PerformanceTrend latest = trends.get(trends.size() - 1);
        VerticalLayout legend = new VerticalLayout();
        legend.setPadding(false);
        legend.setSpacing(false);
        legend.addClassName("dashboard-chart-legend");
        legend.addClassName("dashboard-chart-legend--inline");
        legend.add(EdyraPilotDashboardStyles.chartLegendRow(
                I18n.t("performance.trend.average"),
                String.format(Locale.getDefault(), "%.1f", latest.getAverageGrade()), 0));
        legend.add(EdyraPilotDashboardStyles.chartLegendRow(
                I18n.t("performance.trend.benchmark"),
                String.format(Locale.getDefault(), "%.1f", latest.getBenchmark()), 5));

        VerticalLayout chartWithLegend = new VerticalLayout(chart, legend);
        chartWithLegend.setPadding(false);
        chartWithLegend.setSpacing(true);
        chartWithLegend.setWidthFull();
        trendChartContainer.add(chartWithLegend);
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