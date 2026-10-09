package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.i18n.I18n;

/**
 * Update dialog for {@link CalendarEventDto}. The form itself lives in
 * {@link AbstractEventFormDialog}; this class only updates the event.
 */
public class UpdateEventDialog extends AbstractEventFormDialog {

    private final CalendarEventDto original;

    public UpdateEventDialog(CalendarEventServiceApi service,
                             CalendarEventDto original,
                             Runnable onSuccess) {
        super(I18n.t("calendar.dialog.update.title", original.getTitle()), onSuccess,
                "calendar.dialog.update", service);
        this.original = original;
        setOkButtonText(I18n.t("calendar.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    CalendarEventDto target() {
        return original;
    }

    @Override
    boolean persist(CalendarEventDto dto) {
        // Bug fix: this dialog used to call service.create(original), which duplicated the event.
        // IMappedCrudApi.update(Long, CalendarEventDto) -> ResponseEntity<CalendarEventDto>
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("calendar.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
