package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.OperationsStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.IdentityHashMap;
import java.util.Map;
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

    private static final int RECENT_ACTIVITY_PAGE_SIZE =
            OperationsStatsDto.DEFAULT_RECENT_ACTIVITIES_PAGE_SIZE;

    private final DashboardStatsServiceApi dashboardStatsService;
    private final Map<Component, DashboardStatLoadingIndicator> loadingIndicators = new IdentityHashMap<>();
    private final AtomicLong loadGeneration = new AtomicLong();
    private final AtomicLong operationsPageGeneration = new AtomicLong();
    private final DashboardKpiGlossary kpiGlossary = new DashboardKpiGlossary();
    private EdyraPilotOverviewStats overviewStats;
    private EdyraPilotAcademicStats academicStats;
    private EdyraPilotResourceStats resourceStats;
    private EdyraPilotEnrollmentStatusChart enrollmentStatusChart;
    private EdyraPilotOperationalLists operationalLists;
    private EdyraPilotGeographicMapComponent geographicStats;

    public EdyraPilotStatisticsPanel(UI ui,
                                     DashboardStatsServiceApi dashboardStatsService,
                                     StaffFacadeServiceApi staffService,
                                     RecipientGroupServiceApi recipientGroupService) {
        super(ui);
        this.dashboardStatsService = dashboardStatsService;
        // Initialize all sections with the dashboard service
        overviewStats = new EdyraPilotOverviewStats();
        academicStats = new EdyraPilotAcademicStats();
        enrollmentStatusChart = new EdyraPilotEnrollmentStatusChart();
        resourceStats = new EdyraPilotResourceStats();
        operationalLists = new EdyraPilotOperationalLists(staffService, recipientGroupService);
        operationalLists.setActivityPageChangeHandler(this::loadOperationsPage);
        geographicStats = new EdyraPilotGeographicMapComponent(EdyraPilotGeographicMapComponent.Presentation.DASHBOARD);

        registerLoadingIndicator(overviewStats);
        registerLoadingIndicator(academicStats);
        registerLoadingIndicator(enrollmentStatusChart);
        registerLoadingIndicator(resourceStats);
        registerLoadingIndicator(operationalLists);
        registerLoadingIndicator(geographicStats);

        Div dashboardGrid = new Div();
        dashboardGrid.addClassName("edyra-dashboard-grid");

        // --- Row 1: overview KPIs (full width now for better impact) -----
        overviewStats.addClassName("edyra-dashboard-span-12");

        // --- Row 2: academic KPIs | enrollment chart ----------------------
        academicStats.addClassName("edyra-dashboard-span-8");
        enrollmentStatusChart.addClassName("edyra-dashboard-span-4");

        // --- Row 3: resource KPIs + chart ---------------------------------
        resourceStats.addClassName("edyra-dashboard-span-12");

        // --- Row 4: operational lists (left) | geographic map (right) ----
        operationalLists.addClassName("edyra-dashboard-span-6");
        geographicStats.addClassName("edyra-dashboard-span-6");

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
        this.getStyle().set("min-height", "100vh");

        dashboardGrid.add(
                overviewStats,
                academicStats, enrollmentStatusChart,
                resourceStats,
                operationalLists,
                geographicStats);
        add(kpiGlossary);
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
        loadSection(overviewStats, "overview", "edyra.pilot.stats.section.overview",
                dashboardStatsService::getExecutiveOverview,
                overviewStats::loadStatistics, generation, remaining);
        loadSection(academicStats, "academic", "edyra.pilot.stats.section.academic",
                dashboardStatsService::getAcademicStats,
                academicStats::loadStatistics, generation, remaining);
        loadSection(enrollmentStatusChart, "enrollment", "edyra.pilot.dashboard.enrollment.mix.title",
                () -> dashboardStatsService.getEnrollmentStats(null, null),
                enrollmentStatusChart::loadStatistics, generation, remaining);
        LocalDate today = LocalDate.now();
        loadSection(resourceStats, "finance", "edyra.pilot.stats.section.resources",
                () -> dashboardStatsService.getFinanceComparison(today.getYear(),
                        LocalDate.of(today.getYear(), 1, 1), today),
                resourceStats::loadFinanceComparison, generation, remaining);
        // Resource stats also needs staff stats
        loadSection(resourceStats, "staff", "edyra.pilot.stats.staff",
                dashboardStatsService::getStaffStats,
                resourceStats::loadStaffStatistics, generation, remaining);
        loadSection(operationalLists, "operations", "edyra.pilot.dashboard.kpi.section.operations",
                () -> dashboardStatsService.getOperationsStats(0, RECENT_ACTIVITY_PAGE_SIZE),
                operationalLists::loadStatistics, generation, remaining);
        loadSection(geographicStats, "student-geography", "edyra.pilot.dashboard.kpi.metric.studentsByLocation",
                dashboardStatsService::getStudentGeographicStats,
                geographicStats::loadStudentStatistics, generation, remaining);
        loadSection(geographicStats, "teacher-geography", "edyra.pilot.dashboard.kpi.metric.teachersByLocation",
                dashboardStatsService::getTeacherGeographicStats,
                geographicStats::loadTeacherStatistics, generation, remaining);
        loadSection(geographicStats, "staff-geography", "edyra.pilot.dashboard.kpi.metric.staffByLocation",
                dashboardStatsService::getStaffGeographicStats,
                geographicStats::loadStaffStatistics, generation, remaining);
    }

    @Override
    public void loadStatistics() {
        long generation = loadGeneration.incrementAndGet();
        operationsPageGeneration.incrementAndGet();
        ui.access(() -> {
            if (generation != loadGeneration.get()) {
                return;
            }
            operationalLists.setActivityPageLoading(false);
            loadingBar.setVisible(true);
            refreshButton.setEnabled(false);
            doLoadStatistics();
        });
    }

    private void loadOperationsPage(int page) {
        long dashboardGeneration = loadGeneration.get();
        long requestGeneration = operationsPageGeneration.incrementAndGet();
        DashboardStatLoadingIndicator indicator = loadingIndicators.get(operationalLists);
        indicator.beginLoading();
        operationalLists.setActivityPageLoading(true);

        ContextAwareAsync.supplyAsync(
                        () -> dashboardStatsService.getOperationsStats(page, RECENT_ACTIVITY_PAGE_SIZE))
                .thenApply(response -> {
                    if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                        throw new IllegalStateException(
                                "Dashboard operations request returned no successful response");
                    }
                    eu.isygoit.dto.data.DashboardResponseEnvelopeDto<OperationsStatsDto> envelope = response.getBody();
                    if (envelope == null || envelope.getData() == null) {
                        throw new IllegalStateException("Dashboard operations response did not contain data");
                    }
                    return envelope;
                })
                .whenComplete((envelope, failure) -> ui.access(() -> {
                    indicator.endLoading();
                    if (requestGeneration != operationsPageGeneration.get()) {
                        return;
                    }
                    operationalLists.setActivityPageLoading(false);
                    if (dashboardGeneration != loadGeneration.get()) {
                        return;
                    }
                    if (failure != null) {
                        Throwable cause = failure.getCause() == null ? failure : failure.getCause();
                        log.error("Failed to load recent activity page {}", page, cause);
                        Notification.show(I18n.t("common.stats.load.error"), 3000,
                                        Notification.Position.BOTTOM_END)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                        return;
                    }
                    try {
                        operationalLists.loadStatistics(envelope.getData());
                        kpiGlossary.recordSuccess("operations",
                                "edyra.pilot.dashboard.kpi.section.operations", envelope, LocalDateTime.now());
                        if (envelope.getWarnings() != null && !envelope.getWarnings().isEmpty()) {
                            log.warn("Warnings for operations dashboard statistics: {}", envelope.getWarnings());
                        }
                    } catch (RuntimeException ex) {
                        kpiGlossary.recordFailure("operations", "edyra.pilot.dashboard.kpi.section.operations");
                        log.error("Failed to render recent activity page {}", page, ex);
                        Notification.show(I18n.t("common.stats.load.error"), 3000,
                                        Notification.Position.BOTTOM_END)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    }
                }));
    }

    private <T extends Component & HasComponents> void registerLoadingIndicator(T component) {
        loadingIndicators.put(component, DashboardStatLoadingIndicator.attachTo(component));
    }

    private <T> void loadSection(Component component,
                                 String sectionId,
                                 String sectionLabelKey,
                                 Supplier<ResponseEntity<eu.isygoit.dto.data.DashboardResponseEnvelopeDto<T>>> query,
                                 Consumer<T> renderer,
                                 long generation,
                                 AtomicInteger remaining) {
        loadingIndicators.get(component).beginLoading();
        ContextAwareAsync.supplyAsync(query::get)
                .thenApply(response -> {
                    if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                        throw new IllegalStateException("Dashboard statistics request returned no successful response");
                    }
                    eu.isygoit.dto.data.DashboardResponseEnvelopeDto<T> envelope = response.getBody();
                    if (envelope == null || envelope.getData() == null) {
                        throw new IllegalStateException("Dashboard statistics response did not contain data");
                    }
                    return envelope;
                })
                .whenComplete((envelope, failure) -> ui.access(() -> {
                    loadingIndicators.get(component).endLoading();
                    if (generation != loadGeneration.get()) {
                        return;
                    }
                    try {
                        if (failure != null) {
                            kpiGlossary.recordFailure(sectionId, sectionLabelKey);
                            Throwable cause = failure.getCause() == null ? failure : failure.getCause();
                            log.error("Failed to load {} dashboard statistics",
                                    component.getClass().getSimpleName(), cause);
                            Notification.show(I18n.t("common.stats.load.error"), 3000, Notification.Position.BOTTOM_END)
                                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
                        } else {
                            renderer.accept(envelope.getData());
                            kpiGlossary.recordSuccess(sectionId, sectionLabelKey, envelope, LocalDateTime.now());
                            if (envelope.getWarnings() != null && !envelope.getWarnings().isEmpty()) {
                                log.warn("Warnings for {}: {}", component.getClass().getSimpleName(), envelope.getWarnings());
                            }
                        }
                    } catch (RuntimeException ex) {
                        kpiGlossary.recordFailure(sectionId, sectionLabelKey);
                        log.error("Failed to render {} dashboard statistics", component.getClass().getSimpleName(), ex);
                        Notification.show(I18n.t("common.stats.load.error"), 3000, Notification.Position.BOTTOM_END)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    } finally {
                        if (remaining.decrementAndGet() <= 0) {
                            loadingBar.setVisible(false);
                            refreshButton.setEnabled(true);
                        }
                    }
                }));
    }
}