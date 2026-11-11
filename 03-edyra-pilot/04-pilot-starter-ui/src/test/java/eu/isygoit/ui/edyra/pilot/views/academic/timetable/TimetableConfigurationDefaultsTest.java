package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimetableConfigurationDefaultsTest {

    @Test
    void parsesStoredInstitutionOpeningHours() {
        assertEquals(new TimetableConfigurationDefaults.Hours(
                        LocalTime.of(8, 0), LocalTime.of(18, 0)),
                TimetableConfigurationDefaults.parseOpeningHours("Mon-Fri 08:00 – 18:00").orElseThrow());
        assertFalse(TimetableConfigurationDefaults.parseOpeningHours("hours not configured").isPresent());
    }

    @Test
    void producesACompleteValidWeekFromOperatingHours() {
        TimeTableConfigurationDto configuration = configuration(
                TimetableConfigurationDefaults.defaultWeek(LocalTime.of(8, 0), LocalTime.of(18, 0)));

        assertEquals(7, configuration.getDaySchedules().size());
        assertEquals(DayOfWeek.SUNDAY, configuration.getDaySchedules().get(0).getDayOfWeek());
        assertFalse(configuration.getDaySchedules().get(0).getActive());
        assertTrue(configuration.getDaySchedules().get(1).getActive());
        assertEquals(2, configuration.getDaySchedules().get(1).getBreaks().size());
        assertFalse(TimetableConfigurationValidator.validate(configuration, null, null).hasErrors());
    }

    @Test
    void omitsBreaksOutsideTheInstitutionHours() {
        var week = TimetableConfigurationDefaults.defaultWeek(
                LocalTime.of(8, 0), LocalTime.of(12, 0));

        assertEquals(1, week.get(1).getBreaks().size());
        assertEquals(TimeTableConfigurationDto.BreakType.RECESS, week.get(1).getBreaks().get(0).getType());
        assertFalse(TimetableConfigurationValidator.validate(configuration(week), null, null).hasErrors());
    }

    @Test
    void derivesLessonCountFromConfiguredWeeklyHoursAndUsesExplicitFallbacks() {
        assertEquals(2, TeachingPlanningSection.sessionsPerWeek(2));
        assertEquals(1, TeachingPlanningSection.sessionsPerWeek(null));
        assertEquals(1, TeachingPlanningSection.sessionsPerWeek(50));
    }

    private static TimeTableConfigurationDto configuration(
            java.util.List<TimeTableConfigurationDto.DaySchedule> days) {
        TimeTableConfigurationDto configuration = new TimeTableConfigurationDto();
        configuration.setName("School year proposal");
        configuration.setTimeZone("Africa/Tunis");
        configuration.setSlotDurationMinutes(55);
        configuration.setDaySchedules(days);
        return configuration;
    }
}
