package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.ChartType;
import com.vaadin.flow.component.charts.model.Configuration;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.DashboardStatsMockService;
import eu.isygoit.i18n.I18n;

import java.util.Locale;

public class EdyraPilotEnrollmentStatusChart extends VerticalLayout {

    private final DashboardStatsMockService dashboardStatsService;
    private final Div chartContainer = new Div();

    public EdyraPilotEnrollmentStatusChart(DashboardStatsMockService dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        EdyraPilotDashboardStyles.applySurface(this);

        add(new H4(I18n.t("edyra.pilot.dashboard.enrollment.mix.title")));
        chartContainer.setWidthFull();
        chartContainer.addClassName("edyra-dashboard-enrollment-status-chart-chart-container-8d7c423");
        add(chartContainer);
    }

    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getDashboardStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        render(stats);
    }

    private void render(DashboardStatsDto stats) {
        chartContainer.removeAll();
        if (stats.getEnrollmentStatusBreakdown().isEmpty()) {
            Div emptyState = new Div();
            emptyState.setText(I18n.t("edyra.pilot.dashboard.enrollment.mix.empty"));
            chartContainer.add(emptyState);
            return;
        }

        Chart chart = new Chart(ChartType.PIE);
        chart.setWidthFull();
        chart.setHeight("300px");

        Configuration configuration = chart.getConfiguration();
        DataSeries statusSeries = new DataSeries();
        stats.getEnrollmentStatusBreakdown().forEach(status -> statusSeries.add(
                new DataSeriesItem(
                        I18n.t("enrollment.status." + status.getStatus().toLowerCase(Locale.ROOT)),
                        status.getCount())));
        configuration.addSeries(statusSeries);
        chartContainer.add(chart);
    }
}
