package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.riskassessment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;

public class UpdateRiskAssessmentDialog extends BaseActionDialog {

    private final RiskAssessmentServiceApi service;
    private final RiskAssessmentDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<IEnumRiskLevel.Types> riskLevelCombo;
    private TextField categoryField;
    private TextArea descriptionField;
    private DatePicker assessmentDatePicker;
    private DatePicker reviewDatePicker;
    private TextArea mitigationPlanField;
    private TextField responsibleField;
    private TextField statusField;
    private TextArea notesField;

    public UpdateRiskAssessmentDialog(RiskAssessmentServiceApi service,
                                      RiskAssessmentDto original,
                                      Runnable onSuccess) {
        super(I18n.t("risk.dialog.update.title", original.getName()), onSuccess);
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("risk.dialog.update.button"));
        setWidth("600px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        nameField = new TextField(I18n.t("risk.field.name"));
        nameField.setRequired(true);

        riskLevelCombo = new ComboBox<>(I18n.t("risk.field.riskLevel"));
        riskLevelCombo.setItems(IEnumRiskLevel.Types.values());
        riskLevelCombo.setRequired(true);
        riskLevelCombo.setItemLabelGenerator(level -> I18n.t("risk.level." + level.name()));

        categoryField = new TextField(I18n.t("risk.field.category"));
        categoryField.setRequired(true);

        descriptionField = new TextArea(I18n.t("risk.field.description"));
        descriptionField.setWidthFull();

        assessmentDatePicker = new DatePicker(I18n.t("risk.field.assessmentDate"));
        assessmentDatePicker.setRequired(true);

        reviewDatePicker = new DatePicker(I18n.t("risk.field.reviewDate"));

        mitigationPlanField = new TextArea(I18n.t("risk.field.mitigationPlan"));
        mitigationPlanField.setWidthFull();

        responsibleField = new TextField(I18n.t("risk.field.responsible"));

        statusField = new TextField(I18n.t("risk.field.status"));
        statusField.setPlaceholder(I18n.t("risk.assessment.field.status.placeholder"));

        notesField = new TextArea(I18n.t("risk.field.notes"));
        notesField.setWidthFull();

        form.add(nameField, riskLevelCombo);
        form.add(categoryField, 2);
        form.add(descriptionField, 2);
        form.add(assessmentDatePicker, reviewDatePicker);
        form.add(mitigationPlanField, 2);
        form.add(responsibleField, statusField);
        form.add(notesField, 2);
        add(form);
    }

    private void prefill() {
        nameField.setValue(original.getName());
        riskLevelCombo.setValue(original.getRiskLevel());
        categoryField.setValue(original.getCategory());
        descriptionField.setValue(original.getDescription());
        assessmentDatePicker.setValue(original.getAssessmentDate());
        reviewDatePicker.setValue(original.getReviewDate());
        mitigationPlanField.setValue(original.getMitigationPlan());
        responsibleField.setValue(original.getResponsible());
        statusField.setValue(original.getStatus() != null ? original.getStatus().name() : "");
        notesField.setValue(original.getNotes());
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("risk.error.name.required"));
            return false;
        }
        if (riskLevelCombo.getValue() == null) {
            append(I18n.t("risk.error.riskLevel.required"));
            return false;
        }
        if (categoryField.getValue() == null || categoryField.getValue().isBlank()) {
            append(I18n.t("risk.error.category.required"));
            return false;
        }
        if (assessmentDatePicker.getValue() == null) {
            append(I18n.t("risk.error.assessmentDate.required"));
            return false;
        }

        try {
            RiskAssessmentDto updated = RiskAssessmentDto.builder()
                    .id(original.getId())
                    .name(nameField.getValue().trim())
                    .riskLevel(riskLevelCombo.getValue())
                    .category(categoryField.getValue().trim())
                    .description(descriptionField.getValue())
                    .assessmentDate(assessmentDatePicker.getValue())
                    .reviewDate(reviewDatePicker.getValue())
                    .mitigationPlan(mitigationPlanField.getValue())
                    .responsible(responsibleField.getValue())
                    .status(parseStatus(statusField.getValue()))
                    .notes(notesField.getValue())
                    .build();

            service.create(updated);

            original.setName(updated.getName());
            original.setRiskLevel(updated.getRiskLevel());
            original.setCategory(updated.getCategory());
            original.setDescription(updated.getDescription());
            original.setAssessmentDate(updated.getAssessmentDate());
            original.setReviewDate(updated.getReviewDate());
            original.setMitigationPlan(updated.getMitigationPlan());
            original.setResponsible(updated.getResponsible());
            original.setStatus(updated.getStatus());
            original.setNotes(updated.getNotes());

            append(I18n.t("risk.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("risk.dialog.update.error", e.getMessage()));
            return false;
        }
    }

    private IEnumRiskAssessmentStatus.Types parseStatus(String raw) {
        if (raw == null || raw.isBlank()) return IEnumRiskAssessmentStatus.Types.OPEN;
        try {
            return IEnumRiskAssessmentStatus.Types.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return IEnumRiskAssessmentStatus.Types.OPEN;
        }
    }
}