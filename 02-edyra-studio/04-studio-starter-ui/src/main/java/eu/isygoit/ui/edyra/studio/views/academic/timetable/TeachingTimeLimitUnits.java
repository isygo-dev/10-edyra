package eu.isygoit.ui.edyra.studio.views.academic.timetable;

import com.vaadin.flow.component.UI;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Converts teacher time limits between the UI's decimal hours and the API's minutes.
 */
public final class TeachingTimeLimitUnits {

    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);
    private static final int DISPLAY_DECIMAL_PLACES = 2;

    private TeachingTimeLimitUnits() {
    }

    public static Double toHours(Integer minutes) {
        return minutes == null ? null : BigDecimal.valueOf(minutes)
                .divide(MINUTES_PER_HOUR, DISPLAY_DECIMAL_PLACES, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static Integer toMinutes(Double hours) {
        if (hours == null) {
            return null;
        }
        if (!Double.isFinite(hours)) {
            throw new IllegalArgumentException("Teaching time limit must be a finite number of hours.");
        }
        return BigDecimal.valueOf(hours).multiply(MINUTES_PER_HOUR)
                .setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    public static String formatHours(Integer minutes) {
        if (minutes == null) {
            return "—";
        }
        UI ui = UI.getCurrent();
        Locale locale = ui == null || ui.getLocale() == null ? Locale.getDefault() : ui.getLocale();
        NumberFormat format = NumberFormat.getNumberInstance(eu.isygoit.ui.common.component.NumberStyle.localize(locale));
        format.setMaximumFractionDigits(DISPLAY_DECIMAL_PLACES);
        return format.format(toHours(minutes));
    }
}
