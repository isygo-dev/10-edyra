package eu.isygoit.ui.edyra.studio.dashboard;

import eu.isygoit.dto.data.TeacherLessonDto;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Where a lesson of today stands relative to the current time, so the dashboard can highlight the one in progress and
 * the one to prepare next.
 */
enum LessonTiming {
    /**
     * Already finished.
     */
    PAST,
    /**
     * In progress now.
     */
    CURRENT,
    /**
     * The first lesson still to come (only when none is in progress or it is the first after the current one).
     */
    NEXT,
    /**
     * Later today, after the next one.
     */
    LATER;

    /**
     * One timing per lesson, in the order given (lessons are expected earliest first). A lesson is {@code CURRENT} from
     * its start (included) to its end (excluded); the first one starting after {@code now} is {@code NEXT}.
     */
    static List<LessonTiming> classify(List<TeacherLessonDto> lessons, LocalTime now) {
        List<LessonTiming> timings = new ArrayList<>(lessons.size());
        boolean nextTaken = false;
        for (TeacherLessonDto lesson : lessons) {
            if (!lesson.getEndTime().isAfter(now)) {
                timings.add(PAST);
            } else if (!lesson.getStartTime().isAfter(now)) {
                timings.add(CURRENT);
            } else if (!nextTaken) {
                timings.add(NEXT);
                nextTaken = true;
            } else {
                timings.add(LATER);
            }
        }
        return timings;
    }
}
