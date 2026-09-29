package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.common.time.WeeklyTableGrid;
import eu.isygoit.ui.common.time.WeeklyTableGridConfig;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.CreateEventDialog;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class WeeklyView extends VerticalLayout {

    private final WeeklyTableGrid<CalendarEventMinDto> grid;
    private final CalendarEventServiceApi service;
    private final Consumer<LocalDate> onDayClick;
    private final Runnable onRefresh;

    public WeeklyView(CalendarEventServiceApi service,
                      Consumer<LocalDate> onDayClick,
                      Runnable onRefresh) {
        this.service = service;
        this.onDayClick = onDayClick;
        this.onRefresh = onRefresh;
        setPadding(false);
        setSpacing(false);
        setWidthFull();

        WeeklyTableGridConfig<CalendarEventMinDto> config = WeeklyTableGridConfig.<CalendarEventMinDto>builder()
                // ---- extractors ----
                .withDayOfWeekExtractor(e -> e.getStartTime() != null
                        ? e.getStartTime().getDayOfWeek() : DayOfWeek.MONDAY)
                .withDateExtractor(e -> e.getStartTime() != null
                        ? e.getStartTime().toLocalDate() : LocalDate.now())
                .withStartTimeExtractor(e -> e.getStartTime() != null
                        ? e.getStartTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withEndTimeExtractor(e -> e.getEndTime() != null
                        ? e.getEndTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withTitleExtractor(e -> e.getTitle() != null ? e.getTitle() : "")
                .withLocationExtractor(e -> e.getLocation() != null ? e.getLocation() : "")
                .withCategoryKeyExtractor(e -> e.getCategory() != null ? e.getCategory().name() : "OTHER")

                // ---- handlers ----
                .withIsEditable(e -> true)
                .withOnEventClick(this::openUpdate)
                .withOnEventEdit(this::openUpdate)
                .withOnEventDelete(event -> new PinBaseActionDialog(
                        I18n.t("calendar.delete.dialog.title"),
                        I18n.t("calendar.delete.dialog.confirmation", event.getTitle()),
                        onRefresh, true
                ) {
                    @Override
                    protected boolean onOk() {
                        if (!validatePin()) {
                            append(I18n.t("calendar.delete.dialog.invalid.code"));
                            return false;
                        }
                        try {
                            service.delete(event.getId());   // inherited
                            append(I18n.t("calendar.delete.dialog.success"));
                            return true;
                        } catch (Exception ex) {
                            append(I18n.t("calendar.delete.dialog.error", ex.getMessage()));
                            return false;
                        }
                    }
                }.open())
                .withOnEmptyCellClick((day, start) -> {
                    LocalDate date = LocalDate.now().with(day);
                    new CreateEventDialog(service, date, onRefresh).open();
                })

                // ---- header & timetable settings ----
                .withDaysOfWeek(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
                .withDayLabelExtractor(day -> I18n.t("timetable.day." + day.name().toLowerCase()))
                .withIsTodayPredicate(day -> day == LocalDate.now().getDayOfWeek())
                .withStartHour(7)
                .withEndHour(21)
                .withStepMinutes(30)
                .withPalette(List.of(
                        new String[]{"#E3F2FD", "#1976D2"},
                        new String[]{"#F3E5F5", "#8E24AA"},
                        new String[]{"#E8F5E9", "#2E7D32"},
                        new String[]{"#FFF3E0", "#EF6C00"},
                        new String[]{"#FCE4EC", "#C2185B"},
                        new String[]{"#E0F7FA", "#00838F"},
                        new String[]{"#FFF8E1", "#F9A825"},
                        new String[]{"#EDE7F6", "#5E35B1"}
                ))
                .withShowNowIndicator(true)

                // ---- slot content renderer ----
                // `component` is typed Component  → cast to VerticalLayout.
                // `evt` is already typed CalendarEventDto → no cast.
                .withSlotContentPopulator((component, evt) -> {
                    if (!(component instanceof VerticalLayout content)) return;

                    Span title = new Span(evt.getTitle() != null ? evt.getTitle() : "");
                    title.addClassName("timetable-slot-title");
                    content.add(title);

                    int span = computeSpan(evt);
                    if (span > 1) {
                        Span meta = new Span(evt.getLocation() != null ? evt.getLocation() : "");
                        meta.addClassName("timetable-slot-meta");
                        content.add(meta);
                    }
                    if (span > 2 && evt.getStartTime() != null && evt.getEndTime() != null) {
                        Span timeRange = new Span(
                                evt.getStartTime().toLocalTime() + " – " + evt.getEndTime().toLocalTime()
                        );
                        timeRange.addClassName("timetable-slot-time-range");
                        content.add(timeRange);
                    }
                })
                .build();

        grid = new WeeklyTableGrid<>(config);
        grid.setWidthFull();
        add(grid);
    }

    private int computeSpan(CalendarEventMinDto event) {
        if (event.getStartTime() == null || event.getEndTime() == null) return 1;
        int step = 30;
        int duration = (int) Duration.between(
                event.getStartTime().toLocalTime(),
                event.getEndTime().toLocalTime()
        ).toMinutes();
        if (duration <= 0) return 1;
        return Math.max(1, (int) Math.round(duration / (double) step));
    }

    public void setWeek(LocalDate date) {
        LocalDate start = (date != null ? date : LocalDate.now()).with(DayOfWeek.MONDAY);
        LocalDate end = start.plusDays(6);

        List<CalendarEventMinDto> all = service.findAllList().getBody();
        if (all == null) all = Collections.emptyList();

        List<CalendarEventMinDto> events = all.stream()
                .filter(e -> e.getStartTime() != null)
                .filter(e -> {
                    LocalDate d = e.getStartTime().toLocalDate();
                    return !d.isBefore(start) && !d.isAfter(end);
                })
                .collect(Collectors.toList());
        grid.setItems(events, true);
    }

    private void openUpdate(CalendarEventMinDto event) {
        try {
            CalendarEventDto full = service.findById(event.getId()).getBody();
            if (full != null) {
                new UpdateEventDialog(service, full, onRefresh).open();
            }
        } catch (Exception ignored) {
        }
    }
}