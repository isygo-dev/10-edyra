package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUiPalette;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Create dialog for {@link CalendarEventDto}. The form itself lives in
 * {@link AbstractEventFormDialog}; this class only creates the event.
 */
public class CreateEventDialog extends AbstractEventFormDialog {

    public CreateEventDialog(CalendarEventServiceApi service,
                             LocalDate defaultDate,
                             Runnable onSuccess) {
        super(I18n.t("calendar.dialog.create.title"), onSuccess, "calendar.dialog.create", service);
        setOkButtonText(I18n.t("calendar.dialog.create.button"));

        buildForm();
        LocalDate date = defaultDate != null ? defaultDate : LocalDate.now();
        startPicker.setValue(LocalDateTime.of(date, LocalDateTime.now().toLocalTime()));
        endPicker.setValue(LocalDateTime.of(date, LocalDateTime.now().toLocalTime().plusHours(1)));
        colorField.setValue(PilotUiPalette.PRIMARY);
        categoryCombo.setValue(IEnumEventCategory.Types.MEETING);
        statusCombo.setValue(IEnumTimeSlotStatus.Types.SCHEDULED);
    }

    @Override
    CalendarEventDto target() {
        return new CalendarEventDto();
    }

    @Override
    boolean persist(CalendarEventDto dto) {
        // IMappedCrudApi.create(CalendarEventDto) -> ResponseEntity<CalendarEventDto>
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("calendar.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
