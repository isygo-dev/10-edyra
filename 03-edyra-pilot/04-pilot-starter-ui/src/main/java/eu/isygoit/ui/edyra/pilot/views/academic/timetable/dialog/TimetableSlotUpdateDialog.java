package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.Collections;
import java.util.List;

public class TimetableSlotUpdateDialog extends PilotActionDialog {

    private final TimetableView parentView;
    private final TimeTableServiceApi timetableService;
    private final TimetableDto timetable;
    private final TimetableSlotDto originalSlot;

    private ComboBox<DayOfWeek> dayCombo;
    private TimePicker startTime;
    private TimePicker endTime;
    private ComboBox<SubjectMinDto> subjectCombo;
    private ComboBox<TeacherMinDto> teacherCombo;
    private ComboBox<RoomMinDto> roomCombo;
    private TextArea descriptionField;
    private ComboBox<IEnumTimeSlotStatus.Types> statusCombo;

    public TimetableSlotUpdateDialog(TimetableView parentView,
                                     TimeTableServiceApi timetableService,
                                     TimetableDto timetable,
                                     TimetableSlotDto originalSlot,
                                     Runnable onSuccess) {
        super(I18n.t("timetable.slot.update.title",
                        originalSlot.getTitle() != null ? originalSlot.getTitle() : ""),
                onSuccess);
        this.parentView = parentView;
        this.timetableService = timetableService;
        this.timetable = timetable;
        this.originalSlot = originalSlot;

        setOkButtonText(I18n.t("timetable.slot.update.button"));
        setWidth("600px");
        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        dayCombo = new ComboBox<>(I18n.t("timetable.slot.field.day"));
        dayCombo.setItems(DayOfWeek.values());
        dayCombo.setItemLabelGenerator(day -> I18n.t("timetable.day." + day.name()));
        dayCombo.setRequired(true);

        startTime = new TimePicker(I18n.t("timetable.slot.field.start.time"));
        startTime.setRequired(true);
        startTime.setStep(Duration.ofMinutes(30));

        endTime = new TimePicker(I18n.t("timetable.slot.field.end.time"));
        endTime.setRequired(true);
        endTime.setStep(Duration.ofMinutes(30));

        SubjectServiceApi subjectService = SpringContextUtil.getBean(SubjectServiceApi.class);
        TeacherServiceApi teacherService = SpringContextUtil.getBean(TeacherServiceApi.class);
        RoomServiceApi roomService = SpringContextUtil.getBean(RoomServiceApi.class);

        subjectCombo = new ComboBox<>(I18n.t("timetable.slot.field.subject"));
        subjectCombo.setItems(safeList(subjectService.findAllList().getBody()));
        subjectCombo.setItemLabelGenerator(s -> s.getName() != null ? s.getName() : s.getCode());
        subjectCombo.setRequired(true);

        teacherCombo = new ComboBox<>(I18n.t("timetable.slot.field.teacher"));
        teacherCombo.setItems(safeList(teacherService.findAllList().getBody()));
        teacherCombo.setItemLabelGenerator(t -> {
            String fn = t.getFirstName() != null ? t.getFirstName() : "";
            String ln = t.getLastName() != null ? t.getLastName() : "";
            return (fn + " " + ln).trim();
        });
        teacherCombo.setRequired(true);

        roomCombo = new ComboBox<>(I18n.t("timetable.slot.field.room"));
        roomCombo.setItems(safeList(roomService.findAllList().getBody()));
        roomCombo.setItemLabelGenerator(r -> r.getName() != null ? r.getName() : r.getCode());
        roomCombo.setRequired(true);

        descriptionField = new TextArea(I18n.t("timetable.slot.field.description"));
        descriptionField.setMaxLength(255);
        descriptionField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("timetable.slot.field.status"));
        statusCombo.setItems(IEnumTimeSlotStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("timetable.slot.status." + status.name()));
        statusCombo.setRequired(true);

        form.add(dayCombo, startTime, endTime, subjectCombo, teacherCombo, roomCombo,
                statusCombo, descriptionField);
        add(form);
    }

    private static <T> List<T> safeList(List<T> list) {
        return list != null ? list : Collections.emptyList();
    }

    /** Look up an item in the combo's already-loaded list by business code. */
    private <T> void selectByCode(ComboBox<T> combo, String code, java.util.function.Function<T, String> codeExtractor) {
        if (code == null) return;
        combo.getListDataView().getItems()
                .filter(item -> code.equals(codeExtractor.apply(item)))
                .findFirst()
                .ifPresent(combo::setValue);
    }

    private void prefillData() {
        dayCombo.setValue(originalSlot.getDayOfWeek());
        startTime.setValue(originalSlot.getStartTime());
        endTime.setValue(originalSlot.getEndTime());

        // Slot now holds business codes for subject/teacher/room.
        selectByCode(subjectCombo, originalSlot.getSubject(), SubjectMinDto::getCode);
        selectByCode(teacherCombo, originalSlot.getTeacher(), TeacherMinDto::getCode);
        selectByCode(roomCombo, originalSlot.getRoom(), RoomMinDto::getCode);

        descriptionField.setValue(originalSlot.getDescription() != null ? originalSlot.getDescription() : "");
        statusCombo.setValue(originalSlot.getStatus());
    }

    @Override
    protected boolean onOk() {
        if (dayCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.day.required"));
            return false;
        }
        if (startTime.getValue() == null || endTime.getValue() == null) {
            append(I18n.t("timetable.slot.error.time.required"));
            return false;
        }
        if (!startTime.getValue().isBefore(endTime.getValue())) {
            append(I18n.t("timetable.slot.error.time.invalid"));
            return false;
        }
        if (subjectCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.subject.required"));
            return false;
        }
        if (teacherCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.teacher.required"));
            return false;
        }
        if (roomCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.room.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            SubjectMinDto subject = subjectCombo.getValue();
            TeacherMinDto teacher = teacherCombo.getValue();
            RoomMinDto room = roomCombo.getValue();

            String teacherFullName = ((teacher.getFirstName() != null ? teacher.getFirstName() : "")
                    + " " + (teacher.getLastName() != null ? teacher.getLastName() : "")).trim();

            originalSlot.setDayOfWeek(dayCombo.getValue());
            originalSlot.setStartTime(startTime.getValue());
            originalSlot.setEndTime(endTime.getValue());
            // write-side business codes
            originalSlot.setSubject(subject.getCode());
            originalSlot.setTeacher(teacher.getCode());
            originalSlot.setRoom(room.getCode());
            // display-only
            originalSlot.setTitle(subject.getName());
            originalSlot.setOwner(teacherFullName);
            originalSlot.setLocation(room.getName());
            originalSlot.setDescription(descriptionField.getValue());
            originalSlot.setStatus(statusCombo.getValue());

            parentView.updateSlot(timetable.getId(), originalSlot);
            append(I18n.t("timetable.slot.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("timetable.slot.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}