package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Overview statistics section for EDYRA PILOT dashboard.
 * Displays: total students, total teachers, total classes, attendance rate.
 */
public class EdyraPilotOverviewStats extends AbstractStatSection {

    private final DashboardStatsServiceApi dashboardStatsService;

    private StatCard totalStudentsCard;
    private StatCard totalTeachersCard;
    private StatCard totalClassesCard;
    private StatCard attendanceRateCard;
    private final Div attentionListContainer = new Div();

    public EdyraPilotOverviewStats(DashboardStatsServiceApi dashboardStatsService) {
        super("edyra.pilot.stats.section.overview");
        this.dashboardStatsService = dashboardStatsService;
        EdyraPilotDashboardStyles.applySectionHeader(this, VaadinIcon.CHART);
        ((HorizontalLayout) getComponentAt(1)).addClassName("dashboard-kpis");

        // Initialize cards
        totalStudentsCard = addCard(VaadinIcon.USER, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.total.students", null);
        totalTeachersCard = addCard(VaadinIcon.USER_STAR, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.total.teachers", null);
        totalClassesCard = addCard(VaadinIcon.BOOK, StatCard.Variant.WARNING,
                "edyra.pilot.stats.total.classes", null);
        attendanceRateCard = addCard(VaadinIcon.CHECK_CIRCLE, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.attendance.rate", null);

        attentionListContainer.setWidthFull();
        attentionListContainer.addClassName("dashboard-attention-list");
        add(attentionListContainer);
    }

    @Override
    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getOverviewStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        setCardValue(totalStudentsCard, formatCount(stats.getTotalStudents()));

        setCardValue(totalTeachersCard, formatCount(stats.getTotalTeachers()));

        setCardValue(totalClassesCard, formatCount(stats.getTotalClasses()));

        setCardValue(attendanceRateCard, String.format(Locale.getDefault(), "%.1f%%", stats.getAttendanceRate()));
        renderAttentionList(stats);
    }

    private String formatCount(long value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }

    private void renderAttentionList(DashboardStatsDto stats) {
        attentionListContainer.removeAll();
        H5 title = new H5(I18n.t("edyra.pilot.stats.attention.title"));
        title.addClassName("dashboard-card__subtitle");
        attentionListContainer.add(title);

        VerticalLayout attentionList = new VerticalLayout();
        attentionList.setWidthFull();
        attentionList.setPadding(false);
        attentionList.setSpacing(false);
        attentionList.add(attentionRow(VaadinIcon.CLOCK,
                "edyra.pilot.stats.attention.enrollments", stats.getPendingTasks()));
        attentionList.add(attentionRow(VaadinIcon.WARNING,
                "edyra.pilot.stats.attention.incidents", stats.getActiveIncidents()));
        attentionListContainer.add(attentionList);
    }

    private HorizontalLayout attentionRow(VaadinIcon icon, String labelKey, long count) {
        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.setAlignItems(Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("edyra-dashboard-overview-stats-row-dc38b51");
        row.addClassName("dashboard-row");

        Span label = new Span(I18n.t(labelKey));
        label.addClassName("dashboard-row__title");
        Span value = new Span(formatCount(count));
        value.addClassName("edyra-dashboard-overview-stats-value-16b55a8");
        value.addClassName("dashboard-row__meta");
        var rowIcon = icon.create();
        rowIcon.getElement().setAttribute("aria-hidden", "true");
        rowIcon.addClassName(count > 0 ? "dashboard-icon--warning" : "dashboard-icon--success");
        row.add(rowIcon, label, value);
        row.expand(label);
        return row;
    }
}