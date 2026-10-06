package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.storedobject.chart.AbstractColor;
import com.storedobject.chart.CategoryData;
import com.storedobject.chart.Data;
import com.storedobject.chart.PieChart;
import com.storedobject.chart.SOChart;
import com.storedobject.chart.Tooltip;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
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

    private final DashboardStatsServiceApi dashboardStatsService;
    private final Div chartContainer = new Div();

    public EdyraPilotEnrollmentStatusChart(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        EdyraPilotDashboardStyles.applySurface(this);

        add(EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.CHART, I18n.t("edyra.pilot.dashboard.enrollment.mix.title")));
        chartContainer.setWidthFull();
        chartContainer.addClassName("edyra-dashboard-enrollment-status-chart-chart-container-8d7c423");
        chartContainer.addClassName("dashboard-chart-container");
        add(chartContainer);
    }

    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getEnrollmentStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        render(stats);
    }

    private void render(DashboardStatsDto stats) {
        chartContainer.removeAll();
        if (stats.getEnrollmentStatusBreakdown().isEmpty()) {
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
        for (DashboardStatsDto.EnrollmentStatusCount status : stats.getEnrollmentStatusBreakdown()) {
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