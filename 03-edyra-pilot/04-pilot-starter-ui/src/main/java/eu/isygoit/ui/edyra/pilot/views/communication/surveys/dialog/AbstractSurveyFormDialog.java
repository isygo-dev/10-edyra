package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.SurveyView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Shared form of the survey create/update dialogs: every editable
 * {@link SurveyDto} field is declared here once. {@code id} is never shown,
 * {@code code} is always read-only, {@code totalResponses} and {@code results}
 * are server-managed (details dialog only). Questions are edited through
 * {@link ManageQuestionsDialog}. Subclasses only decide how the DTO is
 * persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractSurveyFormDialog extends PilotActionDialog {

    private static final List<String> PROFILE_OPTIONS = List.of("FAMILY", "TEACHER", "STAFF");

    final SurveyView parentView;
    final SurveyServiceApi service;
    private final String messagePrefix;

    TextField titleField;
    TextField codeField;
    TextArea descriptionField;
    MultiSelectComboBox<String> profilesCombo;
    DateTimePicker startDatePicker;
    DateTimePicker endDatePicker;
    ComboBox<IEnumSurveyStatus.Types> statusCombo;

    AbstractSurveyFormDialog(String title,
                             Runnable onSuccess,
                             String messagePrefix,
                             SurveyView parentView,
                             SurveyServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    /**
     * The DTO that receives the form values on save (and whose questions are managed).
     */
    abstract SurveyDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(SurveyDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildGeneralSection(), buildQuestionsSection());
        add(root);
    }

    private VerticalLayout buildGeneralSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("survey.dialog.details.section.general"), VaadinIcon.CLIPBOARD_TEXT);
        FormLayout form = PilotDialogLayout.responsiveForm();

        titleField = new TextField(I18n.t("survey.field.title"));
        titleField.setRequired(true);
        titleField.setRequiredIndicatorVisible(true);
        titleField.setPlaceholder(I18n.t("survey.field.title.placeholder"));
        titleField.setWidthFull();

        codeField = new TextField(I18n.t("survey.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("survey.field.status"));
        statusCombo.setItems(IEnumSurveyStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("survey.status." + s.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        startDatePicker = new DateTimePicker(I18n.t("survey.field.startDate"));
        startDatePicker.setRequiredIndicatorVisible(true);

        endDatePicker = new DateTimePicker(I18n.t("survey.field.endDate"));
        endDatePicker.setRequiredIndicatorVisible(true);

        profilesCombo = new MultiSelectComboBox<>(I18n.t("survey.field.targetProfiles"));
        profilesCombo.setItems(PROFILE_OPTIONS);
        profilesCombo.setPlaceholder(I18n.t("survey.field.targetProfiles.placeholder"));
        profilesCombo.setRequiredIndicatorVisible(true);
        profilesCombo.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("survey.field.description")));
        descriptionField.setPlaceholder(I18n.t("survey.field.description.placeholder"));

        form.add(titleField, codeField, statusCombo, startDatePicker, endDatePicker,
                profilesCombo, descriptionField);
        form.setColspan(titleField, 2);
        form.setColspan(profilesCombo, 2);
        form.setColspan(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildQuestionsSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("pilot.dialog.tab.questions"), VaadinIcon.QUESTION_CIRCLE);

        Button manageQuestionsBtn = new Button(I18n.t("survey.dialog.create.manageQuestions"),
                VaadinIcon.LIST_OL.create(),
                e -> new ManageQuestionsDialog(target(), () -> { /* in memory, persisted on OK */ }).open());
        manageQuestionsBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        section.add(manageQuestionsBtn);
        return section;
    }

    /**
     * Fills the form from an existing survey.
     */
    final void fillFrom(SurveyDto dto) {
        titleField.setValue(dto.getTitle() != null ? dto.getTitle() : "");
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        profilesCombo.setValue(dto.getTargetProfiles() != null
                ? new HashSet<>(dto.getTargetProfiles()) : new HashSet<>());
        startDatePicker.setValue(dto.getStartDate());
        endDatePicker.setValue(dto.getEndDate());
        statusCombo.setValue(dto.getStatus());
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(SurveyDto dto) {
        dto.setTitle(titleField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        dto.setTargetProfiles(new ArrayList<>(profilesCombo.getValue()));
        dto.setStartDate(startDatePicker.getValue());
        dto.setEndDate(endDatePicker.getValue());
        dto.setStatus(statusCombo.getValue());
    }

    private boolean isValid() {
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
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            SurveyDto dto = target();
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
