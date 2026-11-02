package eu.isygoit.ui.edyra.pilot.views.schoollife.health.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.dto.data.StudentHealthEventDto;
import eu.isygoit.dto.data.StudentHealthEventMinDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumHealthEventCategory;
import eu.isygoit.enums.IEnumHealthEventStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.StudentPicker;
import eu.isygoit.ui.edyra.pilot.views.schoollife.health.HealthView;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
public abstract class AbstractStudentHealthEventFormDialog extends PilotActionDialog {

    private final HealthView parent;
    private final StudentHealthEventServiceApi service;
    private final StudentServiceApi studentService;
    private final StudentHealthEventDto original;
    private final boolean creating;
    private final String messagePrefix;

    private ComboBox<StudentMinDto> student;
    private DateTimePicker eventAt;
    private ComboBox<IEnumHealthEventCategory.Types> category;
    private ComboBox<IEnumHealthEventStatus.Types> status;
    private Checkbox guardianNotified;
    private DateTimePicker guardianNotifiedAt;
    private DatePicker followUpDate;
    private TextField handledBy;

    protected AbstractStudentHealthEventFormDialog(HealthView parent,
                                                   StudentHealthEventServiceApi service,
                                                   StudentServiceApi studentService,
                                                   StudentHealthEventDto original,
                                                   Runnable onSuccess) {
        super(I18n.t(original == null ? "health.dialog.create.title" : "health.dialog.update.title"), onSuccess);
        this.parent = parent;
        this.service = service;
        this.studentService = studentService;
        this.original = original;
        this.creating = original == null;
        this.messagePrefix = creating ? "health.dialog.create" : "health.dialog.update";
        setOkButtonText(I18n.t(messagePrefix + ".button"));
        buildForm(studentService);
        if (original != null) {
            fillFrom(original);
        } else {
            eventAt.setValue(LocalDateTime.now().withSecond(0).withNano(0));
            category.setValue(IEnumHealthEventCategory.Types.FIRST_AID);
            status.setValue(IEnumHealthEventStatus.Types.OPEN);
        }
    }

    private void buildForm(StudentServiceApi studentService) {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("health.dialog.section"), VaadinIcon.HEART);
        FormLayout form = PilotDialogLayout.responsiveForm();

        student = StudentPicker.create(studentService, "health.field.student");
        student.setRequired(true);
        eventAt = new DateTimePicker(I18n.t("health.field.event-at"));
        eventAt.setRequiredIndicatorVisible(true);
        eventAt.setWidthFull();
        category = new ComboBox<>(I18n.t("health.field.category"));
        category.setItems(IEnumHealthEventCategory.Types.values());
        category.setItemLabelGenerator(value -> I18n.t("health.category." + value.name()));
        category.setRequired(true);
        category.setWidthFull();
        status = new ComboBox<>(I18n.t("health.field.status"));
        status.setItems(IEnumHealthEventStatus.Types.values());
        status.setItemLabelGenerator(value -> I18n.t("health.status." + value.name()));
        status.setRequired(true);
        status.setWidthFull();
        guardianNotified = new Checkbox(I18n.t("health.field.guardian-notified"));
        guardianNotifiedAt = new DateTimePicker(I18n.t("health.field.guardian-notified-at"));
        guardianNotifiedAt.setWidthFull();
        guardianNotified.addValueChangeListener(event -> {
            guardianNotifiedAt.setEnabled(Boolean.TRUE.equals(event.getValue()));
            if (Boolean.TRUE.equals(event.getValue()) && guardianNotifiedAt.getValue() == null) {
                guardianNotifiedAt.setValue(LocalDateTime.now().withSecond(0).withNano(0));
            } else if (!Boolean.TRUE.equals(event.getValue())) {
                guardianNotifiedAt.clear();
            }
        });
        followUpDate = new DatePicker(I18n.t("health.field.follow-up-date"));
        followUpDate.setWidthFull();
        handledBy = new TextField(I18n.t("health.field.handled-by"));
        handledBy.setMaxLength(100);
        handledBy.setWidthFull();

        form.add(student, eventAt, category, status, guardianNotified, guardianNotifiedAt, followUpDate, handledBy);
        section.add(form);
        add(section);
    }

    private void fillFrom(StudentHealthEventMinDto dto) {
        StudentPicker.selectByCode(student, studentService, dto.getStudentCode());
        eventAt.setValue(dto.getEventAt());
        category.setValue(dto.getCategory());
        status.setValue(dto.getStatus());
        guardianNotified.setValue(Boolean.TRUE.equals(dto.getGuardianNotified()));
        guardianNotifiedAt.setEnabled(Boolean.TRUE.equals(dto.getGuardianNotified()));
        guardianNotifiedAt.setValue(original.getGuardianNotifiedAt());
        followUpDate.setValue(dto.getFollowUpDate());
        handledBy.setValue(value(dto.getHandledBy()));
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private boolean isValid() {
        if (student.getValue() == null) {
            append(I18n.t("health.error.student.required"));
            return false;
        }
        if (eventAt.getValue() == null) {
            append(I18n.t("health.error.event-at.required"));
            return false;
        }
        if (category.getValue() == null || status.getValue() == null) {
            append(I18n.t("health.error.category-status.required"));
            return false;
        }
        if (status.getValue() == IEnumHealthEventStatus.Types.FOLLOW_UP_REQUIRED
                && followUpDate.getValue() == null) {
            append(I18n.t("health.error.follow-up.required"));
            return false;
        }
        if (Boolean.TRUE.equals(guardianNotified.getValue()) && guardianNotifiedAt.getValue() == null) {
            append(I18n.t("health.error.guardian-notified-at.required"));
            return false;
        }
        return true;
    }

    @Override
    protected boolean onOk() {
        if (!isValid()) return false;
        parent.showLoading(true);
        try {
            StudentHealthEventDto dto = original == null ? new StudentHealthEventDto() : original;
            dto.setStudentCode(student.getValue().getCode());
            dto.setEventAt(eventAt.getValue());
            dto.setCategory(category.getValue());
            dto.setStatus(status.getValue());
            dto.setGuardianNotified(Boolean.TRUE.equals(guardianNotified.getValue()));
            dto.setGuardianNotifiedAt(dto.getGuardianNotified() ? guardianNotifiedAt.getValue() : null);
            dto.setFollowUpDate(followUpDate.getValue());
            dto.setHandledBy(blankToNull(handledBy.getValue()));

            var response = creating ? service.create(dto) : service.update(dto.getId(), dto);
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t(messagePrefix + ".error",
                        response == null ? "no response" : "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception exception) {
            log.error("Cannot save student health event", exception);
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
