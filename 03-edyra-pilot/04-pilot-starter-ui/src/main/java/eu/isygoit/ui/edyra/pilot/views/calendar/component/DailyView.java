package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.service.edyra.CalendarService;
import eu.isygoit.ui.common.time.DailyTableGrid;
import eu.isygoit.ui.common.time.DailyTableGridConfig;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@CssImport("./styles/split/18-calendar.css")
public class DailyView extends VerticalLayout {

    private final CalendarService service;
    private final Runnable onRefresh;
    private final DailyTableGrid<CalendarEventDto> dailyGrid;

    public DailyView(CalendarService service, Runnable onRefresh) {
        this.service = service;
        this.onRefresh = onRefresh;

        setPadding(false);
        setSpacing(false);
        setWidthFull();

        DailyTableGridConfig<CalendarEventDto> config = DailyTableGridConfig.<CalendarEventDto>builder()
                .withStartTimeExtractor(e -> e.getStartTime().toLocalTime())
                .withEndTimeExtractor(e -> e.getEndTime().toLocalTime())
                .withTitleExtractor(CalendarEventDto::getTitle)
                .withDescriptionExtractor(CalendarEventDto::getDescription)
                .withLocationExtractor(e -> e.getLocation() != null ? e.getLocation() : "")
                .withCategoryKeyExtractor(e -> e.getCategory() != null ? e.getCategory().name() : "OTHER")
                .withOnEventClick(e -> {
                    // Optional: show details
                })
                .withOnEventEdit(e -> {
                    new eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog(service, e, onRefresh).open();
                })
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
                .withSlotContentPopulator((content, evt) -> {
                    // Custom render: title + location
                    com.vaadin.flow.component.html.Span title = new com.vaadin.flow.component.html.Span(evt.getTitle());
                    title.addClassName("timetable-slot-title");
                    content.add(title);
                    com.vaadin.flow.component.html.Span meta = new com.vaadin.flow.component.html.Span(
                            evt.getLocation() != null ? evt.getLocation() : ""
                    );
                    meta.addClassName("timetable-slot-meta");
                    content.add(meta);
                })
                .withIsEditable(e -> true)
                .withStartHour(7)
                .withEndHour(21)
                .withStepMinutes(30)
                .withShowNowIndicator(true)
                .withOnEmptyCellClick((start, end) -> {
                    // Create a new event at the clicked time on the current date
                    LocalDate date = currentDate; // we need to capture the current date
                    // We'll use the date stored in the view, or pass it via a lambda
                    new eu.isygoit.ui.edyra.pilot.views.calendar.dialog.CreateEventDialog(service, date, onRefresh).open();
                })
                .build();

        dailyGrid = new DailyTableGrid<>(config);
        dailyGrid.setWidthFull();
        add(dailyGrid);
    }

    private LocalDate currentDate; // store to use in empty cell click

    public void setDay(LocalDate date) {
        this.currentDate = date;
        List<CalendarEventDto> events = service.findAll().stream()
                .filter(e -> e.getStartTime().toLocalDate().equals(date))
                .collect(Collectors.toList());
        dailyGrid.setDate(date, events);
    }
}