package eu.isygoit.ui.edyra.studio.views.classes.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.shared.Registration;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.dto.data.StudentLookupDto;
import eu.isygoit.dto.data.TeacherAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherClassDetailsDto;
import eu.isygoit.dto.data.TeacherClassDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.TeacherStudentAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherWeekDto;
import eu.isygoit.edyra.feign.pilot.StudentFacadeFeignService;
import eu.isygoit.ui.edyra.studio.views.students.dialog.TeacherStudentFileDialog;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

@Slf4j
public class TeacherClassDetailsDialog extends DetailsViewDialog {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final TeacherScheduleServiceApi scheduleService;
    private final TeacherAttendanceServiceApi attendanceService;
    private final StudentFacadeFeignService studentService;
    private final TeacherClassDetailsDto details;
    private final DatePicker weekDate = new DatePicker();
    private final DatePicker periodFrom = new DatePicker();
    private final DatePicker periodTo = new DatePicker();
    private final Div tabContent = new Div();
    private final Span freshness = new Span();
    private final Tab rosterTab = new Tab(I18n.t("edyra.studio.classes.roster"));
    private final Tab timetableTab = new Tab(I18n.t("edyra.studio.classes.timetable"));
    private final Tab attendanceTab = new Tab(I18n.t("edyra.studio.classes.attendance"));
    private final Tabs tabs = new Tabs(rosterTab, timetableTab, attendanceTab);
    private final Registration selectionRegistration;
    private final HorizontalLayout dateControls;

    public TeacherClassDetailsDialog(TeacherScheduleServiceApi scheduleService,
                                     TeacherAttendanceServiceApi attendanceService,
                                     StudentFacadeFeignService studentService,
                                     TeacherClassDetailsDto details) {
        super(I18n.t("edyra.studio.classes.sheet-title",
                details.getSchoolClass().getName(), details.getSchoolClass().getCode()));
        this.scheduleService = scheduleService;
        this.attendanceService = attendanceService;
        this.studentService = studentService;
        this.details = details;
        TeacherClassDto schoolClass = details.getSchoolClass();
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);
        addClassName("studio-class-sheet");

        weekDate.setLabel(I18n.t("edyra.studio.classes.week-of"));
        weekDate.setValue(LocalDate.now());
        periodTo.setLabel(I18n.t("edyra.studio.classes.period-to"));
        periodTo.setValue(LocalDate.now());
        periodFrom.setLabel(I18n.t("edyra.studio.classes.period-from"));
        periodFrom.setValue(LocalDate.now().minusDays(29));
        freshness.addClassName("studio-class-sheet__source");
        tabContent.setWidthFull();
        selectionRegistration = tabs.addSelectedChangeListener(event -> renderSelectedTab());
        tabs.setSelectedTab(rosterTab);

        Button refresh = new Button(I18n.t("edyra.studio.classes.refresh"), event -> renderSelectedTab());
        dateControls = new HorizontalLayout(weekDate, periodFrom, periodTo, refresh);
        dateControls.setAlignItems(FlexComponent.Alignment.END);
        add(hero(schoolClass), tabs, dateControls, freshness, tabContent);
        addDetachListener(event -> selectionRegistration.remove());
        renderSelectedTab();
    }

    /**
     * Headline strip: the class at a glance (level, section, year, headcount, subjects).
     */
    private static Div hero(TeacherClassDto schoolClass) {
        Div hero = new Div();
        hero.addClassName("studio-detail-panel__hero");
        Span headline = new Span(Objects.toString(schoolClass.getName(), schoolClass.getCode()));
        headline.addClassName("studio-detail-panel__headline");
        Span subline = new Span(String.join(" · ", Stream.of(schoolClass.getLevelCode(),
                        schoolClass.getSectionCode(), schoolClass.getSchoolYear())
                .filter(org.springframework.util.StringUtils::hasText).toList()));
        subline.addClassName("studio-detail-panel__subline");
        Div badges = new Div();
        badges.addClassName("studio-detail-panel__badges");
        Span count = new Span(I18n.t("edyra.studio.classes.students-badge", schoolClass.getStudentCount()));
        count.getElement().getThemeList().add("badge primary");
        badges.add(count);
        if (schoolClass.getSubjects() != null) {
            schoolClass.getSubjects().stream().filter(org.springframework.util.StringUtils::hasText)
                    .forEach(subject -> {
                        Span badge = new Span(subject.trim());
                        badge.getElement().getThemeList().add("badge contrast");
                        badges.add(badge);
                    });
        }
        hero.add(headline, subline, badges);
        return hero;
    }

    private void renderSelectedTab() {
        weekDate.setVisible(tabs.getSelectedTab() == timetableTab);
        periodFrom.setVisible(tabs.getSelectedTab() == attendanceTab);
        periodTo.setVisible(tabs.getSelectedTab() == attendanceTab);
        if (dateControls != null) {
            dateControls.setVisible(tabs.getSelectedTab() != rosterTab);
        }
        tabContent.removeAll();
        if (tabs.getSelectedTab() == rosterTab) {
            renderRoster();
        } else if (tabs.getSelectedTab() == timetableTab) {
            renderTimetable();
        } else {
            renderAttendance();
        }
    }

    private void renderRoster() {
        Grid<StudentLookupDto> roster = new Grid<>();
        roster.addColumn(student -> String.join(" ",
                        List.of(Objects.toString(student.getFirstName(), ""),
                                Objects.toString(student.getLastName(), "")).stream()
                                .filter(org.springframework.util.StringUtils::hasText).toList()))
                .setHeader(I18n.t("edyra.studio.classes.student-name"))
                .setFlexGrow(2);
        roster.addColumn(StudentLookupDto::getCode)
                .setHeader(I18n.t("edyra.studio.classes.student-code"));
        roster.addComponentColumn(student -> {
            Button openFile = new Button(I18n.t("edyra.studio.student-file.open"),
                    VaadinIcon.USER_CARD.create());
            openFile.addClickListener(event -> new TeacherStudentFileDialog(
                    scheduleService, attendanceService, details.getSchoolClass().getCode(),
                    student.getCode(), studentService).open());
            return openFile;
        });
        roster.setItems(details.getStudents() == null ? List.of() : details.getStudents());
        roster.setHeight("min(55vh, 30rem)");
        tabContent.add(roster);
        freshness.setText(sourceWithFreshness("edyra.studio.classes.source-pilot-roster",
                "edyra.studio.classes.source-pilot-roster-updated", details.getGeneratedAt()));
    }

    private void renderTimetable() {
        if (weekDate.getValue() == null) {
            notifyError(I18n.t("edyra.studio.classes.date-required"));
            return;
        }
        try {
            ResponseEntity<TeacherWeekDto> response = scheduleService.getMyWeek(weekDate.getValue());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                notifyError(I18n.t("edyra.studio.classes.load-failed"));
                return;
            }
            Grid<LessonRow> timetable = new Grid<>();
            timetable.addColumn(row -> formatDate(row.date()))
                    .setHeader(I18n.t("edyra.studio.classes.date"));
            timetable.addColumn(row -> formatLessonTime(row.lesson()))
                    .setHeader(I18n.t("edyra.studio.classes.time"));
            timetable.addColumn(row -> Objects.toString(row.lesson().getSubjectName(),
                            row.lesson().getSubjectCode()))
                    .setHeader(I18n.t("edyra.studio.classes.subject"));
            timetable.addColumn(row -> Objects.toString(row.lesson().getRoomName(), "—"))
                    .setHeader(I18n.t("edyra.studio.classes.room"));
            timetable.setItems(response.getBody().getDays() == null ? List.of()
                    : response.getBody().getDays().stream()
                    .filter(day -> day.getLessons() != null)
                    .flatMap(day -> day.getLessons().stream()
                            .filter(lesson -> Objects.equals(lesson.getClassCode(),
                                    details.getSchoolClass().getCode()))
                            .map(lesson -> new LessonRow(day.getDate(), lesson)))
                    .toList());
            timetable.setHeight("min(55vh, 30rem)");
            tabContent.add(timetable);
            freshness.setText(sourceWithFreshness("edyra.studio.classes.source-pilot-timetable",
                    "edyra.studio.classes.source-pilot-timetable-updated", response.getBody().getGeneratedAt()));
        } catch (RuntimeException exception) {
            log.error("Unable to load class timetable for {}", details.getSchoolClass().getCode(), exception);
            notifyError(I18n.t("edyra.studio.classes.load-failed"));
        }
    }

    private void renderAttendance() {
        if (periodFrom.getValue() == null || periodTo.getValue() == null
                || periodTo.getValue().isBefore(periodFrom.getValue())) {
            notifyError(I18n.t("edyra.studio.classes.invalid-period"));
            return;
        }
        try {
            ResponseEntity<TeacherAttendanceTrendDto> response = attendanceService.getMyClassAttendanceTrends(
                    details.getSchoolClass().getCode(), periodFrom.getValue(), periodTo.getValue());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                notifyError(I18n.t("edyra.studio.classes.load-failed"));
                return;
            }
            TeacherAttendanceTrendDto trends = response.getBody();
            Grid<TeacherStudentAttendanceTrendDto> attendance = new Grid<>();
            attendance.addColumn(student -> String.join(" ",
                            List.of(Objects.toString(student.getFirstName(), ""),
                                    Objects.toString(student.getLastName(), "")).stream()
                                    .filter(org.springframework.util.StringUtils::hasText).toList()))
                    .setHeader(I18n.t("edyra.studio.classes.student-name"))
                    .setFlexGrow(2);
            attendance.addColumn(TeacherStudentAttendanceTrendDto::getStudentCode)
                    .setHeader(I18n.t("edyra.studio.classes.student-code"));
            attendance.addColumn(TeacherStudentAttendanceTrendDto::getAbsenceCount)
                    .setHeader(I18n.t("edyra.studio.attendance.trends.absences"));
            attendance.addColumn(TeacherStudentAttendanceTrendDto::getLateCount)
                    .setHeader(I18n.t("edyra.studio.attendance.trends.lates"));
            attendance.addColumn(TeacherStudentAttendanceTrendDto::getExcusedCount)
                    .setHeader(I18n.t("edyra.studio.attendance.trends.excused"));
            List<TeacherStudentAttendanceTrendDto> students = trends.getStudents() == null
                    ? List.of() : trends.getStudents();
            attendance.setItems(students);
            attendance.setHeight("min(55vh, 30rem)");
            int absences = students.stream().mapToInt(TeacherStudentAttendanceTrendDto::getAbsenceCount).sum();
            int lates = students.stream().mapToInt(TeacherStudentAttendanceTrendDto::getLateCount).sum();
            int excused = students.stream().mapToInt(TeacherStudentAttendanceTrendDto::getExcusedCount).sum();
            Div summary = new Div(new Span(I18n.t("edyra.studio.classes.period-summary",
                    formatDate(trends.getPeriodStart()), formatDate(trends.getPeriodEnd()))),
                    new Span(I18n.t("edyra.studio.classes.attendance-totals",
                            absences, lates, excused)));
            summary.addClassName("studio-class-sheet__attendance-summary");
            tabContent.add(summary, attendance);
            freshness.setText(sourceWithFreshness("edyra.studio.classes.source-pilot-attendance",
                    "edyra.studio.classes.source-pilot-attendance-updated", trends.getGeneratedAt()));
        } catch (RuntimeException exception) {
            log.error("Unable to load attendance summary for class {}", details.getSchoolClass().getCode(),
                    exception);
            notifyError(I18n.t("edyra.studio.classes.load-failed"));
        }
    }

    private static void notifyError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "" : date.toString();
    }

    private static String sourceWithFreshness(String sourceKey, String updatedKey, LocalDateTime generatedAt) {
        return generatedAt == null ? I18n.t(sourceKey) : I18n.t(updatedKey, generatedAt.toString());
    }

    private static String formatLessonTime(TeacherLessonDto lesson) {
        if (lesson.getStartTime() == null || lesson.getEndTime() == null) {
            return "";
        }
        return TIME.format(lesson.getStartTime()) + "–" + TIME.format(lesson.getEndTime());
    }

    private record LessonRow(LocalDate date, TeacherLessonDto lesson) {
    }
}
