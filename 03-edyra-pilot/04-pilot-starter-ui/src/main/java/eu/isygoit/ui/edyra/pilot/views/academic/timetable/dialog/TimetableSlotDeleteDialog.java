package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableView;
import lombok.extern.slf4j.Slf4j;

import java.util.Locale;

@Slf4j
public class TimetableSlotDeleteDialog extends PinBaseActionDialog {

    private final TimetableView parentView;
    private final TimeTableServiceApi service;
    private final TimetableDto timetable;
    private final TimetableSlotDto slot;

    public TimetableSlotDeleteDialog(TimetableView parentView,
                                     TimeTableServiceApi service,
                                     TimetableDto timetable,
                                     TimetableSlotDto slot,
                                     Runnable onSuccess) {
        super(
                I18n.t("timetable.slot.delete.title"),
                I18n.t("timetable.slot.delete.confirmation",
                        slot.getTitle() != null ? slot.getTitle() : "",
                        slot.getDayOfWeek() != null
                                ? I18n.t("timetable.day."
                                        + slot.getDayOfWeek().name().toLowerCase(Locale.ROOT))
                                : "",
                        slot.getStartTime() != null ? slot.getStartTime().toString() : ""),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.timetable = timetable;
        this.slot = slot;

        setOkButtonText(I18n.t("timetable.slot.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("timetable.slot.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            // removeSlot is a helper on the view → update the parent DTO
            parentView.removeSlot(timetable.getId(), slot.getId());
            append(I18n.t("timetable.slot.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du créneau", e);
            append(I18n.t("timetable.slot.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}