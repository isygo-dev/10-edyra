package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.SchoolClassView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class UpdateSchoolClassDialog extends PilotActionDialog {

    private final SchoolClassView parentView;
    private final SchoolClassServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolYearServiceApi yearService;
    private final SchoolClassDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private ComboBox<SchoolLevelMinDto> levelCombo;
    private ComboBox<SchoolYearMinDto> schoolYearCombo;
    private ComboBox<String> sectionCombo;
    private IntegerField maxStudentsField;
    private TextArea descriptionField;
    private ComboBox<IEnumClassStatus.Types> statusCombo;

    public UpdateSchoolClassDialog(SchoolClassView parentView,
                                   SchoolClassServiceApi service,
                                   SchoolLevelServiceApi levelService,
                                   SchoolYearServiceApi yearService,
                                   SchoolClassDto original,
                                   Runnable onSuccess) {
        super(I18n.t("school.class.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.levelService = levelService;
        this.yearService = yearService;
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

        codeField = new TextField("Code");
        codeField.setReadOnly(true);

        nameField = new TextField(I18n.t("school.class.field.name"));
        nameField.setRequired(true);

        // Level — loaded via SchoolLevelServiceApi.findAllList()
        levelCombo = new ComboBox<>(I18n.t("school.class.field.level"));
        List<SchoolLevelMinDto> levels = levelService.findAllList().getBody();
        levelCombo.setItems(levels != null ? levels : Collections.emptyList());
        levelCombo.setItemLabelGenerator(this::levelLabel);
        levelCombo.setRequired(true);

        // School year — loaded via SchoolYearServiceApi.findAllList()
        schoolYearCombo = new ComboBox<>(I18n.t("school.class.field.school.year"));
        List<SchoolYearMinDto> years = yearService.findAllList().getBody();
        schoolYearCombo.setItems(years != null ? years : Collections.emptyList());
        schoolYearCombo.setItemLabelGenerator(this::yearLabel);
        schoolYearCombo.setRequired(true);

        sectionCombo = new ComboBox<>(I18n.t("school.class.field.section"));
        sectionCombo.setItems("Générale", "Technologique", "Professionnelle",
                "Sportive", "Bilingue", "Internationale");
        sectionCombo.setItemLabelGenerator(this::sectionLabel);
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
        statusCombo.setItemLabelGenerator(s ->
                I18n.t("school.class.status." + s.name()));
        statusCombo.setRequired(true);

        form.add(codeField, nameField, levelCombo, schoolYearCombo, sectionCombo,
                maxStudentsField, descriptionField, statusCombo);
        add(form);
    }

    private String sectionLabel(String section) {
        return switch (section) {
            case "Générale" -> I18n.t("school.class.section.GENERAL");
            case "Technologique" -> I18n.t("school.class.section.TECHNOLOGICAL");
            case "Professionnelle" -> I18n.t("school.class.section.VOCATIONAL");
            case "Sportive" -> I18n.t("school.class.section.SPORTS");
            case "Bilingue" -> I18n.t("school.class.section.BILINGUAL");
            case "Internationale" -> I18n.t("school.class.section.INTERNATIONAL");
            default -> section;
        };
    }

    /** Select the combo item whose business code matches the write-side code. */
    private <T> void selectByCode(ComboBox<T> combo, String code, Function<T, String> codeExtractor) {
        if (code == null) return;
        combo.getListDataView().getItems()
                .filter(item -> code.equals(codeExtractor.apply(item)))
                .findFirst()
                .ifPresent(combo::setValue);
    }

    private void prefillData() {
        codeField.setValue(nz(original.getCode()));
        nameField.setValue(nz(original.getName()));
        // Write side holds the business code; the combo item matches on that code.
        selectByCode(levelCombo, original.getSchoolLevel(), SchoolLevelMinDto::getCode);
        selectByCode(schoolYearCombo, original.getSchoolYear(), SchoolYearMinDto::getCode);
        sectionCombo.setValue(original.getSection());
        if (original.getMaxStudents() != null) maxStudentsField.setValue(original.getMaxStudents());
        descriptionField.setValue(nz(original.getDescription()));
        statusCombo.setValue(original.getStatus());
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
        if (statusCombo.getValue() == null) {
            append(I18n.t("school.class.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            SchoolLevelMinDto level = levelCombo.getValue();
            SchoolYearMinDto year = schoolYearCombo.getValue();

            original.setName(nameField.getValue().trim());
            // write-side business codes
            original.setSchoolLevel(level.getCode());
            original.setSchoolYear(year.getCode());
            original.setSection(sectionCombo.getValue());
            original.setMaxStudents(maxStudentsField.getValue());
            original.setDescription(descriptionField.getValue());
            original.setStatus(statusCombo.getValue());

            // IMappedCrudApi.update(Long, SchoolClassDto) → ResponseEntity<SchoolClassDto>
            var response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.class.dialog.update.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("school.class.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("school.class.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private String levelLabel(SchoolLevelMinDto level) {
        if (level == null) return "";
        String name = level.getName() != null ? level.getName() : "";
        String code = level.getCode() != null ? level.getCode() : "";
        return code.isBlank() ? name : name + " (" + code + ")";
    }

    private String yearLabel(SchoolYearMinDto year) {
        if (year == null) return "";
        String name = year.getName() != null ? year.getName() : "";
        String code = year.getCode() != null ? year.getCode() : "";
        return name.isBlank() ? code : name + " (" + code + ")";
    }
}