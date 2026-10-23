package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.ProjectView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.util.List;

/**
 * Shared form of the project create/update dialogs: every editable
 * {@link ProjectDto} field is declared here once. {@code id} is never shown,
 * {@code code} is always read-only and {@code progress} is computed from the
 * milestones (shown in the details dialog only). Subclasses only decide how the
 * DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm(List)} at the end of their constructor.
 */
abstract class AbstractProjectFormDialog extends PilotActionDialog {

    final ProjectView parentView;
    final ProjectServiceApi service;
    private final String messagePrefix;

    TextField codeField;
    TextField nameField;
    TextArea descriptionField;
    DatePicker startDatePicker;
    DatePicker endDatePicker;
    NumberField budgetField;
    ComboBox<IEnumProjectStatus.Types> statusCombo;
    TextField responsibleField;
    private ProjectMilestonesEditor milestonesEditor;

    AbstractProjectFormDialog(String title,
                              Runnable onSuccess,
                              String messagePrefix,
                              ProjectView parentView,
                              ProjectServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract ProjectDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(ProjectDto dto);

    final void buildForm(List<MilestoneDto> milestones) {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        milestonesEditor = new ProjectMilestonesEditor(milestones);

        VerticalLayout milestonesSection = PilotDialogLayout.section(
                I18n.t("project.dialog.details.section.milestones"), VaadinIcon.FLAG_CHECKERED);
        milestonesSection.add(milestonesEditor);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildGeneralSection(), buildPlanningSection(), milestonesSection);
        add(root);
    }

    private VerticalLayout buildGeneralSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("project.dialog.details.section.general"), VaadinIcon.FOLDER);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("project.field.name"));
        nameField.setRequired(true);
        nameField.setRequiredIndicatorVisible(true);
        nameField.setPlaceholder(I18n.t("project.field.name.placeholder"));
        nameField.setWidthFull();

        codeField = new TextField(I18n.t("project.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("project.field.status"));
        statusCombo.setItems(IEnumProjectStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("project.status." + s.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        responsibleField = new TextField(I18n.t("project.field.responsible"));
        responsibleField.setPlaceholder(I18n.t("project.field.responsible.placeholder"));
        responsibleField.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("project.field.description")));
        descriptionField.setPlaceholder(I18n.t("project.field.description.placeholder"));

        form.add(nameField, codeField, statusCombo, responsibleField, descriptionField);
        form.setColspan(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildPlanningSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("project.dialog.section.planning"), VaadinIcon.CALENDAR);
        FormLayout form = PilotDialogLayout.responsiveForm();

        startDatePicker = new DatePicker(I18n.t("project.field.startDate"));
        MaskedDatePicker.applyMask(startDatePicker);
        startDatePicker.setRequired(true);
        startDatePicker.setRequiredIndicatorVisible(true);
        startDatePicker.setWidthFull();

        endDatePicker = new DatePicker(I18n.t("project.field.endDate"));
        MaskedDatePicker.applyMask(endDatePicker);
        endDatePicker.setRequired(true);
        endDatePicker.setRequiredIndicatorVisible(true);
        endDatePicker.setWidthFull();

        DatePeriodBinder.bind(startDatePicker, endDatePicker);

        budgetField = new NumberField(I18n.t("project.field.budget"));
        budgetField.setRequired(true);
        budgetField.setRequiredIndicatorVisible(true);
        budgetField.setStep(1000);
        budgetField.setWidthFull();

        form.add(startDatePicker, endDatePicker, budgetField);
        section.add(form);
        return section;
    }

    /**
     * Fills the form from an existing project.
     */
    final void fillFrom(ProjectDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        startDatePicker.setValue(dto.getStartDate());
        endDatePicker.setValue(dto.getEndDate());
        budgetField.setValue(dto.getBudget());
        statusCombo.setValue(dto.getStatus());
        responsibleField.setValue(dto.getResponsible() != null ? dto.getResponsible() : "");
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(ProjectDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        dto.setStartDate(startDatePicker.getValue());
        dto.setEndDate(endDatePicker.getValue());
        dto.setBudget(budgetField.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setResponsible(responsibleField.getValue() != null
                ? responsibleField.getValue().trim() : null);
        dto.setMilestones(milestonesEditor.getMilestones());
        dto.updateProgressFromMilestones();
    }

    private boolean isValid() {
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
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            ProjectDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
