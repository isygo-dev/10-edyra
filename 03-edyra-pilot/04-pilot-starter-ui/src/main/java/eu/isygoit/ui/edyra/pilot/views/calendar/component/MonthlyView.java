package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.common.time.MonthlyTableGrid;
import eu.isygoit.ui.common.time.MonthlyTableGridConfig;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class MonthlyView extends VerticalLayout {

    private final MonthlyTableGrid<CalendarEventDto> grid;
    private final CalendarEventServiceApi service;
    private final Consumer<LocalDate> onDayClick;
    private final Runnable onRefresh;

    public MonthlyView(CalendarEventServiceApi service,
                       Consumer<LocalDate> onDayClick,
                       Runnable onRefresh) {
        this.service = service;
        this.onDayClick = onDayClick;
        this.onRefresh = onRefresh;
        setPadding(false);
        setSpacing(false);
        setWidthFull();

        MonthlyTableGridConfig<CalendarEventDto> config = MonthlyTableGridConfig.<CalendarEventDto>builder()
                .withDateExtractor(e -> e.getStartTime() != null
                        ? e.getStartTime().toLocalDate() : LocalDate.now())
                .withStartTimeExtractor(e -> e.getStartTime() != null
                        ? e.getStartTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withEndTimeExtractor(e -> e.getEndTime() != null
                        ? e.getEndTime().toLocalTime() : LocalTime.MIDNIGHT)
                .withTitleExtractor(e -> e.getTitle() != null ? e.getTitle() : "")
                .withColorExtractor(e -> e.getColor() != null ? e.getColor() : "#1976D2")
                .withDescriptionExtractor(e -> e.getDescription() != null ? e.getDescription() : "")
                .withOnDayClick(onDayClick)
                .withOnEventClick(event -> new UpdateEventDialog(service, event, onRefresh).open())
                .withOnEventEdit(event -> new UpdateEventDialog(service, event, onRefresh).open())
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
                            service.delete(event.getId());   // inherited from IMappedCrudApi
                            append(I18n.t("calendar.delete.dialog.success"));
                            return true;
                        } catch (Exception ex) {
                            append(I18n.t("calendar.delete.dialog.error", ex.getMessage()));
                            return false;
                        }
                    }
                }.open())
                .build();

        grid = new MonthlyTableGrid<>(config);
        grid.setWidthFull();
        add(grid);
    }

    public void setMonth(YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now();

        // Client-side filter — the interface exposes no findByMonth(...).
        List<CalendarEventDto> all = service.findAllListFull().getBody();
        if (all == null) all = Collections.emptyList();

        List<CalendarEventDto> events = all.stream()
                .filter(e -> e.getStartTime() != null)
                .filter(e -> {
                    LocalDate d = e.getStartTime().toLocalDate();
                    return d.getYear() == target.getYear()
                            && d.getMonthValue() == target.getMonthValue();
                })
                .collect(Collectors.toList());

        grid.setMonth(target, events);
    }
}