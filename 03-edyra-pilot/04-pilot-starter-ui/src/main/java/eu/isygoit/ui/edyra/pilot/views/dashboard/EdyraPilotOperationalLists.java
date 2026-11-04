package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.OperationsStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.function.IntConsumer;

public class EdyraPilotOperationalLists extends HorizontalLayout {

    private final VerticalLayout activityList = buildPanel(
            "edyra.pilot.dashboard.activity.title", VaadinIcon.CLOCK);
    private final VerticalLayout enrollmentList = buildPanel(
            "edyra.pilot.dashboard.enrollment.actions.title", VaadinIcon.CLIPBOARD_CHECK);
    private final EdyraPilotListPagination activityPagination = new EdyraPilotListPagination();
    private IntConsumer activityPageChangeHandler = page -> { };

    public EdyraPilotOperationalLists() {
        setWidthFull();
        setSpacing(true);
        addClassName("dashboard-operational-group");
        activityList.setWidthFull();
        enrollmentList.setWidthFull();
        activityPagination.setPageChangeHandler(page -> activityPageChangeHandler.accept(page));
        add(activityList, enrollmentList);
    }

    public void setActivityPageChangeHandler(IntConsumer handler) {
        activityPageChangeHandler = handler == null ? page -> { } : handler;
    }

    public void setActivityPageLoading(boolean loading) {
        activityPagination.setLoading(loading);
    }

    public void loadStatistics() {
        // Now loaded via parent panel
    }

    public void loadStatistics(OperationsStatsDto stats) {
        renderActivities(stats);
        renderAdditionalStats(stats);
    }

    private VerticalLayout buildPanel(String titleKey, VaadinIcon icon) {
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.addClassName("edyra-dashboard-operational-panel");
        EdyraPilotDashboardStyles.applySurface(panel);
        panel.add(EdyraPilotDashboardStyles.sectionHeader(icon, I18n.t(titleKey)));
        return panel;
    }

    private void renderActivities(OperationsStatsDto stats) {
        activityList.removeAll();
        activityList.add(EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.CLOCK, I18n.t("edyra.pilot.dashboard.activity.title")));
        if (stats.getRecentActivities() == null || stats.getRecentActivities().isEmpty()) {
            activityList.add(emptyState("edyra.pilot.dashboard.activity.empty"));
            activityPagination.setPage(stats.getRecentActivitiesPage(),
                    stats.getRecentActivitiesTotalPages());
            activityList.add(activityPagination);
            return;
        }
        VerticalLayout rows = new VerticalLayout();
        rows.setPadding(true);
        rows.setSpacing(false);
        rows.setWidthFull();
        stats.getRecentActivities().forEach(activity -> rows.add(
                buildRow(
                        VaadinIcon.CHECK_CIRCLE,
                        valueOrDash(activity.getActor()),
                        activityAction(activity.getAction()) + " · "
                                + valueOrDash(activity.getDescription()),
                        format(activity.getOccurredAt()))));
        activityList.add(rows);
        activityPagination.setPage(stats.getRecentActivitiesPage(),
                stats.getRecentActivitiesTotalPages());
        activityList.add(activityPagination);
    }

    private void renderAdditionalStats(OperationsStatsDto stats) {
        enrollmentList.removeAll();
        enrollmentList.add(EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.CLIPBOARD_CHECK, I18n.t("edyra.pilot.dashboard.enrollment.actions.title")));

        VerticalLayout rows = new VerticalLayout();
        rows.setPadding(true);
        rows.setSpacing(false);
        rows.setWidthFull();
        // Use this space for room utilization or projects as pending enrollment is missing in OperationsStatsDto
        rows.add(buildRow(VaadinIcon.BUILDING,
                I18n.t("edyra.pilot.dashboard.room.occupancy"),
                formatPercentage(stats.getRoomUtilizationRate()),
                I18n.t("edyra.pilot.dashboard.room.occupancy.basis")));
        rows.add(buildRow(VaadinIcon.ROCKET,
                I18n.t("edyra.pilot.dashboard.projects.active"),
                Long.toString(stats.getActiveProjects()),
                I18n.t("edyra.pilot.dashboard.projects.progress") + " "
                        + formatPercentage(stats.getAverageProjectProgress())));
        enrollmentList.add(rows);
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
        return date == null ? "—" : BidiLtr.wrap(LocaleAwareDateFormat.format(date));
    }

    private String format(LocalDateTime dateTime) {
        return dateTime == null ? "—" : BidiLtr.wrap(LocaleAwareDateFormat.format(dateTime));
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private String formatPercentage(Double value) {
        return value == null ? "—" : String.format(Locale.getDefault(), "%.1f%%", value);
    }
}
