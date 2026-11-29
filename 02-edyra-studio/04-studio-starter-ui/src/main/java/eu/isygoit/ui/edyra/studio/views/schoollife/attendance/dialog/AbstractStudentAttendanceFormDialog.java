package eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.dto.data.StudentAttendanceMinDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudentPicker;
import eu.isygoit.ui.edyra.studio.views.schoollife.attendance.AttendanceView;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

@Slf4j
public abstract class AbstractStudentAttendanceFormDialog extends AbstractEditionDialog {

    private final AttendanceView parent;
    private final StudentAttendanceServiceApi service;
    private final StudentServiceApi studentService;
    private final StudentAttendanceDto original;
    private final boolean creating;
    private final String messagePrefix;

    private ComboBox<StudentMinDto> student;
    private TextField classCode;
    private DatePicker attendanceDate;
    private ComboBox<IEnumAttendanceStatus.Types> status;
    private TimePicker arrivalTime;
    private TextField recordedBy;
    private TextArea notes;

    protected AbstractStudentAttendanceFormDialog(AttendanceView parent,
                                                  StudentAttendanceServiceApi service,
                                                  StudentServiceApi studentService,
                                                  StudentAttendanceDto original,
                                                  Runnable onSuccess) {
        super(I18n.t(original == null ? "attendance.dialog.create.title" : "attendance.dialog.update.title"), onSuccess);
        this.parent = parent;
        this.service = service;
        this.studentService = studentService;
        this.original = original;
        this.creating = original == null;
        this.messagePrefix = creating ? "attendance.dialog.create" : "attendance.dialog.update";
        setOkButtonText(I18n.t(messagePrefix + ".button"));
        buildForm(studentService);
        if (original != null) {
            fillFrom(original);
        } else {
            attendanceDate.setValue(LocalDate.now());
            status.setValue(IEnumAttendanceStatus.Types.PRESENT);
        }
    }

    private void buildForm(StudentServiceApi studentService) {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("attendance.dialog.section"), VaadinIcon.CLIPBOARD_CHECK);
        FormLayout form = StudioDialogLayout.responsiveForm();

        student = StudentPicker.create(studentService, "attendance.field.student");
        student.setRequired(true);
        classCode = new TextField(I18n.t("attendance.field.class"));
        classCode.setMaxLength(100);
        classCode.setWidthFull();
        attendanceDate = new DatePicker(I18n.t("attendance.field.date"));
        attendanceDate.setRequired(true);
        attendanceDate.setWidthFull();
        status = new ComboBox<>(I18n.t("attendance.field.status"));
        status.setItems(IEnumAttendanceStatus.Types.values());
        status.setItemLabelGenerator(value -> I18n.t("attendance.status." + value.name()));
        status.setRequired(true);
        status.setWidthFull();
        arrivalTime = new TimePicker(I18n.t("attendance.field.arrival"));
        arrivalTime.setWidthFull();
        recordedBy = new TextField(I18n.t("attendance.field.recorded-by"));
        recordedBy.setMaxLength(100);
        recordedBy.setWidthFull();
        notes = StudioDialogLayout.tall(new TextArea(I18n.t("attendance.field.notes")));
        notes.setMaxLength(500);
        notes.setWidthFull();

        form.add(student, classCode, attendanceDate, status, arrivalTime, recordedBy, notes);
        form.setColspan(notes, 2);
        section.add(form);
        add(section);
    }

    private void fillFrom(StudentAttendanceMinDto dto) {
        StudentPicker.selectByCode(student, studentService, dto.getStudentCode());
        classCode.setValue(value(dto.getClassCode()));
        attendanceDate.setValue(dto.getAttendanceDate());
        status.setValue(dto.getStatus());
        arrivalTime.setValue(dto.getArrivalTime());
        recordedBy.setValue(value(dto.getRecordedBy()));
        notes.setValue(original.getNotes() == null ? "" : original.getNotes());
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private boolean isValid() {
        if (student.getValue() == null) {
            append(I18n.t("attendance.error.student.required"));
            return false;
        }
        if (attendanceDate.getValue() == null) {
            append(I18n.t("attendance.error.date.required"));
            return false;
        }
        if (status.getValue() == null) {
            append(I18n.t("attendance.error.status.required"));
            return false;
        }
        if (status.getValue() == IEnumAttendanceStatus.Types.LATE && arrivalTime.getValue() == null) {
            append(I18n.t("attendance.error.arrival.required"));
            return false;
        }
        return true;
    }

    @Override
    protected boolean onOk() {
        if (!isValid()) return false;
        parent.showLoading(true);
        try {
            StudentAttendanceDto dto = original == null ? new StudentAttendanceDto() : original;
            dto.setStudentCode(student.getValue().getCode());
            dto.setClassCode(blankToNull(classCode.getValue()));
            dto.setAttendanceDate(attendanceDate.getValue());
            dto.setStatus(status.getValue());
            dto.setArrivalTime(arrivalTime.getValue());
            dto.setRecordedBy(blankToNull(recordedBy.getValue()));
            dto.setNotes(blankToNull(notes.getValue()));

            var response = creating ? service.create(dto) : service.update(dto.getId(), dto);
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t(messagePrefix + ".error",
                        response == null ? "no response" : "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception exception) {
            log.error("Cannot save student attendance", exception);
            append(I18n.t(messagePrefix + ".error", exception.getMessage()));
            return false;
        } finally {
            parent.showLoading(false);
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
