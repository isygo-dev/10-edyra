package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolClassMockService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.SchoolClassView;

public class UpdateSchoolClassDialog extends BaseActionDialog {

    private final SchoolClassView parentView;
    private final SchoolClassMockService service;
    private final SchoolClassDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<String> levelCombo;
    private ComboBox<String> schoolYearCombo;
    private ComboBox<String> sectionCombo;
    private IntegerField maxStudentsField;
    private TextArea descriptionField;
    private ComboBox<String> statusCombo;

    public UpdateSchoolClassDialog(SchoolClassView parentView, SchoolClassMockService service,
                                   SchoolClassDto original, Runnable onSuccess) {
        super(I18n.t("school.class.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.class.dialog.update.button"));
        setWidth("650px");

        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.class.field.name"));
        nameField.setRequired(true);

        levelCombo = new ComboBox<>(I18n.t("school.class.field.level"));
        levelCombo.setItems("6ème", "5ème", "4ème", "3ème", "Seconde", "Première", "Terminale");
        levelCombo.setRequired(true);

        schoolYearCombo = new ComboBox<>(I18n.t("school.class.field.school.year"));
        schoolYearCombo.setItems("2024-2025", "2025-2026", "2026-2027");
        schoolYearCombo.setRequired(true);

        sectionCombo = new ComboBox<>(I18n.t("school.class.field.section"));
        sectionCombo.setItems("Générale", "Technologique", "Professionnelle", "Sportive", "Bilingue", "Internationale");

        maxStudentsField = new IntegerField(I18n.t("school.class.field.max.students"));
        maxStudentsField.setMin(1);
        maxStudentsField.setMax(45);
        maxStudentsField.setStepButtonsVisible(true);
        maxStudentsField.setRequired(true);

        descriptionField = new TextArea(I18n.t("school.class.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("school.class.field.status"));
        statusCombo.setItems("ACTIVE", "ARCHIVED", "GRADUATED");
        statusCombo.setRequired(true);

        form.add(nameField, levelCombo, schoolYearCombo, sectionCombo,
                maxStudentsField, descriptionField, statusCombo);

        add(form);
    }

    private void prefillData() {
        nameField.setValue(original.getName());
        levelCombo.setValue(original.getLevel());
        schoolYearCombo.setValue(original.getSchoolYear());
        sectionCombo.setValue(original.getSection());
        maxStudentsField.setValue(original.getMaxStudents());
        descriptionField.setValue(original.getDescription());
        statusCombo.setValue(original.getStatus().name());
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("school.class.error.name.required"));
            return false;
        }
        if (maxStudentsField.getValue() == null || maxStudentsField.getValue() < 1) {
            append(I18n.t("school.class.error.max.students.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue());
            original.setLevel(levelCombo.getValue());
            original.setSchoolYear(schoolYearCombo.getValue());
            original.setSection(sectionCombo.getValue());
            original.setMaxStudents(maxStudentsField.getValue());
            original.setDescription(descriptionField.getValue());
            original.setStatus(IEnumClassStatus.Types.valueOf(statusCombo.getValue()));

            service.save(original);
            append(I18n.t("school.class.dialog.update.success"));
            return true;

        } catch (Exception e) {
            append(I18n.t("school.class.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}