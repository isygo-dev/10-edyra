package eu.isygoit.ui.edyra.studio.views.calendar.component;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.ui.common.time.DailyTableGrid;
import eu.isygoit.ui.common.time.DailyTableGridConfig;
import eu.isygoit.ui.edyra.studio.views.calendar.CalendarEventTooltips;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.CreateEventDialog;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.DeleteEventDialog;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.UpdateEventDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioUiPalette;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DailyView extends VerticalLayout {

    private final CalendarEventFacadeServiceApi service;
    private final StaffServiceApi staffService;
    private final ParentServiceApi parentService;
    private final Runnable onRefresh;
    private final DailyTableGrid<CalendarEventMinDto> dailyGrid;
    private LocalDate currentDate = LocalDate.now();

    public DailyView(CalendarEventFacadeServiceApi service,
                     StaffServiceApi staffService,
                     ParentServiceApi parentService,
                     Runnable onRefresh) {
        this.service = service;
        this.staffService = staffService;
        this.parentService = parentService;
        this.onRefresh = onRefresh;

        setPadding(false);
        setSpacing(false);
        setWidthFull();

        DailyTableGridConfig<CalendarEventMinDto> config = DailyTableGridConfig.<CalendarEventMinDto>builder()
                .withStartTimeExtractor(e -> e.getStartTime() != null ? e.getStartTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withEndTimeExtractor(e -> e.getEndTime() != null ? e.getEndTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withTitleExtractor(e -> e.getTitle() != null ? e.getTitle() : "")
                .withLocationExtractor(e -> e.getLocation() != null ? e.getLocation() : "")
                // same tooltip as the weekly and monthly grids
                .withTooltipExtractor(CalendarEventTooltips::build)
                // Owner line — full name (ownerRef) instead of the raw code
                .withOwnerExtractor(CalendarEventTooltips::ownerDisplayName)
                .withCategoryKeyExtractor(e -> e.getCategory() != null ? e.getCategory().name() : "OTHER")

                .withColorExtractor(e -> {
                    String c = e.getColor();
                    return (c == null || c.isBlank()) ? StudioUiPalette.PRIMARY : c;
                })

                .withOnEventClick(this::openUpdate)
                .withOnEventEdit(this::openUpdate)
                .withOnEventDelete(event -> new DeleteEventDialog(service, event, onRefresh).open())
                .withOnEmptyCellClick((start, end) ->
                        new CreateEventDialog(service, currentDate, onRefresh,
                                staffService, parentService).open())

                .withSlotContentPopulator((component, evt) -> {
                    Span title = new Span(evt.getTitle() != null ? evt.getTitle() : "");
                    title.addClassName("timetable-slot-title");
                    component.add(title);

                    int span = computeSpan(evt);
                    if (span > 1) {
                        Span meta = new Span(evt.getLocation() != null ? evt.getLocation() : "");
                        meta.addClassName("timetable-slot-meta");
                        component.add(meta);
                    }
                    if (span > 2 && evt.getStartTime() != null && evt.getEndTime() != null) {
                        Span timeRange = new Span(
                                evt.getStartTime().toLocalTime() + " – " + evt.getEndTime().toLocalTime()
                        );
                        timeRange.addClassName("timetable-slot-time-range");
                        component.add(timeRange);
                    }
                })

                .withIsEditable(e -> true)
                .withStartHour(7)
                .withEndHour(20)
                .withStepMinutes(5)
                .withShowNowIndicator(true)
                .withPalette(StudioUiPalette.calendarEventPalette())
                .build();

        dailyGrid = new DailyTableGrid<>(config);
        dailyGrid.setWidthFull();
        add(dailyGrid);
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

    public void setDay(LocalDate date) {
        this.currentDate = date != null ? date : LocalDate.now();

        List<CalendarEventMinDto> raw = service.findAllList().getBody();
        // Defensive copy — the REST response may be immutable.
        List<CalendarEventMinDto> all = raw != null ? new ArrayList<>(raw) : new ArrayList<>();

        List<CalendarEventMinDto> events = all.stream()
                .filter(e -> e.getStartTime() != null
                        && e.getStartTime().toLocalDate().equals(currentDate))
                .collect(Collectors.toList());

        dailyGrid.setDate(currentDate, events);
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