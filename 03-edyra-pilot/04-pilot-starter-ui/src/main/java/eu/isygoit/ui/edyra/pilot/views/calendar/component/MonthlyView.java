package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.service.edyra.CalendarService;
import eu.isygoit.ui.common.time.MonthlyTableGrid;
import eu.isygoit.ui.common.time.MonthlyTableGridConfig;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Consumer;

/**
 * Monthly calendar view using MonthlyTableGrid.
 */
@CssImport("./styles/split/18-calendar.css")
public class MonthlyView extends VerticalLayout {

    private final MonthlyTableGrid<CalendarEventDto> grid;
    private final CalendarService service;
    private final Consumer<LocalDate> onDayClick;
    private final Runnable onRefresh;

    public MonthlyView(CalendarService service, Consumer<LocalDate> onDayClick, Runnable onRefresh) {
        this.service = service;
        this.onDayClick = onDayClick;
        this.onRefresh = onRefresh;
        setPadding(false);
        setSpacing(false);
        setWidthFull();

        MonthlyTableGridConfig<CalendarEventDto> config = MonthlyTableGridConfig.<CalendarEventDto>builder()
                .dateExtractor(e -> e.getStartTime().toLocalDate())
                .titleExtractor(CalendarEventDto::getTitle)
                .colorExtractor(e -> e.getColor() != null ? e.getColor() : "#1976D2")
                .descriptionExtractor(CalendarEventDto::getDescription)
                .onDayClick(onDayClick)
                .onEventClick(event -> {
                    // Open event details (or update dialog)
                    new eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog(service, event, onRefresh).open();
                })
                .onEventDelete(event -> {
                    // Delete with PIN confirmation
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
                .build();

        grid = new MonthlyTableGrid<>(config);
        grid.setWidthFull();
        add(grid);
    }

    public void setMonth(YearMonth month) {
        List<CalendarEventDto> events = service.findByMonth(month.getYear(), month.getMonthValue());
        grid.setMonth(month, events);
    }
}