package eu.isygoit.ui.edyra.studio.views.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ExecutiveOverviewStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Locale;

/**
 * Overview statistics section for EDYRA Studio dashboard.
 * Displays: total students, total teachers, total classes, attendance rate.
 */
public class EdyraStudioOverviewStats extends AbstractStatSection {

    private final Div attentionListContainer = new Div();
    private StatCard totalStudentsCard;
    private StatCard totalTeachersCard;
    private StatCard totalClassesCard;
    private StatCard attendanceRateCard;

    public EdyraStudioOverviewStats() {
        super("edyra.studio.stats.section.overview");
        EdyraStudioDashboardStyles.applySectionHeader(this, VaadinIcon.DASHBOARD);
        HorizontalLayout kpis = (HorizontalLayout) getComponentAt(1);
        kpis.addClassName("dashboard-kpis");
        kpis.setWidthFull();

        // Initialize cards
        totalStudentsCard = addCard(VaadinIcon.USERS, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.total.students", null);
        totalTeachersCard = addCard(VaadinIcon.USER_STAR, StatCard.Variant.SUCCESS,
                "edyra.studio.stats.total.teachers", null);
        totalClassesCard = addCard(VaadinIcon.ACADEMY_CAP, StatCard.Variant.WARNING,
                "edyra.studio.stats.total.classes", null);
        attendanceRateCard = addCard(VaadinIcon.CALENDAR_USER, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.attendance.rate", null);

        attentionListContainer.setWidthFull();
        attentionListContainer.addClassName("dashboard-attention-list");
        add(attentionListContainer);
    }

    @Override
    public void loadStatistics() {
        // Now loaded via parent panel
    }

    public void loadStatistics(ExecutiveOverviewStatsDto stats) {
        setCardValue(totalStudentsCard, formatCount(stats.getTotalStudents()));
        setCardValue(totalTeachersCard, formatCount(stats.getTotalTeachers()));
        setCardValue(totalClassesCard, formatCount(stats.getTotalClasses()));

        if (stats.getAttendanceRate() != null) {
            setCardValue(attendanceRateCard, String.format(Locale.getDefault(), "%.1f%%", stats.getAttendanceRate()));
            attendanceRateCard.getElement().setAttribute("title",
                    I18n.t("edyra.studio.stats.attendance.rate.tooltip") + " "
                            + stats.getAttendancePeriodStart() + " – " + stats.getAttendancePeriodEnd());
        } else {
            setCardValue(attendanceRateCard, "—");
            attendanceRateCard.getElement().setAttribute("title",
                    I18n.t("edyra.studio.stats.attendance.rate.no-data"));
        }
        renderAttentionList(stats);
    }

    private String formatCount(long value) {
        return eu.isygoit.ui.common.component.NumberStyle.integerFormat().format(value);
    }

    private void renderAttentionList(ExecutiveOverviewStatsDto stats) {
        attentionListContainer.removeAll();
        H5 title = new H5(I18n.t("edyra.studio.stats.attention.title"));
        title.addClassName("dashboard-card__subtitle");
        attentionListContainer.add(title);

        VerticalLayout attentionList = new VerticalLayout();
        attentionList.setWidthFull();
        attentionList.setPadding(false);
        attentionList.setSpacing(false);
        attentionList.add(attentionRow(VaadinIcon.CLOCK,
                "edyra.studio.stats.attention.enrollments", stats.getPendingTasks()));
        attentionList.add(attentionRow(VaadinIcon.WARNING,
                "edyra.studio.stats.attention.incidents", stats.getActiveIncidents()));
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