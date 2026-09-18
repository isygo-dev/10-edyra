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
 * Dialog for creating a new school class.
 * <p>
 * {@code level} and {@code schoolYear} are selected among the shared
 * {@link SchoolLevelDto} / {@link SchoolYearDto} instances exposed by
 * {@link SchoolClassMockService}, so the new class references the same
 * instances as the rest of the mock dataset.
 */
public class CreateSchoolClassDialog extends BaseActionDialog {

    private final SchoolClassView parentView;
    private final SchoolClassMockService service;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<SchoolLevelDto> levelCombo;
    private ComboBox<SchoolYearDto> schoolYearCombo;
    private ComboBox<String> sectionCombo;
    private IntegerField maxStudentsField;
    private TextArea descriptionField;

    public CreateSchoolClassDialog(SchoolClassView parentView,
                                   SchoolClassMockService service,
                                   Runnable onSuccess) {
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

        /* ── Name ────────────────────────────────────────────────────── */
        nameField = new TextField(I18n.t("school.class.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("school.class.field.name.placeholder"));

        /* ── Level — full DTO from the shared registry ───────────────── */
        levelCombo = new ComboBox<>(I18n.t("school.class.field.level"));
        levelCombo.setItems(service.findAllLevels());
        levelCombo.setItemLabelGenerator(this::levelLabel);
        levelCombo.setRequired(true);

        /* ── School year — full DTO from the shared registry ─────────── */
        schoolYearCombo = new ComboBox<>(I18n.t("school.class.field.school.year"));
        schoolYearCombo.setItems(service.findAllYears());
        schoolYearCombo.setItemLabelGenerator(this::yearLabel);
        schoolYearCombo.setRequired(true);

        // Default to the active school year, if any
        service.findAllYears().stream()
                .filter(y -> Boolean.TRUE.equals(y.getActive()))
                .findFirst()
                .ifPresent(schoolYearCombo::setValue);

        /* ── Section — free-text, still a plain String ──────────────── */
        sectionCombo = new ComboBox<>(I18n.t("school.class.field.section"));
        sectionCombo.setItems("Générale", "Technologique", "Professionnelle",
                "Sportive", "Bilingue", "Internationale");
        sectionCombo.setAllowCustomValue(true);
        sectionCombo.addCustomValueSetListener(e -> sectionCombo.setValue(e.getDetail()));
        sectionCombo.setPlaceholder(I18n.t("school.class.field.section.placeholder"));

        /* ── Capacity ────────────────────────────────────────────────── */
        maxStudentsField = new IntegerField(I18n.t("school.class.field.max.students"));
        maxStudentsField.setMin(1);
        maxStudentsField.setMax(45);
        maxStudentsField.setValue(30);
        maxStudentsField.setStepButtonsVisible(true);
        maxStudentsField.setRequired(true);

        /* ── Description ────────────────────────────────────────────── */
        descriptionField = new TextArea(I18n.t("school.class.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        form.add(nameField, levelCombo, schoolYearCombo, sectionCombo,
                maxStudentsField, descriptionField);
        add(form);
    }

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

        parentView.showLoading(true);
        try {
            SchoolClassDto newClass = SchoolClassDto.builder()
                    .name(nameField.getValue().trim())
                    .schoolLevelRef(levelCombo.getValue())               // full SchoolLevelDto
                    .schoolYearRef(schoolYearCombo.getValue())     // full SchoolYearDto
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

    /* ==================================================================
     * Labels
     * ================================================================== */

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