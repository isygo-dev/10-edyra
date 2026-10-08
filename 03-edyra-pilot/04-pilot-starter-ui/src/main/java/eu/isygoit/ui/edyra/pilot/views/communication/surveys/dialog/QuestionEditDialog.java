package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.binder.Validator;
import eu.isygoit.dto.data.QuestionDto;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumQuestionType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogTabs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

public class QuestionEditDialog extends Dialog {

    private final QuestionDto question;
    private final SurveyDto survey;
    private final Runnable onSave;

    private final Binder<QuestionDto> binder = new Binder<>();
    private TextField textField;
    private ComboBox<IEnumQuestionType.Types> typeCombo;
    private TextArea optionsArea;
    private Checkbox requiredCheckbox;

    public QuestionEditDialog(QuestionDto existing, SurveyDto survey, Runnable onSave) {
        this.survey = survey;
        this.onSave = onSave;

        if (existing == null) {
            this.question = QuestionDto.builder()
                    .id(System.currentTimeMillis())
                    .text("")
                    .type(IEnumQuestionType.Types.RATING)
                    .options(new ArrayList<>())
                    .required(true)
                    .build();
            setHeaderTitle(I18n.t("survey.question.edit.new"));
        } else {
            this.question = existing;
            setHeaderTitle(I18n.t("survey.question.edit.existing"));
        }

        setWidth("550px");
        setMaxWidth("90%");

        buildForm();
        bindFields();

        Button saveBtn = new Button(I18n.t("survey.question.edit.save"), e -> save());
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancelBtn = new Button(I18n.t("survey.question.edit.cancel"), e -> close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        getFooter().add(cancelBtn, saveBtn);
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        textField = new TextField(I18n.t("survey.question.text"));
        textField.setPlaceholder(I18n.t("survey.question.text.placeholder"));
        textField.setWidthFull();

        typeCombo = new ComboBox<>(I18n.t("survey.question.type"));
        typeCombo.setItems(IEnumQuestionType.Types.values());
        typeCombo.setItemLabelGenerator(type -> I18n.t("survey.question.type." + type.name()));
        typeCombo.addValueChangeListener(e -> updateOptionsVisibility());

        optionsArea = new TextArea(I18n.t("survey.question.options"));
        optionsArea.setPlaceholder(I18n.t("survey.question.options.placeholder"));
        optionsArea.setWidthFull();
        optionsArea.setVisible(false);

        requiredCheckbox = new Checkbox(I18n.t("survey.question.required"));

        form.add(textField, typeCombo, optionsArea, requiredCheckbox);
        var tabs = PilotDialogTabs.create();
        PilotDialogTabs.addContent(tabs, form, I18n.t("pilot.dialog.tab.general"));
        add(tabs);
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
                    if ("CHOICE".equals(typeCombo.getValue())) {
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
        optionsArea.setVisible("CHOICE".equals(typeCombo.getValue()));
    }

    private void save() {
        if (binder.writeBeanIfValid(question)) {
            // If new, add to survey
            if (!survey.getQuestions().contains(question)) {
                survey.getQuestions().add(question);
            }
            close();
            if (onSave != null) onSave.run();
        }
    }
}