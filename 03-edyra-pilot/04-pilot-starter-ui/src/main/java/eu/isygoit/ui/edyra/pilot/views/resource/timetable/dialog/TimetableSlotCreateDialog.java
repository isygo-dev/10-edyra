package eu.isygoit.ui.edyra.pilot.views.resource.timetable.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.dto.data.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.*;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.resource.timetable.TimetableView;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public class TimetableSlotCreateDialog extends BaseActionDialog {

    private final TimetableView parentView;
    private final TimetableService timetableService;
    private final TimetableDto timetable;

    private ComboBox<DayOfWeek> dayCombo;
    private TimePicker startTime;
    private TimePicker endTime;
    private ComboBox<SubjectDto> subjectCombo;
    private ComboBox<TeacherDto> teacherCombo;
    private ComboBox<RoomDto> roomCombo;
    private TextArea descriptionField;

    public TimetableSlotCreateDialog(TimetableView parentView,
                                     TimetableService timetableService,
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

    // Surcharge pour pré-remplir jour et heure
    public TimetableSlotCreateDialog(TimetableView parentView,
                                     TimetableService timetableService,
                                     TimetableDto timetable,
                                     DayOfWeek defaultDay,
                                     LocalTime defaultStart,
                                     Runnable onSuccess) {
        this(parentView, timetableService, timetable, onSuccess);
        dayCombo.setValue(defaultDay);
        startTime.setValue(defaultStart);
        endTime.setValue(defaultStart.plusHours(1));
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        dayCombo = new ComboBox<>(I18n.t("timetable.slot.field.day"));
        dayCombo.setItems(DayOfWeek.values());
        dayCombo.setRequired(true);

        startTime = new TimePicker(I18n.t("timetable.slot.field.start.time"));
        startTime.setRequired(true);

        endTime = new TimePicker(I18n.t("timetable.slot.field.end.time"));
        endTime.setRequired(true);

        // Charger les matières, enseignants, salles depuis les services
        SubjectService subjectService = SpringContextUtil.getBean(SubjectService.class);
        TeacherService teacherService = SpringContextUtil.getBean(TeacherService.class);
        RoomService roomService = SpringContextUtil.getBean(RoomService.class);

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
                    .subjectName(subjectCombo.getValue().getName())
                    .teacherId(teacherCombo.getValue().getId())
                    .teacherName(teacherCombo.getValue().getFullName())
                    .roomId(roomCombo.getValue().getId())
                    .roomName(roomCombo.getValue().getName())
                    .description(descriptionField.getValue())
                    .status(TimetableSlotDto.SlotStatus.SCHEDULED)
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