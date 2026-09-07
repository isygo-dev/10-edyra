package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.PerformanceService;

// Vaadin Charts imports (ensure Vaadin Charts dependency is present)
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.*;

import java.util.Map;

public class TrendPanel extends VerticalLayout {

    private final PerformanceService service;
    private final Runnable onUpdateStats;

    private final ComboBox<String> classFilter = new ComboBox<>();
    private final ComboBox<String> subjectFilter = new ComboBox<>();
    private final Div chartContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();

    public TrendPanel(PerformanceService service, Runnable onUpdateStats) {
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
        chartContainer.getStyle().set("min-height", "400px");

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

            if (avgByYear.isEmpty()) {
                Div empty = new Div();
                empty.addClassName(LumoUtility.TextAlignment.CENTER);
                empty.addClassName(LumoUtility.Padding.LARGE);
                empty.setText(I18n.t("performance.chart.noData"));
                chartContainer.add(empty);
                return;
            }

            Chart chart = buildChart(avgByYear, benchByYear);
            chartContainer.add(chart);
            if (onUpdateStats != null) onUpdateStats.run();

        } catch (Exception e) {
            Notification.show(I18n.t("performance.trend.error", e.getMessage()), 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private Chart buildChart(Map<Integer, Double> avgByYear, Map<Integer, Double> benchByYear) {
        Chart chart = new Chart(ChartType.LINE);
        chart.setWidthFull();
        chart.setHeight("400px");

        Configuration conf = chart.getConfiguration();
        conf.setTitle(I18n.t("performance.trend.title"));

        // X axis: years
        XAxis x = new XAxis();
        x.setTitle(I18n.t("performance.trend.year"));
        conf.addxAxis(x);

        YAxis y = new YAxis();
        y.setTitle(I18n.t("performance.trend.score"));
        conf.addyAxis(y);

        // Average series
        DataSeries avgSeries = new DataSeries(I18n.t("performance.trend.average"));
        avgByYear.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> avgSeries.add(new DataSeriesItem(e.getKey(), e.getValue())));
        conf.addSeries(avgSeries);

        // Benchmark series if present
        if (benchByYear != null && !benchByYear.isEmpty()) {
            DataSeries benchSeries = new DataSeries(I18n.t("performance.trend.benchmark"));
            benchByYear.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(e -> benchSeries.add(new DataSeriesItem(e.getKey(), e.getValue())));
            conf.addSeries(benchSeries);
        }

        // Tooltip
        Tooltip tooltip = new Tooltip();
        tooltip.setShared(true);
        conf.setTooltip(tooltip);

        return chart;
    }

    private void showLoading(boolean show) {
        loadingBar.setVisible(show);
        chartContainer.setVisible(!show);
    }
}