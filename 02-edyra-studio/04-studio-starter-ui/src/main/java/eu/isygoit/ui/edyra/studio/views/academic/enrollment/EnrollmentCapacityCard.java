package eu.isygoit.ui.edyra.studio.views.academic.enrollment;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import eu.isygoit.dto.data.EnrollmentCapacityReportDto;
import eu.isygoit.i18n.I18n;

import java.util.Map;

public class EnrollmentCapacityCard extends Div {

    public EnrollmentCapacityCard(EnrollmentCapacityReportDto.LevelCapacity level) {
        this(level.getName(), null, level.getConfirmedCount(), level.getReEnrolledCount(),
                level.getPendingCount(), level.getCapacity(), level.getCapacitySource(),
                level.getProjectedOccupancyPercent(), level.getAlert(), level.getEnrollmentCountsByStatus());
    }

    public EnrollmentCapacityCard(EnrollmentCapacityReportDto.ClassCapacity schoolClass) {
        this(schoolClass.getName(), schoolClass.getSchoolLevelName() == null
                        ? schoolClass.getSchoolLevel() : schoolClass.getSchoolLevelName(),
                schoolClass.getConfirmedCount(), schoolClass.getReEnrolledCount(), schoolClass.getPendingCount(),
                schoolClass.getCapacity(), schoolClass.getCapacitySource(),
                schoolClass.getProjectedOccupancyPercent(), schoolClass.getAlert(),
                schoolClass.getEnrollmentCountsByStatus());
    }

    private EnrollmentCapacityCard(String name, String level, long confirmed, long reEnrolled, long pending,
                                   Integer capacity, EnrollmentCapacityReportDto.CapacitySource source,
                                   Double projectedOccupancy, EnrollmentCapacityReportDto.CapacityAlert alert,
                                   Map<String, Long> counts) {
        addClassName("admin-section");
        addClassName("capacity-card");
        add(new H4(dash(name)));

        if (level != null && !level.isBlank()) {
            addRow("enrollment.capacity.level", level);
        }
        addRow("enrollment.capacity.confirmed", Long.toString(confirmed));
        addRow("enrollment.capacity.re-enrolled", Long.toString(reEnrolled));
        addRow("enrollment.capacity.pending", Long.toString(pending));
        addRow("enrollment.capacity.target",
                capacity == null ? I18n.t("enrollment.capacity.unknown") : capacity.toString());
        addRow("enrollment.capacity.source",
                I18n.t("enrollment.capacity.source." + (source == null ? "UNKNOWN" : source.name())));
        addRow("enrollment.capacity.projected", projectedOccupancy == null
                ? I18n.t("enrollment.capacity.unknown")
                : String.format(java.util.Locale.getDefault(), "%.1f%%", projectedOccupancy));
        addRow("enrollment.capacity.alert",
                I18n.t("enrollment.capacity.alert." + (alert == null ? "UNKNOWN" : alert.name())));
        addRow("enrollment.capacity.status.breakdown", statusBreakdown(counts));
    }

    private void addRow(String labelKey, String value) {
        Div row = new Div(new Span(I18n.t(labelKey)), new Span(value));
        row.addClassName("capacity-card__row");
        add(row);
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

    private String dash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
