package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableView;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TimetableSlotCreateDialog extends BaseActionDialog {

    private final TimetableView parentView;
    private final TimeTableServiceApi timetableService;
    private final TimetableDto timetable;

    private ComboBox<DayOfWeek> dayCombo;
    private TimePicker startTime;
    private TimePicker endTime;
    private ComboBox<SubjectDto> subjectCombo;
    private ComboBox<TeacherDto> teacherCombo;
    private ComboBox<RoomDto> roomCombo;
    private TextArea descriptionField;

    public TimetableSlotCreateDialog(TimetableView parentView,
                                     TimeTableServiceApi timetableService,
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

        // Load options via the inherited IMappedCrudApi.findAllListFull()
        SubjectServiceApi subjectService = SpringContextUtil.getBean(SubjectServiceApi.class);
        TeacherServiceApi teacherService = SpringContextUtil.getBean(TeacherServiceApi.class);
        RoomServiceApi roomService = SpringContextUtil.getBean(RoomServiceApi.class);

        subjectCombo = new ComboBox<>(I18n.t("timetable.slot.field.subject"));
        subjectCombo.setItems(safeList(subjectService.findAllListFull().getBody()));
        subjectCombo.setItemLabelGenerator(s -> s.getName() != null ? s.getName() : s.getCode());
        subjectCombo.setRequired(true);

        teacherCombo = new ComboBox<>(I18n.t("timetable.slot.field.teacher"));
        teacherCombo.setItems(safeList(teacherService.findAllListFull().getBody()));
        teacherCombo.setItemLabelGenerator(t -> {
            String fn = t.getFirstName() != null ? t.getFirstName() : "";
            String ln = t.getLastName() != null ? t.getLastName() : "";
            return (fn + " " + ln).trim();
        });
        teacherCombo.setRequired(true);

        roomCombo = new ComboBox<>(I18n.t("timetable.slot.field.room"));
        roomCombo.setItems(safeList(roomService.findAllListFull().getBody()));
        roomCombo.setItemLabelGenerator(r -> r.getName() != null ? r.getName() : r.getCode());
        roomCombo.setRequired(true);

        descriptionField = new TextArea(I18n.t("timetable.slot.field.description"));
        descriptionField.setMaxLength(255);
        descriptionField.setWidthFull();

        form.add(dayCombo, startTime, endTime, subjectCombo, teacherCombo, roomCombo, descriptionField);
        add(form);
    }

    private static <T> List<T> safeList(List<T> list) {
        return list != null ? list : Collections.emptyList();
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

        parentView.showLoading(true);
        try {
            SubjectDto subject = subjectCombo.getValue();
            TeacherDto teacher = teacherCombo.getValue();
            RoomDto room = roomCombo.getValue();

            String teacherFullName = ((teacher.getFirstName() != null ? teacher.getFirstName() : "")
                    + " " + (teacher.getLastName() != null ? teacher.getLastName() : "")).trim();

            TimetableSlotDto slot = TimetableSlotDto.builder()
                    .dayOfWeek(dayCombo.getValue())
                    .startTime(startTime.getValue())
                    .endTime(endTime.getValue())
                    // write-side business codes
                    .subject(subject.getCode())
                    .teacher(teacher.getCode())
                    .room(room.getCode())
                    // display-only
                    .title(subject.getName())
                    .owner(teacherFullName)
                    .location(room.getName())
                    .description(descriptionField.getValue())
                    .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                    .build();

            // addSlot is a helper on the view that delegates to timetableService.update(...)
            parentView.addSlot(timetable.getId(), slot);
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