package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableReplacementCandidateDto;
import eu.isygoit.dto.data.TimetableReplacementRequestCreateDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;

import java.util.List;

public class TimetableReplacementRequestDialog extends Dialog {

    private final TimeTableServiceApi timetableService;
    private final TimetableDto timetable;
    private final Runnable onSuccess;
    private final ComboBox<TimetableSlotDto> slotCombo;
    private final ComboBox<TimetableReplacementCandidateDto> candidateCombo;
    private final TextArea reasonField;

    public TimetableReplacementRequestDialog(TimeTableServiceApi timetableService,
                                             TimetableDto timetable,
                                             Runnable onSuccess) {
        this.timetableService = timetableService;
        this.timetable = timetable;
        this.onSuccess = onSuccess;
        setHeaderTitle(I18n.t("timetable.replacement.request.title"));
        setWidth("520px");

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

        candidateCombo = new ComboBox<>(I18n.t("timetable.replacement.candidate"));
        candidateCombo.setItemLabelGenerator(candidate -> candidate.getTeacherName() + " · "
                + candidate.getRoomName());
        candidateCombo.setRequired(true);
        candidateCombo.setWidthFull();
        candidateCombo.setEnabled(false);
        slotCombo.addValueChangeListener(event -> loadCandidates(event.getValue()));

        reasonField = new TextArea(I18n.t("timetable.replacement.reason"));
        reasonField.setMaxLength(255);
        reasonField.setRequired(true);
        reasonField.setWidthFull();

        Button submit = new Button(I18n.t("timetable.replacement.submit"), event -> submit());
        Button cancel = new Button(I18n.t("common.cancel"), event -> close());
        getFooter().add(cancel, submit);
        add(new VerticalLayout(slotCombo, candidateCombo, reasonField));
    }

    private void loadCandidates(TimetableSlotDto slot) {
        candidateCombo.clear();
        candidateCombo.setItems(List.of());
        candidateCombo.setEnabled(slot != null);
        if (slot == null) {
            return;
        }
        try {
            List<TimetableReplacementCandidateDto> candidates = timetableService.replacementCandidates(
                    timetable.getId(), slot.getId());
            candidateCombo.setItems(candidates);
            if (candidates.isEmpty()) {
                Notification.show(I18n.t("timetable.replacement.no.candidates"),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
            }
        } catch (Exception exception) {
            candidateCombo.setEnabled(false);
            Notification.show(I18n.t("timetable.replacement.error", exception.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void submit() {
        TimetableSlotDto slot = slotCombo.getValue();
        TimetableReplacementCandidateDto candidate = candidateCombo.getValue();
        if (slot == null || candidate == null || reasonField.getValue() == null
                || reasonField.getValue().isBlank()) {
            Notification.show(I18n.t("timetable.replacement.required"),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        try {
            timetableService.requestReplacement(timetable.getId(), TimetableReplacementRequestCreateDto.builder()
                    .slotId(slot.getId())
                    .newTeacherCode(candidate.getTeacherCode())
                    .newRoomCode(candidate.getRoomCode())
                    .reason(reasonField.getValue().trim())
                    .build());
            Notification.show(I18n.t("timetable.replacement.request.success"),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            close();
            onSuccess.run();
        } catch (Exception exception) {
            Notification.show(I18n.t("timetable.replacement.error", exception.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private String slotLabel(TimetableSlotDto slot) {
        String subject = slot.getTitle() == null ? slot.getSubject() : slot.getTitle();
        String day = slot.getDayOfWeek() == null ? "" : I18n.t("timetable.day." + slot.getDayOfWeek().name());
        return day + " " + slot.getStartTime() + "–" + slot.getEndTime() + " · " + subject;
    }
}
