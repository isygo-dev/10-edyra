package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.StudentGeographicStatsDto;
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
    private EdyraPilotEnrollmentStatusChart enrollmentStatusChart;
    private EdyraPilotOperationalLists operationalLists;
    private EdyraPilotGeographicMapComponent geographicStats;

    public EdyraPilotStatisticsPanel(UI ui,
                                     DashboardStatsServiceApi dashboardStatsService) {
        super(ui);
        this.dashboardStatsService = dashboardStatsService;
        // Initialize all sections with the dashboard service
        overviewStats = new EdyraPilotOverviewStats();
        academicStats = new EdyraPilotAcademicStats();
        enrollmentStatusChart = new EdyraPilotEnrollmentStatusChart();
        resourceStats = new EdyraPilotResourceStats();
        operationalLists = new EdyraPilotOperationalLists();
        geographicStats = new EdyraPilotGeographicMapComponent(EdyraPilotGeographicMapComponent.Presentation.DASHBOARD);

        registerLoadingIndicator(overviewStats);
        registerLoadingIndicator(academicStats);
        registerLoadingIndicator(enrollmentStatusChart);
        registerLoadingIndicator(resourceStats);
        registerLoadingIndicator(operationalLists);
        registerLoadingIndicator(geographicStats);

        Div dashboardGrid = new Div();
        dashboardGrid.addClassName("dashboard-grid");
        dashboardGrid.getStyle().set("display", "grid");
        dashboardGrid.getStyle().set("grid-template-columns", "repeat(12, 1fr)");
        dashboardGrid.getStyle().set("gap", "var(--lumo-space-l)");
        dashboardGrid.getStyle().set("padding", "var(--lumo-space-m)");

        // --- Row 1: overview KPIs (full width now for better impact) -----
        overviewStats.addClassName("dashboard-span-12");
        overviewStats.getStyle().set("grid-column", "span 12");

        // --- Row 2: academic KPIs | enrollment chart ----------------------
        academicStats.addClassName("dashboard-span-8");
        academicStats.getStyle().set("grid-column", "span 8");
        enrollmentStatusChart.addClassName("dashboard-span-4");
        enrollmentStatusChart.getStyle().set("grid-column", "span 4");

        // --- Row 3: resource KPIs + chart ---------------------------------
        resourceStats.addClassName("dashboard-span-12");
        resourceStats.getStyle().set("grid-column", "span 12");

        // --- Row 4: operational lists (left) | geographic map (right) ----
        operationalLists.addClassName("dashboard-span-6");
        operationalLists.getStyle().set("grid-column", "span 6");
        geographicStats.addClassName("dashboard-span-6");
        geographicStats.getStyle().set("grid-column", "span 6");

        overviewStats.setWidthFull();
        academicStats.setWidthFull();
        enrollmentStatusChart.setWidthFull();
        resourceStats.setWidthFull();
        operationalLists.setWidthFull();
        geographicStats.setWidthFull();

        EdyraPilotDashboardStyles.applySurface(overviewStats);
        EdyraPilotDashboardStyles.applySurface(academicStats);
        EdyraPilotDashboardStyles.applySurface(resourceStats);
        EdyraPilotDashboardStyles.applySurface(geographicStats);
        // Note: enrollmentStatusChart and operationalLists apply surface in their own constructor or we do it here
        // Looking at their code, enrollmentStatusChart and operationalLists panels DO call applySurface.
        
        this.addClassName("dashboard-root");
        this.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        this.getStyle().set("min-height", "100vh");

        dashboardGrid.add(
                overviewStats,
                academicStats, enrollmentStatusChart,
                resourceStats,
                operationalLists,
                geographicStats);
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
        loadSection(overviewStats, dashboardStatsService::getExecutiveOverview,
                obj -> overviewStats.loadStatistics((eu.isygoit.dto.data.ExecutiveOverviewStatsDto) obj), generation, remaining);
        loadSection(academicStats, dashboardStatsService::getAcademicStats,
                obj -> academicStats.loadStatistics((eu.isygoit.dto.data.AcademicStatsDto) obj), generation, remaining);
        loadSection(enrollmentStatusChart, () -> dashboardStatsService.getEnrollmentStats(null, null),
                obj -> enrollmentStatusChart.loadStatistics((eu.isygoit.dto.data.EnrollmentStatsDto) obj), generation, remaining);
        loadSection(resourceStats, () -> dashboardStatsService.getFinanceStats(null, null),
                obj -> resourceStats.loadFinanceStatistics((eu.isygoit.dto.data.FinanceStatsDto) obj), generation, remaining);
        // Resource stats also needs staff stats
        loadSection(resourceStats, dashboardStatsService::getStaffStats,
                obj -> resourceStats.loadStaffStatistics((eu.isygoit.dto.data.StaffStatsDto) obj), generation, remaining);
        loadSection(operationalLists, dashboardStatsService::getOperationsStats,
                obj -> operationalLists.loadStatistics((eu.isygoit.dto.data.OperationsStatsDto) obj), generation, remaining);
        loadSection(geographicStats, dashboardStatsService::getStudentGeographicStats,
                obj -> geographicStats.loadStudentStatistics((eu.isygoit.dto.data.StudentGeographicStatsDto) obj), generation, remaining);
        loadSection(geographicStats, dashboardStatsService::getTeacherGeographicStats,
                obj -> geographicStats.loadTeacherStatistics((eu.isygoit.dto.data.TeacherGeographicStatsDto) obj), generation, remaining);
        loadSection(geographicStats, dashboardStatsService::getStaffGeographicStats,
                obj -> geographicStats.loadStaffStatistics((eu.isygoit.dto.data.StaffGeographicStatsDto) obj), generation, remaining);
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

    private <T extends Component & HasComponents> void loadSection(Component component,
                                                            Supplier<org.springframework.http.ResponseEntity<?>> query,
                                                            Consumer<Object> renderer,
                                                            long generation,
                                                            AtomicInteger remaining) {
        loadingIndicators.get(component).setLoading(true);
        ContextAwareAsync.supplyAsync(() -> {
            try {
                Object body = query.get().getBody();
                if (body instanceof eu.isygoit.dto.data.DashboardResponseEnvelopeDto<?> envelope) {
                    return envelope;
                }
                return null;
            } catch (Exception e) {
                log.error("Error fetching dashboard section", e);
                return null;
            }
        }).whenComplete((envelope, failure) -> ui.access(() -> {
            if (generation != loadGeneration.get()) {
                return;
            }
            loadingIndicators.get(component).setLoading(false);
            if (failure != null || envelope == null) {
                log.error("Failed to load {} dashboard statistics", component.getClass().getSimpleName(), failure);
                Notification.show(I18n.t("common.stats.load.error"), 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            } else {
                try {
                    renderer.accept(envelope.getData());
                    if (envelope.getWarnings() != null && !envelope.getWarnings().isEmpty()) {
                        // Optionally show warnings
                        log.warn("Warnings for {}: {}", component.getClass().getSimpleName(), envelope.getWarnings());
                    }
                } catch (RuntimeException ex) {
                    log.error("Failed to render {} dashboard statistics", component.getClass().getSimpleName(), ex);
                }
            }
            if (remaining.decrementAndGet() <= 0) {
                loadingBar.setVisible(false);
                refreshButton.setEnabled(true);
            }
        }));
    }

    private <T extends Component & HasComponents> void loadSection(Component component,
                                                            Supplier<Object> query,
                                                            Consumer<Object> renderer,
                                                            long generation,
                                                            AtomicInteger remaining,
                                                            boolean nonStandard) {
        // Overload for geographicStats which doesn't use the standard envelope yet
        loadingIndicators.get(component).setLoading(true);
        ContextAwareAsync.supplyAsync(query)
                .whenComplete((stats, failure) -> ui.access(() -> {
                    if (generation != loadGeneration.get()) {
                        return;
                    }
                    loadingIndicators.get(component).setLoading(false);
                    if (failure == null) {
                        renderer.accept(stats);
                    }
                    if (remaining.decrementAndGet() <= 0) {
                        loadingBar.setVisible(false);
                        refreshButton.setEnabled(true);
                    }
                }));
    }
}