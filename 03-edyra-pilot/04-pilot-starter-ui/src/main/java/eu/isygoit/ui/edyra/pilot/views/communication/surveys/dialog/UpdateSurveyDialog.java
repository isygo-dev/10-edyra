package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.SurveyView;

import java.util.ArrayList;
import java.util.List;

public class UpdateSurveyDialog extends PilotActionDialog {

    private static final List<String> PROFILE_OPTIONS = List.of("FAMILY", "TEACHER", "STAFF");

    private final SurveyView parentView;
    private final SurveyServiceApi service;
    private final SurveyDto original;
    private final Runnable onSuccess;

    private TextField titleField;
    private TextField codeField;
    private TextArea descriptionField;
    private MultiSelectComboBox<String> profilesCombo;
    private DateTimePicker startDatePicker;
    private DateTimePicker endDatePicker;
    private ComboBox<IEnumSurveyStatus.Types> statusCombo;

    public UpdateSurveyDialog(SurveyView parentView,
                              SurveyServiceApi service,
                              SurveyDto original,
                              Runnable onSuccess) {
        super(I18n.t("survey.dialog.update.title", original.getTitle()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("survey.dialog.update.button"));
        setWidth("650px");
        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        titleField = new TextField(I18n.t("survey.field.title"));
        titleField.setRequired(true);

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);

        descriptionField = new TextArea(I18n.t("survey.field.description"));

        profilesCombo = new MultiSelectComboBox<>(I18n.t("survey.field.targetProfiles"));
        profilesCombo.setItems(PROFILE_OPTIONS);
        profilesCombo.setPlaceholder(I18n.t("survey.field.targetProfiles.placeholder"));
        profilesCombo.setWidthFull();

        startDatePicker = new DateTimePicker(I18n.t("survey.field.startDate"));
        startDatePicker.setRequiredIndicatorVisible(true);

        endDatePicker = new DateTimePicker(I18n.t("survey.field.endDate"));
        endDatePicker.setRequiredIndicatorVisible(true);

        statusCombo = new ComboBox<>(I18n.t("survey.field.status"));
        statusCombo.setItems(IEnumSurveyStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("survey.status." + s.name()));
        statusCombo.setRequired(true);

        Button manageQuestionsButton = new Button(
                I18n.t("survey.dialog.create.manageQuestions"),
                event -> new ManageQuestionsDialog(original, () -> { }).open());
        manageQuestionsButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        form.add(titleField, codeField, descriptionField, profilesCombo, startDatePicker,
                endDatePicker, statusCombo, manageQuestionsButton);
        add(form);
    }

    private void prefillData() {
        titleField.setValue(original.getTitle());
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        descriptionField.setValue(original.getDescription());
        if (original.getTargetProfiles() != null) {
            profilesCombo.setValue(new ArrayList<>(original.getTargetProfiles()));
        }
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        statusCombo.setValue(original.getStatus());
    }

    @Override
    protected boolean onOk() {
        if (titleField.getValue() == null || titleField.getValue().isBlank()) {
            append(I18n.t("survey.error.title.required"));
            return false;
        }
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            append(I18n.t("survey.error.dates.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("survey.error.endDate.after.start"));
            return false;
        }
        if (profilesCombo.getValue() == null || profilesCombo.getValue().isEmpty()) {
            append(I18n.t("survey.error.targetProfiles.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("survey.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setTitle(titleField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setTargetProfiles(new ArrayList<>(profilesCombo.getValue()));
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setStatus(statusCombo.getValue());

            service.update(original.getId(), original);
            append(I18n.t("survey.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("survey.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}