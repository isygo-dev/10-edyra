package eu.isygoit.ui.edyra.studio.views.common;

import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.dto.data.TeacherClassDto;
import eu.isygoit.dto.data.TeacherClassPageDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.TeacherWeekDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * What the signed-in teacher teaches: the classes, and the subjects with the classes they are taught in. It is read
 * from PILOT (the teacher's classes and the lessons of their published timetable, this week and the next so that
 * A/B weeks are both seen); nothing is stored here. Calls block: use it off the UI thread or from a dialog that
 * accepts a short wait.
 */
@Component
@RequiredArgsConstructor
public class TeacherTeachingCatalog {

    private final TeacherScheduleServiceApi scheduleService;

    /**
     * A class of the teacher.
     */
    public record ClassRef(String code, String name) {
        @Override
        public String toString() {
            return StringUtils.hasText(name) ? name : code;
        }
    }

    /**
     * A subject of the teacher, with the classes it is taught in.
     */
    public record SubjectRef(String code, String name, List<ClassRef> classes) {
        @Override
        public String toString() {
            return StringUtils.hasText(name) ? name : code;
        }
    }

    /**
     * The classes of the teacher.
     */
    public List<ClassRef> classes() {
        TeacherClassPageDto page = StudioCalls.body(scheduleService.getMyClasses(null, null, null, 0, 100));
        List<TeacherClassDto> classes = page.getClasses() == null ? List.of() : page.getClasses();
        return classes.stream()
                .map(c -> new ClassRef(c.getCode(), StringUtils.hasText(c.getName()) ? c.getName() : c.getCode()))
                .sorted(Comparator.comparing(ClassRef::toString, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * The subjects the teacher teaches, each with its classes, from this week's and next week's lessons.
     */
    public List<SubjectRef> subjects() {
        Map<String, String> names = new LinkedHashMap<>();
        Map<String, Set<ClassRef>> classesBySubject = new TreeMap<>();
        LocalDate today = LocalDate.now();
        for (LocalDate day : List.of(today, today.plusWeeks(1))) {
            TeacherWeekDto week = StudioCalls.body(scheduleService.getMyWeek(day));
            if (week.getDays() == null) {
                continue;
            }
            week.getDays().stream()
                    .filter(d -> d != null && d.getLessons() != null)
                    .flatMap(d -> d.getLessons().stream())
                    .filter(lesson -> StringUtils.hasText(lesson.getSubjectCode()))
                    .forEach(lesson -> collect(names, classesBySubject, lesson));
        }
        List<SubjectRef> subjects = new ArrayList<>();
        classesBySubject.forEach((code, classes) -> subjects.add(new SubjectRef(code, names.get(code),
                classes.stream().sorted(Comparator.comparing(ClassRef::toString, String.CASE_INSENSITIVE_ORDER))
                        .toList())));
        subjects.sort(Comparator.comparing(SubjectRef::toString, String.CASE_INSENSITIVE_ORDER));
        return subjects;
    }

    private static void collect(Map<String, String> names, Map<String, Set<ClassRef>> classesBySubject,
                                TeacherLessonDto lesson) {
        String code = lesson.getSubjectCode();
        names.putIfAbsent(code, StringUtils.hasText(lesson.getSubjectName()) ? lesson.getSubjectName() : code);
        Set<ClassRef> classes = classesBySubject.computeIfAbsent(code, key -> new LinkedHashSet<>());
        if (StringUtils.hasText(lesson.getClassCode())) {
            classes.add(new ClassRef(lesson.getClassCode(),
                    StringUtils.hasText(lesson.getClassName()) ? lesson.getClassName() : lesson.getClassCode()));
        }
    }
}
