package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.common.time.DailyTableGrid;
import eu.isygoit.ui.common.time.DailyTableGridConfig;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.CreateEventDialog;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DailyView extends VerticalLayout {

    private final CalendarEventServiceApi service;
    private final Runnable onRefresh;
    private final DailyTableGrid<CalendarEventMinDto> dailyGrid;
    private LocalDate currentDate = LocalDate.now();

    public DailyView(CalendarEventServiceApi service, Runnable onRefresh) {
        this.service = service;
        this.onRefresh = onRefresh;

        setPadding(false);
        setSpacing(false);
        setWidthFull();

        DailyTableGridConfig<CalendarEventMinDto> config = DailyTableGridConfig.<CalendarEventMinDto>builder()
                .withStartTimeExtractor(e -> e.getStartTime() != null ? e.getStartTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withEndTimeExtractor(e -> e.getEndTime() != null ? e.getEndTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withTitleExtractor(e -> e.getTitle() != null ? e.getTitle() : "")
                .withLocationExtractor(e -> e.getLocation() != null ? e.getLocation() : "")
                // Always provide a description extractor — the tooltip calls it.
                .withDescriptionExtractor(e -> e.getDescription() != null ? e.getDescription() : "")
                // Provide an owner extractor so the tooltip line is well-defined.
                .withOwnerExtractor(e -> "")
                .withCategoryKeyExtractor(e -> e.getCategory() != null ? e.getCategory().name() : "OTHER")

                // ---- actions ----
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
                            service.delete(event.getId());
                            append(I18n.t("calendar.delete.dialog.success"));
                            return true;
                        } catch (Exception ex) {
                            append(I18n.t("calendar.delete.dialog.error", ex.getMessage()));
                            return false;
                        }
                    }
                }.open())
                .withOnEmptyCellClick((start, end) ->
                        new CreateEventDialog(service, currentDate, onRefresh).open())

                // ---- slot renderer ----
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
                .withEndHour(21)
                .withStepMinutes(30)
                .withShowNowIndicator(true)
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
                .build();

        dailyGrid = new DailyTableGrid<>(config);
        dailyGrid.setWidthFull();
        add(dailyGrid);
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
                new UpdateEventDialog(service, full, onRefresh).open();
            }
        } catch (Exception ignored) {
        }
    }
}