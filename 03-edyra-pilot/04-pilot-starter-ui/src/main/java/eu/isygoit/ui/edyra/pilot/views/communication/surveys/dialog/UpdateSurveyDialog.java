package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.edyra.mock.mock.SurveyMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.SurveyView;

import java.util.ArrayList;

public class UpdateSurveyDialog extends BaseActionDialog {

    private final SurveyView parentView;
    private final SurveyMockService service;
    private final SurveyDto original;
    private final Runnable onSuccess;

    private TextField titleField;
    private TextArea descriptionField;
    private MultiSelectComboBox<String> profilesCombo;
    private DateTimePicker startDatePicker;
    private DateTimePicker endDatePicker;
    private ComboBox<String> statusCombo;

    public UpdateSurveyDialog(SurveyView parentView, SurveyMockService service, SurveyDto original, Runnable onSuccess) {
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

        descriptionField = new TextArea(I18n.t("survey.field.description"));

        profilesCombo = new MultiSelectComboBox<>(I18n.t("survey.field.targetProfiles"));
        profilesCombo.setItems(service.getAvailableProfiles());
        profilesCombo.setPlaceholder(I18n.t("survey.field.targetProfiles.placeholder"));
        profilesCombo.setWidthFull();

        startDatePicker = new DateTimePicker(I18n.t("survey.field.startDate"));
        startDatePicker.setRequiredIndicatorVisible(true);

        endDatePicker = new DateTimePicker(I18n.t("survey.field.endDate"));
        endDatePicker.setRequiredIndicatorVisible(true);

        statusCombo = new ComboBox<>(I18n.t("survey.field.status"));
        statusCombo.setItems(service.getAvailableStatuses());
        statusCombo.setRequired(true);

        form.add(titleField, descriptionField, profilesCombo, startDatePicker, endDatePicker, statusCombo);

        add(form);
    }

    private void prefillData() {
        titleField.setValue(original.getTitle());
        descriptionField.setValue(original.getDescription());
        profilesCombo.setValue(new ArrayList<>(original.getTargetProfiles()));
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        statusCombo.setValue(original.getStatus());
    }

    @Override
    protected boolean onOk() {
        if (titleField.getValue().isBlank()) {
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

        parentView.showLoading(true);
        try {
            original.setTitle(titleField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setTargetProfiles(new ArrayList<>(profilesCombo.getValue()));
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setStatus(statusCombo.getValue());

            service.save(original);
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