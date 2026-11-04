package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.storedobject.chart.*;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.EnrollmentStatsDto;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;

public class EdyraPilotEnrollmentStatusChart extends VerticalLayout {

    private static final int STATUS_PAGE_SIZE = 5;
    private static final int LEVEL_PAGE_SIZE = 5;
    private static final List<AbstractColor> CHART_COLORS = List.of(
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-warning-text-color)"),
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-success-text-color)"),
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-primary-text-color)"),
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-error-text-color)"),
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-info-text-color)"));

    private final Div chartContainer = new Div();
    private final EdyraPilotListPagination statusPagination = new EdyraPilotListPagination();
    private final EdyraPilotListPagination levelPagination = new EdyraPilotListPagination();
    private EnrollmentStatsDto currentStats;
    private int currentStatusPage;
    private int currentLevelPage;

    public EdyraPilotEnrollmentStatusChart() {
        setWidthFull();
        setPadding(false);
        setSpacing(false);
        EdyraPilotDashboardStyles.applySurface(this);

        add(EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.PIE_CHART, I18n.t("edyra.pilot.dashboard.enrollment.mix.title")));
        chartContainer.setWidthFull();
        chartContainer.addClassName("dashboard-chart-container");
        chartContainer.getStyle().set("padding", "var(--lumo-space-l)");
        add(chartContainer);
        statusPagination.setPageChangeHandler(page -> {
            currentStatusPage = page;
            if (currentStats != null) {
                render(currentStats);
            }
        });
        levelPagination.setPageChangeHandler(page -> {
            currentLevelPage = page;
            if (currentStats != null) {
                render(currentStats);
            }
        });
    }

    public void loadStatistics() {
        // Now loaded via parent panel
    }

    public void loadStatistics(EnrollmentStatsDto stats) {
        currentStats = stats;
        currentStatusPage = 0;
        currentLevelPage = 0;
        render(stats);
    }

    private void render(EnrollmentStatsDto stats) {
        chartContainer.removeAll();
        if (stats.getStatusBreakdown() == null || stats.getStatusBreakdown().isEmpty()) {
            statusPagination.setPage(0, 0);
            chartContainer.add(buildConversionSummary(stats),
                    EdyraPilotDashboardStyles.emptyState(
                            VaadinIcon.CHART, I18n.t("edyra.pilot.dashboard.enrollment.mix.empty")),
                    buildConversionTrend(stats),
                    buildLevelBreakdown(stats));
            return;
        }

        SOChart chart = new SOChart();
        chart.setWidthFull();
        chart.setHeight("240px");
        chart.addClassName("dashboard-chart");
        chart.getElement().setAttribute("aria-label", I18n.t("edyra.pilot.dashboard.enrollment.mix.title"));
        chart.disableDefaultLegend();
        chart.getDefaultTooltip().setType(Tooltip.Type.Item);

        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        VerticalLayout legend = new VerticalLayout();
        legend.setWidthFull();
        legend.setPadding(false);
        legend.setSpacing(false);
        legend.addClassName("dashboard-chart-legend");

        List<EnrollmentStatsDto.StatusCount> statuses = stats.getStatusBreakdown();
        int statusTotalPages = (int) Math.ceil((double) statuses.size() / STATUS_PAGE_SIZE);
        currentStatusPage = Math.min(currentStatusPage, statusTotalPages - 1);
        int statusFromIndex = currentStatusPage * STATUS_PAGE_SIZE;
        int statusToIndex = Math.min(statusFromIndex + STATUS_PAGE_SIZE, statuses.size());
        for (int colorIndex = statusFromIndex; colorIndex < statusToIndex; colorIndex++) {
            EnrollmentStatsDto.StatusCount status = statuses.get(colorIndex);
            String label = I18n.t("enrollment.status." + status.getStatus());
            legend.add(EdyraPilotDashboardStyles.chartLegendRow(
                    label, Long.toString(status.getCount()),
                    Math.min(colorIndex, CHART_COLORS.size() - 1)));
        }
        for (EnrollmentStatsDto.StatusCount status : statuses) {
            labels.add(I18n.t("enrollment.status." + status.getStatus()));
            values.add(status.getCount());
        }
        statusPagination.setPage(currentStatusPage, statusTotalPages);
        legend.add(statusPagination);
        PieChart statusChart = new PieChart(
                new CategoryData(labels.toArray(String[]::new)),
                new Data(values.toArray(Number[]::new)));
        statusChart.setColors(CHART_COLORS.toArray(AbstractColor[]::new));
        statusChart.setHoleRadius(com.storedobject.chart.Size.percentage(58));
        chart.add(statusChart);

        HorizontalLayout chartLayout = new HorizontalLayout(chart, legend);
        chartLayout.setWidthFull();
        chartLayout.setSpacing(true);
        chartLayout.setAlignItems(Alignment.CENTER);
        chartLayout.addClassName("dashboard-enrollment-layout");
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);
        content.setWidthFull();
        content.add(buildConversionSummary(stats), chartLayout, buildConversionTrend(stats),
                buildLevelBreakdown(stats));
        chartContainer.add(content);
    }

    private HorizontalLayout buildConversionSummary(EnrollmentStatsDto stats) {
        HorizontalLayout summary = new HorizontalLayout();
        summary.setWidthFull();
        summary.setAlignItems(Alignment.CENTER);
        summary.addClassName("edyra-dashboard-conversion-summary");
        summary.add(EdyraPilotDashboardStyles.chartLegendRow(
                I18n.t("edyra.pilot.dashboard.enrollment.conversion"),
                stats.getYield() == null ? "—"
                        : String.format(java.util.Locale.getDefault(), "%.1f%%", stats.getYield() * 100), 1));
        summary.add(EdyraPilotDashboardStyles.chartLegendRow(
                I18n.t("edyra.pilot.dashboard.enrollment.change"),
                stats.getYieldChangePoints() == null ? "—"
                        : String.format(java.util.Locale.getDefault(), "%+.1f %s",
                        stats.getYieldChangePoints(), I18n.t("edyra.pilot.dashboard.enrollment.change.unit")), 4));
        summary.getElement().setAttribute("title", I18n.t(
                "edyra.pilot.dashboard.comparison.periods",
                formatRange(stats.getPreviousPeriodStart(), stats.getPreviousPeriodEnd()),
                formatRange(stats.getPeriodStart(), stats.getPeriodEnd())));
        return summary;
    }

    private Component buildConversionTrend(EnrollmentStatsDto stats) {
        if (stats.getYield() == null || stats.getPreviousPeriodYield() == null) {
            VerticalLayout unavailable = new VerticalLayout(
                    EdyraPilotDashboardStyles.emptyState(
                            VaadinIcon.CHART_LINE,
                            I18n.t("edyra.pilot.dashboard.enrollment.trend.unavailable")),
                    new Span(I18n.t("edyra.pilot.dashboard.comparison.periods",
                            formatRange(stats.getPreviousPeriodStart(), stats.getPreviousPeriodEnd()),
                            formatRange(stats.getPeriodStart(), stats.getPeriodEnd()))));
            unavailable.setPadding(false);
            unavailable.setSpacing(false);
            return unavailable;
        }

        CategoryData periods = new CategoryData(
                I18n.t("edyra.pilot.dashboard.enrollment.previous"),
                I18n.t("edyra.pilot.dashboard.enrollment.current"));
        XAxis xAxis = new XAxis(periods);
        EdyraPilotDashboardStyles.styleAxis(xAxis,
                I18n.t("edyra.pilot.dashboard.enrollment.period"), false);
        EdyraPilotDashboardStyles.crosshair(xAxis);
        YAxis yAxis = new YAxis(DataType.NUMBER);
        EdyraPilotDashboardStyles.styleAxis(yAxis, "%", true);
        yAxis.setMin(0);
        yAxis.setMax(100);
        RectangularCoordinate coordinate = new RectangularCoordinate(xAxis, yAxis);

        LineChart series = new LineChart(periods, new Data(new Number[]{
                stats.getPreviousPeriodYield() * 100, stats.getYield() * 100}));
        series.setName(I18n.t("edyra.pilot.dashboard.enrollment.conversion"));
        series.setSmoothness(true);
        Color accent = EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-primary-text-color)");
        series.getLineStyle(true).setColor(accent);
        series.getLineStyle(true).setWidth(3);
        series.getPointSymbol(true).setType(PointSymbolType.CIRCLE);
        series.getPointSymbol(true).setSize(9);
        series.getAreaStyle(true).setColor(accent);
        series.getAreaStyle(true).setOpacity(12);
        series.plotOn(coordinate);

        SOChart chart = new SOChart();
        chart.setWidthFull();
        chart.setHeight("180px");
        chart.addClassName("dashboard-chart");
        chart.getElement().setAttribute("aria-label",
                I18n.t("edyra.pilot.dashboard.enrollment.conversion.trend"));
        chart.disableDefaultLegend();
        chart.getDefaultTooltip().setType(Tooltip.Type.Axis);
        chart.add(coordinate, series);
        VerticalLayout trend = new VerticalLayout(chart,
                new Span(I18n.t("edyra.pilot.dashboard.comparison.periods",
                        formatRange(stats.getPreviousPeriodStart(), stats.getPreviousPeriodEnd()),
                        formatRange(stats.getPeriodStart(), stats.getPeriodEnd()))));
        trend.setPadding(false);
        trend.setSpacing(false);
        return trend;
    }

    private String formatRange(java.time.LocalDate start, java.time.LocalDate end) {
        return start == null || end == null ? "—" : start + " – " + end;
    }

    private Component buildLevelBreakdown(EnrollmentStatsDto stats) {
        if (stats.getEnrollmentByLevel() == null || stats.getEnrollmentByLevel().isEmpty()) {
            levelPagination.setPage(0, 0);
            return new Div();
        }
        H5 title = new H5(I18n.t("edyra.pilot.dashboard.enrollment.levels"));
        title.addClassName("dashboard-card__subtitle");
        VerticalLayout rows = new VerticalLayout();
        rows.setPadding(false);
        rows.setSpacing(false);
        rows.add(title);
        List<EnrollmentStatsDto.LevelCount> levels = stats.getEnrollmentByLevel();
        int totalPages = (int) Math.ceil((double) levels.size() / LEVEL_PAGE_SIZE);
        currentLevelPage = Math.min(currentLevelPage, totalPages - 1);
        int fromIndex = currentLevelPage * LEVEL_PAGE_SIZE;
        int toIndex = Math.min(fromIndex + LEVEL_PAGE_SIZE, levels.size());
        for (int index = fromIndex; index < toIndex; index++) {
            EnrollmentStatsDto.LevelCount level = levels.get(index);
            int colorIndex = index;
            rows.add(EdyraPilotDashboardStyles.chartLegendRow(
                    level.getLevel() == null ? "—" : level.getLevel(),
                    Long.toString(level.getCount()), colorIndex % CHART_COLORS.size()));
        }
        rows.addClassName("edyra-dashboard-level-breakdown");
        levelPagination.setPage(currentLevelPage, totalPages);
        rows.add(levelPagination);
        return rows;
    }
}