package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import eu.isygoit.enums.PlanGenerationLevel;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;

/**
 * Plain-language description of the generation parameters. The same text is shown before the request is sent
 * (what will be submitted) and afterwards on the run (what was submitted), so both always agree. The values come from
 * {@link PlanGenerationLevel}, which the server uses to build the Plan request.
 */
final class PlanGenerationSummary {

    private PlanGenerationSummary() {
    }

    /**
     * @param level            chosen level
     * @param customSeconds    search time typed by the school (null: the level's default)
     * @param unlimited        no time limit chosen
     * @param planMaxSeconds   longest search Plan accepts (null when not known)
     * @param reproducible     reproducible search chosen
     */
    static List<String> lines(PlanGenerationLevel level, Integer customSeconds, boolean unlimited,
                              Integer planMaxSeconds, boolean reproducible) {
        List<String> lines = new ArrayList<>();
        lines.add(I18n.t("timetable.generation.summary.rules"));
        lines.add(I18n.t(level.comfort()
                ? "timetable.generation.summary.comfort.on" : "timetable.generation.summary.comfort.off"));
        lines.add(I18n.t("timetable.generation.summary.teachers." + level.teacherStability().name().toLowerCase()));
        lines.add(I18n.t("timetable.generation.summary.goal." + level.searchGoal().name().toLowerCase(),
                Math.round(level.gapTolerance() * 100)));
        lines.add(timeLine(level, customSeconds, unlimited, planMaxSeconds));
        if (reproducible) {
            lines.add(I18n.t("timetable.generation.summary.reproducible"));
        }
        return lines;
    }

    /**
     * One line about the time: the limit and what happens if nothing is found before it.
     */
    static String timeLine(PlanGenerationLevel level, Integer customSeconds, boolean unlimited,
                           Integer planMaxSeconds) {
        if (unlimited) {
            return planMaxSeconds == null
                    ? I18n.t("timetable.generation.summary.time.unlimited.unknown")
                    : I18n.t("timetable.generation.summary.time.unlimited", duration(planMaxSeconds));
        }
        int seconds = customSeconds == null ? level.defaultSeconds() : customSeconds;
        return I18n.t(customSeconds == null
                        ? "timetable.generation.summary.time.default" : "timetable.generation.summary.time.custom",
                duration(seconds), duration(Math.min(Math.max(3600, seconds), 2 * seconds)));
    }

    /**
     * One line that names the level and time of a run, for the status shown while it computes or after it ends.
     */
    static String runLine(eu.isygoit.dto.data.TimeTablePlanRunDto run) {
        if (run == null || run.getGenerationLevel() == null) {
            return "";
        }
        PlanGenerationLevel level = PlanGenerationLevel.of(run.getGenerationLevel());
        String time = Boolean.TRUE.equals(run.getUnlimitedTime())
                ? I18n.t("timetable.generation.run.time.unlimited",
                run.getMaxTimeSeconds() == null ? "—" : duration(run.getMaxTimeSeconds()))
                : I18n.t("timetable.generation.run.time.limit",
                run.getMaxTimeSeconds() == null ? duration(level.defaultSeconds()) : duration(run.getMaxTimeSeconds()));
        String reproducible = Boolean.TRUE.equals(run.getReproducible())
                ? " · " + I18n.t("timetable.configuration.generation.reproducible") : "";
        return I18n.t("timetable.generation.run.parameters", levelName(level), time) + reproducible;
    }

    static String levelName(PlanGenerationLevel level) {
        return I18n.t("timetable.configuration.generation.level." + level.level());
    }

    /**
     * "45 s", "10 min", "1 h 30 min", "24 h".
     */
    static String duration(int seconds) {
        if (seconds < 60) {
            return seconds + " s";
        }
        int minutes = Math.round(seconds / 60f);
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int rest = minutes % 60;
        return rest == 0 ? hours + " h" : hours + " h " + rest + " min";
    }
}
