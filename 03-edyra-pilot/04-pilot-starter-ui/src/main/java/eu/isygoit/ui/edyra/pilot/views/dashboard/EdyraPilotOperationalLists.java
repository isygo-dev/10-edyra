package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.i18n.I18n;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class EdyraPilotOperationalLists extends HorizontalLayout {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMM", Locale.getDefault());
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.getDefault());

    private final DashboardStatsServiceApi dashboardStatsService;
    private final VerticalLayout activityList = buildPanel(
            "edyra.pilot.dashboard.activity.title", VaadinIcon.CLOCK);
    private final VerticalLayout enrollmentList = buildPanel(
            "edyra.pilot.dashboard.enrollment.actions.title", VaadinIcon.CLIPBOARD_CHECK);

    public EdyraPilotOperationalLists(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setWidthFull();
        setSpacing(true);
        this.addClassName("edyra-dashboard-operational-lists-this-f0298ab");
        addClassName("dashboard-operational-group");
        activityList.addClassName("edyra-dashboard-operational-lists-activity-list-b90bc98");
        enrollmentList.addClassName("edyra-dashboard-operational-lists-enrollment-list-b90bc98");
        add(activityList, enrollmentList);
    }

    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getOperationalStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        renderActivities(stats);
        renderPendingEnrollments(stats);
    }

    private VerticalLayout buildPanel(String titleKey, VaadinIcon icon) {
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(true);
        panel.setSpacing(true);
        panel.addClassName("edyra-dashboard-operational-panel");
        EdyraPilotDashboardStyles.applySurface(panel);
        panel.add(EdyraPilotDashboardStyles.sectionHeader(icon, I18n.t(titleKey)));
        return panel;
    }

    private void renderActivities(DashboardStatsDto stats) {
        activityList.removeAll();
        activityList.add(EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.CLOCK, I18n.t("edyra.pilot.dashboard.activity.title")));
        if (stats.getRecentActivities().isEmpty()) {
            activityList.add(emptyState("edyra.pilot.dashboard.activity.empty"));
            return;
        }
        stats.getRecentActivities().forEach(activity -> activityList.add(
                buildRow(
                        activity.isSuccessful() ? VaadinIcon.CHECK_CIRCLE : VaadinIcon.WARNING,
                        valueOrDash(activity.getActor()),
                        activityAction(activity.getAction()) + " · "
                                + valueOrDash(activity.getDescription()),
                        format(activity.getOccurredAt()))));
    }

    private void renderPendingEnrollments(DashboardStatsDto stats) {
        enrollmentList.removeAll();
        enrollmentList.add(EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.CLIPBOARD_CHECK, I18n.t("edyra.pilot.dashboard.enrollment.actions.title")));
        if (stats.getPendingEnrollmentActions().isEmpty()) {
            enrollmentList.add(emptyState("edyra.pilot.dashboard.enrollment.actions.empty"));
            return;
        }
        stats.getPendingEnrollmentActions().forEach(action -> enrollmentList.add(
                buildRow(
                        VaadinIcon.CLOCK,
                        I18n.t("edyra.pilot.dashboard.enrollment.reference") + " #" + action.getEnrollmentId(),
                        statusLabel(action.getStatus()) + " · " + valueOrDash(action.getSchoolYear()),
                        format(action.getRegistrationDate()))));
    }

    private HorizontalLayout buildRow(VaadinIcon icon, String title, String detail, String date) {
        HorizontalLayout row = new HorizontalLayout();
        row.addClassName("edyra-dashboard-list-row");
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("edyra-dashboard-operational-lists-row-bd8d2aa");
        row.addClassName("dashboard-row");

        Span titleSpan = new Span(title);
        titleSpan.addClassName("edyra-dashboard-list-title");
        titleSpan.addClassName("dashboard-list-title");
        titleSpan.addClassName("edyra-dashboard-operational-lists-title-span-16b55a8");
        titleSpan.getElement().setAttribute("title", title);
        Span detailSpan = new Span(detail);
        detailSpan.addClassName("edyra-dashboard-list-detail");
        detailSpan.addClassName("dashboard-list-detail");
        detailSpan.addClassName("edyra-dashboard-operational-lists-detail-span-efebeeb");
        detailSpan.getElement().setAttribute("title", detail);
        VerticalLayout text = new VerticalLayout(titleSpan, detailSpan);
        text.addClassName("edyra-dashboard-list-text");
        text.addClassName("dashboard-list-text");
        text.setPadding(false);
        text.setSpacing(false);

        Span dateSpan = new Span(date);
        dateSpan.addClassName("edyra-dashboard-list-date");
        dateSpan.addClassName("dashboard-list-date");
        dateSpan.addClassName("edyra-dashboard-operational-lists-date-span-85a8c9b");
        dateSpan.getElement().setAttribute("title", date);
        Icon rowIcon = icon.create();
        rowIcon.getElement().setAttribute("aria-hidden", "true");
        rowIcon.addClassName(icon == VaadinIcon.CHECK_CIRCLE
                ? "dashboard-icon--success" : "dashboard-icon--warning");
        row.add(rowIcon, text, dateSpan);
        row.expand(text);
        return row;
    }

    private Div emptyState(String key) {
        Div empty = EdyraPilotDashboardStyles.emptyState(VaadinIcon.CLIPBOARD_CHECK, I18n.t(key));
        empty.addClassName("edyra-dashboard-operational-lists-empty-3908568");
        return empty;
    }

    private String statusLabel(String status) {
        return I18n.t("enrollment.status." + status);
    }

    private String activityAction(String action) {
        return action == null ? I18n.t("edyra.pilot.dashboard.activity.sent")
                : I18n.t("edyra.pilot.dashboard.activity." + action);
    }

    private String format(LocalDate date) {
        return date == null ? "—" : date.format(DATE_FORMAT);
    }

    private String format(LocalDateTime dateTime) {
        return dateTime == null ? "—" : dateTime.format(DATE_TIME_FORMAT);
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
