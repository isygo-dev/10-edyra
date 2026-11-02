package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.storedobject.chart.*;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.EnrollmentStatsDto;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;

public class EdyraPilotEnrollmentStatusChart extends VerticalLayout {

    private static final List<AbstractColor> CHART_COLORS = List.of(
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-warning-text-color)"),
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-success-text-color)"),
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-primary-text-color)"),
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-error-text-color)"),
            EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-info-text-color)"));

    private final Div chartContainer = new Div();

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
    }

    public void loadStatistics() {
        // Now loaded via parent panel
    }

    public void loadStatistics(EnrollmentStatsDto stats) {
        render(stats);
    }

    private void render(EnrollmentStatsDto stats) {
        chartContainer.removeAll();
        if (stats.getStatusBreakdown() == null || stats.getStatusBreakdown().isEmpty()) {
            chartContainer.add(EdyraPilotDashboardStyles.emptyState(
                    VaadinIcon.CHART, I18n.t("edyra.pilot.dashboard.enrollment.mix.empty")));
            return;
        }

        SOChart chart = new SOChart();
        chart.setWidthFull();
        chart.setHeight(EdyraPilotDashboardStyles.DEFAULT_CHART_HEIGHT);
        chart.addClassName("dashboard-chart");
        chart.getElement().setAttribute("aria-label", I18n.t("edyra.pilot.dashboard.enrollment.mix.title"));
        chart.disableDefaultLegend();
        chart.getDefaultTooltip().setType(Tooltip.Type.Item);

        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        VerticalLayout legend = new VerticalLayout();
        legend.setPadding(false);
        legend.setSpacing(false);
        legend.addClassName("dashboard-chart-legend");

        int colorIndex = 0;
        for (EnrollmentStatsDto.StatusCount status : stats.getStatusBreakdown()) {
            String label = I18n.t("enrollment.status." + status.getStatus());
            int paletteIndex = Math.min(colorIndex, CHART_COLORS.size() - 1);
            labels.add(label);
            values.add(status.getCount());
            legend.add(EdyraPilotDashboardStyles.chartLegendRow(
                    label, Long.toString(status.getCount()), paletteIndex));
            colorIndex++;
        }
        PieChart statusChart = new PieChart(
                new CategoryData(labels.toArray(String[]::new)),
                new Data(values.toArray(Number[]::new)));
        statusChart.setColors(CHART_COLORS.toArray(AbstractColor[]::new));
        statusChart.setHoleRadius(com.storedobject.chart.Size.percentage(58));
        chart.add(statusChart);

        HorizontalLayout chartLayout = new HorizontalLayout(chart, legend);
        chartLayout.setWidthFull();
        chartLayout.setSpacing(true);
        chartLayout.addClassName("dashboard-enrollment-layout");
        chartContainer.add(chartLayout);
    }
}