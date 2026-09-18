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
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableView;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;

public class TimetableSlotCreateDialog extends BaseActionDialog {

    private final TimetableView parentView;
    private final TimeTableMockService timetableService;
    private final TimetableDto timetable;

    private ComboBox<DayOfWeek> dayCombo;
    private TimePicker startTime;
    private TimePicker endTime;
    private ComboBox<SubjectDto> subjectCombo;
    private ComboBox<TeacherDto> teacherCombo;
    private ComboBox<RoomDto> roomCombo;
    private TextArea descriptionField;

    public TimetableSlotCreateDialog(TimetableView parentView,
                                     TimeTableMockService timetableService,
                                     TimetableDto timetable,
                                     Runnable onSuccess) {
        super(I18n.t("timetable.slot.create.title"), onSuccess);
        this.parentView = parentView;
        this.timetableService = timetableService;
        this.timetable = timetable;

        setOkButtonText(I18n.t("timetable.slot.create.button"));
        setWidth("600px");

        buildForm();
    }

    public TimetableSlotCreateDialog(TimetableView parentView,
                                     TimeTableMockService timetableService,
                                     TimetableDto timetable,
                                     DayOfWeek defaultDay,
                                     LocalTime defaultStart,
                                     Runnable onSuccess) {
        this(parentView, timetableService, timetable, onSuccess);
        dayCombo.setValue(defaultDay);
        startTime.setValue(defaultStart);
        // Proposer une heure de fin par défaut (30 min plus tard)
        endTime.setValue(defaultStart.plusMinutes(30));
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        dayCombo = new ComboBox<>(I18n.t("timetable.slot.field.day"));
        dayCombo.setItems(DayOfWeek.values());
        dayCombo.setRequired(true);

        startTime = new TimePicker(I18n.t("timetable.slot.field.start.time"));
        startTime.setRequired(true);
        // Pas de 30 minutes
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
            TimetableSlotDto slot = TimetableSlotDto.builder()
                    .dayOfWeek(dayCombo.getValue())
                    .startTime(startTime.getValue())
                    .endTime(endTime.getValue())
                    .subjectId(subjectCombo.getValue().getId())
                    .description(subjectCombo.getValue().getName())
                    .teacherId(teacherCombo.getValue().getId())
                    .owner(teacherCombo.getValue().getFullName())
                    .roomId(roomCombo.getValue().getId())
                    .location(roomCombo.getValue().getName())
                    .description(descriptionField.getValue())
                    .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                    .build();

            timetableService.addSlot(timetable.getId(), slot);
            append(I18n.t("timetable.slot.create.success"));
            return true;

        } catch (Exception e) {
            append(I18n.t("timetable.slot.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}