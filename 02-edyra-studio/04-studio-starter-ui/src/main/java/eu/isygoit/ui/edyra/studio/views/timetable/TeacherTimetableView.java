package eu.isygoit.ui.edyra.studio.views.timetable;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.shared.Registration;
import com.vaadin.flow.shared.communication.PushMode;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.TeacherBreakDto;
import eu.isygoit.dto.data.StudentLookupDto;
import eu.isygoit.dto.data.TeacherCoverLessonPlanDto;
import eu.isygoit.dto.data.TeacherCoverLessonPlanUpdateDto;
import eu.isygoit.dto.data.TeacherCoverRosterDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.TeacherWeekDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.time.WeeklyTableGrid;
import eu.isygoit.ui.common.time.WeeklyTableGridConfig;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextPanel;
import eu.isygoit.ui.edyra.studio.context.TeacherContextResult;
import eu.isygoit.edyra.feign.studio.TeacherCoverLessonPlanFeignService;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/timetable", layout = EdyraStudioMainLayout.class)
@RouteAlias(value = "edyra-studio/timetables", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherTimetableView extends VerticalLayout implements HasDynamicTitle {

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");
    private static final List<DayOfWeek> WEEK_DAYS = List.of(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);

    private final TeacherScheduleServiceApi scheduleService;
    private final TeacherAttendanceServiceApi attendanceService;
    private final StudentFacadeServiceApi studentService;
    private final TeacherCoverLessonPlanFeignService coverPlanService;
    private final TeacherContextHolder contextHolder;
    private final AtomicLong requestSequence = new AtomicLong();
    private final DatePicker datePicker = new DatePicker();
    private final Button previousButton = new Button(VaadinIcon.CHEVRON_LEFT.create());
    private final Button nextButton = new Button(VaadinIcon.CHEVRON_RIGHT.create());
    private final Button dayButton = new Button();
    private final Button weekButton = new Button();
    private final Button printButton = new Button();
    private final Button retryButton = new Button();
    private final Span rangeLabel = new Span();
    private final Span updatedLabel = new Span();
    private final Div pendingNotice = new Div();
    private final Div stateHost = new Div();
    private final Div dayAgenda = new Div();
    private final Div weekMobileAgenda = new Div();
    private final WeeklyTableGrid<TeacherAgendaSlot> weekGrid;

    private Mode mode = Mode.DAY;
    private LocalDate selectedDate = LocalDate.now();
    private TeacherDayDto currentDay;
    private TeacherWeekDto currentWeek;
    private Registration contextRegistration;
    private boolean changingDate;

    public TeacherTimetableView(TeacherScheduleServiceApi scheduleService,
                                TeacherAttendanceServiceApi attendanceService,
                                StudentFacadeServiceApi studentService,
                                TeacherCoverLessonPlanFeignService coverPlanService,
                                TeacherContextHolder contextHolder) {
        this.scheduleService = scheduleService;
        this.attendanceService = attendanceService;
        this.studentService = studentService;
        this.coverPlanService = coverPlanService;
        this.contextHolder = contextHolder;
        setSizeFull();
        setPadding(false);
        setSpacing(true);
        addClassName("edyra-studio-timetable");

        weekGrid = new WeeklyTableGrid<>(buildWeekGridConfig());
        weekGrid.addClassName("studio-timetable__week-grid");
        weekGrid.setWeekStartDate(monday(selectedDate));

        PageHeader header = new PageHeader("edyra.studio.timetable.title", "edyra.studio.timetable.subtitle");
        header.addClassName("studio-timetable__page-header");
        retryButton.addClickListener(event -> loadSelectedPeriod());
        add(header, new TeacherContextPanel(contextHolder), buildToolbar(), buildStateHost());
        updateModeButtons();
        updateRangeLabel();
    }

    private HorizontalLayout buildToolbar() {
        previousButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        previousButton.getElement().setAttribute("aria-label", I18n.t("edyra.studio.timetable.previous"));
        previousButton.addClickListener(event -> movePeriod(-1));

        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.getElement().setAttribute("aria-label", I18n.t("edyra.studio.timetable.next"));
        nextButton.addClickListener(event -> movePeriod(1));

        datePicker.setLabel(I18n.t("edyra.studio.timetable.date"));
        datePicker.setValue(selectedDate);
        datePicker.setClearButtonVisible(false);
        datePicker.addValueChangeListener(event -> {
            if (!changingDate && event.getValue() != null) {
                selectedDate = event.getValue();
                updateRangeLabel();
                loadSelectedPeriod();
            }
        });

        dayButton.setText(I18n.t("edyra.studio.timetable.day"));
        dayButton.addClickListener(event -> setMode(Mode.DAY));
        weekButton.setText(I18n.t("edyra.studio.timetable.week"));
        weekButton.addClickListener(event -> setMode(Mode.WEEK));

        printButton.setText(I18n.t("edyra.studio.timetable.print"));
        printButton.setIcon(VaadinIcon.PRINT.create());
        printButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        printButton.addClassName("studio-timetable__print");
        printButton.addClickListener(event -> UI.getCurrent().getPage().executeJs("window.print()"));

        rangeLabel.addClassName("studio-timetable__range");
        updatedLabel.addClassName("studio-timetable__updated");
        pendingNotice.setText(I18n.t("edyra.studio.timetable.pending"));
        pendingNotice.addClassName("studio-timetable__pending");
        pendingNotice.getElement().setAttribute("role", "status");

        HorizontalLayout modes = new HorizontalLayout(dayButton, weekButton);
        modes.setPadding(false);
        modes.setSpacing(false);
        modes.addClassName("studio-timetable__modes");

        HorizontalLayout navigation = new HorizontalLayout(previousButton, datePicker, nextButton);
        navigation.setAlignItems(Alignment.END);
        navigation.setPadding(false);
        navigation.setSpacing(false);
        navigation.addClassName("studio-timetable__navigation");

        HorizontalLayout toolbar = new HorizontalLayout(navigation, rangeLabel, modes, printButton);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");
        toolbar.setPadding(false);
        toolbar.addClassName("studio-timetable__toolbar");
        return toolbar;
    }

    private Div buildStateHost() {
        stateHost.addClassName("studio-timetable__state-host");
        return stateHost;
    }

    private WeeklyTableGridConfig<TeacherAgendaSlot> buildWeekGridConfig() {
        return WeeklyTableGridConfig.<TeacherAgendaSlot>builder()
                .withDayOfWeekExtractor(TimetableSlotDto::getDayOfWeek)
                .withStartTimeExtractor(TimetableSlotDto::getStartTime)
                .withEndTimeExtractor(TimetableSlotDto::getEndTime)
                .withTitleExtractor(TimetableSlotDto::getTitle)
                .withDescriptionExtractor(TimetableSlotDto::getDescription)
                .withLocationExtractor(TimetableSlotDto::getLocation)
                .withCategoryKeyExtractor(slot -> slot.isBreak() ? "BREAK" : slot.getSubjectCode())
                .withOwnerExtractor(TimetableSlotDto::getOwner)
                .withDateExtractor(TeacherAgendaSlot::getDate)
                .withColorExtractor(slot -> slot.isBreak() ? "#8A8F98" : null)
                .withDaysOfWeek(WEEK_DAYS)
                .withDayLabelExtractor(day -> I18n.t("timetable.day." + day.name()))
                .withIsTodayPredicate(day -> monday(selectedDate).plusDays(day.getValue() - 1L)
                        .equals(LocalDate.now()))
                .withStartHour(7)
                .withEndHour(20)
                .withStepMinutes(5)
                .withShowNowIndicator(true)
                .withIsEditable(slot -> false)
                .withOnEventClick(this::openDetails)
                .withTooltipExtractor(TeacherAgendaSlot::tooltip)
                .withSlotContentPopulator(this::populateWeekSlot)
                .build();
    }

    private void populateWeekSlot(com.vaadin.flow.component.Component component, TeacherAgendaSlot slot) {
        if (!(component instanceof VerticalLayout content)) {
            return;
        }
        content.addClassName(slot.isBreak()
                ? "studio-timetable__break-chip" : "studio-timetable__lesson-chip");
        if (!slot.isBreak() && slot.getLesson().isChanged()) {
            content.addClassName("studio-timetable__lesson-chip--changed");
        }
        Span title = new Span(slot.getTitle());
        title.addClassName("timetable-slot-title");
        content.add(title);
        if (slot.getStartTime() != null && slot.getEndTime() != null) {
            content.add(new Span(slot.getStartTime().format(HOUR) + " – " + slot.getEndTime().format(HOUR)));
        }
        if (StringUtils.hasText(slot.getDescription())) {
            Span meta = new Span(slot.getDescription());
            meta.addClassName("timetable-slot-meta");
            content.add(meta);
        }
        if (!slot.isBreak() && StringUtils.hasText(slot.getWeekPattern())
                && !"DEFAULT".equalsIgnoreCase(slot.getWeekPattern())) {
            Span pattern = new Span(I18n.t("edyra.studio.timetable.pattern." + slot.getWeekPattern()));
            pattern.addClassName("studio-timetable__pattern");
            content.add(pattern);
        }
        if (!slot.isBreak() && slot.getLesson().isChanged()) {
            Span changed = new Span(I18n.t("edyra.studio.timetable.changed"));
            changed.addClassName("studio-timetable__changed");
            content.add(changed);
        }
        if (!slot.isBreak() && slot.getLesson().isCoverLesson()) {
            Span cover = new Span(I18n.t("edyra.studio.timetable.cover-for",
                    Objects.toString(slot.getLesson().getCoverForTeacher(),
                            I18n.t("edyra.studio.timetable.unknown"))));
            cover.addClassName("studio-timetable__cover-badge");
            content.add(cover);
            if (StringUtils.hasText(slot.getLesson().getCoverWork())) {
                Span coverWork = new Span(I18n.t("edyra.studio.timetable.cover-work-label")
                        + ": " + coverWorkSummary(slot.getLesson().getCoverWork()));
                coverWork.addClassName("studio-timetable__cover-work");
                coverWork.getElement().setAttribute("title", slot.getLesson().getCoverWork());
                content.add(coverWork);
            }
        }
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        UI ui = event.getUI();
        ui.getPushConfiguration().setPushMode(PushMode.AUTOMATIC);
        contextRegistration = contextHolder.addResultListener(result -> ui.access(() -> handleContext(result)));
        TeacherContextResult current = contextHolder.current();
        if (current == null) {
            contextHolder.load();
        } else {
            handleContext(current);
        }
    }

    @Override
    protected void onDetach(DetachEvent event) {
        requestSequence.incrementAndGet();
        if (contextRegistration != null) {
            contextRegistration.remove();
            contextRegistration = null;
        }
        super.onDetach(event);
    }

    private void handleContext(TeacherContextResult result) {
        if (!isAttached()) {
            return;
        }
        if (result.isLinked()) {
            loadSelectedPeriod();
        } else {
            currentDay = null;
            currentWeek = null;
            stateHost.removeAll();
            stateHost.add(new Div(new Span(I18n.t("edyra.studio.timetable.teacher-unavailable"))));
        }
    }

    private void setMode(Mode selectedMode) {
        if (mode == selectedMode) {
            return;
        }
        mode = selectedMode;
        if (mode == Mode.WEEK) {
            selectedDate = monday(selectedDate);
            setPickerValue(selectedDate);
        }
        updateModeButtons();
        updateRangeLabel();
        loadSelectedPeriod();
    }

    private void updateModeButtons() {
        dayButton.setThemeName(mode == Mode.DAY ? "primary" : "tertiary");
        weekButton.setThemeName(mode == Mode.WEEK ? "primary" : "tertiary");
        printButton.setVisible(mode == Mode.WEEK);
    }

    private void movePeriod(int direction) {
        selectedDate = mode == Mode.DAY
                ? selectedDate.plusDays(direction)
                : monday(selectedDate).plusWeeks(direction);
        setPickerValue(selectedDate);
        updateRangeLabel();
        loadSelectedPeriod();
    }

    private void setPickerValue(LocalDate date) {
        changingDate = true;
        datePicker.setValue(date);
        changingDate = false;
    }

    private void updateRangeLabel() {
        if (mode == Mode.DAY) {
            rangeLabel.setText(LocaleAwareDateFormat.format(selectedDate));
        } else {
            LocalDate from = monday(selectedDate);
            rangeLabel.setText(LocaleAwareDateFormat.format(from) + " – "
                    + LocaleAwareDateFormat.format(from.plusDays(6)));
        }
    }

    private void loadSelectedPeriod() {
        TeacherContextResult context = contextHolder.current();
        if (context == null) {
            showLoading();
            contextHolder.load();
            return;
        }
        if (!context.isLinked()) {
            handleContext(context);
            return;
        }

        long sequence = requestSequence.incrementAndGet();
        Mode requestedMode = mode;
        LocalDate requestedDate = selectedDate;
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        showLoading();
        ContextAwareAsync.supplyAsync(() -> fetchPeriod(requestedMode, requestedDate))
                .whenComplete((data, failure) -> {
                    if (!ui.isAttached()) {
                        return;
                    }
                    ui.access(() -> {
                        if (!isAttached() || sequence != requestSequence.get()) {
                            return;
                        }
                        if (failure != null) {
                            showError(failure);
                        } else {
                            showData(data);
                        }
                    });
                });
    }

    private TimetableData fetchPeriod(Mode requestedMode, LocalDate requestedDate) {
        if (requestedMode == Mode.DAY) {
            ResponseEntity<TeacherDayDto> response = scheduleService.getMyDay(requestedDate);
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null || response.getBody().getLessons() == null) {
                throw new IllegalStateException("Pilot returned an empty or unsuccessful day timetable response");
            }
            return new TimetableData(response.getBody(), null);
        }
        ResponseEntity<TeacherWeekDto> response = scheduleService.getMyWeek(requestedDate);
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null || response.getBody().getDays() == null) {
            throw new IllegalStateException("Pilot returned an empty or unsuccessful week timetable response");
        }
        return new TimetableData(null, response.getBody());
    }

    private void renderDay(TeacherDayDto day) {
        dayAgenda.removeAll();
        dayAgenda.addClassName("studio-timetable__agenda");
        List<TeacherAgendaSlot> slots = slotsForDay(day);
        dayAgenda.add(new Span(LocaleAwareDateFormat.format(day.getDate())));
        if (slots.isEmpty()) {
            dayAgenda.add(new Div(new Span(I18n.t("edyra.studio.timetable.empty"))));
        } else {
            slots.forEach(slot -> dayAgenda.add(agendaItem(slot)));
        }
        stateHost.add(dayAgenda);
    }

    private void renderWeek(TeacherWeekDto week) {
        LocalDate from = week.getFrom();
        if (from == null) {
            from = monday(selectedDate);
        }
        weekGrid.setWeekStartDate(from);
        List<TeacherAgendaSlot> slots = week.getDays().stream()
                .filter(Objects::nonNull)
                .flatMap(day -> slotsForDay(day).stream())
                .toList();
        weekGrid.setItems(slots, false);
        weekGrid.setVisible(!slots.isEmpty());
        if (slots.isEmpty()) {
            stateHost.add(new Div(new Span(I18n.t("edyra.studio.timetable.empty"))));
        }
        stateHost.add(weekGrid);
        renderWeekMobileAgenda(week);
        stateHost.add(weekMobileAgenda);
    }

    private void renderWeekMobileAgenda(TeacherWeekDto week) {
        weekMobileAgenda.removeAll();
        weekMobileAgenda.addClassName("studio-timetable__mobile-week");
        List<TeacherDayDto> days = week.getDays() == null ? List.of() : week.getDays();
        LocalDate first = days.stream().map(TeacherDayDto::getDate)
                .filter(Objects::nonNull).findFirst().orElse(monday(selectedDate));
        if (selectedDate.isBefore(first) || selectedDate.isAfter(first.plusDays(6))) {
            selectedDate = first;
        }

        Div tabs = new Div();
        tabs.addClassName("studio-timetable__day-tabs");
        tabs.getElement().setAttribute("role", "tablist");
        for (TeacherDayDto day : days) {
            if (day == null || day.getDate() == null) {
                continue;
            }
            boolean selected = day.getDate().equals(selectedDate);
            String label = I18n.t("timetable.day." + day.getDate().getDayOfWeek().name());
            Button tab = new Button(label.length() > 3 ? label.substring(0, 3) : label);
            tab.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            tab.setClassName("is-selected", selected);
            tab.getElement().setAttribute("role", "tab");
            tab.getElement().setAttribute("aria-selected", Boolean.toString(selected));
            tab.addClickListener(event -> {
                selectedDate = day.getDate();
                setPickerValue(selectedDate);
                updateRangeLabel();
                renderWeekMobileAgenda(currentWeek);
            });
            tabs.add(tab);
        }
        weekMobileAgenda.add(tabs);

        TeacherDayDto selectedDay = days.stream()
                .filter(day -> day != null && selectedDate.equals(day.getDate()))
                .findFirst().orElse(null);
        if (selectedDay == null) {
            return;
        }
        weekMobileAgenda.add(new Span(LocaleAwareDateFormat.format(selectedDay.getDate())));
        List<TeacherAgendaSlot> slots = slotsForDay(selectedDay);
        if (slots.isEmpty()) {
            weekMobileAgenda.add(new Div(new Span(I18n.t("edyra.studio.timetable.empty"))));
        } else {
            slots.forEach(slot -> weekMobileAgenda.add(agendaItem(slot)));
        }
    }

    private List<TeacherAgendaSlot> slotsForDay(TeacherDayDto day) {
        List<TeacherAgendaSlot> slots = new ArrayList<>();
        if (day.getDate() == null) {
            return slots;
        }
        if (day.getLessons() != null) {
            day.getLessons().stream()
                    .filter(Objects::nonNull)
                    .map(lesson -> new TeacherAgendaSlot(day.getDate(), lesson, null))
                    .forEach(slots::add);
        }
        if (day.getBreaks() != null) {
            day.getBreaks().stream()
                    .filter(Objects::nonNull)
                    .map(period -> new TeacherAgendaSlot(day.getDate(), null, period))
                    .forEach(slots::add);
        }
        return slots.stream()
                .sorted(Comparator.comparing(TeacherAgendaSlot::getStartTime,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(TeacherAgendaSlot::getEndTime,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    private Div agendaItem(TeacherAgendaSlot slot) {
        Div item = new Div();
        item.addClassName(slot.isBreak()
                ? "studio-timetable__agenda-item studio-timetable__agenda-item--break"
                : "studio-timetable__agenda-item");
        if (!slot.isBreak()) {
            item.addClassName("studio-timetable__subject--" + Math.floorMod(
                    Objects.toString(slot.getSubjectCode(), "").hashCode(), 8));
            if (slot.getLesson().isChanged()) {
                item.addClassName("studio-timetable__agenda-item--changed");
            }
        }
        Span time = new Span(formatTime(slot.getStartTime()) + " – " + formatTime(slot.getEndTime()));
        time.addClassName("studio-timetable__agenda-time");
        Span title = new Span(slot.getTitle());
        title.addClassName("studio-timetable__agenda-title");
        item.add(time, title);
        if (!slot.isBreak() && slot.getLesson().isCoverLesson()) {
            Span cover = new Span(I18n.t("edyra.studio.timetable.cover-for",
                    Objects.toString(slot.getLesson().getCoverForTeacher(),
                            I18n.t("edyra.studio.timetable.unknown"))));
            cover.addClassName("studio-timetable__cover-badge");
            item.add(cover);
            if (StringUtils.hasText(slot.getLesson().getCoverWork())) {
                Span coverWork = new Span(I18n.t("edyra.studio.timetable.cover-work-label")
                        + ": " + coverWorkSummary(slot.getLesson().getCoverWork()));
                coverWork.addClassName("studio-timetable__cover-work");
                coverWork.getElement().setAttribute("title", slot.getLesson().getCoverWork());
                item.add(coverWork);
            }
        }
        if (StringUtils.hasText(slot.getDescription())) {
            item.add(new Span(slot.getDescription()));
        }
        if (!slot.isBreak() && slot.getLesson().isChanged()) {
            item.add(new Span(I18n.t("edyra.studio.timetable.changed")));
        }
        item.setWidthFull();
        item.getElement().setAttribute("role", "button");
        item.getElement().setAttribute("tabindex", "0");
        item.getElement().setAttribute("aria-label", slot.tooltip());
        item.getElement().addEventListener("click", event -> openDetails(slot));
        item.getElement().addEventListener("keydown", event -> {
            String key = event.getEventData().getString("event.key");
            if ("Enter".equals(key) || " ".equals(key)) {
                openDetails(slot);
            }
        }).addEventData("event.key");
        return item;
    }

    private void openDetails(TeacherAgendaSlot slot) {
        Dialog panel = new Dialog();
        panel.setHeaderTitle(slot.isBreak()
                ? I18n.t("edyra.studio.timetable.break-details")
                : I18n.t("edyra.studio.timetable.slot-details"));
        panel.setWidth("min(32rem, calc(100vw - 2rem))");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);
        content.add(detailRow(I18n.t("edyra.studio.timetable.date"), LocaleAwareDateFormat.format(slot.getDate())));
        content.add(detailRow(I18n.t("edyra.studio.timetable.time"),
                formatTime(slot.getStartTime()) + " – " + formatTime(slot.getEndTime())));
        content.add(detailRow(I18n.t("edyra.studio.timetable.subject"), slot.getTitle()));
        if (StringUtils.hasText(slot.getDescription())) {
            content.add(detailRow(I18n.t("edyra.studio.timetable.class-room"), slot.getDescription()));
        }
        if (!slot.isBreak() && StringUtils.hasText(slot.getWeekPattern())
                && !"DEFAULT".equalsIgnoreCase(slot.getWeekPattern())) {
            content.add(detailRow(I18n.t("edyra.studio.timetable.week-pattern"),
                    I18n.t("edyra.studio.timetable.pattern." + slot.getWeekPattern())));
        }
        if (!slot.isBreak() && slot.getLesson().isChanged()) {
            String previous = I18n.t("edyra.studio.timetable.previous-values",
                    Objects.toString(slot.getLesson().getPreviousTeacher(), I18n.t("edyra.studio.timetable.unknown")),
                    Objects.toString(slot.getLesson().getPreviousRoom(), I18n.t("edyra.studio.timetable.unknown")));
            content.add(detailRow(I18n.t("edyra.studio.timetable.changed"), previous));
        }
        if (!slot.isBreak()) {
            Button attendance = new Button(I18n.t("edyra.studio.attendance.open"),
                    event -> new TeacherAttendanceDialog(
                            attendanceService, studentService, slot.getLesson(), slot.getDate()));
            attendance.setIcon(VaadinIcon.CHECK_SQUARE.create());
            content.add(attendance);
        }
        if (!slot.isBreak() && slot.getLesson().isCoverLesson()) {
            content.add(detailRow(I18n.t("edyra.studio.timetable.cover-for-label"),
                    Objects.toString(slot.getLesson().getCoverForTeacher(),
                            I18n.t("edyra.studio.timetable.unknown"))));
            if (StringUtils.hasText(slot.getLesson().getCoverWork())) {
                content.add(detailRow(I18n.t("edyra.studio.timetable.cover-work-label"),
                        slot.getLesson().getCoverWork()));
            }
            Button roster = new Button(I18n.t("edyra.studio.timetable.cover-roster"),
                    event -> openCoverRoster(slot));
            roster.setIcon(VaadinIcon.USERS.create());
            content.add(roster);
            Button plan = new Button(I18n.t("edyra.studio.timetable.cover-plan"),
                    event -> openCoverPlan(slot));
            plan.setIcon(VaadinIcon.BOOK.create());
            content.add(plan);
        } else if (!slot.isBreak()) {
            Button plan = new Button(I18n.t("edyra.studio.timetable.prepare-cover-plan"),
                    event -> editCoverPlan(slot));
            plan.setIcon(VaadinIcon.EDIT.create());
            content.add(plan);
        }
        Button close = new Button(I18n.t("edyra.studio.timetable.close"), event -> panel.close());
        close.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        content.add(close);
        panel.add(content);
        panel.open();
    }

    private void openCoverRoster(TeacherAgendaSlot slot) {
        try {
            ResponseEntity<TeacherCoverRosterDto> response =
                    scheduleService.getMyCoverRoster(slot.getLesson().getSlotId(), slot.getDate());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Pilot did not return the approved cover roster");
            }

            TeacherCoverRosterDto roster = response.getBody();
            Grid<StudentLookupDto> grid = new Grid<>();
            grid.addColumn(student -> (Objects.toString(student.getFirstName(), "") + " "
                    + Objects.toString(student.getLastName(), "")).trim())
                    .setHeader(I18n.t("edyra.studio.timetable.student"));
            grid.addColumn(StudentLookupDto::getCode)
                    .setHeader(I18n.t("edyra.studio.timetable.student-code"));
            grid.setItems(roster.getStudents() == null ? List.of() : roster.getStudents());
            grid.setHeight("min(55vh, 30rem)");
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle(I18n.t("edyra.studio.timetable.cover-roster"));
            dialog.setWidth("min(42rem, calc(100vw - 2rem))");
            dialog.add(new Span(roster.getClassName()), grid);
            dialog.open();
        } catch (Exception exception) {
            log.warn("Could not load approved cover roster for slot {}", slot.getLesson().getSlotId(), exception);
            Notification.show(I18n.t("edyra.studio.timetable.cover-action-error"),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private static String coverWorkSummary(String coverWork) {
        return coverWork.length() <= 120 ? coverWork : coverWork.substring(0, 117) + "...";
    }

    private void openCoverPlan(TeacherAgendaSlot slot) {
        try {
            ResponseEntity<TeacherCoverLessonPlanDto> response =
                    coverPlanService.getMyPlan(slot.getLesson().getSlotId(), slot.getDate());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Studio did not return the cover plan state");
            }
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle(I18n.t("edyra.studio.timetable.cover-plan"));
            dialog.setWidth("min(42rem, calc(100vw - 2rem))");
            TeacherCoverLessonPlanDto plan = response.getBody();
            if (!plan.isAvailable()) {
                dialog.add(new Span(I18n.t("edyra.studio.timetable.no-plan-shared")));
            } else {
                VerticalLayout content = new VerticalLayout();
                content.setPadding(false);
                content.add(new Span(plan.getTitle()));
                TextArea planText = new TextArea(I18n.t("edyra.studio.timetable.plan-content"));
                planText.setValue(Objects.toString(plan.getContent(), ""));
                planText.setReadOnly(true);
                planText.setWidthFull();
                content.add(planText);
                dialog.add(content);
            }
            dialog.open();
        } catch (Exception exception) {
            log.warn("Could not load shared cover plan for slot {}", slot.getLesson().getSlotId(), exception);
            Notification.show(I18n.t("edyra.studio.timetable.cover-action-error"),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void editCoverPlan(TeacherAgendaSlot slot) {
        try {
            ResponseEntity<TeacherCoverLessonPlanDto> response =
                    coverPlanService.getMyPlan(slot.getLesson().getSlotId(), slot.getDate());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Studio did not return the lesson plan state");
            }
            TeacherCoverLessonPlanDto current = response.getBody();
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle(I18n.t("edyra.studio.timetable.prepare-cover-plan"));
            dialog.setWidth("min(42rem, calc(100vw - 2rem))");
            TextField title = new TextField(I18n.t("edyra.studio.timetable.plan-title"));
            title.setValue(Objects.toString(current.getTitle(), ""));
            title.setRequired(true);
            title.setWidthFull();
            TextArea planText = new TextArea(I18n.t("edyra.studio.timetable.plan-content"));
            planText.setMaxLength(1000);
            planText.setMinHeight("14rem");
            planText.setWidthFull();
            planText.setValue(Objects.toString(current.getContent(), ""));
            Checkbox share = new Checkbox(I18n.t("edyra.studio.timetable.share-with-cover"),
                    current.isSharedWithCover());
            Button save = new Button(I18n.t("edyra.studio.timetable.save-plan"), event -> {
                if (!StringUtils.hasText(title.getValue())) {
                    title.setInvalid(true);
                    return;
                }
                try {
                    ResponseEntity<TeacherCoverLessonPlanDto> saved = coverPlanService.saveMyPlan(
                            slot.getLesson().getSlotId(), slot.getDate(),
                            TeacherCoverLessonPlanUpdateDto.builder()
                                    .title(title.getValue())
                                    .content(planText.getValue())
                                    .sharedWithCover(share.getValue())
                                    .build());
                    if (saved == null || !saved.getStatusCode().is2xxSuccessful()) {
                        throw new IllegalStateException("Studio could not save the lesson plan");
                    }
                    dialog.close();
                    Notification.show(I18n.t("edyra.studio.timetable.plan-saved"),
                                    3000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                } catch (Exception exception) {
                    log.warn("Could not save cover plan for slot {}", slot.getLesson().getSlotId(), exception);
                    Notification.show(I18n.t("edyra.studio.timetable.cover-action-error"),
                                    5000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            });
            save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            Button cancel = new Button(I18n.t("edyra.studio.timetable.close"), event -> dialog.close());
            VerticalLayout content = new VerticalLayout(title, planText, share);
            content.setPadding(false);
            dialog.add(content);
            dialog.getFooter().add(cancel, save);
            dialog.open();
        } catch (Exception exception) {
            log.warn("Could not load lesson plan for slot {}", slot.getLesson().getSlotId(), exception);
            Notification.show(I18n.t("edyra.studio.timetable.cover-action-error"),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private static HorizontalLayout detailRow(String label, String value) {
        Span key = new Span(label);
        key.addClassName("studio-timetable__detail-label");
        Span text = new Span(value == null ? "" : value);
        HorizontalLayout row = new HorizontalLayout(key, text);
        row.setWidthFull();
        row.setAlignItems(Alignment.BASELINE);
        return row;
    }

    private void showLoading() {
        stateHost.removeAll();
        stateHost.addClassName("studio-timetable__loading");
        stateHost.add(new ProgressBar(), new Span(I18n.t("edyra.studio.timetable.loading")));
    }

    private void showError(Throwable failure) {
        String reference = UUID.randomUUID().toString().substring(0, 8);
        log.error("Teacher timetable unavailable (reference {})", reference, failure);
        stateHost.removeAll();
        stateHost.removeClassName("studio-timetable__loading");
        stateHost.add(new Span(I18n.t("edyra.studio.timetable.error", reference)));
        retryButton.setText(I18n.t("edyra.studio.timetable.retry"));
        retryButton.setIcon(VaadinIcon.REFRESH.create());
        retryButton.addClickListener(event -> loadSelectedPeriod());
        stateHost.add(retryButton);
    }

    private void showData(TimetableData data) {
        stateHost.removeAll();
        stateHost.removeClassName("studio-timetable__loading");
        LocalTime generatedTime = data.generatedAt() == null ? null : data.generatedAt().toLocalTime();
        updatedLabel.setText(I18n.t("edyra.studio.timetable.updated",
                generatedTime == null ? "" : generatedTime.format(HOUR)));
        stateHost.add(updatedLabel);
        if (mode == Mode.DAY) {
            currentDay = data.day();
            currentWeek = null;
            pendingNotice.setVisible(currentDay.isTimetableUpdatePending());
            stateHost.add(pendingNotice);
            renderDay(currentDay);
        } else {
            currentWeek = data.week();
            currentDay = null;
            pendingNotice.setVisible(currentWeek.isTimetableUpdatePending());
            stateHost.add(pendingNotice);
            renderWeek(currentWeek);
        }
    }

    private static String formatTime(LocalTime time) {
        return time == null ? "" : time.format(HOUR);
    }

    private static LocalDate monday(LocalDate date) {
        return date.with(DayOfWeek.MONDAY);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.timetable.title");
    }

    private enum Mode {
        DAY,
        WEEK
    }

    private record TimetableData(TeacherDayDto day, TeacherWeekDto week) {
        LocalDateTime generatedAt() {
            if (day != null && day.getGeneratedAt() != null) {
                return day.getGeneratedAt();
            }
            if (week != null && week.getGeneratedAt() != null) {
                return week.getGeneratedAt();
            }
            return null;
        }
    }

    private static final class TeacherAgendaSlot extends TimetableSlotDto {

        private final LocalDate date;
        private final TeacherLessonDto lesson;
        private final TeacherBreakDto breakPeriod;

        private TeacherAgendaSlot(LocalDate date, TeacherLessonDto lesson, TeacherBreakDto breakPeriod) {
            this.date = date;
            this.lesson = lesson;
            this.breakPeriod = breakPeriod;
            setDayOfWeek(date.getDayOfWeek());
            setStatus(IEnumTimeSlotStatus.Types.SCHEDULED);
            if (lesson != null) {
                setId(lesson.getSlotId());
                setTitle(StringUtils.hasText(lesson.getSubjectName())
                        ? lesson.getSubjectName() : Objects.toString(lesson.getSubjectCode(), ""));
                setDescription(Stream.of(
                                StringUtils.hasText(lesson.getClassName())
                                        ? lesson.getClassName() : lesson.getClassCode(),
                                StringUtils.hasText(lesson.getRoomName())
                                        ? lesson.getRoomName() : lesson.getRoomCode())
                        .filter(StringUtils::hasText)
                        .collect(Collectors.joining(" · ")));
                setLocation(StringUtils.hasText(lesson.getRoomName())
                        ? lesson.getRoomName() : lesson.getRoomCode());
                setSubject(lesson.getSubjectCode());
                setRoom(lesson.getRoomCode());
                setWeekPattern(lesson.getWeekPattern());
                setStartTime(lesson.getStartTime());
                setEndTime(lesson.getEndTime());
            } else {
                setTitle(I18n.t("edyra.studio.timetable.break." +
                        Objects.toString(breakPeriod.getType(), "OTHER").toLowerCase(Locale.ROOT)));
                setDescription("");
                setStartTime(breakPeriod.getStartTime());
                setEndTime(breakPeriod.getEndTime());
            }
        }

        private LocalDate getDate() {
            return date;
        }

        private TeacherLessonDto getLesson() {
            return lesson;
        }

        private String getSubjectCode() {
            return lesson == null ? "BREAK" : lesson.getSubjectCode();
        }

        private boolean isBreak() {
            return breakPeriod != null;
        }

        private String tooltip() {
            String time = formatTime(getStartTime()) + " – " + formatTime(getEndTime());
            if (isBreak()) {
                return getTitle() + "\n" + time;
            }
            StringBuilder details = new StringBuilder(getTitle())
                    .append("\n").append(time);
            if (StringUtils.hasText(getDescription())) {
                details.append("\n").append(getDescription());
            }
            if (lesson.isCoverLesson()) {
                details.append("\n").append(I18n.t("edyra.studio.timetable.cover-for",
                        Objects.toString(lesson.getCoverForTeacher(),
                                I18n.t("edyra.studio.timetable.unknown"))));
                if (StringUtils.hasText(lesson.getCoverWork())) {
                    details.append("\n").append(I18n.t("edyra.studio.timetable.cover-work-label"))
                            .append(": ").append(lesson.getCoverWork());
                }
            }
            if (StringUtils.hasText(getWeekPattern())
                    && !"DEFAULT".equalsIgnoreCase(getWeekPattern())) {
                details.append("\n").append(I18n.t("edyra.studio.timetable.pattern."
                        + getWeekPattern()));
            }
            if (lesson.isChanged()) {
                details.append("\n").append(I18n.t("edyra.studio.timetable.previous-values",
                        Objects.toString(lesson.getPreviousTeacher(),
                                I18n.t("edyra.studio.timetable.unknown")),
                        Objects.toString(lesson.getPreviousRoom(),
                                I18n.t("edyra.studio.timetable.unknown"))));
            }
            return details.toString();
        }
    }
}
