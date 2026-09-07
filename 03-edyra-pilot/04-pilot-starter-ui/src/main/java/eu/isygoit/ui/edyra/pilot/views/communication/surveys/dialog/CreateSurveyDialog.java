package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SurveyService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.SurveyView;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class CreateSurveyDialog extends BaseActionDialog {

    private final SurveyView parentView;
    private final SurveyService service;
    private final Runnable onSuccess;

    private TextField titleField;
    private TextArea descriptionField;
    private MultiSelectComboBox<String> profilesCombo;
    private DateTimePicker startDatePicker;
    private DateTimePicker endDatePicker;
    private ComboBox<String> statusCombo;

    public CreateSurveyDialog(SurveyView parentView, SurveyService service, Runnable onSuccess) {
        super(I18n.t("survey.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;
        setOkButtonText(I18n.t("survey.dialog.create.button"));
        setWidth("650px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        titleField = new TextField(I18n.t("survey.field.title"));
        titleField.setRequired(true);
        titleField.setPlaceholder(I18n.t("survey.field.title.placeholder"));

        descriptionField = new TextArea(I18n.t("survey.field.description"));
        descriptionField.setPlaceholder(I18n.t("survey.field.description.placeholder"));

        profilesCombo = new MultiSelectComboBox<>(I18n.t("survey.field.targetProfiles"));
        profilesCombo.setItems(service.getAvailableProfiles());
        profilesCombo.setPlaceholder(I18n.t("survey.field.targetProfiles.placeholder"));
        profilesCombo.setWidthFull();

        startDatePicker = new DateTimePicker(I18n.t("survey.field.startDate"));
        startDatePicker.setRequiredIndicatorVisible(true);
        startDatePicker.setValue(LocalDateTime.now());

        endDatePicker = new DateTimePicker(I18n.t("survey.field.endDate"));
        endDatePicker.setRequiredIndicatorVisible(true);
        endDatePicker.setValue(LocalDateTime.now().plusDays(14));

        statusCombo = new ComboBox<>(I18n.t("survey.field.status"));
        statusCombo.setItems(service.getAvailableStatuses());
        statusCombo.setValue("DRAFT");
        statusCombo.setRequired(true);

        form.add(titleField, descriptionField, profilesCombo, startDatePicker, endDatePicker, statusCombo);

        add(form);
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
            SurveyDto newSurvey = SurveyDto.builder()
                    .title(titleField.getValue().trim())
                    .description(descriptionField.getValue())
                    .targetProfiles(new ArrayList<>(profilesCombo.getValue()))
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .status(statusCombo.getValue())
                    .questions(new ArrayList<>()) // will add later
                    .totalResponses(0)
                    .build();

            service.save(newSurvey);
            append(I18n.t("survey.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("survey.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}