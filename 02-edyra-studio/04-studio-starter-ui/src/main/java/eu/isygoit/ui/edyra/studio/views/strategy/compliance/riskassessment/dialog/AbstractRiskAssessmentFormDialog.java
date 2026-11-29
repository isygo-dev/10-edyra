package eu.isygoit.ui.edyra.studio.views.strategy.compliance.riskassessment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

/**
 * Shared form of the risk assessment create/update dialogs: every editable
 * {@link RiskAssessmentDto} field is declared here once, in two sections
 * (assessment, review &amp; mitigation). {@code id} is never shown; the DTO has
 * no {@code code}. Ten fields, so sections but no tabs. Subclasses only decide
 * how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractRiskAssessmentFormDialog extends AbstractEditionDialog {

    final RiskAssessmentServiceApi service;
    private final String messagePrefix;

    TextField nameField;
    ComboBox<IEnumRiskLevel.Types> riskLevelCombo;
    TextField categoryField;
    ComboBox<IEnumRiskAssessmentStatus.Types> statusCombo;
    TextArea descriptionField;
    DatePicker assessmentDatePicker;
    DatePicker reviewDatePicker;
    TextField responsibleField;
    TextArea mitigationPlanField;
    TextArea notesField;

    AbstractRiskAssessmentFormDialog(String title,
                                     Runnable onSuccess,
                                     String messagePrefix,
                                     RiskAssessmentServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.service = service;
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract RiskAssessmentDto target();

    /**
     * Persists the DTO; exceptions are reported by {@link #onOk()}.
     */
    abstract void persist(RiskAssessmentDto dto);

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildAssessmentSection(), buildReviewSection());
        add(root);
    }

    private VerticalLayout buildAssessmentSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("risk.section.assessment"), VaadinIcon.WARNING);
        FormLayout form = StudioDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("risk.field.name"));
        nameField.setRequired(true);

        riskLevelCombo = new ComboBox<>(I18n.t("risk.field.riskLevel"));
        riskLevelCombo.setItems(IEnumRiskLevel.Types.values());
        riskLevelCombo.setRequired(true);
        riskLevelCombo.setItemLabelGenerator(level -> I18n.t("risk.level." + level.name()));

        categoryField = new TextField(I18n.t("risk.field.category"));
        categoryField.setRequired(true);

        statusCombo = new ComboBox<>(I18n.t("risk.field.status"));
        statusCombo.setItems(IEnumRiskAssessmentStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("risk.status." + status.name()));

        descriptionField = StudioDialogLayout.tall(new TextArea(I18n.t("risk.field.description")));

        form.add(nameField, riskLevelCombo);
        form.add(categoryField, statusCombo);
        form.add(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildReviewSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("risk.section.review"), VaadinIcon.CLIPBOARD_CHECK);
        FormLayout form = StudioDialogLayout.responsiveForm();

        assessmentDatePicker = new DatePicker(I18n.t("risk.field.assessmentDate"));
        MaskedDatePicker.applyMask(assessmentDatePicker);
        assessmentDatePicker.setRequired(true);

        reviewDatePicker = new DatePicker(I18n.t("risk.field.reviewDate"));
        MaskedDatePicker.applyMask(reviewDatePicker);
        DatePeriodBinder.bind(assessmentDatePicker, reviewDatePicker);

        responsibleField = new TextField(I18n.t("risk.field.responsible"));

        mitigationPlanField = StudioDialogLayout.tall(new TextArea(I18n.t("risk.field.mitigationPlan")));

        notesField = StudioDialogLayout.tall(new TextArea(I18n.t("risk.field.notes")));

        form.add(assessmentDatePicker, reviewDatePicker);
        form.add(responsibleField, 2);
        form.add(mitigationPlanField, 2);
        form.add(notesField, 2);
        section.add(form);
        return section;
    }

    /**
     * Fills the form from an existing assessment (update flow).
     */
    final void fillFrom(RiskAssessmentDto dto) {
        nameField.setValue(nvl(dto.getName()));
        riskLevelCombo.setValue(dto.getRiskLevel());
        categoryField.setValue(nvl(dto.getCategory()));
        statusCombo.setValue(dto.getStatus() != null ? dto.getStatus() : IEnumRiskAssessmentStatus.Types.OPEN);
        descriptionField.setValue(nvl(dto.getDescription()));
        assessmentDatePicker.setValue(dto.getAssessmentDate());
        reviewDatePicker.setValue(dto.getReviewDate());
        responsibleField.setValue(nvl(dto.getResponsible()));
        mitigationPlanField.setValue(nvl(dto.getMitigationPlan()));
        notesField.setValue(nvl(dto.getNotes()));
    }

    /**
     * Copies the form values into the DTO ({@code id} is left untouched).
     */
    private void applyTo(RiskAssessmentDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setRiskLevel(riskLevelCombo.getValue());
        dto.setCategory(categoryField.getValue().trim());
        dto.setStatus(statusCombo.getValue() != null
                ? statusCombo.getValue()
                : IEnumRiskAssessmentStatus.Types.OPEN);
        dto.setDescription(descriptionField.getValue());
        dto.setAssessmentDate(assessmentDatePicker.getValue());
        dto.setReviewDate(reviewDatePicker.getValue());
        dto.setResponsible(responsibleField.getValue());
        dto.setMitigationPlan(mitigationPlanField.getValue());
        dto.setNotes(notesField.getValue());
    }

    private boolean isValid() {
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
        if (reviewDatePicker.getValue() != null
                && reviewDatePicker.getValue().isBefore(assessmentDatePicker.getValue())) {
            append("Review date must not be before the assessment date");
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        try {
            RiskAssessmentDto dto = target();
            applyTo(dto);
            persist(dto);
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        }
    }
}
