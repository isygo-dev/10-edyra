package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.edyra.mock.mock.TeacherMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CreateTeacherDialog extends BaseActionDialog {

    private final TeacherView parentView;
    private final TeacherMockService service;
    private final Runnable onSuccess;

    private TextField firstNameField;
    private TextField lastNameField;
    private EmailField emailField;
    private TextField phoneField;
    private TextField specializationField;
    private TextArea qualificationsField;
    private ComboBox<String> statusCombo;

    public CreateTeacherDialog(TeacherView parentView, TeacherMockService service, Runnable onSuccess) {
        super(I18n.t("teacher.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("teacher.dialog.create.button"));
        setWidth("650px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        firstNameField = new TextField(I18n.t("teacher.field.first.name"));
        firstNameField.setRequired(true);
        firstNameField.setPlaceholder(I18n.t("teacher.field.first.name.placeholder"));

        lastNameField = new TextField(I18n.t("teacher.field.last.name"));
        lastNameField.setRequired(true);
        lastNameField.setPlaceholder(I18n.t("teacher.field.last.name.placeholder"));

        emailField = new EmailField(I18n.t("teacher.field.email"));
        emailField.setRequired(true);
        emailField.setPlaceholder(I18n.t("teacher.field.email.placeholder"));

        phoneField = new TextField(I18n.t("teacher.field.phone"));
        phoneField.setPlaceholder(I18n.t("teacher.field.phone.placeholder"));

        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        specializationField.setRequired(true);
        specializationField.setPlaceholder(I18n.t("teacher.field.specialization.placeholder"));

        qualificationsField = new TextArea(I18n.t("teacher.field.qualifications"));
        qualificationsField.setPlaceholder(I18n.t("teacher.field.qualifications.placeholder"));
        qualificationsField.setHelperText(I18n.t("teacher.field.qualifications.helper"));
        qualificationsField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems("ACTIVE", "ON_LEAVE", "RESIGNED");
        statusCombo.setValue("ACTIVE");
        statusCombo.setRequired(true);

        form.add(firstNameField, lastNameField, emailField, phoneField,
                specializationField, qualificationsField, statusCombo);

        add(form);
    }

    @Override
    protected boolean onOk() {
        if (firstNameField.getValue().isBlank()) {
            append(I18n.t("teacher.error.first.name.required"));
            return false;
        }
        if (lastNameField.getValue().isBlank()) {
            append(I18n.t("teacher.error.last.name.required"));
            return false;
        }
        if (emailField.getValue().isBlank()) {
            append(I18n.t("teacher.error.email.required"));
            return false;
        }
        if (specializationField.getValue().isBlank()) {
            append(I18n.t("teacher.error.specialization.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            List<String> qualifications = null;
            if (!qualificationsField.getValue().isBlank()) {
                qualifications = Arrays.stream(qualificationsField.getValue().split(","))
                        .map(String::trim)
                        .collect(Collectors.toList());
            }

            TeacherDto newTeacher = TeacherDto.builder()
                    .firstName(firstNameField.getValue().trim())
                    .lastName(lastNameField.getValue().trim())
                    .email(emailField.getValue().trim())
                    .phone(phoneField.getValue())
                    .specialization(specializationField.getValue().trim())
                    .qualifications(qualifications)
                    .status(statusCombo.getValue())
                    .hireDate(LocalDateTime.now())
                    .build();

            service.save(newTeacher);
            append(I18n.t("teacher.dialog.create.success"));
            return true;

        } catch (Exception e) {
            append(I18n.t("teacher.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}