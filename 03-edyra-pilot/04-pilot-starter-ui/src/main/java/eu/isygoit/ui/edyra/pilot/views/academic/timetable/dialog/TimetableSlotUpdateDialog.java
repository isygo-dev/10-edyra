package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.dto.data.*;
import eu.isygoit.edyra.mock.mock.RoomMockService;
import eu.isygoit.edyra.mock.mock.SubjectMockService;
import eu.isygoit.edyra.mock.mock.TeacherMockService;
import eu.isygoit.edyra.mock.mock.TimeTableMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableView;

import java.time.DayOfWeek;
import java.time.Duration;

public class TimetableSlotUpdateDialog extends BaseActionDialog {

    private final TimetableView parentView;
    private final TimeTableMockService timetableService;
    private final TimetableDto timetable;
    private final TimetableSlotDto originalSlot;

    private ComboBox<DayOfWeek> dayCombo;
    private TimePicker startTime;
    private TimePicker endTime;
    private ComboBox<SubjectDto> subjectCombo;
    private ComboBox<TeacherDto> teacherCombo;
    private ComboBox<RoomDto> roomCombo;
    private TextArea descriptionField;

    public TimetableSlotUpdateDialog(TimetableView parentView,
                                     TimeTableMockService timetableService,
                                     TimetableDto timetable,
                                     TimetableSlotDto originalSlot,
                                     Runnable onSuccess) {
        super(I18n.t("timetable.slot.update.title", originalSlot.getDescription()), onSuccess);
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
        dayCombo.setRequired(true);

        startTime = new TimePicker(I18n.t("timetable.slot.field.start.time"));
        startTime.setRequired(true);
        startTime.setStep(Duration.ofMinutes(30));

        endTime = new TimePicker(I18n.t("timetable.slot.field.end.time"));
        endTime.setRequired(true);
        endTime.setStep(Duration.ofMinutes(30));

        SubjectMockService subjectService = SpringContextUtil.getBean(SubjectMockService.class);
        TeacherMockService teacherService = SpringContextUtil.getBean(TeacherMockService.class);
        RoomMockService roomService = SpringContextUtil.getBean(RoomMockService.class);

        subjectCombo = new ComboBox<>(I18n.t("timetable.slot.field.subject"));
        subjectCombo.setItems(subjectService.findAll());
        subjectCombo.setItemLabelGenerator(SubjectDto::getName);
        subjectCombo.setRequired(true);

        teacherCombo = new ComboBox<>(I18n.t("timetable.slot.field.teacher"));
        teacherCombo.setItems(teacherService.findAll());
        teacherCombo.setItemLabelGenerator(TeacherDto::getFullName);
        teacherCombo.setRequired(true);

        roomCombo = new ComboBox<>(I18n.t("timetable.slot.field.room"));
        roomCombo.setItems(roomService.findAll());
        roomCombo.setItemLabelGenerator(RoomDto::getName);
        roomCombo.setRequired(true);

        descriptionField = new TextArea(I18n.t("timetable.slot.field.description"));
        descriptionField.setMaxLength(255);
        descriptionField.setWidthFull();

        form.add(dayCombo, startTime, endTime, subjectCombo, teacherCombo, roomCombo, descriptionField);
        add(form);
    }

    private void prefillData() {
        dayCombo.setValue(originalSlot.getDayOfWeek());
        startTime.setValue(originalSlot.getStartTime());
        endTime.setValue(originalSlot.getEndTime());

        SubjectMockService subjectService = SpringContextUtil.getBean(SubjectMockService.class);
        TeacherMockService teacherService = SpringContextUtil.getBean(TeacherMockService.class);
        RoomMockService roomService = SpringContextUtil.getBean(RoomMockService.class);

        subjectService.findById(originalSlot.getSubjectId()).ifPresent(subjectCombo::setValue);
        teacherService.findById(originalSlot.getTeacherId()).ifPresent(teacherCombo::setValue);
        roomService.findById(originalSlot.getRoomId()).ifPresent(roomCombo::setValue);

        descriptionField.setValue(originalSlot.getDescription() != null ? originalSlot.getDescription() : "");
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
        if (startTime.getValue().isAfter(endTime.getValue()) || startTime.getValue().equals(endTime.getValue())) {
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

        parentView.showLoading(true);
        try {
            originalSlot.setDayOfWeek(dayCombo.getValue());
            originalSlot.setStartTime(startTime.getValue());
            originalSlot.setEndTime(endTime.getValue());
            originalSlot.setSubjectId(subjectCombo.getValue().getId());
            originalSlot.setDescription(subjectCombo.getValue().getName());
            originalSlot.setTeacherId(teacherCombo.getValue().getId());
            originalSlot.setOwner(teacherCombo.getValue().getFullName());
            originalSlot.setRoomId(roomCombo.getValue().getId());
            originalSlot.setLocation(roomCombo.getValue().getName());
            originalSlot.setDescription(descriptionField.getValue());

            timetableService.updateSlot(timetable.getId(), originalSlot);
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