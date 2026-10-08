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

public class CreateSchoolClassDialog extends PilotActionDialog {

    private final SchoolClassView parentView;
    private final SchoolClassServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolYearServiceApi yearService;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private ComboBox<SchoolLevelMinDto> levelCombo;
    private ComboBox<SchoolYearMinDto> schoolYearCombo;
    private ComboBox<String> sectionCombo;
    private IntegerField maxStudentsField;
    private TextArea descriptionField;
    private ComboBox<IEnumClassStatus.Types> statusCombo;

    public CreateSchoolClassDialog(SchoolClassView parentView,
                                   SchoolClassServiceApi service,
                                   SchoolLevelServiceApi levelService,
                                   SchoolYearServiceApi yearService,
                                   Runnable onSuccess) {
        super(I18n.t("school.class.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.levelService = levelService;
        this.yearService = yearService;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.class.dialog.create.button"));
        setWidth("var(--dialog-width-standard, 700px)");
        setMaxWidth("95%");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));

        codeField = new TextField(I18n.t("school.class.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        nameField = new TextField(I18n.t("school.class.field.name"));
        nameField.setRequired(true);
        nameField.setRequiredIndicatorVisible(true);
        nameField.setPlaceholder(I18n.t("school.class.field.name.placeholder"));
        nameField.setWidthFull();

        levelCombo = new ComboBox<>(I18n.t("school.class.field.level"));
        List<SchoolLevelMinDto> levels = levelService.findAllList().getBody();
        levelCombo.setItems(levels != null ? levels : Collections.emptyList());
        levelCombo.setItemLabelGenerator(this::levelLabel);
        levelCombo.setRequired(true);
        levelCombo.setRequiredIndicatorVisible(true);
        levelCombo.setWidthFull();

        schoolYearCombo = new ComboBox<>(I18n.t("school.class.field.school.year"));
        List<SchoolYearMinDto> years = yearService.findAllList().getBody();
        schoolYearCombo.setItems(years != null ? years : Collections.emptyList());
        schoolYearCombo.setItemLabelGenerator(this::yearLabel);
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setRequiredIndicatorVisible(true);
        schoolYearCombo.setWidthFull();

        if (years != null) {
            years.stream()
                    .filter(y -> Boolean.TRUE.equals(y.getStatus()))
                    .findFirst()
                    .ifPresent(schoolYearCombo::setValue);
        }

        sectionCombo = new ComboBox<>(I18n.t("school.class.field.section"));
        sectionCombo.setItems("Générale", "Technologique", "Professionnelle",
                "Sportive", "Bilingue", "Internationale");
        sectionCombo.setItemLabelGenerator(this::sectionLabel);
        sectionCombo.setAllowCustomValue(true);
        sectionCombo.addCustomValueSetListener(e -> sectionCombo.setValue(e.getDetail()));
        sectionCombo.setPlaceholder(I18n.t("school.class.field.section.placeholder"));
        sectionCombo.setWidthFull();

        maxStudentsField = new IntegerField(I18n.t("school.class.field.max.students"));
        maxStudentsField.setMin(1);
        maxStudentsField.setMax(45);
        maxStudentsField.setValue(30);
        maxStudentsField.setStepButtonsVisible(true);
        maxStudentsField.setRequired(true);
        maxStudentsField.setRequiredIndicatorVisible(true);
        maxStudentsField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("school.class.field.status"));
        statusCombo.setItems(IEnumClassStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("school.class.status." + s.name()));
        statusCombo.setValue(IEnumClassStatus.Types.ACTIVE);
        statusCombo.setWidthFull();

        descriptionField = new TextArea(I18n.t("school.class.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();
        descriptionField.setMinHeight("80px");

        form.add(codeField, nameField, levelCombo, schoolYearCombo, sectionCombo,
                maxStudentsField, statusCombo, descriptionField);
        form.setColspan(descriptionField, 2);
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
            SchoolLevelMinDto level = levelCombo.getValue();
            SchoolYearMinDto year = schoolYearCombo.getValue();

            SchoolClassDto newClass = SchoolClassDto.builder()
                    .name(nameField.getValue().trim())
                    // write-side business codes — required for persistence
                    .schoolLevel(level.getCode())
                    .schoolYear(year.getCode())
                    .section(sectionCombo.getValue())
                    .maxStudents(maxStudentsField.getValue())
                    .description(descriptionField.getValue())
                    .studentCount(0)
                    .status(statusCombo.getValue())
                    .build();
            if (codeField.getValue() != null && !codeField.getValue().isBlank()) {
                newClass.setCode(codeField.getValue().trim());
            }

            // IMappedCrudApi.create(SchoolClassDto) → ResponseEntity<SchoolClassDto>
            var response = service.create(newClass);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.class.dialog.create.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("school.class.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("school.class.dialog.create.error", e.getMessage()));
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