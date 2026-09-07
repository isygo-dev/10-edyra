package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.PerformanceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.PerformanceService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TrendPanel extends VerticalLayout {

    private final PerformanceService service;
    private final Runnable onUpdateStats;

    private final ComboBox<String> classFilter = new ComboBox<>();
    private final ComboBox<String> subjectFilter = new ComboBox<>();
    private final Div chartContainer = new Div();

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

        chartContainer.setWidthFull();
        chartContainer.getStyle().set("min-height", "300px");
        add(toolbar, chartContainer);

        refresh();
    }

    public void refresh() {
        String cls = classFilter.getValue();
        String subject = subjectFilter.getValue();

        List<PerformanceDto> allData = service.filter(null, cls, subject);

        Map<Integer, Double> avgByYear = allData.stream()
                .collect(Collectors.groupingBy(
                        PerformanceDto::getYear,
                        Collectors.averagingDouble(PerformanceDto::getAverageScore)
                ));

        chartContainer.removeAll();

        if (avgByYear.isEmpty()) {
            chartContainer.add(new Span(I18n.t("performance.chart.noData")));
            return;
        }

        Div chart = buildModernTrendChart(avgByYear);
        chartContainer.add(chart);
        if (onUpdateStats != null) onUpdateStats.run();
    }

    private Div buildModernTrendChart(Map<Integer, Double> data) {
        Div wrapper = new Div();
        wrapper.addClassName("trend-chart-modern");

        Span title = new Span(I18n.t("performance.trend.title"));
        title.addClassName("trend-title");
        wrapper.add(title);

        Div barsContainer = new Div();
        barsContainer.addClassName("bars-container-modern");

        double max = data.values().stream().mapToDouble(v -> v).max().orElse(1.0);
        double min = data.values().stream().mapToDouble(v -> v).min().orElse(0.0);
        double range = max - min;
        if (range < 1) range = 1;

        var sortedEntries = data.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .toList();

        for (var entry : sortedEntries) {
            int year = entry.getKey();
            double value = entry.getValue();

            Div barGroup = new Div();
            barGroup.addClassName("bar-group-modern");

            Span valueLabel = new Span(String.format("%.1f", value));
            valueLabel.addClassName("bar-value-modern");

            Div bar = new Div();
            double heightPercent = ((value - min) / range) * 100;
            if (heightPercent < 5) heightPercent = 5;
            bar.addClassName("bar-modern");
            bar.getStyle().set("height", heightPercent + "%");

            Span yearLabel = new Span(String.valueOf(year));
            yearLabel.addClassName("bar-label-modern");

            barGroup.add(valueLabel, bar, yearLabel);
            barsContainer.add(barGroup);
        }

        wrapper.add(barsContainer);
        return wrapper;
    }
}