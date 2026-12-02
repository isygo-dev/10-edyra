package eu.isygoit.ui.edyra.studio.views.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.OperationsStatsDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;

@Slf4j
public class EdyraStudioOperationalLists extends HorizontalLayout {

    private final StaffFacadeServiceApi staffService;
    private final RecipientGroupServiceApi recipientGroupService;
    private final VerticalLayout activityList = buildPanel(
            "edyra.studio.dashboard.activity.title", VaadinIcon.CLOCK);
    private final VerticalLayout enrollmentList = buildPanel(
            "edyra.studio.dashboard.enrollment.actions.title", VaadinIcon.CLIPBOARD_CHECK);
    private final EdyraStudioListPagination activityPagination = new EdyraStudioListPagination();
    private IntConsumer activityPageChangeHandler = page -> {
    };
    private Map<String, StaffMinDto> staffByCode = Map.of();
    private Map<String, RecipientGroupMinDto> groupsByCode = Map.of();
    private boolean lookupsLoaded;

    public EdyraStudioOperationalLists(StaffFacadeServiceApi staffService,
                                       RecipientGroupServiceApi recipientGroupService) {
        this.staffService = staffService;
        this.recipientGroupService = recipientGroupService;
        setWidthFull();
        setSpacing(true);
        addClassName("dashboard-operational-group");
        activityList.setWidthFull();
        enrollmentList.setWidthFull();
        activityPagination.setPageChangeHandler(page -> activityPageChangeHandler.accept(page));
        add(activityList, enrollmentList);
    }

    public void setActivityPageChangeHandler(IntConsumer handler) {
        activityPageChangeHandler = handler == null ? page -> {
        } : handler;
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
        EdyraStudioDashboardStyles.applySurface(panel);
        panel.add(EdyraStudioDashboardStyles.sectionHeader(icon, I18n.t(titleKey)));
        return panel;
    }

    private void renderActivities(OperationsStatsDto stats) {
        activityList.removeAll();
        activityList.add(EdyraStudioDashboardStyles.sectionHeader(
                VaadinIcon.CLOCK, I18n.t("edyra.studio.dashboard.activity.title")));
        if (stats.getRecentActivities() == null || stats.getRecentActivities().isEmpty()) {
            activityList.add(emptyState("edyra.studio.dashboard.activity.empty"));
            activityPagination.setPage(stats.getRecentActivitiesPage(),
                    stats.getRecentActivitiesTotalPages());
            activityList.add(activityPagination);
            return;
        }
        ensureLookupsLoaded();
        VerticalLayout rows = new VerticalLayout();
        rows.setPadding(true);
        rows.setSpacing(false);
        rows.setWidthFull();
        stats.getRecentActivities().forEach(activity -> rows.add(
                buildRow(
                        VaadinIcon.CHECK_CIRCLE,
                        senderName(activity.getActor()),
                        activityAction(activity.getAction()) + " · "
                                + valueOrDash(activity.getDescription()),
                        format(activity.getOccurredAt()),
                        activityTooltip(activity))));
        activityList.add(rows);
        activityPagination.setPage(stats.getRecentActivitiesPage(),
                stats.getRecentActivitiesTotalPages());
        activityList.add(activityPagination);
    }

    private void renderAdditionalStats(OperationsStatsDto stats) {
        enrollmentList.removeAll();
        enrollmentList.add(EdyraStudioDashboardStyles.sectionHeader(
                VaadinIcon.CLIPBOARD_CHECK, I18n.t("edyra.studio.dashboard.enrollment.actions.title")));

        VerticalLayout rows = new VerticalLayout();
        rows.setPadding(true);
        rows.setSpacing(false);
        rows.setWidthFull();
        // Use this space for room utilization or projects as pending enrollment is missing in OperationsStatsDto
        rows.add(buildRow(VaadinIcon.BUILDING,
                I18n.t("edyra.studio.dashboard.room.occupancy"),
                formatPercentage(stats.getRoomUtilizationRate()),
                I18n.t("edyra.studio.dashboard.room.occupancy.basis")));
        rows.add(buildRow(VaadinIcon.ROCKET,
                I18n.t("edyra.studio.dashboard.projects.active"),
                Long.toString(stats.getActiveProjects()),
                I18n.t("edyra.studio.dashboard.projects.progress") + " "
                        + formatPercentage(stats.getAverageProjectProgress())));
        enrollmentList.add(rows);
    }

    private HorizontalLayout buildRow(VaadinIcon icon, String title, String detail, String date) {
        return buildRow(icon, title, detail, date, null);
    }

    private HorizontalLayout buildRow(VaadinIcon icon,
                                      String title,
                                      String detail,
                                      String date,
                                      String tooltip) {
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
        titleSpan.getElement().setAttribute("title", tooltip == null ? title : tooltip);
        Span detailSpan = new Span(detail);
        detailSpan.addClassName("edyra-dashboard-list-detail");
        detailSpan.addClassName("dashboard-list-detail");
        detailSpan.addClassName("edyra-dashboard-operational-lists-detail-span-efebeeb");
        detailSpan.getElement().setAttribute("title", tooltip == null ? detail : tooltip);
        VerticalLayout text = new VerticalLayout(titleSpan, detailSpan);
        text.addClassName("edyra-dashboard-list-text");
        text.addClassName("dashboard-list-text");
        text.setPadding(false);
        text.setSpacing(false);

        Span dateSpan = new Span(date);
        dateSpan.addClassName("edyra-dashboard-list-date");
        dateSpan.addClassName("dashboard-list-date");
        dateSpan.addClassName("edyra-dashboard-operational-lists-date-span-85a8c9b");
        dateSpan.getElement().setAttribute("title", tooltip == null ? date : tooltip);
        Icon rowIcon = icon.create();
        rowIcon.getElement().setAttribute("aria-hidden", "true");
        if (tooltip != null) {
            row.getElement().setAttribute("title", tooltip);
            rowIcon.getElement().setAttribute("title", tooltip);
        }
        rowIcon.addClassName(icon == VaadinIcon.CHECK_CIRCLE
                ? "dashboard-icon--success" : "dashboard-icon--warning");
        row.add(rowIcon, text, dateSpan);
        row.expand(text);
        return row;
    }

    private String activityTooltip(OperationsStatsDto.RecentActivity activity) {
        return tooltipLine("edyra.studio.dashboard.activity.tooltip.title",
                valueOrDash(activity.getDescription()))
                + "\n" + tooltipLine("edyra.studio.dashboard.activity.tooltip.sender",
                senderName(activity.getActor()))
                + "\n" + tooltipLine("edyra.studio.dashboard.activity.tooltip.destination",
                destinations(activity.getTargetGroups()))
                + "\n" + tooltipLine("edyra.studio.dashboard.activity.tooltip.sent-at",
                format(activity.getOccurredAt()));
    }

    private String tooltipLine(String key, String value) {
        return I18n.t(key) + ": " + value;
    }

    private String senderName(String code) {
        if (code == null || code.isBlank()) {
            return "—";
        }
        StaffMinDto staff = staffByCode.get(code);
        String firstName = staff == null || staff.getFirstName() == null ? "" : staff.getFirstName();
        String lastName = staff == null || staff.getLastName() == null ? "" : staff.getLastName();
        String fullName = (firstName + " " + lastName).trim();
        if (fullName.isEmpty()) {
            fullName = I18n.t("message.sender.unknown");
        }
        return fullName + " (" + code + ")";
    }

    private String destinations(List<String> targetGroups) {
        if (targetGroups == null || targetGroups.isEmpty()) {
            return "—";
        }
        String result = targetGroups.stream()
                .filter(code -> code != null && !code.isBlank())
                .map(code -> {
                    RecipientGroupMinDto group = groupsByCode.get(code);
                    String name = group == null || group.getName() == null ? "" : group.getName().trim();
                    if (name.isEmpty()) {
                        name = I18n.t("message.destination.unknown");
                    }
                    return name + " (" + code + ")";
                })
                .collect(Collectors.joining(", "));
        return result.isEmpty() ? "—" : result;
    }

    private void ensureLookupsLoaded() {
        if (lookupsLoaded) {
            return;
        }
        lookupsLoaded = true;
        if (staffService != null) {
            try {
                var response = staffService.findAllList();
                if (response != null && response.getBody() != null) {
                    staffByCode = response.getBody().stream()
                            .filter(staff -> staff.getCode() != null)
                            .collect(Collectors.toMap(StaffMinDto::getCode, staff -> staff, (first, ignored) -> first));
                }
            } catch (Exception e) {
                log.warn("Cannot load staff for recent communication tooltips", e);
            }
        }
        if (recipientGroupService != null) {
            try {
                var response = recipientGroupService.findAllList();
                if (response != null && response.getBody() != null) {
                    groupsByCode = response.getBody().stream()
                            .filter(group -> group.getCode() != null)
                            .collect(Collectors.toMap(
                                    RecipientGroupMinDto::getCode, group -> group, (first, ignored) -> first));
                }
            } catch (Exception e) {
                log.warn("Cannot load recipient groups for recent communication tooltips", e);
            }
        }
    }

    private Div emptyState(String key) {
        Div empty = EdyraStudioDashboardStyles.emptyState(VaadinIcon.CLIPBOARD_CHECK, I18n.t(key));
        empty.addClassName("edyra-dashboard-operational-lists-empty-3908568");
        return empty;
    }

    private String statusLabel(String status) {
        return I18n.t("enrollment.status." + status);
    }

    private String activityAction(String action) {
        return action == null ? I18n.t("edyra.studio.dashboard.activity.sent")
                : I18n.t("edyra.studio.dashboard.activity." + action);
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
