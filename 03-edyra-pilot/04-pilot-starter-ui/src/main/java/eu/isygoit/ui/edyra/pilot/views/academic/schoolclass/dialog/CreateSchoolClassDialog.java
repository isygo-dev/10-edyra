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

public class CreateSchoolClassDialog extends BaseActionDialog {

    private final SchoolClassView parentView;
    private final SchoolClassMockService service;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<String> levelCombo;
    private ComboBox<String> schoolYearCombo;
    private ComboBox<String> sectionCombo;
    private IntegerField maxStudentsField;
    private TextArea descriptionField;

    public CreateSchoolClassDialog(SchoolClassView parentView, SchoolClassMockService service, Runnable onSuccess) {
        super(I18n.t("school.class.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.class.dialog.create.button"));
        setWidth("650px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.class.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("school.class.field.name.placeholder"));

        levelCombo = new ComboBox<>(I18n.t("school.class.field.level"));
        levelCombo.setItems("6ème", "5ème", "4ème", "3ème", "Seconde", "Première", "Terminale");
        levelCombo.setRequired(true);
        levelCombo.setValue("6ème");

        schoolYearCombo = new ComboBox<>(I18n.t("school.class.field.school.year"));
        schoolYearCombo.setItems("2024-2025", "2025-2026", "2026-2027");
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setValue("2025-2026");

        sectionCombo = new ComboBox<>(I18n.t("school.class.field.section"));
        sectionCombo.setItems("Générale", "Technologique", "Professionnelle", "Sportive", "Bilingue", "Internationale");
        sectionCombo.setPlaceholder(I18n.t("school.class.field.section.placeholder"));

        maxStudentsField = new IntegerField(I18n.t("school.class.field.max.students"));
        maxStudentsField.setMin(1);
        maxStudentsField.setMax(45);
        maxStudentsField.setValue(30);
        maxStudentsField.setStepButtonsVisible(true);
        maxStudentsField.setRequired(true);

        descriptionField = new TextArea(I18n.t("school.class.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        form.add(nameField, levelCombo, schoolYearCombo, sectionCombo, maxStudentsField, descriptionField);

        add(form);
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("school.class.error.name.required"));
            return false;
        }
        if (levelCombo.getValue() == null) {
            append(I18n.t("school.class.error.level.required"));
            return false;
        }
        if (maxStudentsField.getValue() == null || maxStudentsField.getValue() < 1) {
            append(I18n.t("school.class.error.max.students.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            SchoolClassDto newClass = SchoolClassDto.builder()
                    .name(nameField.getValue())
                    .level(levelCombo.getValue())
                    .schoolYear(schoolYearCombo.getValue())
                    .section(sectionCombo.getValue())
                    .maxStudents(maxStudentsField.getValue())
                    .description(descriptionField.getValue())
                    .studentCount(0)
                    .status(IEnumClassStatus.Types.ACTIVE)
                    .build();

            service.save(newClass);
            append(I18n.t("school.class.dialog.create.success"));
            return true;

        } catch (Exception e) {
            append(I18n.t("school.class.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}