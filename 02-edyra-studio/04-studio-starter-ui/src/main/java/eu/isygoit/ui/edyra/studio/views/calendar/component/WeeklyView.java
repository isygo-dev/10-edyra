package eu.isygoit.ui.edyra.studio.views.calendar.component;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.time.WeeklyTableGrid;
import eu.isygoit.ui.common.time.WeeklyTableGridConfig;
import eu.isygoit.ui.edyra.studio.views.calendar.CalendarEventTooltips;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.CreateEventDialog;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.DeleteEventDialog;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.UpdateEventDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioUiPalette;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class WeeklyView extends VerticalLayout {

    /**
     * Format court pour les en-têtes : "27", "28", …
     */
    private static final DateTimeFormatter DAY_OF_MONTH_FMT = DateTimeFormatter.ofPattern("d");

    private final WeeklyTableGrid<CalendarEventMinDto> grid;
    private final CalendarEventFacadeServiceApi service;
    private final StaffServiceApi staffService;
    private final ParentServiceApi parentService;
    private final Consumer<LocalDate> onDayClick;
    private final Runnable onRefresh;

    public WeeklyView(CalendarEventFacadeServiceApi service,
                      StaffServiceApi staffService,
                      ParentServiceApi parentService,
                      Consumer<LocalDate> onDayClick,
                      Runnable onRefresh) {
        this.service = service;
        this.staffService = staffService;
        this.parentService = parentService;
        this.onDayClick = onDayClick;
        this.onRefresh = onRefresh;
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("weekly-view");   // ← ancre CSS

        // Date du lundi de la semaine affichée, utilisée par le label enrichi
        // (sera recalculée par setWeek ; valeur initiale = semaine courante).
        LocalDate[] weekStartRef = {LocalDate.now().with(DayOfWeek.MONDAY)};

        WeeklyTableGridConfig<CalendarEventMinDto> config = WeeklyTableGridConfig.<CalendarEventMinDto>builder()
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

                .withColorExtractor(e -> {
                    String c = e.getColor();
                    return (c == null || c.isBlank()) ? StudioUiPalette.PRIMARY : c;
                })

                .withIsEditable(e -> true)
                .withOnEventClick(this::openUpdate)
                .withOnEventEdit(this::openUpdate)
                .withOnEventDelete(event -> new DeleteEventDialog(service, event, onRefresh).open())
                .withOnEmptyCellClick((day, start) -> {
                    LocalDate date = weekStartRef[0].with(day);
                    new CreateEventDialog(service, date, onRefresh,
                            staffService, parentService).open();
                })

                .withDaysOfWeek(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))

                // En-tête enrichi : "Lundi 27" — améliore la lisibilité,
                // indépendamment du problème de CSS.
                .withDayLabelExtractor(day -> {
                    String label = I18n.t("timetable.day." + day.name());
                    LocalDate d = weekStartRef[0].with(day);
                    return label + " " + d.format(DAY_OF_MONTH_FMT);
                })

                .withIsTodayPredicate(day -> day == LocalDate.now().getDayOfWeek())
                .withStartHour(7)
                .withEndHour(20)
                .withStepMinutes(5)
                .withPalette(StudioUiPalette.calendarEventPalette())
                .withShowNowIndicator(true)

                .withTooltipExtractor(CalendarEventTooltips::build)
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

    private static int computeSpan(CalendarEventMinDto event) {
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

        grid.setWeekStartDate(start);
        grid.setItems(events, true);
    }

    private void openUpdate(CalendarEventMinDto event) {
        try {
            CalendarEventDto full = service.findById(event.getId()).getBody();
            if (full != null) {
                new UpdateEventDialog(service, full, onRefresh,
                        staffService, parentService).open();
            }
        } catch (Exception ignored) {
        }
    }
}