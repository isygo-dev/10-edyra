package eu.isygoit.ui.edyra.studio.views.calendar;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.shared.Registration;
import com.vaadin.flow.shared.communication.PushMode;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.dto.data.TeacherEventDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.time.MonthlyTableGrid;
import eu.isygoit.ui.common.time.MonthlyTableGridConfig;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextPanel;
import eu.isygoit.ui.edyra.studio.context.TeacherContextResult;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.TeacherScheduleConflictDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/calendar", layout = EdyraStudioMainLayout.class)
@RouteAlias(value = "edyra-studio/events", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherCalendarView extends VerticalLayout implements HasDynamicTitle {

    private static final String ALL_CATEGORIES = "ALL";
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final TeacherScheduleServiceApi scheduleService;
    private final TeacherContextHolder contextHolder;
    private final AtomicLong requestSequence = new AtomicLong();
    private final DatePicker datePicker = new DatePicker();
    private final Button previousButton = new Button(VaadinIcon.CHEVRON_LEFT.create());
    private final Button nextButton = new Button(VaadinIcon.CHEVRON_RIGHT.create());
    private final Button todayButton = new Button();
    private final Button conflictCheckButton = new Button();
    private final Button retryButton = new Button();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final Span monthLabel = new Span();
    private final Span updatedLabel = new Span();
    private final Span selectedDayLabel = new Span();
    private final Div stateHost = new Div();
    private final Div selectedDayEvents = new Div();
    private final HorizontalLayout calendarContent = new HorizontalLayout();
    private final VerticalLayout agendaPanel = new VerticalLayout();
    private final MonthlyTableGrid<TeacherCalendarSlot> monthGrid;

    private LocalDate selectedDate = LocalDate.now();
    private List<TeacherEventDto> events = List.of();
    private Registration contextRegistration;
    private boolean changingDate;

    public TeacherCalendarView(TeacherScheduleServiceApi scheduleService, TeacherContextHolder contextHolder) {
        this.scheduleService = scheduleService;
        this.contextHolder = contextHolder;
        setSizeFull();
        setPadding(false);
        setSpacing(true);
        addClassName("edyra-studio-calendar");

        monthGrid = new MonthlyTableGrid<>(buildMonthGridConfig());
        monthGrid.addClassName("studio-calendar__month-grid");

        PageHeader header = new PageHeader("edyra.studio.calendar.title", "edyra.studio.calendar.subtitle");
        header.addClassName("studio-calendar__page-header");
        retryButton.addClickListener(event -> loadSelectedMonth());
        configureAgendaPanel();
        add(header, new TeacherContextPanel(contextHolder), buildToolbar(), buildStateHost());
        updateMonthLabel();
    }

    private HorizontalLayout buildToolbar() {
        previousButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        previousButton.getElement().setAttribute("aria-label", I18n.t("edyra.studio.calendar.previous"));
        previousButton.addClickListener(event -> moveMonth(-1));

        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.getElement().setAttribute("aria-label", I18n.t("edyra.studio.calendar.next"));
        nextButton.addClickListener(event -> moveMonth(1));

        todayButton.setText(I18n.t("edyra.studio.calendar.today"));
        todayButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        todayButton.addClickListener(event -> selectDate(LocalDate.now()));

        conflictCheckButton.setText(I18n.t("edyra.studio.calendar.conflicts.open"));
        conflictCheckButton.setIcon(VaadinIcon.CHECK_CIRCLE.create());
        conflictCheckButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        conflictCheckButton.addClickListener(event ->
                new TeacherScheduleConflictDialog(scheduleService).open());

        datePicker.setLabel(I18n.t("edyra.studio.calendar.select-date"));
        datePicker.setValue(selectedDate);
        datePicker.setClearButtonVisible(false);
        datePicker.addValueChangeListener(event -> {
            if (!changingDate && event.getValue() != null) {
                selectDate(event.getValue());
            }
        });

        categoryFilter.setLabel(I18n.t("edyra.studio.calendar.filter"));
        categoryFilter.setItems(categoryOptions());
        categoryFilter.setItemLabelGenerator(this::categoryFilterLabel);
        categoryFilter.setValue(ALL_CATEGORIES);
        categoryFilter.setClearButtonVisible(false);
        categoryFilter.addValueChangeListener(event -> renderCalendar());

        monthLabel.addClassName("studio-calendar__month-label");
        HorizontalLayout navigation = new HorizontalLayout(previousButton, monthLabel, nextButton, todayButton);
        navigation.setAlignItems(Alignment.CENTER);
        navigation.setPadding(false);
        navigation.setSpacing(false);
        navigation.addClassName("studio-calendar__navigation");

        HorizontalLayout controls = new HorizontalLayout(datePicker, categoryFilter);
        controls.setAlignItems(Alignment.END);
        controls.setPadding(false);
        controls.setSpacing(true);

        HorizontalLayout toolbar = new HorizontalLayout(navigation, controls, conflictCheckButton);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");
        toolbar.setPadding(false);
        toolbar.addClassName("studio-calendar__toolbar");
        return toolbar;
    }

    private Div buildStateHost() {
        stateHost.addClassName("studio-calendar__state-host");
        return stateHost;
    }

    private MonthlyTableGridConfig<TeacherCalendarSlot> buildMonthGridConfig() {
        return MonthlyTableGridConfig.<TeacherCalendarSlot>builder()
                .withDateExtractor(TeacherCalendarSlot::date)
                .withStartTimeExtractor(TeacherCalendarSlot::startTimeOfDay)
                .withEndTimeExtractor(TeacherCalendarSlot::endTimeOfDay)
                .withTitleExtractor(slot -> slot.event().getTitle())
                .withColorExtractor(slot -> categoryColor(slot.event().getCategory()))
                .withDescriptionExtractor(slot -> categoryLabel(slot.event().getCategory()))
                .withTooltipExtractor(TeacherCalendarSlot::tooltip)
                .withIsEditable(slot -> false)
                .withOnDayClick(this::selectDate)
                .withOnEventClick(this::openDetails)
                .withEventDotPopulator((component, slot) -> {
                    if (component instanceof Div dot) {
                        dot.addClassName("studio-calendar__event-dot");
                        dot.addClassName(categoryClass(slot.event().getCategory()));
                        Span label = new Span(slot.event().getTitle());
                        label.addClassName("monthly-grid-event-label");
                        dot.add(label);
                    }
                })
                .build();
    }

    private void configureAgendaPanel() {
        agendaPanel.setPadding(false);
        agendaPanel.setSpacing(true);
        agendaPanel.addClassName("studio-calendar__agenda-panel");
        selectedDayLabel.addClassName("studio-calendar__selected-day");
        selectedDayEvents.addClassName("studio-calendar__agenda-list");
        selectedDayEvents.getElement().setAttribute("role", "list");
        agendaPanel.add(selectedDayLabel, selectedDayEvents);

        calendarContent.setWidthFull();
        calendarContent.setPadding(false);
        calendarContent.setSpacing(true);
        calendarContent.addClassName("studio-calendar__content");
        calendarContent.add(monthGrid, agendaPanel);
        calendarContent.expand(monthGrid);
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        UI ui = event.getUI();
        ui.getPushConfiguration().setPushMode(PushMode.AUTOMATIC);
        contextRegistration = contextHolder.addResultListener(result -> ui.access(() -> handleContext(result)));
        TeacherContextResult current = contextHolder.current();
        if (current == null) {
            showLoading();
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
            loadSelectedMonth();
        } else {
            showTeacherUnavailable();
        }
    }

    private void loadSelectedMonth() {
        TeacherContextResult context = contextHolder.current();
        if (context == null) {
            showLoading();
            contextHolder.load();
            return;
        }
        if (!context.isLinked()) {
            showTeacherUnavailable();
            return;
        }

        long sequence = requestSequence.incrementAndGet();
        YearMonth requestedMonth = YearMonth.from(selectedDate);
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        showLoading();
        ContextAwareAsync.supplyAsync(() -> fetchMonth(requestedMonth))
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
                            showEvents(data);
                        }
                    });
                });
    }

    private TeacherEventsDto fetchMonth(YearMonth month) {
        ResponseEntity<TeacherEventsDto> response =
                scheduleService.getMyEvents(month.atDay(1), month.lengthOfMonth());
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null || response.getBody().getEvents() == null) {
            throw new IllegalStateException("Pilot returned an empty or unsuccessful calendar response");
        }
        return response.getBody();
    }

    private void showLoading() {
        stateHost.removeAll();
        stateHost.addClassName("studio-calendar__loading");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        stateHost.add(progress, new Span(I18n.t("edyra.studio.calendar.loading")));
    }

    private void showError(Throwable failure) {
        String reference = UUID.randomUUID().toString().substring(0, 8);
        log.error("Teacher calendar unavailable (reference {})", reference, failure);
        stateHost.removeAll();
        stateHost.removeClassName("studio-calendar__loading");
        Span message = new Span(I18n.t("edyra.studio.calendar.error", reference));
        retryButton.setText(I18n.t("edyra.studio.calendar.retry"));
        retryButton.setIcon(VaadinIcon.REFRESH.create());
        stateHost.add(message, retryButton);
    }

    private void showTeacherUnavailable() {
        events = List.of();
        stateHost.removeAll();
        stateHost.removeClassName("studio-calendar__loading");
        stateHost.add(new Div(new Span(I18n.t("edyra.studio.calendar.teacher-unavailable"))));
    }

    private void showEvents(TeacherEventsDto data) {
        events = data.getEvents();
        updatedLabel.setText(data.getGeneratedAt() == null ? ""
                : I18n.t("edyra.studio.calendar.updated", data.getGeneratedAt().toLocalTime().format(HOUR)));
        updatedLabel.addClassName("studio-calendar__updated");
        updateMonthLabel();
        renderCalendar();
        stateHost.removeAll();
        stateHost.removeClassName("studio-calendar__loading");
        stateHost.add(updatedLabel, calendarContent);
    }

    private void renderCalendar() {
        YearMonth month = YearMonth.from(selectedDate);
        updateMonthLabel();
        List<TeacherCalendarSlot> slots = expandEvents(events, month).stream()
                .filter(this::matchesCategory)
                .sorted(Comparator.comparing(TeacherCalendarSlot::date)
                        .thenComparing(TeacherCalendarSlot::startTimeOfDay,
                                Comparator.nullsFirst(Comparator.naturalOrder())))
                .toList();
        monthGrid.setMonth(month, slots);
        renderSelectedDay(slots);
    }

    private void renderSelectedDay(List<TeacherCalendarSlot> slots) {
        selectedDayLabel.setText(LocaleAwareDateFormat.format(selectedDate));
        selectedDayEvents.removeAll();
        List<TeacherCalendarSlot> dayEvents = slots.stream()
                .filter(slot -> slot.date().equals(selectedDate))
                .toList();
        if (dayEvents.isEmpty()) {
            selectedDayEvents.add(new Div(new Span(I18n.t("edyra.studio.calendar.empty-day"))));
            return;
        }
        dayEvents.forEach(slot -> selectedDayEvents.add(agendaItem(slot)));
    }

    private Div agendaItem(TeacherCalendarSlot slot) {
        TeacherEventDto event = slot.event();
        Div item = new Div();
        item.addClassNames("studio-calendar__event", categoryClass(event.getCategory()));
        Span time = new Span(eventTimeLabel(event));
        time.addClassName("studio-calendar__event-time");
        Span title = new Span(Objects.toString(event.getTitle(), ""));
        title.addClassName("studio-calendar__event-title");
        Span category = new Span(categoryLabel(event.getCategory()));
        category.addClassName("studio-calendar__event-category");

        VerticalLayout text = new VerticalLayout(title, category);
        text.setPadding(false);
        text.setSpacing(false);
        item.add(time, text);
        if (StringUtils.hasText(event.getLocation())) {
            Span location = new Span(event.getLocation());
            location.addClassName("studio-calendar__event-location");
            item.add(location);
        }
        if (event.isRecurring()) {
            Span recurring = new Span(I18n.t("edyra.studio.calendar.recurring"));
            recurring.addClassName("studio-calendar__event-recurring");
            item.add(recurring);
        }
        item.getElement().setAttribute("role", "button");
        item.getElement().setAttribute("tabindex", "0");
        item.getElement().setAttribute("aria-label", slot.tooltip());
        item.getElement().addEventListener("click", eventClick -> openDetails(slot));
        item.getElement().addEventListener("keydown", eventKey -> {
            String key = eventKey.getEventData().getString("event.key");
            if ("Enter".equals(key) || " ".equals(key)) {
                openDetails(slot);
            }
        }).addEventData("event.key");
        return item;
    }

    private void openDetails(TeacherCalendarSlot slot) {
        selectedDate = slot.date();
        setDatePickerValue(selectedDate);
        renderCalendar();

        TeacherEventDto event = slot.event();
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(Objects.toString(event.getTitle(), I18n.t("edyra.studio.calendar.event")));
        dialog.setWidth("min(32rem, calc(100vw - 2rem))");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);
        content.add(detailRow(I18n.t("edyra.studio.calendar.category"), categoryLabel(event.getCategory())));
        content.add(detailRow(I18n.t("edyra.studio.calendar.date"), eventDateLabel(event)));
        content.add(detailRow(I18n.t("edyra.studio.calendar.time"), eventTimeLabel(event)));
        if (StringUtils.hasText(event.getLocation())) {
            content.add(detailRow(I18n.t("edyra.studio.calendar.location"), event.getLocation()));
        }
        if (StringUtils.hasText(event.getClassCode())) {
            content.add(detailRow(I18n.t("edyra.studio.calendar.class"), event.getClassCode()));
        }
        if (StringUtils.hasText(event.getRoomCode())) {
            content.add(detailRow(I18n.t("edyra.studio.calendar.room"), event.getRoomCode()));
        }
        if (event.isRecurring()) {
            content.add(detailRow(I18n.t("edyra.studio.calendar.recurrence"),
                    I18n.t("edyra.studio.calendar.recurring")));
        }
        Button close = new Button(I18n.t("edyra.studio.calendar.close"), click -> dialog.close());
        close.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        content.add(close);
        dialog.add(content);
        dialog.open();
    }

    private static HorizontalLayout detailRow(String label, String value) {
        Span key = new Span(label);
        key.addClassName("studio-calendar__detail-label");
        Span text = new Span(value == null ? "" : value);
        HorizontalLayout row = new HorizontalLayout(key, text);
        row.setWidthFull();
        row.setAlignItems(Alignment.BASELINE);
        return row;
    }

    private void moveMonth(int offset) {
        YearMonth target = YearMonth.from(selectedDate).plusMonths(offset);
        selectedDate = target.atDay(Math.min(selectedDate.getDayOfMonth(), target.lengthOfMonth()));
        setDatePickerValue(selectedDate);
        updateMonthLabel();
        loadSelectedMonth();
    }

    private void selectDate(LocalDate date) {
        if (date == null) {
            return;
        }
        boolean monthChanged = !YearMonth.from(selectedDate).equals(YearMonth.from(date));
        selectedDate = date;
        setDatePickerValue(date);
        updateMonthLabel();
        if (monthChanged) {
            loadSelectedMonth();
        } else {
            renderCalendar();
        }
    }

    private void setDatePickerValue(LocalDate date) {
        changingDate = true;
        datePicker.setValue(date);
        changingDate = false;
    }

    private void updateMonthLabel() {
        Locale locale = UI.getCurrent() == null ? Locale.getDefault() : UI.getCurrent().getLocale();
        monthLabel.setText(YearMonth.from(selectedDate).atDay(1)
                .format(DateTimeFormatter.ofPattern("LLLL yyyy", locale)));
    }

    private List<TeacherCalendarSlot> expandEvents(List<TeacherEventDto> source, YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.atEndOfMonth();
        List<TeacherCalendarSlot> result = new ArrayList<>();
        for (TeacherEventDto event : source) {
            if (event == null || event.getStartTime() == null) {
                continue;
            }
            LocalDate start = event.getStartTime().toLocalDate();
            LocalDate end = event.getEndTime() == null ? start : event.getEndTime().toLocalDate();
            if (end.isBefore(start)) {
                end = start;
            }
            LocalDate date = start.isBefore(monthStart) ? monthStart : start;
            LocalDate lastDate = end.isAfter(monthEnd) ? monthEnd : end;
            while (!date.isAfter(lastDate)) {
                result.add(new TeacherCalendarSlot(event, date));
                date = date.plusDays(1);
            }
        }
        return result;
    }

    private boolean matchesCategory(TeacherCalendarSlot slot) {
        String selected = categoryFilter.getValue();
        return selected == null || ALL_CATEGORIES.equals(selected)
                || (slot.event().getCategory() != null && selected.equals(slot.event().getCategory().name()));
    }

    private List<String> categoryOptions() {
        List<String> options = new ArrayList<>();
        options.add(ALL_CATEGORIES);
        for (IEnumEventCategory.Types category : IEnumEventCategory.Types.values()) {
            options.add(category.name());
        }
        return options;
    }

    private String categoryFilterLabel(String value) {
        return ALL_CATEGORIES.equals(value) ? I18n.t("edyra.studio.calendar.all-categories")
                : categoryLabel(IEnumEventCategory.Types.valueOf(value));
    }

    private static String categoryLabel(IEnumEventCategory.Types category) {
        return I18n.t("calendar.category." + (category == null ? "OTHER" : category.name()));
    }

    private static String categoryClass(IEnumEventCategory.Types category) {
        return "studio-calendar__category--"
                + (category == null ? "other" : category.name().toLowerCase(Locale.ROOT));
    }

    private static String categoryColor(IEnumEventCategory.Types category) {
        if (category == null) {
            return "#eef2f7";
        }
        return switch (category) {
            case MEETING -> "#e4efff";
            case EXAM -> "#fff1d6";
            case PROJECT -> "#eee9ff";
            case SCHOOL_EVENT -> "#e4f6e9";
            case PARENT_MEETING -> "#fde8f1";
            case FIELD_TRIP -> "#e1f4f3";
            case CLASS_COUNCIL -> "#e2f2fa";
            case OTHER -> "#eef2f7";
        };
    }

    private static String eventTimeLabel(TeacherEventDto event) {
        if (event.isAllDay()) {
            return I18n.t("edyra.studio.calendar.all-day");
        }
        if (event.getStartTime() == null) {
            return "";
        }
        String start = event.getStartTime().toLocalTime().format(HOUR);
        return event.getEndTime() == null ? start
                : start + " – " + event.getEndTime().toLocalTime().format(HOUR);
    }

    private static String eventDateLabel(TeacherEventDto event) {
        if (event.getStartTime() == null) {
            return "";
        }
        String start = LocaleAwareDateFormat.format(event.getStartTime().toLocalDate());
        if (event.getEndTime() == null || event.getEndTime().toLocalDate().equals(event.getStartTime().toLocalDate())) {
            return start;
        }
        return start + " – " + LocaleAwareDateFormat.format(event.getEndTime().toLocalDate());
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.calendar.title");
    }

    private record TeacherCalendarSlot(TeacherEventDto event, LocalDate date)
            implements DayTimeSlot<LocalDateTime, IEnumTimeSlotStatus.Types> {

        @Override
        public DayOfWeek getDayOfWeek() {
            return date.getDayOfWeek();
        }

        @Override
        public LocalDateTime getStartTime() {
            return event.getStartTime();
        }

        @Override
        public LocalDateTime getEndTime() {
            return event.getEndTime();
        }

        @Override
        public String getTitle() {
            return Objects.toString(event.getTitle(), "");
        }

        @Override
        public String getDescription() {
            return categoryLabel(event.getCategory());
        }

        @Override
        public String getLocation() {
            return event.getLocation();
        }

        @Override
        public String getOwner() {
            return null;
        }

        @Override
        public IEnumTimeSlotStatus.Types getStatus() {
            return IEnumTimeSlotStatus.Types.SCHEDULED;
        }

        LocalTime startTimeOfDay() {
            return event.isAllDay() || event.getStartTime() == null ? null : event.getStartTime().toLocalTime();
        }

        LocalTime endTimeOfDay() {
            return event.isAllDay() || event.getEndTime() == null ? null : event.getEndTime().toLocalTime();
        }

        String tooltip() {
            StringBuilder result = new StringBuilder(getTitle())
                    .append("\n").append(categoryLabel(event.getCategory()))
                    .append("\n").append(LocaleAwareDateFormat.format(date));
            if (StringUtils.hasText(eventTimeLabel(event))) {
                result.append("\n").append(eventTimeLabel(event));
            }
            if (StringUtils.hasText(event.getLocation())) {
                result.append("\n").append(event.getLocation());
            }
            if (StringUtils.hasText(event.getClassCode())) {
                result.append("\n").append(I18n.t("edyra.studio.calendar.class"))
                        .append(": ").append(event.getClassCode());
            }
            if (StringUtils.hasText(event.getRoomCode())) {
                result.append("\n").append(I18n.t("edyra.studio.calendar.room"))
                        .append(": ").append(event.getRoomCode());
            }
            if (event.isRecurring()) {
                result.append("\n").append(I18n.t("edyra.studio.calendar.recurring"));
            }
            return result.toString();
        }
    }
}
