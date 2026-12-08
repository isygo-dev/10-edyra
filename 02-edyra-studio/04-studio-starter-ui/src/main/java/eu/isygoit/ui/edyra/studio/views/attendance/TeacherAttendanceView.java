package eu.isygoit.ui.edyra.studio.views.attendance;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.shared.Registration;
import com.vaadin.flow.shared.communication.PushMode;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextPanel;
import eu.isygoit.ui.edyra.studio.context.TeacherContextResult;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioCalls;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordCard;
import eu.isygoit.ui.edyra.studio.views.timetable.TeacherAttendanceDialog;
import eu.isygoit.ui.edyra.studio.views.timetable.TeacherAttendanceTrendDialog;
import jakarta.annotation.security.PermitAll;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Attendance workspace of the teacher: the roll calls of today, one click away, and the attendance trends of the
 * class of each lesson. Attendance records belong to PILOT; this page only reads and writes them through the PILOT
 * API. It is an {@link AbstractPaginatedView} (cards or table, search, pagination) over today's lessons.
 */
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/attendance", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherAttendanceView extends AbstractPaginatedView<TeacherLessonDto> implements HasDynamicTitle {

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final TeacherContextHolder contextHolder;
    private final TeacherScheduleServiceApi scheduleService;
    private final TeacherAttendanceServiceApi attendanceService;
    private final StudentFacadeServiceApi studentService;
    private Registration contextRegistration;
    private boolean fetchedOnce;

    public TeacherAttendanceView(TeacherContextHolder contextHolder,
                                 TeacherScheduleServiceApi scheduleService,
                                 TeacherAttendanceServiceApi attendanceService,
                                 StudentFacadeServiceApi studentService) {
        this.contextHolder = contextHolder;
        this.scheduleService = scheduleService;
        this.attendanceService = attendanceService;
        this.studentService = studentService;
        initPaginatedView();
        createButton.setVisible(false); // the lessons come from the published timetable
    }

    @Override
    protected PaginatedResponseDto<TeacherLessonDto> fetchPage(int page, int size) {
        TeacherContextResult context = contextHolder.current();
        if (context == null) {
            contextHolder.load();
            return null;
        }
        if (!context.isLinked()) {
            return null;
        }
        fetchedOnce = true;
        TeacherDayDto day = StudioCalls.body(scheduleService.getMyDay(LocalDate.now()));
        List<TeacherLessonDto> lessons = day.getLessons() == null ? List.of() : day.getLessons();
        String needle = normalize(searchField.getValue());
        List<TeacherLessonDto> matching = needle.isEmpty() ? lessons : lessons.stream()
                .filter(lesson -> normalize(Stream.of(lesson.getSubjectName(), lesson.getClassName(),
                                lesson.getRoomName()).filter(StringUtils::hasText)
                        .collect(Collectors.joining(" "))).contains(needle))
                .toList();
        int from = Math.min(matching.size(), page * size);
        int to = Math.min(matching.size(), from + size);
        return PaginatedResponseDto.<TeacherLessonDto>builder()
                .content(matching.subList(from, to))
                .totalElements(matching.size())
                .totalPages((matching.size() + size - 1) / size)
                .pageNumber(page)
                .pageSize(size)
                .build();
    }

    @Override
    protected Component renderItem(TeacherLessonDto lesson) {
        return StudioRecordCard.of(VaadinIcon.CHECK_SQUARE, label(lesson.getSubjectName(), lesson.getSubjectCode()))
                .subtitle(where(lesson))
                .row(VaadinIcon.CLOCK, I18n.t("edyra.studio.attendance.column.time"), time(lesson))
                .action(VaadinIcon.CHECK_SQUARE, I18n.t("edyra.studio.attendance.open"), () -> rollCall(lesson))
                .action(VaadinIcon.CHART_LINE, I18n.t("edyra.studio.attendance.trends.open"), () -> trends(lesson))
                .onClick(() -> rollCall(lesson))
                .build();
    }

    /**
     * Table mode: the same page as the cards, with the card actions in the last column.
     */
    @Override
    protected boolean configureGrid(Grid<TeacherLessonDto> grid) {
        grid.addColumn(TeacherAttendanceView::time).setHeader(I18n.t("edyra.studio.attendance.column.time"))
                .setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(lesson -> label(lesson.getSubjectName(), lesson.getSubjectCode()))
                .setHeader(I18n.t("edyra.studio.attendance.column.subject")).setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(lesson -> label(lesson.getClassName(), lesson.getClassCode()))
                .setHeader(I18n.t("edyra.studio.attendance.column.class")).setAutoWidth(true);
        grid.addColumn(lesson -> label(lesson.getRoomName(), lesson.getRoomCode()))
                .setHeader(I18n.t("edyra.studio.attendance.column.room")).setAutoWidth(true);
        addCardActionsColumn(grid);
        return true;
    }

    private void rollCall(TeacherLessonDto lesson) {
        new TeacherAttendanceDialog(attendanceService, studentService, lesson, LocalDate.now());
    }

    private void trends(TeacherLessonDto lesson) {
        new TeacherAttendanceTrendDialog(attendanceService, lesson.getClassCode(), lesson.getClassName(),
                LocalDate.now());
    }

    private static String time(TeacherLessonDto lesson) {
        return lesson.getStartTime() == null || lesson.getEndTime() == null ? ""
                : lesson.getStartTime().format(HOUR) + " – " + lesson.getEndTime().format(HOUR);
    }

    private static String where(TeacherLessonDto lesson) {
        return Stream.of(label(lesson.getClassName(), lesson.getClassCode()),
                        label(lesson.getRoomName(), lesson.getRoomCode()))
                .filter(StringUtils::hasText).collect(Collectors.joining(" · "));
    }

    private static String label(String name, String code) {
        return StringUtils.hasText(name) ? name : code;
    }

    private static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    @Override
    protected boolean matchesSearch(TeacherLessonDto item, String search) {
        return true; // applied before pagination, in fetchPage
    }

    @Override
    protected void onSearchChanged() {
        loadPage(0);
    }

    @Override
    protected void openCreateDialog() {
        throw new UnsupportedOperationException("Lessons come from the published timetable");
    }

    @Override
    protected Component buildPreToolbarContent() {
        return new TeacherContextPanel(contextHolder);
    }

    @Override
    protected String extractErrorMessage(Exception e) {
        return StudioCalls.userMessage(e);
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"studio-attendance-page"};
    }

    @Override
    protected String getTitleKey() {
        return "edyra.studio.nav.attendance";
    }

    @Override
    protected String getSubtitleKey() {
        return "edyra.studio.attendance.page.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "edyra.studio.attendance.open";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "edyra.studio.attendance.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "edyra.studio.attendance.today.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "edyra.studio.attendance.today.empty.message";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.CHECK_SQUARE;
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.nav.attendance");
    }

    // ── teacher context ───────────────────────────────────────────────────────

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        UI ui = event.getUI();
        ui.getPushConfiguration().setPushMode(PushMode.AUTOMATIC);
        contextRegistration = contextHolder.addResultListener(result -> ui.access(() -> {
            if (isAttached() && result.isLinked()) {
                loadPage(0);
            }
        }));
        TeacherContextResult current = contextHolder.current();
        if (current == null) {
            contextHolder.load();
        } else if (current.isLinked() && !fetchedOnce) {
            loadPage(0);
        }
    }

    @Override
    protected void onDetach(DetachEvent event) {
        if (contextRegistration != null) {
            contextRegistration.remove();
            contextRegistration = null;
        }
        super.onDetach(event);
    }
}
