package eu.isygoit.ui.edyra.studio.views.academic.timetable.dialog;

import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.timetable.TimetableView;

/**
 * Update dialog for {@link TimetableSlotDto}. The form itself lives in
 * {@link AbstractTimetableSlotFormDialog}; this class only updates the slot.
 */
public class TimetableSlotUpdateDialog extends AbstractTimetableSlotFormDialog {

    private final TimetableSlotDto originalSlot;

    /**
     * @param timetableService kept for signature compatibility; persistence goes through the view
     */
    public TimetableSlotUpdateDialog(TimetableView parentView,
                                     TimeTableServiceApi timetableService,
                                     TimetableDto timetable,
                                     TimetableSlotDto originalSlot,
                                     Runnable onSuccess) {
        super(I18n.t("timetable.slot.update.title",
                        originalSlot.getTitle() != null ? originalSlot.getTitle() : ""),
                onSuccess, "timetable.slot.update", parentView, timetable);
        this.originalSlot = originalSlot;
        setOkButtonText(I18n.t("timetable.slot.update.button"));

        buildForm();
        fillFrom(originalSlot);
    }

    @Override
    TimetableSlotDto target() {
        return originalSlot;
    }

    @Override
    void persist(TimetableSlotDto slot) {
        parentView.updateSlot(timetable.getId(), slot);
    }
}
