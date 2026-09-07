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
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class QuestionEditDialog extends Dialog {

    private final SurveyDto.QuestionDto question;
    private final SurveyDto survey;
    private final Runnable onSave;

    private TextField textField;
    private ComboBox<String> typeCombo;
    private TextArea optionsArea; // for CHOICE type
    private Checkbox requiredCheckbox;

    public QuestionEditDialog(SurveyDto.QuestionDto existing, SurveyDto survey, Runnable onSave) {
        this.survey = survey;
        this.onSave = onSave;

        if (existing == null) {
            this.question = SurveyDto.QuestionDto.builder()
                    .id(System.currentTimeMillis()) // temporary ID
                    .text("")
                    .type("RATING")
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
        prefillData();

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
        textField.setRequired(true);
        textField.setPlaceholder(I18n.t("survey.question.text.placeholder"));

        typeCombo = new ComboBox<>(I18n.t("survey.question.type"));
        typeCombo.setItems("RATING", "TEXT", "CHOICE");
        typeCombo.setRequired(true);
        typeCombo.addValueChangeListener(e -> updateOptionsVisibility());

        optionsArea = new TextArea(I18n.t("survey.question.options"));
        optionsArea.setPlaceholder(I18n.t("survey.question.options.placeholder"));
        optionsArea.setWidthFull();
        optionsArea.setVisible(false);

        requiredCheckbox = new Checkbox(I18n.t("survey.question.required"));
        requiredCheckbox.setValue(true);

        form.add(textField, typeCombo, optionsArea, requiredCheckbox);
        add(form);
    }

    private void prefillData() {
        textField.setValue(question.getText());
        typeCombo.setValue(question.getType());
        if (question.getOptions() != null && !question.getOptions().isEmpty()) {
            optionsArea.setValue(String.join("\n", question.getOptions()));
            optionsArea.setVisible("CHOICE".equals(question.getType()));
        }
        requiredCheckbox.setValue(question.isRequired());
    }

    private void updateOptionsVisibility() {
        optionsArea.setVisible("CHOICE".equals(typeCombo.getValue()));
    }

    private void save() {
        if (textField.getValue().isBlank()) {
            // Simple validation – you can use a Binder for more robust validation
            textField.setInvalid(true);
            textField.setErrorMessage(I18n.t("survey.question.error.text.required"));
            return;
        }
        textField.setInvalid(false);

        question.setText(textField.getValue().trim());
        question.setType(typeCombo.getValue());

        if ("CHOICE".equals(question.getType())) {
            String raw = optionsArea.getValue();
            List<String> opts = raw == null ? new ArrayList<>() :
                    Arrays.stream(raw.split("\n"))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .collect(Collectors.toList());
            question.setOptions(opts);
        } else {
            question.setOptions(new ArrayList<>());
        }
        question.setRequired(requiredCheckbox.getValue());

        // If new question, add to survey
        if (!survey.getQuestions().contains(question)) {
            survey.getQuestions().add(question);
        }

        close();
        if (onSave != null) onSave.run();
    }
}