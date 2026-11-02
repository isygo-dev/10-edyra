package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.dto.data.AcademicStatsDto;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Academic management statistics section.
 * Displays: total subjects, timetables, rooms, enrollments.
 */
public class EdyraPilotAcademicStats extends AbstractStatSection {

    private StatCard totalSubjectsCard;
    private StatCard timetablesCard;
    private StatCard roomsCard;
    private StatCard enrollmentsCard;

    public EdyraPilotAcademicStats() {
        super("edyra.pilot.stats.section.academic");
        EdyraPilotDashboardStyles.applySectionHeader(this, VaadinIcon.ACADEMY_CAP);
        HorizontalLayout kpis = (HorizontalLayout) getComponentAt(1);
        kpis.addClassName("dashboard-kpis");
        kpis.getStyle().set("display", "grid");
        kpis.getStyle().set("grid-template-columns", "repeat(auto-fit, minmax(200px, 1fr))");
        kpis.getStyle().set("gap", "var(--lumo-space-l)");
        kpis.getStyle().set("padding", "var(--lumo-space-l)");
        kpis.setWidthFull();

        totalSubjectsCard = addCard(VaadinIcon.BOOK, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.total.subjects", null);
        timetablesCard = addCard(VaadinIcon.CALENDAR_CLOCK, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.timetables", null);
        roomsCard = addCard(VaadinIcon.BUILDING, StatCard.Variant.WARNING,
                "edyra.pilot.stats.rooms", null);
        enrollmentsCard = addCard(VaadinIcon.GROUP, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.enrollments", null);
    }

    @Override
    public void loadStatistics() {
        // Now loaded via parent panel
    }

    public void loadStatistics(AcademicStatsDto stats) {
        setCardValue(totalSubjectsCard, formatCount(stats.getTotalSubjects()));
        setCardValue(timetablesCard, formatCount(stats.getActiveTimetables()));
        setCardValue(roomsCard, formatCount(stats.getTotalRooms()));
        // Note: enrollmentsCard was mapping to activeEnrollments, 
        // which might need to come from EnrollmentStatsDto or we keep it here if available in DTO
        // Actually AcademicStatsDto has totalSubjects, totalRooms, activeTimetables.
        // It's missing activeEnrollments now.
        setCardValue(enrollmentsCard, "—"); 
    }

    private String formatCount(long value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }
}