package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.edyra.mock.mock.SchoolClassMockService;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.SchoolClassView;

/**
 * Dialog for updating an existing school class.
 * <p>
 * {@code level} and {@code schoolYear} are selected among the shared
 * {@link SchoolLevelDto} / {@link SchoolYearDto} instances exposed by
 * {@link SchoolClassMockService}. The passed {@link SchoolClassDto} instance
 * is mutated in place so callers keep their reference valid after save.
 */
public class UpdateSchoolClassDialog extends BaseActionDialog {

    private final SchoolClassView parentView;
    private final SchoolClassMockService service;
    private final SchoolClassDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<SchoolLevelDto> levelCombo;
    private ComboBox<SchoolYearDto> schoolYearCombo;
    private ComboBox<String> sectionCombo;
    private IntegerField maxStudentsField;
    private TextArea descriptionField;
    private ComboBox<IEnumClassStatus.Types> statusCombo;

    public UpdateSchoolClassDialog(SchoolClassView parentView,
                                   SchoolClassMockService service,
                                   SchoolClassDto original,
                                   Runnable onSuccess) {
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

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.class.field.name"));
        nameField.setRequired(true);

        levelCombo = new ComboBox<>(I18n.t("school.class.field.level"));
        levelCombo.setItems(service.findAllLevels());
        levelCombo.setItemLabelGenerator(this::levelLabel);
        levelCombo.setRequired(true);

        schoolYearCombo = new ComboBox<>(I18n.t("school.class.field.school.year"));
        schoolYearCombo.setItems(service.findAllYears());
        schoolYearCombo.setItemLabelGenerator(this::yearLabel);
        schoolYearCombo.setRequired(true);

        sectionCombo = new ComboBox<>(I18n.t("school.class.field.section"));
        sectionCombo.setItems("Générale", "Technologique", "Professionnelle",
                "Sportive", "Bilingue", "Internationale");
        sectionCombo.setAllowCustomValue(true);
        sectionCombo.addCustomValueSetListener(e -> sectionCombo.setValue(e.getDetail()));

        maxStudentsField = new IntegerField(I18n.t("school.class.field.max.students"));
        maxStudentsField.setMin(1);
        maxStudentsField.setMax(45);
        maxStudentsField.setStepButtonsVisible(true);
        maxStudentsField.setRequired(true);

        descriptionField = new TextArea(I18n.t("school.class.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("school.class.field.status"));
        statusCombo.setItems(IEnumClassStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("school.class.status." + s.name()));
        statusCombo.setRequired(true);

        form.add(nameField, levelCombo, schoolYearCombo, sectionCombo,
                maxStudentsField, descriptionField, statusCombo);
        add(form);
    }

    private void prefillData() {
        nameField.setValue(nz(original.getName()));
        levelCombo.setValue(original.getSchoolLevelRef());
        schoolYearCombo.setValue(original.getSchoolYearRef());
        sectionCombo.setValue(original.getSection());
        if (original.getMaxStudents() != null) maxStudentsField.setValue(original.getMaxStudents());
        descriptionField.setValue(nz(original.getDescription()));
        statusCombo.setValue(original.getStatus());
    }

    /* ==================================================================
     * Labels & helpers
     * ================================================================== */

    @Override
    protected boolean onOk() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("school.class.error.name.required"));
            return false;
        }
        if (levelCombo.getValue() == null) {
            append(I18n.t("school.class.error.level.required"));
            return false;
        }
        if (schoolYearCombo.getValue() == null) {
            append(I18n.t("school.class.error.school.year.required"));
            return false;
        }
        if (maxStudentsField.getValue() == null || maxStudentsField.getValue() < 1) {
            append(I18n.t("school.class.error.max.students.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("school.class.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setSchoolLevelRef(levelCombo.getValue());                 // full SchoolLevelDto
            original.setSchoolYearRef(schoolYearCombo.getValue());       // full SchoolYearDto
            original.setSection(sectionCombo.getValue());
            original.setMaxStudents(maxStudentsField.getValue());
            original.setDescription(descriptionField.getValue());
            original.setStatus(statusCombo.getValue());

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

    private String levelLabel(SchoolLevelDto level) {
        if (level == null) return "";
        String name = level.getName() != null ? level.getName() : "";
        String code = level.getCode() != null ? level.getCode() : "";
        return code.isBlank() ? name : name + " (" + code + ")";
    }

    private String yearLabel(SchoolYearDto year) {
        if (year == null) return "";
        String name = year.getName() != null ? year.getName() : "";
        String code = year.getCode() != null ? year.getCode() : "";
        return name.isBlank() ? code : name + " (" + code + ")";
    }
}