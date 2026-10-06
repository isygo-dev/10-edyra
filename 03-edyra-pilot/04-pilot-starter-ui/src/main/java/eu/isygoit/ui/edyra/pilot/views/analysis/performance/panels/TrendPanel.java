package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import com.storedobject.chart.Data;
import com.storedobject.chart.DataType;
import com.storedobject.chart.LineChart;
import com.storedobject.chart.RectangularCoordinate;
import com.storedobject.chart.SOChart;
import com.storedobject.chart.Tooltip;
import com.storedobject.chart.XAxis;
import com.storedobject.chart.YAxis;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.edyra.mock.PerformanceMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.dashboard.EdyraPilotDashboardStyles;

import java.util.Map;

public class TrendPanel extends VerticalLayout {

    private final PerformanceMockService service;
    private final Runnable onUpdateStats;

    private final ComboBox<String> classFilter = new ComboBox<>();
    private final ComboBox<String> subjectFilter = new ComboBox<>();
    private final Div chartContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();

    public TrendPanel(PerformanceMockService service, Runnable onUpdateStats) {
        this.service = service;
        this.onUpdateStats = onUpdateStats;
        setPadding(true);
        setSpacing(true);
        setWidthFull();

        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setSpacing(true);
        toolbar.setAlignItems(Alignment.END);
        toolbar.addClassName("compliance-toolbar");

        classFilter.setLabel(I18n.t("performance.filter.class"));
        classFilter.setItems(service.getAvailableClasses());
        classFilter.setPlaceholder(I18n.t("performance.filter.class.placeholder"));
        classFilter.setClearButtonVisible(true);
        classFilter.addValueChangeListener(e -> refresh());

        subjectFilter.setLabel(I18n.t("performance.filter.subject"));
        subjectFilter.setItems(service.getAvailableSubjects());
        subjectFilter.setPlaceholder(I18n.t("performance.filter.subject.placeholder"));
        subjectFilter.setClearButtonVisible(true);
        subjectFilter.addValueChangeListener(e -> refresh());

        toolbar.add(classFilter, subjectFilter);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");

        chartContainer.setWidthFull();
        chartContainer.addClassName("edyra-analysis-performance-panels-trend-panel-chart-container-7f148d2");
        chartContainer.addClassName("trend-chart-modern");

        add(toolbar, loadingBar, chartContainer);
        refresh();
    }

    public void refresh() {
        showLoading(true);
        try {
            String cls = classFilter.getValue();
            String subject = subjectFilter.getValue();

            var avgByYear = service.getAverageByYear(cls, subject);
            var benchByYear = service.getBenchmarkByYear(cls, subject);

            chartContainer.removeAll();
            H4 chartTitle = new H4(I18n.t("performance.trend.title"));
            chartTitle.addClassName("dashboard-card__title");
            chartContainer.add(chartTitle);

            if (avgByYear.isEmpty()) {
                chartContainer.add(EdyraPilotDashboardStyles.emptyState(
                        VaadinIcon.CHART_LINE, I18n.t("performance.chart.noData")));
                return;
            }

            SOChart chart = buildChart(avgByYear, benchByYear);
            chartContainer.add(chart);
            if (onUpdateStats != null) onUpdateStats.run();

        } catch (Exception e) {
            Notification.show(I18n.t("performance.trend.error", e.getMessage()), 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private SOChart buildChart(Map<Integer, Double> avgByYear, Map<Integer, Double> benchByYear) {
        SOChart chart = new SOChart();
        chart.setWidthFull();
        chart.setHeight("340px");
        chart.getDefaultTooltip().setType(Tooltip.Type.Axis);
        EdyraPilotDashboardStyles.styleLegend(chart);

        var averageEntries = avgByYear.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .toList();
        Data years = new Data(averageEntries.stream()
                .map(entry -> (Number) entry.getKey()).toArray(Number[]::new));
        XAxis xAxis = new XAxis(years);
        EdyraPilotDashboardStyles.styleAxis(xAxis, I18n.t("performance.trend.year"), false);
        EdyraPilotDashboardStyles.crosshair(xAxis);
        YAxis yAxis = new YAxis(DataType.NUMBER);
        EdyraPilotDashboardStyles.styleAxis(yAxis, I18n.t("performance.trend.score"), true);
        RectangularCoordinate coordinate = new RectangularCoordinate(xAxis, yAxis);

        LineChart averageSeries = new LineChart(years, new Data(averageEntries.stream()
                .map(Map.Entry::getValue).toArray(Double[]::new)));
        averageSeries.setName(I18n.t("performance.trend.average"));
        averageSeries.setSmoothness(true);
        averageSeries.plotOn(coordinate);

        if (benchByYear != null && !benchByYear.isEmpty()) {
            var benchmarkEntries = benchByYear.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .toList();
            Data benchmarkYears = new Data(benchmarkEntries.stream()
                    .map(entry -> (Number) entry.getKey()).toArray(Number[]::new));
            LineChart benchmarkSeries = new LineChart(benchmarkYears, new Data(benchmarkEntries.stream()
                    .map(Map.Entry::getValue).toArray(Double[]::new)));
            benchmarkSeries.setName(I18n.t("performance.trend.benchmark"));
            benchmarkSeries.setSmoothness(true);
            benchmarkSeries.plotOn(coordinate);
            chart.add(coordinate, averageSeries, benchmarkSeries);
        } else {
            chart.add(coordinate, averageSeries);
        }
        return chart;
    }

    private void showLoading(boolean show) {
        loadingBar.setVisible(show);
        chartContainer.setVisible(!show);
    }
}