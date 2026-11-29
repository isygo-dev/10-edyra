package eu.isygoit.ui.edyra.studio.views.communication.surveys.dialog;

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
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyQuestionDto;
import eu.isygoit.enums.IEnumQuestionType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Create / edit form of one {@link SurveyQuestionDto}. {@code id} is never shown.
 *
 * <p><b>New questions carry no id.</b> The {@link SurveyQuestionDto} is added to
 * {@link SurveyDto#getSurveyQuestions()} with a {@code null} id; the backend
 * generates the real one when the survey is persisted (JPA cascade). A
 * fabricated client-side id would make the backend treat the row as an
 * existing one to update — which fails because the row does not exist yet.
 *
 * <p><b>Existing questions are edited in place.</b> The dialog receives the
 * same reference that already lives in {@link SurveyDto#getSurveyQuestions()}, so
 * the binder's {@code writeBean(...)} updates it in the parent DTO directly.
 * No re-insertion is needed.
 *
 * <p>The question is applied to the survey in memory; the caller decides when
 * the survey itself is persisted.
 */
public class QuestionEditDialog extends AbstractEditionDialog {

    private final SurveyQuestionDto question;
    private final SurveyDto survey;
    private final boolean isNew;

    private final Binder<SurveyQuestionDto> binder = new Binder<>();
    private TextField textField;
    private ComboBox<IEnumQuestionType.Types> typeCombo;
    private TextArea optionsArea;
    private Checkbox requiredCheckbox;

    public QuestionEditDialog(SurveyQuestionDto existing, SurveyDto survey, Runnable onSave) {
        super(I18n.t(existing == null ? "survey.surveyQuestion.edit.new" : "survey.surveyQuestion.edit.existing"), onSave);
        this.survey = survey;
        this.isNew = existing == null;

        if (isNew) {
            // No fabricated id — the backend assigns it during the survey save.
            this.question = SurveyQuestionDto.builder()
                    .text("")
                    .type(IEnumQuestionType.Types.RATING)
                    .options(new ArrayList<>())
                    .required(true)
                    .build();
        } else {
            this.question = existing;
        }

        setOkButtonText(I18n.t("survey.surveyQuestion.edit.save"));
        setCancelButtonText(I18n.t("survey.surveyQuestion.edit.cancel"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        buildForm();
        bindFields();
    }

    private void buildForm() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("studio.dialog.tab.general"), VaadinIcon.QUESTION_CIRCLE);
        FormLayout form = StudioDialogLayout.responsiveForm();

        textField = new TextField(I18n.t("survey.surveyQuestion.text"));
        textField.setPlaceholder(I18n.t("survey.surveyQuestion.text.placeholder"));
        textField.setRequiredIndicatorVisible(true);
        textField.setWidthFull();

        typeCombo = new ComboBox<>(I18n.t("survey.surveyQuestion.type"));
        typeCombo.setItems(IEnumQuestionType.Types.values());
        typeCombo.setItemLabelGenerator(type -> I18n.t("survey.surveyQuestion.type." + type.name()));
        typeCombo.setRequiredIndicatorVisible(true);
        typeCombo.setWidthFull();
        typeCombo.addValueChangeListener(e -> updateOptionsVisibility());

        requiredCheckbox = new Checkbox(I18n.t("survey.surveyQuestion.required"));

        optionsArea = StudioDialogLayout.tall(new TextArea(I18n.t("survey.surveyQuestion.options")));
        optionsArea.setPlaceholder(I18n.t("survey.surveyQuestion.options.placeholder"));
        optionsArea.setVisible(false);

        form.add(textField, typeCombo, requiredCheckbox, optionsArea);
        form.setColspan(textField, 2);
        form.setColspan(optionsArea, 2);
        section.add(form);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(section);
        add(root);
    }

    private boolean isChoice() {
        return typeCombo.getValue() == IEnumQuestionType.Types.CHOICE;
    }

    private void bindFields() {
        binder.forField(textField)
                .asRequired(I18n.t("survey.surveyQuestion.error.text.required"))
                .bind(SurveyQuestionDto::getText, SurveyQuestionDto::setText);

        binder.forField(typeCombo)
                .asRequired(I18n.t("survey.surveyQuestion.error.type.required"))
                .bind(SurveyQuestionDto::getType, SurveyQuestionDto::setType);

        binder.forField(optionsArea)
                .withValidator((Validator<String>) (value, context) -> {
                    if (isChoice()) {
                        if (value == null || value.trim().isEmpty()) {
                            return ValidationResult.error(I18n.t("survey.surveyQuestion.error.options.required"));
                        }
                        String[] lines = value.split("\n");
                        if (lines.length < 2) {
                            return ValidationResult.error(I18n.t("survey.surveyQuestion.error.options.min"));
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
                .bind(SurveyQuestionDto::isRequired, SurveyQuestionDto::setRequired);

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

        // New question → add the (id-less) object to the parent DTO; the backend
        // inserts it when the survey is saved.
        // Existing question → already in the list (same reference); the binder
        // has just mutated it in place, nothing to add.
        if (isNew) {
            survey.getSurveyQuestions().add(question);
        }

        append(I18n.t("survey.surveyQuestion.edit.added"));
        return true;
    }
}