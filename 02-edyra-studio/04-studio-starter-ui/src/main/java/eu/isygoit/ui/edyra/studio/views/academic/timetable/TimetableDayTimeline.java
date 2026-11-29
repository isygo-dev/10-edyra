package eu.isygoit.ui.edyra.studio.views.academic.timetable;

import com.vaadin.flow.component.html.Div;
import eu.isygoit.dto.data.TimeTableConfigurationDto.BreakPeriod;

import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

/**
 * Read-only mini timeline of one school day: a teaching bar from the opening to the closing time with the breaks
 * drawn over it, on a fixed 06:00-20:00 axis so every day of the week is directly comparable.
 *
 * <p>Pure presentation, driven by {@link #update}; positions are percentages of the axis, so it scales with the
 * container. Not thread-safe (Vaadin UI thread only). Times are wall-clock minutes of the configuration zone.
 */
final class TimetableDayTimeline extends Div {

    private static final int AXIS_START_MINUTES = 6 * 60;
    private static final int AXIS_END_MINUTES = 20 * 60;

    TimetableDayTimeline() {
        addClassName("timetable-timeline");
        getElement().setAttribute("aria-hidden", "true");
    }

    private static Div segment(String classNames, LocalTime start, LocalTime end) {
        double axis = AXIS_END_MINUTES - AXIS_START_MINUTES;
        double from = clamp(minutes(start)) - AXIS_START_MINUTES;
        double to = clamp(minutes(end)) - AXIS_START_MINUTES;
        Div segment = new Div();
        for (String className : classNames.split(" ")) {
            segment.addClassName(className);
        }
        segment.getStyle().set("inset-inline-start", percent(from / axis));
        segment.getStyle().set("width", percent(Math.max(0, to - from) / axis));
        return segment;
    }

    private static int minutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    private static double clamp(int minutes) {
        return Math.min(AXIS_END_MINUTES, Math.max(AXIS_START_MINUTES, minutes));
    }

    private static String percent(double ratio) {
        return String.format(Locale.ROOT, "%.2f%%", ratio * 100);
    }

    /**
     * Redraws the bar; a null or inverted range clears it.
     */
    void update(LocalTime start, LocalTime end, List<BreakPeriod> breaks) {
        removeAll();
        if (start == null || end == null || !start.isBefore(end)) {
            return;
        }
        add(segment("timetable-timeline__teach", start, end));
        if (breaks != null) {
            for (BreakPeriod period : breaks) {
                if (period == null || period.getStartTime() == null || period.getEndTime() == null
                        || !period.getStartTime().isBefore(period.getEndTime())) {
                    continue;
                }
                String type = period.getType() == null ? "other" : period.getType().name().toLowerCase(Locale.ROOT);
                add(segment("timetable-timeline__break timetable-timeline__break--" + type,
                        period.getStartTime(), period.getEndTime()));
            }
        }
    }
}
