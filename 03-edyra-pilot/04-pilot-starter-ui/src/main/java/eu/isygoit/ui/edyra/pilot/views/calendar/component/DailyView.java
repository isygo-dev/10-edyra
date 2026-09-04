package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.service.edyra.CalendarService;
import eu.isygoit.ui.common.time.DailyTableGrid;
import eu.isygoit.ui.common.time.DailyTableGridConfig;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@CssImport("./styles/split/18-calendar.css")
public class DailyView extends VerticalLayout {

    private final CalendarService service;
    private final Runnable onRefresh;
    private final DailyTableGrid<CalendarEventDto> dailyGrid;
    private LocalDate currentDate; // used in empty‑cell click

    public DailyView(CalendarService service, Runnable onRefresh) {
        this.service = service;
        this.onRefresh = onRefresh;

        setPadding(false);
        setSpacing(false);
        setWidthFull();

        // ─── build configuration ────────────────────────────────
        DailyTableGridConfig<CalendarEventDto> config = DailyTableGridConfig.<CalendarEventDto>builder()
                .withStartTimeExtractor(e -> e.getStartTime().toLocalTime())
                .withEndTimeExtractor(e -> e.getEndTime().toLocalTime())
                .withTitleExtractor(CalendarEventDto::getTitle)
                .withDescriptionExtractor(CalendarEventDto::getDescription)
                .withLocationExtractor(e -> e.getLocation() != null ? e.getLocation() : "")
                .withCategoryKeyExtractor(e -> e.getCategory() != null ? e.getCategory().name() : "OTHER")
                // ─── actions ─────────────────────────────────────
                .withOnEventClick(e -> {new UpdateEventDialog(service, e, onRefresh).open();})
                .withOnEventEdit(e -> {new UpdateEventDialog(service, e, onRefresh).open();})
                .withOnEventDelete(e -> {
                    new eu.isygoit.ui.common.dialog.PinBaseActionDialog(
                            eu.isygoit.i18n.I18n.t("calendar.delete.dialog.title"),
                            eu.isygoit.i18n.I18n.t("calendar.delete.dialog.confirmation", e.getTitle()),
                            onRefresh, true
                    ) {
                        @Override
                        protected boolean onOk() {
                            if (!validatePin()) {
                                append(eu.isygoit.i18n.I18n.t("calendar.delete.dialog.invalid.code"));
                                return false;
                            }
                            try {
                                service.deleteById(e.getId());
                                append(eu.isygoit.i18n.I18n.t("calendar.delete.dialog.success"));
                                return true;
                            } catch (Exception ex) {
                                append(eu.isygoit.i18n.I18n.t("calendar.delete.dialog.error", ex.getMessage()));
                                return false;
                            }
                        }
                    }.open();
                })
                .withOnEmptyCellClick((start, end) -> {
                    // Create a new event for the selected day at the clicked time
                    new eu.isygoit.ui.edyra.pilot.views.calendar.dialog.CreateEventDialog(service, currentDate, onRefresh).open();
                })
                // ─── slot content renderer (like weekly) ──────
                .withSlotContentPopulator((content, evt) -> {
                    com.vaadin.flow.component.html.Span title =
                            new com.vaadin.flow.component.html.Span(evt.getTitle());
                    title.addClassName("timetable-slot-title");
                    content.add(title);

                    int span = computeSpan(evt);
                    if (span > 1) {
                        com.vaadin.flow.component.html.Span meta =
                                new com.vaadin.flow.component.html.Span(
                                        evt.getLocation() != null ? evt.getLocation() : ""
                                );
                        meta.addClassName("timetable-slot-meta");
                        content.add(meta);
                    }
                    if (span > 2) {
                        com.vaadin.flow.component.html.Span timeRange =
                                new com.vaadin.flow.component.html.Span(
                                        evt.getStartTime().toLocalTime() + " – " + evt.getEndTime().toLocalTime()
                                );
                        timeRange.addClassName("timetable-slot-time-range");
                        content.add(timeRange);
                    }
                })
                // ─── same settings as weekly ──────────────────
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

    // ─── helper to compute how many time slots an event spans ──
    private int computeSpan(CalendarEventDto event) {
        int step = 30; // must match the config step
        int duration = (int) Duration.between(
                event.getStartTime().toLocalTime(),
                event.getEndTime().toLocalTime()
        ).toMinutes();
        return Math.max(1, (int) Math.round(duration / (double) step));
    }

    public void setDay(LocalDate date) {
        this.currentDate = date;
        List<CalendarEventDto> events = service.findAll().stream()
                .filter(e -> e.getStartTime().toLocalDate().equals(date))
                .collect(Collectors.toList());
        dailyGrid.setDate(date, events);
    }
}