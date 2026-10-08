package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.ProjectView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

public class UpdateProjectDialog extends PilotActionDialog {

    private final ProjectView parentView;
    private final ProjectServiceApi service;
    private final ProjectDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private TextArea descriptionField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private NumberField budgetField;
    private ComboBox<IEnumProjectStatus.Types> statusCombo;
    private TextField responsibleField;
    private ProjectMilestonesEditor milestonesEditor;

    public UpdateProjectDialog(ProjectView parentView,
                               ProjectServiceApi service,
                               ProjectDto original,
                               Runnable onSuccess) {
        super(I18n.t("project.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;
        setOkButtonText(I18n.t("project.dialog.update.button"));
        setWidth("650px");
        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("project.field.name"));
        nameField.setRequired(true);

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);

        descriptionField = new TextArea(I18n.t("project.field.description"));

        startDatePicker = new DatePicker(I18n.t("project.field.startDate"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("project.field.endDate"));
        endDatePicker.setRequired(true);

        budgetField = new NumberField(I18n.t("project.field.budget"));
        budgetField.setRequired(true);
        budgetField.setStep(1000);

        statusCombo = new ComboBox<>(I18n.t("project.field.status"));
        statusCombo.setItems(IEnumProjectStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("project.status." + s.name()));
        statusCombo.setRequired(true);

        responsibleField = new TextField(I18n.t("project.field.responsible"));

        milestonesEditor = new ProjectMilestonesEditor(original.getMilestones());

        form.add(nameField, codeField, descriptionField, startDatePicker, endDatePicker,
                budgetField, statusCombo, responsibleField);

        add(form, milestonesEditor);
    }

    private void prefillData() {
        nameField.setValue(original.getName() != null ? original.getName() : "");
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        descriptionField.setValue(original.getDescription() != null ? original.getDescription() : "");
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        budgetField.setValue(original.getBudget());
        statusCombo.setValue(original.getStatus());         // ← enum, direct
        responsibleField.setValue(original.getResponsible() != null ? original.getResponsible() : "");
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("project.error.name.required"));
            return false;
        }
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            append(I18n.t("project.error.dates.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("project.error.endDate.after.start"));
            return false;
        }
        if (budgetField.getValue() == null || budgetField.getValue() <= 0) {
            append(I18n.t("project.error.budget.positive"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("project.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setBudget(budgetField.getValue());
            original.setStatus(statusCombo.getValue());      // ← enum
            original.setResponsible(responsibleField.getValue() != null
                    ? responsibleField.getValue().trim() : null);
            original.setMilestones(milestonesEditor.getMilestones());
            original.updateProgressFromMilestones();

            var response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("project.dialog.update.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("project.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("project.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}