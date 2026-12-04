package eu.isygoit.ui.edyra.studio.dashboard;

import eu.isygoit.dto.data.TeacherLessonDto;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LessonTimingTest {

    private static final List<TeacherLessonDto> DAY = List.of(
            lesson("08:00", "09:00"), lesson("09:00", "10:00"), lesson("10:15", "11:15"), lesson("14:00", "15:00"));

    @Test
    void beforeTheFirstLessonTheFirstIsNext() {
        assertEquals(List.of(LessonTiming.NEXT, LessonTiming.LATER, LessonTiming.LATER, LessonTiming.LATER),
                LessonTiming.classify(DAY, LocalTime.parse("07:30")));
    }

    @Test
    void lessonInProgressIsCurrentAndTheFollowingOneIsNext() {
        assertEquals(List.of(LessonTiming.PAST, LessonTiming.CURRENT, LessonTiming.NEXT, LessonTiming.LATER),
                LessonTiming.classify(DAY, LocalTime.parse("09:30")));
    }

    @Test
    void startIsIncludedAndEndIsExcluded() {
        assertEquals(LessonTiming.CURRENT, LessonTiming.classify(DAY, LocalTime.parse("09:00")).get(1));
        assertEquals(LessonTiming.PAST, LessonTiming.classify(DAY, LocalTime.parse("09:00")).get(0));
    }

    @Test
    void betweenLessonsNothingIsCurrentAndNextIsTheFollowingOne() {
        assertEquals(List.of(LessonTiming.PAST, LessonTiming.PAST, LessonTiming.PAST, LessonTiming.NEXT),
                LessonTiming.classify(DAY, LocalTime.parse("12:00")));
    }

    @Test
    void afterTheLastLessonEverythingIsPast() {
        assertEquals(List.of(LessonTiming.PAST, LessonTiming.PAST, LessonTiming.PAST, LessonTiming.PAST),
                LessonTiming.classify(DAY, LocalTime.parse("18:00")));
    }

    @Test
    void noLessonsGivesNoTimings() {
        assertEquals(List.of(), LessonTiming.classify(List.of(), LocalTime.parse("10:00")));
    }

    private static TeacherLessonDto lesson(String start, String end) {
        return TeacherLessonDto.builder().startTime(LocalTime.parse(start)).endTime(LocalTime.parse(end)).build();
    }
}
