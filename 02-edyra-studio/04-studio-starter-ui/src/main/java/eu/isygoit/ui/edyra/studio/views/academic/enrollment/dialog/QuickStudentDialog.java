package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.edyra.studio.views.common.ServiceErrors;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Creates a student from the enrollment form with only what the record requires: first name, last name, gender and
 * birth date. The tenant and the code are assigned by the system, and the student starts as a prospect; the rest of
 * the record can be completed later from the student screen. UI thread only.
 */
class QuickStudentDialog extends Dialog {

    private final StudentServiceApi service;
    private final Consumer<StudentDto> onCreated;

    private final TextField firstName = new TextField(I18n.t("student.field.first.name"));
    private final TextField lastName = new TextField(I18n.t("student.field.last.name"));
    private final ComboBox<IEnumGender.Types> gender = new ComboBox<>(I18n.t("student.field.gender"));
    private final DatePicker birthDate = new DatePicker(I18n.t("student.field.birth.date"));
    private final Span error = new Span();

    /**
     * @param onCreated called with the created student (the server's version, with its code)
     */
    QuickStudentDialog(StudentServiceApi service, Consumer<StudentDto> onCreated) {
        this.service = service;
        this.onCreated = onCreated;
        setHeaderTitle(I18n.t("enrollment.student.quick.title"));
        setWidth(StudioDialogLayout.WIDTH_S);

        firstName.setRequired(true);
        firstName.setMaxLength(50);
        lastName.setRequired(true);
        lastName.setMaxLength(50);
        gender.setItems(IEnumGender.Types.values());
        gender.setItemLabelGenerator(value -> I18n.t("student.gender." + value.name()));
        gender.setRequired(true);
        MaskedDatePicker.applyMask(birthDate);
        birthDate.setRequired(true);
        birthDate.setMax(LocalDate.now());
        error.addClassName("payment-list__error");

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(firstName, lastName, gender, birthDate);
        form.add(StudioDialogLayout.help(I18n.t("enrollment.student.quick.help")), 2);
        form.add(error, 2);
        add(form);

        Button create = new Button(I18n.t("enrollment.student.quick.button"), event -> create());
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button(I18n.t("common.cancel"), event -> close()), create);
    }

    private void create() {
        if (firstName.getValue().isBlank() || lastName.getValue().isBlank()
                || gender.getValue() == null || birthDate.getValue() == null) {
            error.setText(I18n.t("enrollment.student.quick.required"));
            return;
        }
        StudentDto student = new StudentDto();
        student.setFirstName(firstName.getValue().trim());
        student.setLastName(lastName.getValue().trim());
        student.setGender(gender.getValue());
        student.setBirthDate(birthDate.getValue());
        student.setStatus(IEnumStudentStatus.Types.PROSPECT);
        try {
            var response = service.create(student);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                error.setText(I18n.t("student.dialog.create.error", "HTTP " + response.getStatusCode().value()));
                return;
            }
            close();
            onCreated.accept(response.getBody());
        } catch (Exception failure) {
            error.setText(ServiceErrors.detail(failure)
                    .orElseGet(() -> I18n.t("student.dialog.create.error", String.valueOf(failure.getMessage()))));
        }
    }
}
