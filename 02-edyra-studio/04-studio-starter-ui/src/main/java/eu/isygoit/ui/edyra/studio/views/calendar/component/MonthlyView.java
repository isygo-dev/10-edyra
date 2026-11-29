package eu.isygoit.ui.edyra.studio.views.calendar.component;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.ui.common.time.MonthlyTableGrid;
import eu.isygoit.ui.common.time.MonthlyTableGridConfig;
import eu.isygoit.ui.edyra.studio.views.calendar.CalendarEventTooltips;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.DeleteEventDialog;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.UpdateEventDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioUiPalette;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class MonthlyView extends VerticalLayout {

    private final MonthlyTableGrid<CalendarEventMinDto> grid;
    private final CalendarEventFacadeServiceApi service;
    private final StaffServiceApi staffService;
    private final ParentServiceApi parentService;
    private final Consumer<LocalDate> onDayClick;
    private final Runnable onRefresh;

    public MonthlyView(CalendarEventFacadeServiceApi service,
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

        MonthlyTableGridConfig<CalendarEventMinDto> config = MonthlyTableGridConfig.<CalendarEventMinDto>builder()
                .withDateExtractor(e -> e.getStartTime() != null
                        ? e.getStartTime().toLocalDate() : LocalDate.now())
                .withStartTimeExtractor(e -> e.getStartTime() != null
                        ? e.getStartTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withEndTimeExtractor(e -> e.getEndTime() != null
                        ? e.getEndTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withTitleExtractor(e -> e.getTitle() != null ? e.getTitle() : "")
                .withColorExtractor(e -> {
                    String c = e.getColor();
                    return (c == null || c.isBlank()) ? StudioUiPalette.PRIMARY : c;
                })
                // same tooltip as the daily and weekly grids
                .withTooltipExtractor(CalendarEventTooltips::build)
                .withOnDayClick(onDayClick)
                .withOnEventClick(this::openUpdate)
                .withOnEventEdit(this::openUpdate)
                .withOnEventDelete(event -> new DeleteEventDialog(service, event, onRefresh).open())
                .withEventDotPopulator((marker, event) -> {
                    String color = event.getColor();
                    if (color == null || !color.matches("^#[A-Fa-f0-9]{6}$")) {
                        color = StudioUiPalette.PRIMARY;
                    }
                    marker.getStyle()
                            .set("background-color", "color-mix(in srgb, " + color + " 14%, white)")
                            .set("border-inline-start", "3px solid " + color);

                    Span label = new Span(event.getTitle() != null ? event.getTitle() : "");
                    label.addClassName("monthly-grid-event-label");
                    if (marker instanceof Div eventMarker) {
                        eventMarker.add(label);
                    }
                })
                .build();

        grid = new MonthlyTableGrid<>(config);
        grid.setWidthFull();
        add(grid);
    }

    public void setMonth(YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now();

        List<CalendarEventMinDto> all = service.findAllList().getBody();
        if (all == null) all = Collections.emptyList();

        List<CalendarEventMinDto> events = all.stream()
                .filter(e -> e.getStartTime() != null)
                .filter(e -> {
                    LocalDate d = e.getStartTime().toLocalDate();
                    return d.getYear() == target.getYear()
                            && d.getMonthValue() == target.getMonthValue();
                })
                .collect(Collectors.toList());

        grid.setMonth(target, events);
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