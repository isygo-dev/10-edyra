package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.ChartType;
import com.vaadin.flow.component.charts.model.Configuration;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.charts.model.Legend;
import com.vaadin.flow.component.charts.model.PlotOptionsPie;
import com.vaadin.flow.component.charts.model.Tooltip;
import com.vaadin.flow.component.charts.model.style.Color;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.i18n.I18n;

import java.util.List;

public class EdyraPilotEnrollmentStatusChart extends VerticalLayout {

    private static final List<Color> CHART_COLORS = List.of(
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

        Chart chart = new Chart(ChartType.PIE);
        chart.setWidthFull();
        chart.setHeight("300px");
        chart.addClassName("dashboard-chart");
        chart.getElement().setAttribute("aria-label", I18n.t("edyra.pilot.dashboard.enrollment.mix.title"));

        Configuration configuration = chart.getConfiguration();
        configuration.setLegend(new Legend(false));
        Tooltip tooltip = new Tooltip();
        tooltip.setBackgroundColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-base-color)"));
        tooltip.setBorderColor(EdyraPilotDashboardStyles.resolveChartColor("var(--lumo-contrast-20pct)"));
        tooltip.setStyle(EdyraPilotDashboardStyles.chartTextStyle("var(--lumo-body-text-color)"));
        configuration.setTooltip(tooltip);
        PlotOptionsPie pieOptions = new PlotOptionsPie();
        pieOptions.setInnerSize("58%");
        configuration.setPlotOptions(pieOptions);
        DataSeries statusSeries = new DataSeries();
        VerticalLayout legend = new VerticalLayout();
        legend.setPadding(false);
        legend.setSpacing(false);
        legend.addClassName("dashboard-chart-legend");

        int colorIndex = 0;
        for (DashboardStatsDto.EnrollmentStatusCount status : stats.getEnrollmentStatusBreakdown()) {
            String label = I18n.t("enrollment.status." + status.getStatus());
            int paletteIndex = Math.min(colorIndex, CHART_COLORS.size() - 1);
            DataSeriesItem item = new DataSeriesItem(label, status.getCount());
            item.setColor(CHART_COLORS.get(paletteIndex));
            statusSeries.add(item);
            legend.add(legendRow(label, status.getCount(), paletteIndex));
            colorIndex++;
        }
        configuration.addSeries(statusSeries);

        HorizontalLayout chartLayout = new HorizontalLayout(chart, legend);
        chartLayout.setWidthFull();
        chartLayout.setSpacing(true);
        chartLayout.addClassName("dashboard-enrollment-layout");
        chartContainer.add(chartLayout);
    }

    private HorizontalLayout legendRow(String label, long count, int colorIndex) {
        Div swatch = new Div();
        swatch.addClassName("dashboard-chart-legend__swatch");
        swatch.getElement().setAttribute("data-color", Integer.toString(colorIndex));
        swatch.getElement().setAttribute("aria-hidden", "true");

        Span name = new Span(label);
        name.addClassName("dashboard-chart-legend__label");
        name.getElement().setAttribute("title", label);
        Span value = new Span(Long.toString(count));
        value.addClassName("dashboard-chart-legend__value");

        HorizontalLayout row = new HorizontalLayout(swatch, name, value);
        row.setWidthFull();
        row.setAlignItems(Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("dashboard-chart-legend__row");
        row.expand(name);
        return row;
    }
}
