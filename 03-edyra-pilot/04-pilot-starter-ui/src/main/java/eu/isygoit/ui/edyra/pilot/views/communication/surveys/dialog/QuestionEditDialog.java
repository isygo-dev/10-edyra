package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.binder.Validator;
import eu.isygoit.dto.data.QuestionDto;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumQuestionType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Create / edit form of one {@link QuestionDto}. {@code id} is never shown
 * ({@code id} of a new question is generated as before), {@code survey} is the
 * link to the parent survey and is not editable. The question is applied to the
 * survey in memory; the caller decides when the survey itself is persisted.
 */
public class QuestionEditDialog extends PilotActionDialog {

    private final QuestionDto question;
    private final SurveyDto survey;

    private final Binder<QuestionDto> binder = new Binder<>();
    private TextField textField;
    private ComboBox<IEnumQuestionType.Types> typeCombo;
    private TextArea optionsArea;
    private Checkbox requiredCheckbox;

    public QuestionEditDialog(QuestionDto existing, SurveyDto survey, Runnable onSave) {
        super(I18n.t(existing == null ? "survey.question.edit.new" : "survey.question.edit.existing"), onSave);
        this.survey = survey;

        if (existing == null) {
            this.question = QuestionDto.builder()
                    .id(System.currentTimeMillis())
                    .text("")
                    .type(IEnumQuestionType.Types.RATING)
                    .options(new ArrayList<>())
                    .required(true)
                    .build();
        } else {
            this.question = existing;
        }

        setOkButtonText(I18n.t("survey.question.edit.save"));
        setCancelButtonText(I18n.t("survey.question.edit.cancel"));
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_S);

        buildForm();
        bindFields();
    }

    private void buildForm() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("pilot.dialog.tab.general"), VaadinIcon.QUESTION_CIRCLE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        textField = new TextField(I18n.t("survey.question.text"));
        textField.setPlaceholder(I18n.t("survey.question.text.placeholder"));
        textField.setRequiredIndicatorVisible(true);
        textField.setWidthFull();

        typeCombo = new ComboBox<>(I18n.t("survey.question.type"));
        typeCombo.setItems(IEnumQuestionType.Types.values());
        typeCombo.setItemLabelGenerator(type -> I18n.t("survey.question.type." + type.name()));
        typeCombo.setRequiredIndicatorVisible(true);
        typeCombo.setWidthFull();
        typeCombo.addValueChangeListener(e -> updateOptionsVisibility());

        requiredCheckbox = new Checkbox(I18n.t("survey.question.required"));

        optionsArea = PilotDialogLayout.tall(new TextArea(I18n.t("survey.question.options")));
        optionsArea.setPlaceholder(I18n.t("survey.question.options.placeholder"));
        optionsArea.setVisible(false);

        form.add(textField, typeCombo, requiredCheckbox, optionsArea);
        form.setColspan(textField, 2);
        form.setColspan(optionsArea, 2);
        section.add(form);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(section);
        add(root);
    }

    private boolean isChoice() {
        return typeCombo.getValue() == IEnumQuestionType.Types.CHOICE;
    }

    private void bindFields() {
        binder.forField(textField)
                .asRequired(I18n.t("survey.question.error.text.required"))
                .bind(QuestionDto::getText, QuestionDto::setText);

        binder.forField(typeCombo)
                .asRequired(I18n.t("survey.question.error.type.required"))
                .bind(QuestionDto::getType, QuestionDto::setType);

        binder.forField(optionsArea)
                .withValidator((Validator<String>) (value, context) -> {
                    if (isChoice()) {
                        if (value == null || value.trim().isEmpty()) {
                            return ValidationResult.error(I18n.t("survey.question.error.options.required"));
                        }
                        String[] lines = value.split("\n");
                        if (lines.length < 2) {
                            return ValidationResult.error(I18n.t("survey.question.error.options.min"));
                        }
                    }
                    return ValidationResult.ok();
                })
                .bind(q -> {
                    if (q.getOptions() != null) {
                        return String.join("\n", q.getOptions());
                    }
                    return "";
                }, (q, val) -> {
                    if (val != null) {
                        q.setOptions(Arrays.stream(val.split("\n"))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .collect(Collectors.toList()));
                    } else {
                        q.setOptions(new ArrayList<>());
                    }
                });

        binder.forField(requiredCheckbox)
                .bind(QuestionDto::isRequired, QuestionDto::setRequired);

        // Initial data
        binder.readBean(question);
        updateOptionsVisibility();
    }

    private void updateOptionsVisibility() {
        optionsArea.setVisible(isChoice());
    }

    @Override
    protected boolean onOk() {
        try {
            binder.writeBean(question);
        } catch (ValidationException e) {
            e.getFieldValidationErrors().forEach(status -> status.getMessage().ifPresent(this::append));
            return false;
        }
        // If new, add to survey
        if (!survey.getQuestions().contains(question)) {
            survey.getQuestions().add(question);
        }
        append(I18n.t("survey.question.edit.saved"));
        return true;
    }
}
