package eu.isygoit.ui.edyra.studio.views.academic.timetable;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TeachingTimeLimitUnitsTest {

    @Test
    void convertsMinutesToDecimalHoursAndBackWithoutLosingMinutePrecision() {
        for (int minutes = 0; minutes <= 10000; minutes++) {
            assertEquals(minutes, TeachingTimeLimitUnits.toMinutes(
                    TeachingTimeLimitUnits.toHours(minutes)));
        }
    }

    @Test
    void preservesNullLimits() {
        assertNull(TeachingTimeLimitUnits.toHours(null));
        assertNull(TeachingTimeLimitUnits.toMinutes(null));
        assertEquals("—", TeachingTimeLimitUnits.formatHours(null));
    }
}
