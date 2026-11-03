package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.EnrollmentCapacityReportDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.StatCard;
import eu.isygoit.ui.common.component.StatCardGrid;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCardTable;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@RouteScope
@Route(value = "edyra-pilot/enrollment-capacity", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN"})
public class EnrollmentCapacityView extends ManagementVerticalView implements HasDynamicTitle {

    private final DashboardStatsServiceApi dashboardStatsService;
    private final SchoolYearServiceApi schoolYearService;
    private final ComboBox<SchoolYearMinDto> schoolYearCombo = new ComboBox<>();
    private final Div levelCards = new Div();
    private final Div classCards = new Div();
    private final PilotCardTable<EnrollmentCapacityReportDto.LevelCapacity> levelDisplay =
            new PilotCardTable<>(levelCards, EnrollmentCapacityView.class.getName() + ":levels");
    private final PilotCardTable<EnrollmentCapacityReportDto.ClassCapacity> classDisplay =
            new PilotCardTable<>(classCards, EnrollmentCapacityView.class.getName() + ":classes");
    private final Paragraph thresholdInfo = new Paragraph();
    private final Paragraph unassignedInfo = new Paragraph();
    private final Button refreshButton = new Button(I18n.t("enrollment.capacity.refresh"), VaadinIcon.REFRESH.create());
    private final StatCard confirmedCard = new StatCard(
            VaadinIcon.GROUP, StatCard.Variant.PRIMARY, I18n.t("enrollment.capacity.confirmed"), "—");
    private final StatCard pendingCard = new StatCard(
            VaadinIcon.CLOCK, StatCard.Variant.WARNING, I18n.t("enrollment.capacity.pending"), "—");
    private final StatCard reEnrolledCard = new StatCard(
            VaadinIcon.REFRESH, StatCard.Variant.SUCCESS, I18n.t("enrollment.capacity.re-enrolled"), "—");
    private final StatCard alertCard = new StatCard(
            VaadinIcon.WARNING, StatCard.Variant.WARNING, I18n.t("enrollment.capacity.alert"), "—");
    private final StatCardGrid stats = new StatCardGrid(confirmedCard, pendingCard, reEnrolledCard, alertCard);
    private List<SchoolYearMinDto> schoolYears = List.of();
    private EnrollmentCapacityReportDto currentReport;

    @Autowired
    public EnrollmentCapacityView(DashboardStatsServiceApi dashboardStatsService,
                                  SchoolYearServiceApi schoolYearService) {
        this.dashboardStatsService = dashboardStatsService;
        this.schoolYearService = schoolYearService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("enrollment-capacity-view");

        Div header = new Div();
        header.addClassName("administration-header");
        H2 title = new H2(I18n.t("enrollment.capacity.title"));
        Paragraph subtitle = new Paragraph(I18n.t("enrollment.capacity.subtitle"));
        subtitle.addClassName("administration-subtitle");
        header.add(title, subtitle);

        levelDisplay.configure(this::configureLevelGrid, this::renderCurrent);
        classDisplay.configure(this::configureClassGrid, this::renderCurrent);
        add(header, buildToolbar(), stats, thresholdInfo, unassignedInfo,
                buildSection("enrollment.capacity.levels", levelDisplay, levelCards),
                buildSection("enrollment.capacity.classes", classDisplay, classCards));

        loadSchoolYears();
    }

    private Component buildSection(String titleKey,
                                   PilotCardTable<?> display,
                                   Div cardsContainer) {
        Div section = new Div();
        section.addClassName("admin-section");
        section.addClassName("enrollment-capacity-section");
        H3 title = new H3(I18n.t(titleKey));
        Div heading = new Div(title, display.modeSwitch());
        heading.addClassName("admin-section__header");
        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        section.add(heading, cardsContainer, display.grid());
        return section;
    }

    private HorizontalLayout buildToolbar() {
        schoolYearCombo.setLabel(I18n.t("enrollment.capacity.school.year"));
        schoolYearCombo.setItemLabelGenerator(this::schoolYearLabel);
        schoolYearCombo.setWidth("22rem");
        schoolYearCombo.addClassName("filter-control");
        schoolYearCombo.addValueChangeListener(event -> {
            if (event.isFromClient()) {
                loadReport();
            }
        });

        refreshButton.addClickListener(event -> loadReport());
        Button openEnrollments = new Button(I18n.t("enrollment.capacity.open.enrollments"),
                VaadinIcon.GROUP.create(), event -> UI.getCurrent().navigate("edyra-pilot/enrollments"));
        Button manageCapacities = new Button(I18n.t("enrollment.capacity.manage"),
                VaadinIcon.COG.create(), event -> UI.getCurrent().navigate("edyra-pilot/school-classes"));
        FilterBar filters = new FilterBar();
        filters.addControl(schoolYearCombo, schoolYearCombo::clear);
        filters.setOnRefresh(this::loadReport);
        filters.setOnClear(() -> {
            SchoolYearMinDto currentYear = selectCurrentYear(schoolYears);
            if (currentYear != null) {
                schoolYearCombo.setValue(currentYear);
            }
            loadReport();
        });

        HorizontalLayout toolbar = new HorizontalLayout(filters, refreshButton, openEnrollments, manageCapacities);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setWidthFull();
        toolbar.addClassName("enrollment-capacity-toolbar");
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private boolean configureLevelGrid(Grid<EnrollmentCapacityReportDto.LevelCapacity> grid) {
        grid.addColumn(EnrollmentCapacityReportDto.LevelCapacity::getName)
                .setHeader(I18n.t("enrollment.capacity.level")).setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(EnrollmentCapacityReportDto.LevelCapacity::getConfirmedCount)
                .setHeader(I18n.t("enrollment.capacity.confirmed")).setAutoWidth(true);
        grid.addColumn(EnrollmentCapacityReportDto.LevelCapacity::getReEnrolledCount)
                .setHeader(I18n.t("enrollment.capacity.re-enrolled")).setAutoWidth(true);
        grid.addColumn(EnrollmentCapacityReportDto.LevelCapacity::getPendingCount)
                .setHeader(I18n.t("enrollment.capacity.pending")).setAutoWidth(true);
        grid.addColumn(row -> capacityLabel(row.getCapacity()))
                .setHeader(I18n.t("enrollment.capacity.target")).setAutoWidth(true);
        grid.addColumn(row -> sourceLabel(row.getCapacitySource()))
                .setHeader(I18n.t("enrollment.capacity.source")).setAutoWidth(true);
        grid.addColumn(row -> projectedOccupancyLabel(row.getProjectedOccupancyPercent()))
                .setHeader(I18n.t("enrollment.capacity.projected")).setAutoWidth(true);
        grid.addColumn(row -> alertLabel(row.getAlert()))
                .setHeader(I18n.t("enrollment.capacity.alert")).setAutoWidth(true);
        grid.addColumn(row -> statusBreakdown(row.getEnrollmentCountsByStatus()))
                .setHeader(I18n.t("enrollment.capacity.status.breakdown")).setAutoWidth(true).setFlexGrow(2);
        grid.setWidthFull();
        grid.setHeight("260px");
        return true;
    }

    private boolean configureClassGrid(Grid<EnrollmentCapacityReportDto.ClassCapacity> grid) {
        grid.addColumn(EnrollmentCapacityReportDto.ClassCapacity::getName)
                .setHeader(I18n.t("enrollment.capacity.class")).setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(row -> row.getSchoolLevelName() == null
                        ? dash(row.getSchoolLevel()) : row.getSchoolLevelName())
                .setHeader(I18n.t("enrollment.capacity.level")).setAutoWidth(true);
        grid.addColumn(EnrollmentCapacityReportDto.ClassCapacity::getConfirmedCount)
                .setHeader(I18n.t("enrollment.capacity.confirmed")).setAutoWidth(true);
        grid.addColumn(EnrollmentCapacityReportDto.ClassCapacity::getReEnrolledCount)
                .setHeader(I18n.t("enrollment.capacity.re-enrolled")).setAutoWidth(true);
        grid.addColumn(EnrollmentCapacityReportDto.ClassCapacity::getPendingCount)
                .setHeader(I18n.t("enrollment.capacity.pending")).setAutoWidth(true);
        grid.addColumn(row -> capacityLabel(row.getCapacity()))
                .setHeader(I18n.t("enrollment.capacity.target")).setAutoWidth(true);
        grid.addColumn(row -> sourceLabel(row.getCapacitySource()))
                .setHeader(I18n.t("enrollment.capacity.source")).setAutoWidth(true);
        grid.addColumn(row -> projectedOccupancyLabel(row.getProjectedOccupancyPercent()))
                .setHeader(I18n.t("enrollment.capacity.projected")).setAutoWidth(true);
        grid.addColumn(row -> alertLabel(row.getAlert()))
                .setHeader(I18n.t("enrollment.capacity.alert")).setAutoWidth(true);
        grid.addColumn(row -> statusBreakdown(row.getEnrollmentCountsByStatus()))
                .setHeader(I18n.t("enrollment.capacity.status.breakdown")).setAutoWidth(true).setFlexGrow(2);
        grid.setWidthFull();
        grid.setHeight("360px");
        return true;
    }

    private void loadSchoolYears() {
        try {
            var response = schoolYearService.findAllList();
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("School year service returned no data");
            }
            List<SchoolYearMinDto> years = response.getBody();
            schoolYears = years;
            schoolYearCombo.setItems(years);
            SchoolYearMinDto selected = selectCurrentYear(years);
            if (selected == null) {
                showError(I18n.t("enrollment.capacity.no.school.years"));
                return;
            }
            schoolYearCombo.setValue(selected);
            loadReport();
        } catch (Exception e) {
            log.error("Cannot load school years for enrollment capacity report", e);
            showError(I18n.t("enrollment.capacity.load.error", e.getMessage()));
        }
    }

    private SchoolYearMinDto selectCurrentYear(List<SchoolYearMinDto> years) {
        LocalDate today = LocalDate.now();
        Comparator<SchoolYearMinDto> byStartDate =
                Comparator.comparing(SchoolYearMinDto::getStartDate, Comparator.nullsFirst(Comparator.naturalOrder()));
        return years.stream()
                .filter(year -> year.getStartDate() != null
                        && !today.isBefore(year.getStartDate())
                        && (year.getEndDate() == null || !today.isAfter(year.getEndDate())))
                .max(byStartDate)
                .orElseGet(() -> years.stream().max(byStartDate).orElse(null));
    }

    private String schoolYearLabel(SchoolYearMinDto year) {
        if (year == null) {
            return "";
        }
        String name = year.getName() == null || year.getName().isBlank() ? year.getCode() : year.getName();
        return name == null ? "" : name;
    }

    private void loadReport() {
        SchoolYearMinDto selected = schoolYearCombo.getValue();
        if (selected == null || selected.getCode() == null || selected.getCode().isBlank()) {
            return;
        }
        refreshButton.setEnabled(false);
        try {
            var response = dashboardStatsService.getEnrollmentCapacity(selected.getCode());
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null || response.getBody().getData() == null) {
                throw new IllegalStateException("Capacity report service returned no data");
            }
            render(response.getBody().getData());
        } catch (Exception e) {
            log.error("Cannot load enrollment capacity for school year {}", selected.getCode(), e);
            clearReport();
            showError(I18n.t("enrollment.capacity.load.error", e.getMessage()));
        } finally {
            refreshButton.setEnabled(true);
        }
    }

    private void render(EnrollmentCapacityReportDto report) {
        currentReport = report;
        thresholdInfo.setText(I18n.t("enrollment.capacity.threshold", report.getNearCapacityThresholdPercent()));
        unassignedInfo.setText(I18n.t("enrollment.capacity.unassigned.pending", report.getUnassignedPendingCount()));
        updateStats(report);
        renderCurrent();
    }

    private void renderCurrent() {
        List<EnrollmentCapacityReportDto.LevelCapacity> levels =
                currentReport == null || currentReport.getLevels() == null ? List.of() : currentReport.getLevels();
        List<EnrollmentCapacityReportDto.ClassCapacity> classes =
                currentReport == null || currentReport.getClasses() == null ? List.of() : currentReport.getClasses();
        levelDisplay.render(levels, EnrollmentCapacityCard::new, emptyState());
        classDisplay.render(classes, EnrollmentCapacityCard::new, emptyState());
    }

    private void updateStats(EnrollmentCapacityReportDto report) {
        List<EnrollmentCapacityReportDto.LevelCapacity> levels =
                report.getLevels() == null ? List.of() : report.getLevels();
        List<EnrollmentCapacityReportDto.ClassCapacity> classes =
                report.getClasses() == null ? List.of() : report.getClasses();
        confirmedCard.setValue(Long.toString(levels.stream()
                .mapToLong(EnrollmentCapacityReportDto.LevelCapacity::getConfirmedCount).sum()));
        pendingCard.setValue(Long.toString(levels.stream()
                .mapToLong(EnrollmentCapacityReportDto.LevelCapacity::getPendingCount).sum()));
        reEnrolledCard.setValue(Long.toString(levels.stream()
                .mapToLong(EnrollmentCapacityReportDto.LevelCapacity::getReEnrolledCount).sum()));
        alertCard.setValue(Long.toString(classes.stream()
                .filter(row -> row.getAlert() == EnrollmentCapacityReportDto.CapacityAlert.NEAR_CAPACITY
                        || row.getAlert() == EnrollmentCapacityReportDto.CapacityAlert.AT_CAPACITY
                        || row.getAlert() == EnrollmentCapacityReportDto.CapacityAlert.OVER_CAPACITY)
                .count()));
    }

    private Component emptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");
        empty.add(new Span(I18n.t("common.empty.title")));
        return empty;
    }

    private void clearReport() {
        currentReport = null;
        confirmedCard.setValue("—");
        pendingCard.setValue("—");
        reEnrolledCard.setValue("—");
        alertCard.setValue("—");
        thresholdInfo.setText("");
        unassignedInfo.setText("");
        renderCurrent();
    }

    private String statusBreakdown(Map<String, Long> counts) {
        if (counts == null || counts.isEmpty()) {
            return I18n.t("enrollment.capacity.no.statuses");
        }
        return counts.entrySet().stream()
                .filter(entry -> entry.getValue() != null && entry.getValue() > 0)
                .map(entry -> I18n.t("enrollment.status." + entry.getKey()) + ": " + entry.getValue())
                .reduce((first, second) -> first + " · " + second)
                .orElse(I18n.t("enrollment.capacity.no.statuses"));
    }

    private String capacityLabel(Integer capacity) {
        return capacity == null ? I18n.t("enrollment.capacity.unknown") : capacity.toString();
    }

    private String sourceLabel(EnrollmentCapacityReportDto.CapacitySource source) {
        return I18n.t("enrollment.capacity.source." + (source == null ? "UNKNOWN" : source.name()));
    }

    private String alertLabel(EnrollmentCapacityReportDto.CapacityAlert alert) {
        return I18n.t("enrollment.capacity.alert." + (alert == null ? "UNKNOWN" : alert.name()));
    }

    private String projectedOccupancyLabel(Double value) {
        return value == null
                ? I18n.t("enrollment.capacity.unknown")
                : String.format(Locale.getDefault(), "%.1f%%", value);
    }

    private String dash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private void showError(String message) {
        Notification.show(message, 5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("enrollment.capacity.title");
    }
}
