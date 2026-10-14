package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;
import lombok.extern.slf4j.Slf4j;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Main dashboard panel combining KPI cards, charts, target comparisons, and operational lists.
 * <p>
 * Layout/visual rules (grid gap, tile spans, spacing) all live in SCSS under
 * .edyra-dashboard-grid / .dashboard-grid / .edyra-dashboard-span-* — no inline
 * getStyle() calls here on purpose.
 */
@Slf4j
public class EdyraPilotStatisticsPanel extends AbstractStatisticsPanel {

    private final DashboardStatsServiceApi dashboardStatsService;
    private final Map<Component, DashboardStatLoadingIndicator> loadingIndicators = new IdentityHashMap<>();
    private final AtomicLong loadGeneration = new AtomicLong();
    private EdyraPilotOverviewStats overviewStats;
    private EdyraPilotAcademicStats academicStats;
    private EdyraPilotResourceStats resourceStats;
    private EdyraPilotPerformanceStats performanceStats;
    private EdyraPilotCommunicationStats communicationStats;
    private EdyraPilotWelcomePanel welcomePanel;
    private EdyraPilotEnrollmentStatusChart enrollmentStatusChart;
    private EdyraPilotGeographicStats geographicStats;
    private EdyraPilotOperationalLists operationalLists;

    public EdyraPilotStatisticsPanel(UI ui,
                                     DashboardStatsServiceApi dashboardStatsService,
                                     StudentServiceApi studentService) {
        super(ui);
        this.dashboardStatsService = dashboardStatsService;
        // Initialize all sections with the dashboard service
        welcomePanel = new EdyraPilotWelcomePanel(dashboardStatsService);
        overviewStats = new EdyraPilotOverviewStats(dashboardStatsService);
        academicStats = new EdyraPilotAcademicStats(dashboardStatsService);
        enrollmentStatusChart = new EdyraPilotEnrollmentStatusChart(dashboardStatsService);
        geographicStats = new EdyraPilotGeographicStats(studentService);
        resourceStats = new EdyraPilotResourceStats(dashboardStatsService);
        performanceStats = new EdyraPilotPerformanceStats(dashboardStatsService);
        communicationStats = new EdyraPilotCommunicationStats(dashboardStatsService);
        operationalLists = new EdyraPilotOperationalLists(dashboardStatsService);

        registerLoadingIndicator(welcomePanel);
        registerLoadingIndicator(overviewStats);
        registerLoadingIndicator(academicStats);
        registerLoadingIndicator(enrollmentStatusChart);
        registerLoadingIndicator(geographicStats);
        registerLoadingIndicator(resourceStats);
        registerLoadingIndicator(performanceStats);
        registerLoadingIndicator(communicationStats);
        registerLoadingIndicator(operationalLists);

        Div dashboardGrid = new Div();
        dashboardGrid.addClassName("edyra-dashboard-grid");
        dashboardGrid.addClassName("dashboard-grid");

        // --- Row 1: welcome banner ---------------------------------------
        welcomePanel.addClassName("edyra-dashboard-span-12");
        welcomePanel.addClassName("dashboard-span-12");

        // --- Row 2: overview KPIs | communication KPIs --------------------
        overviewStats.addClassName("edyra-dashboard-span-8");
        overviewStats.addClassName("dashboard-span-8");
        communicationStats.addClassName("edyra-dashboard-span-4");
        communicationStats.addClassName("dashboard-span-4");

        // --- Row 3: academic KPIs | enrollment chart ----------------------
        academicStats.addClassName("edyra-dashboard-span-8");
        academicStats.addClassName("dashboard-span-8");
        enrollmentStatusChart.addClassName("edyra-dashboard-span-4");
        enrollmentStatusChart.addClassName("dashboard-span-4");

        // --- Row 4: performance (trend + KPI targets, full width) ---------
        performanceStats.addClassName("edyra-dashboard-span-12");
        performanceStats.addClassName("dashboard-span-12");

        // --- Row 5: resource KPIs + chart | geographic map ----------------
        resourceStats.addClassName("edyra-dashboard-span-8");
        resourceStats.addClassName("dashboard-span-8");
        geographicStats.addClassName("edyra-dashboard-span-4");
        geographicStats.addClassName("dashboard-span-4");

        // --- Row 6: operational lists (full width) ------------------------
        operationalLists.addClassName("edyra-dashboard-span-12");
        operationalLists.addClassName("dashboard-span-12");

        overviewStats.setWidthFull();
        academicStats.setWidthFull();
        enrollmentStatusChart.setWidthFull();
        resourceStats.setWidthFull();
        geographicStats.setWidthFull();
        performanceStats.setWidthFull();
        communicationStats.setWidthFull();
        operationalLists.setWidthFull();

        EdyraPilotDashboardStyles.applySurface(overviewStats);
        EdyraPilotDashboardStyles.applySurface(academicStats);
        EdyraPilotDashboardStyles.applySurface(resourceStats);
        EdyraPilotDashboardStyles.applySurface(performanceStats);
        EdyraPilotDashboardStyles.applySurface(communicationStats);
        this.addClassName("edyra-dashboard-statistics-panel");
        this.addClassName("dashboard-root");

        dashboardGrid.add(
                welcomePanel,
                overviewStats, communicationStats,
                academicStats, enrollmentStatusChart,
                performanceStats,
                resourceStats, geographicStats,
                operationalLists);
        add(dashboardGrid);
        loadStatistics();
    }

    @Override
    protected String getTitleKey() {
        return null; // I18n.t("edyra.pilot.stats.title");
    }

    @Override
    protected void buildSections() {
    }

    @Override
    protected void doLoadStatistics() {
        long generation = loadGeneration.get();
        AtomicInteger remaining = new AtomicInteger(9);
        loadSection(welcomePanel, dashboardStatsService::getWelcomeStats,
                welcomePanel::loadStatistics, generation, remaining);
        loadSection(overviewStats, dashboardStatsService::getOverviewStats,
                overviewStats::loadStatistics, generation, remaining);
        loadSection(academicStats, dashboardStatsService::getAcademicStats,
                academicStats::loadStatistics, generation, remaining);
        loadSection(enrollmentStatusChart, dashboardStatsService::getEnrollmentStats,
                enrollmentStatusChart::loadStatistics, generation, remaining);
        loadSection(geographicStats, geographicStats::fetchStatistics,
                geographicStats::loadStatistics, generation, remaining);
        loadSection(resourceStats, dashboardStatsService::getResourceStats,
                resourceStats::loadStatistics, generation, remaining);
        loadSection(performanceStats, dashboardStatsService::getPerformanceStats,
                performanceStats::loadStatistics, generation, remaining);
        loadSection(communicationStats, dashboardStatsService::getCommunicationStats,
                communicationStats::loadStatistics, generation, remaining);
        loadSection(operationalLists, dashboardStatsService::getOperationalStats,
                operationalLists::loadStatistics, generation, remaining);
    }

    @Override
    public void loadStatistics() {
        long generation = loadGeneration.incrementAndGet();
        ui.access(() -> {
            if (generation != loadGeneration.get()) {
                return;
            }
            loadingBar.setVisible(true);
            refreshButton.setEnabled(false);
            doLoadStatistics();
        });
    }

    private <T extends Component & HasComponents> void registerLoadingIndicator(T component) {
        loadingIndicators.put(component, DashboardStatLoadingIndicator.attachTo(component));
    }

    private void loadSection(Component component,
                             Supplier<DashboardStatsDto> query,
                             Consumer<DashboardStatsDto> renderer,
                             long generation,
                             AtomicInteger remaining) {
        loadingIndicators.get(component).setLoading(true);
        ContextAwareAsync.supplyAsync(query)
                .whenComplete((stats, failure) -> ui.access(() -> {
                    if (generation != loadGeneration.get()) {
                        return;
                    }
                    loadingIndicators.get(component).setLoading(false);
                    if (failure != null) {
                        Throwable cause = failure instanceof CompletionException && failure.getCause() != null
                                ? failure.getCause() : failure;
                        log.error("Failed to load {} dashboard statistics",
                                component.getClass().getSimpleName(), cause);
                        Notification.show(I18n.t("common.stats.load.error"), 3000,
                                        Notification.Position.BOTTOM_END)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    } else {
                        try {
                            renderer.accept(stats);
                        } catch (RuntimeException ex) {
                            log.error("Failed to render {} dashboard statistics",
                                    component.getClass().getSimpleName(), ex);
                            Notification.show(I18n.t("common.stats.load.error"), 3000,
                                            Notification.Position.BOTTOM_END)
                                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
                        }
                    }
                    if (remaining.decrementAndGet() == 0) {
                        loadingBar.setVisible(false);
                        refreshButton.setEnabled(true);
                    }
                }));
    }
}