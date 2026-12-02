package eu.isygoit.ui.edyra.studio.views.dashboard;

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
 * The shared dashboard grid and span classes own the layout; Studio-specific
 * presentation is kept in the Studio SCSS.
 */
@Slf4j
public class EdyraStudioStatisticsPanel extends AbstractStatisticsPanel {

    private static final int RECENT_ACTIVITY_PAGE_SIZE =
            OperationsStatsDto.DEFAULT_RECENT_ACTIVITIES_PAGE_SIZE;

    private final DashboardStatsServiceApi dashboardStatsService;
    private final Map<Component, DashboardStatLoadingIndicator> loadingIndicators = new IdentityHashMap<>();
    private final AtomicLong loadGeneration = new AtomicLong();
    private final AtomicLong operationsPageGeneration = new AtomicLong();
    private final DashboardKpiGlossary kpiGlossary = new DashboardKpiGlossary();
    private EdyraStudioOverviewStats overviewStats;
    private EdyraStudioAcademicStats academicStats;
    private EdyraStudioResourceStats resourceStats;
    private EdyraStudioEnrollmentStatusChart enrollmentStatusChart;
    private EdyraStudioOperationalLists operationalLists;
    private EdyraStudioGeographicMapComponent geographicStats;

    public EdyraStudioStatisticsPanel(UI ui,
                                      DashboardStatsServiceApi dashboardStatsService,
                                      StaffFacadeServiceApi staffService,
                                      RecipientGroupServiceApi recipientGroupService) {
        super(ui);
        this.dashboardStatsService = dashboardStatsService;
        // Initialize all sections with the dashboard service
        overviewStats = new EdyraStudioOverviewStats();
        academicStats = new EdyraStudioAcademicStats();
        enrollmentStatusChart = new EdyraStudioEnrollmentStatusChart();
        resourceStats = new EdyraStudioResourceStats();
        operationalLists = new EdyraStudioOperationalLists(staffService, recipientGroupService);
        operationalLists.setActivityPageChangeHandler(this::loadOperationsPage);
        geographicStats = new EdyraStudioGeographicMapComponent(EdyraStudioGeographicMapComponent.Presentation.DASHBOARD);

        registerLoadingIndicator(overviewStats);
        registerLoadingIndicator(academicStats);
        registerLoadingIndicator(enrollmentStatusChart);
        registerLoadingIndicator(resourceStats);
        registerLoadingIndicator(operationalLists);
        registerLoadingIndicator(geographicStats);

        Div dashboardGrid = new Div();
        dashboardGrid.addClassName("dashboard-grid");

        // --- Row 1: overview KPIs (full width now for better impact) -----
        overviewStats.addClassName("dashboard-span-12");

        // --- Row 2: academic KPIs | enrollment chart ----------------------
        academicStats.addClassName("dashboard-span-8");
        enrollmentStatusChart.addClassName("dashboard-span-4");

        // --- Row 3: resource KPIs + chart ---------------------------------
        resourceStats.addClassName("dashboard-span-12");

        // --- Row 4: operational lists (left) | geographic map (right) ----
        operationalLists.addClassName("dashboard-span-6");
        geographicStats.addClassName("dashboard-span-6");

        overviewStats.setWidthFull();
        academicStats.setWidthFull();
        enrollmentStatusChart.setWidthFull();
        resourceStats.setWidthFull();
        operationalLists.setWidthFull();
        geographicStats.setWidthFull();

        EdyraStudioDashboardStyles.applySurface(overviewStats);
        EdyraStudioDashboardStyles.applySurface(academicStats);
        EdyraStudioDashboardStyles.applySurface(resourceStats);
        EdyraStudioDashboardStyles.applySurface(geographicStats);
        // Note: enrollmentStatusChart and operationalLists apply surface in their own constructor or we do it here
        // Looking at their code, enrollmentStatusChart and operationalLists panels DO call applySurface.

        this.addClassNames("dashboard-root", "edyra-studio-dashboard");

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
        return null; // I18n.t("edyra.studio.stats.title");
    }

    @Override
    protected void buildSections() {
    }

    @Override
    protected void doLoadStatistics() {
        long generation = loadGeneration.get();
        AtomicInteger remaining = new AtomicInteger(9);
        loadSection(overviewStats, "overview", "edyra.studio.stats.section.overview",
                dashboardStatsService::getExecutiveOverview,
                overviewStats::loadStatistics, generation, remaining);
        loadSection(academicStats, "academic", "edyra.studio.stats.section.academic",
                dashboardStatsService::getAcademicStats,
                academicStats::loadStatistics, generation, remaining);
        loadSection(enrollmentStatusChart, "enrollment", "edyra.studio.dashboard.enrollment.mix.title",
                () -> dashboardStatsService.getEnrollmentStats(null, null),
                enrollmentStatusChart::loadStatistics, generation, remaining);
        LocalDate today = LocalDate.now();
        loadSection(resourceStats, "finance", "edyra.studio.stats.section.resources",
                () -> dashboardStatsService.getFinanceComparison(today.getYear(),
                        LocalDate.of(today.getYear(), 1, 1), today),
                resourceStats::loadFinanceComparison, generation, remaining);
        // Resource stats also needs staff stats
        loadSection(resourceStats, "staff", "edyra.studio.stats.staff",
                dashboardStatsService::getStaffStats,
                resourceStats::loadStaffStatistics, generation, remaining);
        loadSection(operationalLists, "operations", "edyra.studio.dashboard.kpi.section.operations",
                () -> dashboardStatsService.getOperationsStats(0, RECENT_ACTIVITY_PAGE_SIZE),
                operationalLists::loadStatistics, generation, remaining);
        loadSection(geographicStats, "student-geography", "edyra.studio.dashboard.kpi.metric.studentsByLocation",
                dashboardStatsService::getStudentGeographicStats,
                geographicStats::loadStudentStatistics, generation, remaining);
        loadSection(geographicStats, "teacher-geography", "edyra.studio.dashboard.kpi.metric.teachersByLocation",
                dashboardStatsService::getTeacherGeographicStats,
                geographicStats::loadTeacherStatistics, generation, remaining);
        loadSection(geographicStats, "staff-geography", "edyra.studio.dashboard.kpi.metric.staffByLocation",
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
            refreshFab.setLoading(true);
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
                                "edyra.studio.dashboard.kpi.section.operations", envelope, LocalDateTime.now());
                        if (envelope.getWarnings() != null && !envelope.getWarnings().isEmpty()) {
                            log.warn("Warnings for operations dashboard statistics: {}", envelope.getWarnings());
                        }
                    } catch (RuntimeException ex) {
                        kpiGlossary.recordFailure("operations", "edyra.studio.dashboard.kpi.section.operations");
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
                            refreshFab.setLoading(false);
                        }
                    }
                }));
    }
}