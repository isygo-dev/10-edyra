package eu.isygoit.ui.edyra.studio.views.academic.timetable.dialog;

import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.timetable.TimetableView;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Create dialog for {@link TimetableSlotDto}. The form itself lives in
 * {@link AbstractTimetableSlotFormDialog}; this class only adds the slot.
 */
public class TimetableSlotCreateDialog extends AbstractTimetableSlotFormDialog {

    /**
     * @param timetableService kept for signature compatibility; persistence goes through the view
     */
    public TimetableSlotCreateDialog(TimetableView parentView,
                                     TimeTableServiceApi timetableService,
                                     TimetableDto timetable,
                                     Runnable onSuccess) {
        super(I18n.t("timetable.slot.create.title"), onSuccess, "timetable.slot.create",
                parentView, timetable);
        setOkButtonText(I18n.t("timetable.slot.create.button"));

        buildForm();
        statusCombo.setValue(IEnumTimeSlotStatus.Types.SCHEDULED);
    }

    public TimetableSlotCreateDialog(TimetableView parentView,
                                     TimeTableServiceApi timetableService,
                                     TimetableDto timetable,
                                     DayOfWeek defaultDay,
                                     LocalTime defaultStart,
                                     Runnable onSuccess) {
        this(parentView, timetableService, timetable, onSuccess);
        dayCombo.setValue(defaultDay);
        startTime.setValue(defaultStart);
        endTime.setValue(defaultStart.plusMinutes(30));
    }

    @Override
    TimetableSlotDto target() {
        return new TimetableSlotDto();
    }

    @Override
    void persist(TimetableSlotDto slot) {
        // addSlot is a helper on the view that delegates to timetableService.update(...)
        parentView.addSlot(timetable.getId(), slot);
    }
}
