package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableReplacementRequestCreateDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;

import java.util.List;
import java.time.DayOfWeek;
import java.time.LocalDate;

public class TimetableReplacementRequestDialog extends AbstractEditionDialog {

    private final TimeTableServiceApi timetableService;
    private final TimetableDto timetable;
    private final ComboBox<TimetableSlotDto> slotCombo;
    private final DatePicker datePicker;
    private final TextArea reasonField;

    public TimetableReplacementRequestDialog(TimeTableServiceApi timetableService,
                                             TimetableDto timetable,
                                             Runnable onSuccess) {
        super(I18n.t("timetable.replacement.request.title"), onSuccess);
        this.timetableService = timetableService;
        this.timetable = timetable;
        setWidth("520px");
        setCloseOnOutsideClick(false);
        setOkButtonText(I18n.t("timetable.replacement.submit"));
        setCancelButtonText(I18n.t("common.cancel"));

        slotCombo = new ComboBox<>(I18n.t("timetable.replacement.slot"));
        List<TimetableSlotDto> scheduledSlots = timetable.getSlots() == null
                ? List.of()
                : timetable.getSlots().stream()
                .filter(slot -> slot.getStatus() == IEnumTimeSlotStatus.Types.SCHEDULED)
                .toList();
        slotCombo.setItems(scheduledSlots);
        slotCombo.setItemLabelGenerator(this::slotLabel);
        slotCombo.setRequired(true);
        slotCombo.setWidthFull();

        datePicker = new DatePicker(I18n.t("timetable.replacement.date"));
        datePicker.setRequired(true);
        datePicker.setWidthFull();
        datePicker.addValueChangeListener(event -> {
            if (event.getValue() != null && datePicker.isInvalid()) {
                datePicker.setInvalid(false);
            }
        });

        slotCombo.addValueChangeListener(event -> configureDate(event.getValue()));

        reasonField = new TextArea(I18n.t("timetable.replacement.reason"));
        reasonField.setMaxLength(255);
        reasonField.setRequired(true);
        reasonField.setWidthFull();

        addContent(new VerticalLayout(slotCombo, datePicker, reasonField));
    }

    private void configureDate(TimetableSlotDto slot) {
        if (slot != null) {
            datePicker.setMin(timetable.getStartDate() != null && timetable.getStartDate().isAfter(LocalDate.now())
                    ? timetable.getStartDate() : LocalDate.now());
            datePicker.setMax(timetable.getEndDate());
            datePicker.setValue(nextOccurrence(slot.getDayOfWeek()));
        } else {
            datePicker.clear();
        }
    }

    @Override
    protected boolean onOk() {
        TimetableSlotDto slot = slotCombo.getValue();
        if (slot == null || datePicker.getValue() == null || reasonField.getValue() == null
                || reasonField.getValue().isBlank()) {
            append(I18n.t("timetable.replacement.required"));
            return false;
        }
        if (datePicker.getValue().getDayOfWeek() != slot.getDayOfWeek()) {
            append(I18n.t("timetable.replacement.date.invalid"));
            return false;
        }
        try {
            timetableService.requestReplacement(timetable.getId(), TimetableReplacementRequestCreateDto.builder()
                    .slotId(slot.getId())
                    .replacementDate(datePicker.getValue())
                    .reason(reasonField.getValue().trim())
                    .build());
            showSuccess(I18n.t("timetable.replacement.request.success"));
            return true;
        } catch (Exception exception) {
            append(I18n.t("timetable.replacement.error", exception.getMessage()));
            return false;
        }
    }

    private String slotLabel(TimetableSlotDto slot) {
        String subject = slot.getTitle() == null ? slot.getSubject() : slot.getTitle();
        String day = slot.getDayOfWeek() == null ? "" : I18n.t("timetable.day." + slot.getDayOfWeek().name());
        return day + " " + slot.getStartTime() + "–" + slot.getEndTime() + " · " + subject;
    }

    private LocalDate nextOccurrence(DayOfWeek dayOfWeek) {
        if (dayOfWeek == null) {
            return LocalDate.now();
        }
        LocalDate date = LocalDate.now();
        if (timetable.getStartDate() != null && date.isBefore(timetable.getStartDate())) {
            date = timetable.getStartDate();
        }
        return date.plusDays(Math.floorMod(dayOfWeek.getValue() - date.getDayOfWeek().getValue(), 7));
    }
}
