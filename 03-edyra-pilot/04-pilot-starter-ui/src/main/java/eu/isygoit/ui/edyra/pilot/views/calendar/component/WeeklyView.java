package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.service.edyra.CalendarService;
import eu.isygoit.ui.common.time.WeeklyTableGrid;
import eu.isygoit.ui.common.time.WeeklyTableGridConfig;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Weekly calendar view using WeeklyTableGrid adapted for events.
 */
@CssImport("./styles/split/18-calendar.css")
public class WeeklyView extends VerticalLayout {

    private final WeeklyTableGrid<CalendarEventDto> grid;
    private final CalendarService service;
    private final Consumer<LocalDate> onDayClick;
    private final Runnable onRefresh;

    public WeeklyView(CalendarService service, Consumer<LocalDate> onDayClick, Runnable onRefresh) {
        this.service = service;
        this.onDayClick = onDayClick;
        this.onRefresh = onRefresh;
        setPadding(false);
        setSpacing(false);
        setWidthFull();

        WeeklyTableGridConfig<CalendarEventDto> config = WeeklyTableGridConfig.<CalendarEventDto>builder()
                // Map event to DayOfWeek
                .dayOfWeekExtractor(e -> e.getStartTime().getDayOfWeek())
                // Map event to start/end times
                .startTimeExtractor(e -> e.getStartTime().toLocalTime())
                .endTimeExtractor(e -> e.getEndTime().toLocalTime())
                // Subject = title, teacher = empty, room = location
                .subjectNameExtractor(CalendarEventDto::getTitle)
                .teacherNameExtractor(e -> "")
                .roomNameExtractor(e -> e.getLocation() != null ? e.getLocation() : "")
                // Category key for color
                .categoryKeyExtractor(e -> e.getCategory() != null ? e.getCategory().name() : "OTHER")
                // Description
                .descriptionExtractor(CalendarEventDto::getDescription)
                // Actions
                .onSlotClick(event -> new UpdateEventDialog(service, event, onRefresh).open())
                .onSlotDelete(event -> {
                    new eu.isygoit.ui.common.dialog.PinBaseActionDialog(
                            eu.isygoit.i18n.I18n.t("calendar.delete.dialog.title"),
                            eu.isygoit.i18n.I18n.t("calendar.delete.dialog.confirmation", event.getTitle()),
                            onRefresh, true
                    ) {
                        @Override
                        protected boolean onOk() {
                            if (!validatePin()) {
                                append(eu.isygoit.i18n.I18n.t("calendar.delete.dialog.invalid.code"));
                                return false;
                            }
                            try {
                                service.deleteById(event.getId());
                                append(eu.isygoit.i18n.I18n.t("calendar.delete.dialog.success"));
                                return true;
                            } catch (Exception ex) {
                                append(eu.isygoit.i18n.I18n.t("calendar.delete.dialog.error", ex.getMessage()));
                                return false;
                            }
                        }
                    }.open();
                })
                .onEmptyCellClick((day, start) -> {
                    // Create event at this day and time
                    LocalDate date = LocalDate.now().with(day);
                    new eu.isygoit.ui.edyra.pilot.views.calendar.dialog.CreateEventDialog(service, date, onRefresh).open();
                })
                .isEditable(e -> true)
                // Header
                .daysOfWeek(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
                .dayLabelExtractor(day -> eu.isygoit.i18n.I18n.t("timetable.day." + day.name().toLowerCase()))
                .isTodayPredicate(day -> day == LocalDate.now().getDayOfWeek())
                .startHour(7)
                .endHour(21)
                .stepMinutes(30)
                .palette(List.of(
                        new String[]{"#E3F2FD", "#1976D2"},
                        new String[]{"#F3E5F5", "#8E24AA"},
                        new String[]{"#E8F5E9", "#2E7D32"},
                        new String[]{"#FFF3E0", "#EF6C00"},
                        new String[]{"#FCE4EC", "#C2185B"},
                        new String[]{"#E0F7FA", "#00838F"},
                        new String[]{"#FFF8E1", "#F9A825"},
                        new String[]{"#EDE7F6", "#5E35B1"}
                ))
                .showNowIndicator(true)
                .slotContentPopulator((component, slot) -> {
                    // Custom render: show title, time, and location
                    if (component instanceof com.vaadin.flow.component.orderedlayout.VerticalLayout content) {
                        com.vaadin.flow.component.html.Span title = new com.vaadin.flow.component.html.Span(slot.getTitle());
                        title.addClassName("timetable-slot-title");
                        content.add(title);
                        int span = computeSpan(slot);
                        if (span > 1) {
                            com.vaadin.flow.component.html.Span meta = new com.vaadin.flow.component.html.Span(
                                    slot.getLocation() != null ? slot.getLocation() : ""
                            );
                            meta.addClassName("timetable-slot-meta");
                            content.add(meta);
                        }
                        if (span > 2) {
                            com.vaadin.flow.component.html.Span timeRange = new com.vaadin.flow.component.html.Span(
                                    slot.getStartTime().toLocalTime() + " – " + slot.getEndTime().toLocalTime()
                            );
                            timeRange.addClassName("timetable-slot-time-range");
                            content.add(timeRange);
                        }
                    }
                })
                .build();

        grid = new WeeklyTableGrid<>(config);
        grid.setWidthFull();
        add(grid);
    }

    private int computeSpan(CalendarEventDto event) {
        int step = 30;
        int duration = (int) java.time.Duration.between(
                event.getStartTime().toLocalTime(),
                event.getEndTime().toLocalTime()
        ).toMinutes();
        return Math.max(1, (int) Math.round(duration / (double) step));
    }

    public void setWeek(LocalDate date) {
        // Get all events for the week starting from Monday
        LocalDate start = date.with(DayOfWeek.MONDAY);
        LocalDate end = start.plusDays(6);
        List<CalendarEventDto> events = service.findAll().stream()
                .filter(e -> !e.getStartTime().toLocalDate().isBefore(start) &&
                        !e.getStartTime().toLocalDate().isAfter(end))
                .collect(Collectors.toList());
        grid.setItems(events, true);
    }
}