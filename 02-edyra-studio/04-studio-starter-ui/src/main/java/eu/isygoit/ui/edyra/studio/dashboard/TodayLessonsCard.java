package eu.isygoit.ui.edyra.studio.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AsyncCardPanel;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.StateView;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Today's lessons from the published timetable: time, subject, class, room. The lesson in progress and the next one
 * are highlighted; when there is no lesson, the card says when teaching resumes. Read-only: the timetable belongs to
 * PILOT. (Actions on a lesson - attendance, diary - are added with those workflows.)
 */
class TodayLessonsCard extends AsyncCardPanel<TeacherDayDto> {

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final TeacherScheduleServiceApi scheduleService;

    TodayLessonsCard(TeacherScheduleServiceApi scheduleService) {
        super("edyra.studio.dashboard.lessons.title", null, null);
        this.scheduleService = scheduleService;
        addClassNames("dashboard-card", "studio-dashboard-card", "studio-dashboard-card--lessons");
    }

    @Override
    protected TeacherDayDto fetch() {
        ResponseEntity<TeacherDayDto> response = scheduleService.getMyDay(LocalDate.now());
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null
                || response.getBody().getLessons() == null) {
            throw new IllegalStateException("Teacher day response was empty or unsuccessful");
        }
        return response.getBody();
    }

    @Override
    protected boolean isEmpty(TeacherDayDto data) {
        return data.getLessons().isEmpty();
    }

    @Override
    protected LocalDateTime generatedAt(TeacherDayDto data) {
        return data.getGeneratedAt();
    }

    @Override
    protected StateView emptyState(TeacherDayDto data) {
        String message = data.getNextTeachingDate() == null
                ? I18n.t("edyra.studio.dashboard.lessons.empty.none")
                : I18n.t("edyra.studio.dashboard.lessons.empty.next",
                LocaleAwareDateFormat.format(data.getNextTeachingDate()));
        return StateView.resolved(StateView.Kind.EMPTY, I18n.t("edyra.studio.dashboard.lessons.empty.title"), message);
    }

    @Override
    protected Component renderContent(TeacherDayDto data) {
        List<TeacherLessonDto> lessons = data.getLessons();
        List<LessonTiming> timings = LessonTiming.classify(lessons, LocalTime.now());
        VerticalLayout list = new VerticalLayout();
        list.setPadding(false);
        list.setSpacing(false);
        list.getElement().setAttribute("role", "list");
        for (int i = 0; i < lessons.size(); i++) {
            list.add(row(lessons.get(i), timings.get(i)));
        }
        return list;
    }

    private Component row(TeacherLessonDto lesson, LessonTiming timing) {
        Span time = new Span(lesson.getStartTime().format(HOUR) + " - " + lesson.getEndTime().format(HOUR));
        time.getStyle().set("font-weight", "600").set("min-width", "7.5em");

        Span subject = new Span(label(lesson.getSubjectName(), lesson.getSubjectCode()));
        subject.getStyle().set("font-weight", "500");
        String where = Stream.of(label(lesson.getClassName(), lesson.getClassCode()),
                        label(lesson.getRoomName(), lesson.getRoomCode()))
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" - "));
        Span detail = new Span(where);
        detail.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "var(--lumo-font-size-s)");
        VerticalLayout text = new VerticalLayout(subject, detail);
        text.setPadding(false);
        text.setSpacing(false);
        if (lesson.isCoverLesson() && StringUtils.hasText(lesson.getCoverWork())) {
            Span coverWork = new Span(I18n.t("edyra.studio.timetable.cover-work-label")
                    + ": " + lesson.getCoverWork());
            coverWork.getStyle().set("color", "var(--lumo-secondary-text-color)")
                    .set("font-size", "var(--lumo-font-size-s)");
            text.add(coverWork);
        }

        HorizontalLayout row = new HorizontalLayout(time, text);
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.addClassNames("studio-lesson", "studio-lesson--" + timing.name().toLowerCase(Locale.ROOT));
        row.getElement().setAttribute("role", "listitem");

        switch (timing) {
            case CURRENT -> row.add(badge("edyra.studio.dashboard.lessons.badge.current", "success"));
            case NEXT -> row.add(badge("edyra.studio.dashboard.lessons.badge.next", "primary"));
            case PAST -> row.getStyle().set("opacity", "0.55");
            case LATER -> {
            }
        }
        if (lesson.isCoverLesson()) {
            Span cover = new Span(I18n.t("edyra.studio.timetable.cover-for",
                    StringUtils.hasText(lesson.getCoverForTeacher())
                            ? lesson.getCoverForTeacher()
                            : I18n.t("edyra.studio.timetable.unknown")));
            cover.getElement().getThemeList().add("badge primary");
            row.add(cover);
        }
        if (!lesson.isWeekPatternResolved()) {
            Span unconfirmed = badge("edyra.studio.dashboard.lessons.week.unconfirmed", "warning");
            unconfirmed.getElement().setAttribute("title", I18n.t("edyra.studio.dashboard.lessons.week.tooltip"));
            row.add(unconfirmed);
        }
        return row;
    }

    private static String label(String name, String code) {
        return StringUtils.hasText(name) ? name : code;
    }

    private static Span badge(String labelKey, String variant) {
        Span badge = new Span(I18n.t(labelKey));
        badge.getElement().getThemeList().add("badge " + variant);
        return badge;
    }

}
