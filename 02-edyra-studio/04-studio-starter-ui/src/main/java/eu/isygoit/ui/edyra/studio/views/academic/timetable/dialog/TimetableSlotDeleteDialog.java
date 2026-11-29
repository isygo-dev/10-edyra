package eu.isygoit.ui.edyra.studio.views.academic.timetable.dialog;

import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.timetable.TimetableView;

public class TimetableSlotDeleteDialog extends DeleteActionDialog {

    public TimetableSlotDeleteDialog(TimetableView parentView, TimeTableServiceApi service, TimetableDto timetable, TimetableSlotDto slot, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("timetable.slot.delete.title"),
                        I18n.t("timetable.slot.delete.confirmation",
                                slot.getTitle() != null ? slot.getTitle() : "",
                                slot.getDayOfWeek() != null
                                        ? I18n.t("timetable.day." + slot.getDayOfWeek().name())
                                        : "",
                                slot.getStartTime() != null ? slot.getStartTime().toString() : ""),
                        I18n.t("timetable.slot.delete.button"),
                        I18n.t("timetable.slot.delete.invalid.code"),
                        I18n.t("timetable.slot.delete.success"),
                        detail -> I18n.t("timetable.slot.delete.error", detail)),
                () -> {
                    // removeSlot is a helper on the view: update the parent DTO
                    parentView.removeSlot(timetable.getId(), slot.getId());
                    return null;
                },
                onSuccess,
                parentView::showLoading,
                null);
    }
}
