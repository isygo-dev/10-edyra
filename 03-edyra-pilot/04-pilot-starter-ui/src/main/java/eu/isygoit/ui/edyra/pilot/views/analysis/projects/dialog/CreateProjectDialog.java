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

import java.time.LocalDate;

public class CreateProjectDialog extends PilotActionDialog {

    private final ProjectView parentView;
    private final ProjectServiceApi service;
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

    public CreateProjectDialog(ProjectView parentView,
                               ProjectServiceApi service,
                               Runnable onSuccess) {
        super(I18n.t("project.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;
        setOkButtonText(I18n.t("project.dialog.create.button"));
        setWidth("650px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("project.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("project.field.name.placeholder"));

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);

        descriptionField = new TextArea(I18n.t("project.field.description"));
        descriptionField.setPlaceholder(I18n.t("project.field.description.placeholder"));

        startDatePicker = new DatePicker(I18n.t("project.field.startDate"));
        startDatePicker.setRequired(true);
        startDatePicker.setValue(LocalDate.now());

        endDatePicker = new DatePicker(I18n.t("project.field.endDate"));
        endDatePicker.setRequired(true);
        endDatePicker.setValue(LocalDate.now().plusMonths(6));

        budgetField = new NumberField(I18n.t("project.field.budget"));
        budgetField.setRequired(true);
        budgetField.setValue(10000.0);
        budgetField.setStep(1000);

        statusCombo = new ComboBox<>(I18n.t("project.field.status"));
        // Enum-typed combo — no String conversion needed
        statusCombo.setItems(IEnumProjectStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("project.status." + s.name()));
        statusCombo.setValue(IEnumProjectStatus.Types.PLANNED);
        statusCombo.setRequired(true);

        responsibleField = new TextField(I18n.t("project.field.responsible"));
        responsibleField.setPlaceholder(I18n.t("project.field.responsible.placeholder"));

        milestonesEditor = new ProjectMilestonesEditor(java.util.List.of());

        form.add(nameField, codeField, descriptionField, startDatePicker, endDatePicker,
                budgetField, statusCombo, responsibleField);

        add(form, milestonesEditor);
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
            ProjectDto newProject = ProjectDto.builder()
                    .name(nameField.getValue().trim())
                    .description(descriptionField.getValue())
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .budget(budgetField.getValue())
                    .status(statusCombo.getValue())        // ← enum
                    .responsible(responsibleField.getValue() != null
                            ? responsibleField.getValue().trim() : null)
                    .progress(0)
                    .milestones(milestonesEditor.getMilestones())
                    .build();
            newProject.updateProgressFromMilestones();

            var response = service.create(newProject);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("project.dialog.create.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("project.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("project.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}