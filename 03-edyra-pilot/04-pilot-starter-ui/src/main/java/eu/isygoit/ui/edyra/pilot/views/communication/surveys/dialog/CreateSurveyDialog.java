package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationResult;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.SurveyView;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CreateSurveyDialog extends PilotActionDialog {

    private static final List<String> PROFILE_OPTIONS = List.of("FAMILY", "TEACHER", "STAFF");

    private final SurveyView parentView;
    private final SurveyServiceApi service;
    private final Runnable onSuccess;
    private final SurveyDto surveyDto;

    private TextField titleField;
    private TextField codeField;
    private TextArea descriptionField;
    private MultiSelectComboBox<String> profilesCombo;
    private DateTimePicker startDatePicker;
    private DateTimePicker endDatePicker;
    private ComboBox<IEnumSurveyStatus.Types> statusCombo;

    private Binder<SurveyDto> binder;

    public CreateSurveyDialog(SurveyView parentView, SurveyServiceApi service, Runnable onSuccess) {
        super(I18n.t("survey.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;
        this.surveyDto = SurveyDto.builder()
                .title("")
                .description("")
                .targetProfiles(new ArrayList<>())
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusDays(14))
                .status(IEnumSurveyStatus.Types.DRAFT)
                .questions(new ArrayList<>())
                .totalResponses(0)
                .build();

        setOkButtonText(I18n.t("survey.dialog.create.button"));
        setWidth("750px");
        buildForm();
        bindFields();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        titleField = new TextField(I18n.t("survey.field.title"));
        titleField.setPlaceholder(I18n.t("survey.field.title.placeholder"));
        titleField.setWidthFull();

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);

        descriptionField = new TextArea(I18n.t("survey.field.description"));
        descriptionField.setPlaceholder(I18n.t("survey.field.description.placeholder"));
        descriptionField.setHeight("80px");

        profilesCombo = new MultiSelectComboBox<>(I18n.t("survey.field.targetProfiles"));
        profilesCombo.setItems(PROFILE_OPTIONS);
        profilesCombo.setPlaceholder(I18n.t("survey.field.targetProfiles.placeholder"));
        profilesCombo.setWidthFull();

        startDatePicker = new DateTimePicker(I18n.t("survey.field.startDate"));
        endDatePicker = new DateTimePicker(I18n.t("survey.field.endDate"));

        statusCombo = new ComboBox<>(I18n.t("survey.field.status"));
        statusCombo.setItems(IEnumSurveyStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("survey.status." + s.name()));

        Button manageQuestionsBtn = new Button(I18n.t("survey.dialog.create.manageQuestions"),
                e -> openManageQuestions());
        manageQuestionsBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);

        HorizontalLayout bottomRow = new HorizontalLayout(manageQuestionsBtn);
        bottomRow.setWidthFull();
        bottomRow.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        form.add(titleField, codeField, descriptionField, profilesCombo, startDatePicker, endDatePicker, statusCombo, bottomRow);
        add(form);
    }

    private void bindFields() {
        binder = new Binder<>();

        binder.forField(titleField)
                .asRequired(I18n.t("survey.error.title.required"))
                .bind(SurveyDto::getTitle, SurveyDto::setTitle);

        binder.forField(descriptionField)
                .bind(SurveyDto::getDescription, SurveyDto::setDescription);

        binder.forField(profilesCombo)
                .asRequired(I18n.t("survey.error.targetProfiles.required"))
                .withConverter(
                        (Set<String> set) -> set != null ? new ArrayList<>(set) : new ArrayList<>(),
                        (List<String> list) -> list != null ? new HashSet<>(list) : new HashSet<>()
                )
                .bind(SurveyDto::getTargetProfiles, SurveyDto::setTargetProfiles);

        binder.forField(startDatePicker)
                .asRequired(I18n.t("survey.error.dates.required"))
                .bind(SurveyDto::getStartDate, SurveyDto::setStartDate);

        binder.forField(endDatePicker)
                .asRequired(I18n.t("survey.error.dates.required"))
                .withValidator((date, ctx) -> {
                    if (date != null && startDatePicker.getValue() != null
                            && date.isBefore(startDatePicker.getValue())) {
                        return ValidationResult.error(I18n.t("survey.error.endDate.after.start"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SurveyDto::getEndDate, SurveyDto::setEndDate);

        binder.forField(statusCombo)
                .asRequired(I18n.t("survey.error.status.required"))
                .bind(SurveyDto::getStatus, SurveyDto::setStatus);

        binder.readBean(surveyDto);
    }

    private void openManageQuestions() {
        if (binder != null) {
            binder.writeBeanIfValid(surveyDto);
        }
        // In-memory only — the survey is persisted by onOk() at the end
        new ManageQuestionsDialog(surveyDto, () -> { /* no-op */ }).open();
    }

    @Override
    protected boolean onOk() {
        if (binder == null) {
            append(I18n.t("survey.error.invalid"));
            return false;
        }
        if (!binder.writeBeanIfValid(surveyDto)) {
            append(I18n.t("survey.error.invalid"));
            return false;
        }

        parentView.showLoading(true);
        try {
            service.create(surveyDto);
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