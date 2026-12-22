package eu.isygoit.ui.edyra.studio.dashboard;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.StatCard;
import eu.isygoit.ui.common.component.StatCardGrid;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Three at-a-glance figures at the top of the teacher dashboard: lessons today, the next lesson, and events in the
 * next days. Each figure loads on its own; a figure that could not be loaded shows a dash and says so in its
 * tooltip, it is never shown as zero.
 */
class TeacherKpiRow extends StatCardGrid {

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");
    private static final String UNAVAILABLE = "—";

    private final TeacherScheduleServiceApi scheduleService;
    private final StatCard lessons = new StatCard(VaadinIcon.ACADEMY_CAP, StatCard.Variant.PRIMARY,
            I18n.t("edyra.studio.dashboard.kpi.lessons"), null)
            .withNavigation(() -> UI.getCurrent().navigate("edyra-studio/timetable"));
    private final StatCard next = new StatCard(VaadinIcon.CLOCK, StatCard.Variant.SUCCESS,
            I18n.t("edyra.studio.dashboard.kpi.next"), null)
            .withNavigation(() -> UI.getCurrent().navigate("edyra-studio/timetable"));
    private final StatCard events = new StatCard(VaadinIcon.CALENDAR_CLOCK, StatCard.Variant.WARNING,
            I18n.t("edyra.studio.dashboard.kpi.events", UpcomingEventsCard.DAYS), null)
            .withNavigation(() -> UI.getCurrent().navigate("edyra-studio/calendar"));

    TeacherKpiRow(TeacherScheduleServiceApi scheduleService) {
        super();
        this.scheduleService = scheduleService;
        add(lessons, next, events);
        addClassName("studio-kpi-row");
    }

    private static String nextLessonLabel(List<TeacherLessonDto> day) {
        List<LessonTiming> timings = LessonTiming.classify(day, LocalTime.now());
        for (int i = 0; i < day.size(); i++) {
            if (timings.get(i) == LessonTiming.CURRENT) {
                return I18n.t("edyra.studio.dashboard.kpi.in-progress");
            }
        }
        for (int i = 0; i < day.size(); i++) {
            if (timings.get(i) == LessonTiming.NEXT) {
                return day.get(i).getStartTime().format(HOUR);
            }
        }
        return UNAVAILABLE;
    }

    private static void setAvailable(StatCard card, String value) {
        card.getElement().removeAttribute("title");
        card.setValue(value);
    }

    private static void unavailable(StatCard card) {
        card.getElement().setAttribute("title", I18n.t("edyra.studio.dashboard.kpi.unavailable"));
        card.setValue(UNAVAILABLE);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        refresh();
    }

    void refresh() {
        UI ui = getUI().orElse(UI.getCurrent());
        if (ui == null) {
            return;
        }
        lessons.setValue(null);
        next.setValue(null);
        events.setValue(null);

        ContextAwareAsync.supplyAsync(this::fetchDay).whenComplete((day, failure) -> ui.access(() -> {
            if (failure != null) {
                unavailable(lessons);
                unavailable(next);
                return;
            }
            setAvailable(lessons, Integer.toString(day.getLessons().size()));
            setAvailable(next, nextLessonLabel(day.getLessons()));
        }));
        ContextAwareAsync.supplyAsync(this::fetchEvents).whenComplete((data, failure) -> ui.access(() -> {
            if (failure != null) {
                unavailable(events);
                return;
            }
            setAvailable(events, Integer.toString(data.getEvents().size()));
        }));
    }

    private TeacherDayDto fetchDay() {
        ResponseEntity<TeacherDayDto> response = scheduleService.getMyDay(LocalDate.now());
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null
                || response.getBody().getLessons() == null) {
            throw new IllegalStateException("Teacher day response was empty or unsuccessful");
        }
        return response.getBody();
    }

    private TeacherEventsDto fetchEvents() {
        ResponseEntity<TeacherEventsDto> response =
                scheduleService.getMyEvents(LocalDate.now(), UpcomingEventsCard.DAYS);
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null
                || response.getBody().getEvents() == null) {
            throw new IllegalStateException("Teacher events response was empty or unsuccessful");
        }
        return response.getBody();
    }
}
