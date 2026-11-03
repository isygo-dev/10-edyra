package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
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
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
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
    private final Grid<EnrollmentCapacityReportDto.LevelCapacity> levelGrid = new Grid<>();
    private final Grid<EnrollmentCapacityReportDto.ClassCapacity> classGrid = new Grid<>();
    private final Paragraph thresholdInfo = new Paragraph();
    private final Paragraph unassignedInfo = new Paragraph();
    private final Button refreshButton = new Button(I18n.t("enrollment.capacity.refresh"), VaadinIcon.REFRESH.create());

    @Autowired
    public EnrollmentCapacityView(DashboardStatsServiceApi dashboardStatsService,
                                  SchoolYearServiceApi schoolYearService) {
        this.dashboardStatsService = dashboardStatsService;
        this.schoolYearService = schoolYearService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("enrollment-capacity-view");

        add(new H2(I18n.t("enrollment.capacity.title")));
        add(new Paragraph(I18n.t("enrollment.capacity.subtitle")));
        add(buildToolbar());
        add(thresholdInfo, unassignedInfo);

        configureLevelGrid();
        configureClassGrid();
        add(new H3(I18n.t("enrollment.capacity.levels")), levelGrid);
        add(new H3(I18n.t("enrollment.capacity.classes")), classGrid);

        loadSchoolYears();
    }

    private HorizontalLayout buildToolbar() {
        schoolYearCombo.setLabel(I18n.t("enrollment.capacity.school.year"));
        schoolYearCombo.setItemLabelGenerator(this::schoolYearLabel);
        schoolYearCombo.setWidth("22rem");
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
        HorizontalLayout toolbar = new HorizontalLayout(schoolYearCombo, refreshButton,
                openEnrollments, manageCapacities);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setWidthFull();
        toolbar.addClassName("enrollment-capacity-toolbar");
        return toolbar;
    }

    private void configureLevelGrid() {
        levelGrid.addColumn(EnrollmentCapacityReportDto.LevelCapacity::getName)
                .setHeader(I18n.t("enrollment.capacity.level")).setAutoWidth(true).setFlexGrow(1);
        levelGrid.addColumn(EnrollmentCapacityReportDto.LevelCapacity::getConfirmedCount)
                .setHeader(I18n.t("enrollment.capacity.confirmed")).setAutoWidth(true);
        levelGrid.addColumn(EnrollmentCapacityReportDto.LevelCapacity::getReEnrolledCount)
                .setHeader(I18n.t("enrollment.capacity.re-enrolled")).setAutoWidth(true);
        levelGrid.addColumn(EnrollmentCapacityReportDto.LevelCapacity::getPendingCount)
                .setHeader(I18n.t("enrollment.capacity.pending")).setAutoWidth(true);
        levelGrid.addColumn(row -> capacityLabel(row.getCapacity()))
                .setHeader(I18n.t("enrollment.capacity.target")).setAutoWidth(true);
        levelGrid.addColumn(row -> sourceLabel(row.getCapacitySource()))
                .setHeader(I18n.t("enrollment.capacity.source")).setAutoWidth(true);
        levelGrid.addColumn(row -> projectedOccupancyLabel(row.getProjectedOccupancyPercent()))
                .setHeader(I18n.t("enrollment.capacity.projected")).setAutoWidth(true);
        levelGrid.addColumn(row -> alertLabel(row.getAlert()))
                .setHeader(I18n.t("enrollment.capacity.alert")).setAutoWidth(true);
        levelGrid.addColumn(row -> statusBreakdown(row.getEnrollmentCountsByStatus()))
                .setHeader(I18n.t("enrollment.capacity.status.breakdown")).setAutoWidth(true).setFlexGrow(2);
        levelGrid.setWidthFull();
        levelGrid.setHeight("260px");
    }

    private void configureClassGrid() {
        classGrid.addColumn(EnrollmentCapacityReportDto.ClassCapacity::getName)
                .setHeader(I18n.t("enrollment.capacity.class")).setAutoWidth(true).setFlexGrow(1);
        classGrid.addColumn(row -> row.getSchoolLevelName() == null
                        ? dash(row.getSchoolLevel()) : row.getSchoolLevelName())
                .setHeader(I18n.t("enrollment.capacity.level")).setAutoWidth(true);
        classGrid.addColumn(EnrollmentCapacityReportDto.ClassCapacity::getConfirmedCount)
                .setHeader(I18n.t("enrollment.capacity.confirmed")).setAutoWidth(true);
        classGrid.addColumn(EnrollmentCapacityReportDto.ClassCapacity::getReEnrolledCount)
                .setHeader(I18n.t("enrollment.capacity.re-enrolled")).setAutoWidth(true);
        classGrid.addColumn(EnrollmentCapacityReportDto.ClassCapacity::getPendingCount)
                .setHeader(I18n.t("enrollment.capacity.pending")).setAutoWidth(true);
        classGrid.addColumn(row -> capacityLabel(row.getCapacity()))
                .setHeader(I18n.t("enrollment.capacity.target")).setAutoWidth(true);
        classGrid.addColumn(row -> sourceLabel(row.getCapacitySource()))
                .setHeader(I18n.t("enrollment.capacity.source")).setAutoWidth(true);
        classGrid.addColumn(row -> projectedOccupancyLabel(row.getProjectedOccupancyPercent()))
                .setHeader(I18n.t("enrollment.capacity.projected")).setAutoWidth(true);
        classGrid.addColumn(row -> alertLabel(row.getAlert()))
                .setHeader(I18n.t("enrollment.capacity.alert")).setAutoWidth(true);
        classGrid.addColumn(row -> statusBreakdown(row.getEnrollmentCountsByStatus()))
                .setHeader(I18n.t("enrollment.capacity.status.breakdown")).setAutoWidth(true).setFlexGrow(2);
        classGrid.setWidthFull();
        classGrid.setHeight("360px");
    }

    private void loadSchoolYears() {
        try {
            var response = schoolYearService.findAllList();
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("School year service returned no data");
            }
            List<SchoolYearMinDto> years = response.getBody();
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
            showError(I18n.t("enrollment.capacity.load.error", e.getMessage()));
        } finally {
            refreshButton.setEnabled(true);
        }
    }

    private void render(EnrollmentCapacityReportDto report) {
        levelGrid.setItems(report.getLevels() == null ? List.of() : report.getLevels());
        classGrid.setItems(report.getClasses() == null ? List.of() : report.getClasses());
        thresholdInfo.setText(I18n.t("enrollment.capacity.threshold", report.getNearCapacityThresholdPercent()));
        unassignedInfo.setText(I18n.t("enrollment.capacity.unassigned.pending", report.getUnassignedPendingCount()));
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
