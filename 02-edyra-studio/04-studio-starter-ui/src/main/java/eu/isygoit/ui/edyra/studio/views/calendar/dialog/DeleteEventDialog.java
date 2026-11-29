package eu.isygoit.ui.edyra.studio.views.calendar.dialog;

import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;

/**
 * Confirms the deletion of a calendar event (PIN protected).
 */
public class DeleteEventDialog extends DeleteActionDialog {

    public DeleteEventDialog(CalendarEventServiceApi service,
                             CalendarEventMinDto event,
                             Runnable onSuccess) {
        super(new Texts(
                        I18n.t("calendar.delete.dialog.title"),
                        I18n.t("calendar.delete.dialog.confirmation", event.getTitle()),
                        I18n.t("calendar.delete.dialog.button"),
                        I18n.t("calendar.delete.dialog.invalid.code"),
                        I18n.t("calendar.delete.dialog.success"),
                        detail -> I18n.t("calendar.delete.dialog.error", detail)),
                () -> service.delete(event.getId()),
                onSuccess,
                null,
                null);
    }
}