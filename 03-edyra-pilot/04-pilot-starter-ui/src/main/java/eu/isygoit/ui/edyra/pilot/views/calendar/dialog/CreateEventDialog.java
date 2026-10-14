package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUiPalette;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Create dialog for {@link CalendarEventDto}. The form itself lives in
 * {@link AbstractEventFormDialog}; this class only creates the event and
 * uploads the pending attachments afterwards.
 */
public class CreateEventDialog extends AbstractEventFormDialog {

    public CreateEventDialog(CalendarEventFacadeServiceApi service,
                             LocalDate defaultDate,
                             Runnable onSuccess) {
        super(I18n.t("calendar.dialog.create.title"), onSuccess, "calendar.dialog.create", service);
        setOkButtonText(I18n.t("calendar.dialog.create.button"));

        buildForm();

        LocalDate date = defaultDate != null ? defaultDate : LocalDate.now();
        LocalDateTime base = LocalDateTime.of(date, LocalTime.now().withSecond(0).withNano(0));
        startPicker.setValue(base);
        endPicker.setValue(base.plusHours(1));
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
        var response = service.create(dto);
        if (response == null
                || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("calendar.dialog.create.error",
                    response == null ? "no response" : "HTTP " + response.getStatusCode()));
            return false;
        }
        // Needed by uploadAttachments(...)
        dto.setId(response.getBody().getId());
        return true;
    }
}