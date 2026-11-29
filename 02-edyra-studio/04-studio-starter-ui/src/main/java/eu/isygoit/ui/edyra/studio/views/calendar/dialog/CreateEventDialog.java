package eu.isygoit.ui.edyra.studio.views.calendar.dialog;

import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioUiPalette;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

public class CreateEventDialog extends AbstractEventFormDialog {

    public CreateEventDialog(CalendarEventFacadeServiceApi service,
                             LocalDate defaultDate,
                             Runnable onSuccess,
                             StaffServiceApi staffService,
                             ParentServiceApi parentService) {
        this(service, defaultDate, onSuccess, staffService, parentService, null);
    }

    public CreateEventDialog(CalendarEventFacadeServiceApi service,
                             LocalDate defaultDate,
                             Runnable onSuccess,
                             StaffServiceApi staffService,
                             ParentServiceApi parentService,
                             IEnumEventCategory.Types fixedCategory) {
        super(I18n.t("calendar.dialog.create.title"), onSuccess, "calendar.dialog.create",
                service, staffService, parentService, fixedCategory);
        setOkButtonText(I18n.t("calendar.dialog.create.button"));

        buildForm();

        LocalDate date = defaultDate != null ? defaultDate : LocalDate.now();
        LocalTime now = LocalTime.now();
        int snappedMinute = (now.getMinute() / STEP_MINUTES) * STEP_MINUTES;
        LocalTime baseTime = now.withMinute(snappedMinute).withSecond(0).withNano(0);
        LocalDateTime base = LocalDateTime.of(date, baseTime);

        startPicker.setValue(base);
        endPicker.setValue(base.plusHours(1));
        colorField.setValue(StudioUiPalette.PRIMARY);
        categoryCombo.setValue(Objects.requireNonNullElse(fixedCategory, IEnumEventCategory.Types.MEETING));
        if (fixedCategory != null) {
            categoryCombo.setReadOnly(true);
        }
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
        dto.setId(response.getBody().getId());
        return true;
    }
}