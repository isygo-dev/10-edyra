package eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.RegulationService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.RegulationsPanel;

public class CreateRegulationDialog extends BaseActionDialog {
    private final RegulationsPanel parentView;
    private final RegulationService service;
    private final Runnable onSuccess;

    private ComboBox<String> categoryCombo;
    private TextField keyField;
    private TextField valueField;
    private TextField descriptionField;
    private Checkbox activeCheckbox;

    public CreateRegulationDialog(RegulationsPanel parentView, RegulationService service, Runnable onSuccess) {
        super(I18n.t("regulation.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("regulation.dialog.create.button"));
        setWidth("550px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        categoryCombo = new ComboBox<>(I18n.t("regulation.field.category"));
        categoryCombo.setItems("GRADING", "ATTENDANCE", "DISCIPLINE");
        categoryCombo.setRequired(true);

        keyField = new TextField(I18n.t("regulation.field.key"));
        keyField.setRequired(true);

        valueField = new TextField(I18n.t("regulation.field.value"));
        valueField.setRequired(true);

        descriptionField = new TextField(I18n.t("regulation.field.description"));

        activeCheckbox = new Checkbox(I18n.t("regulation.field.active"));
        activeCheckbox.setValue(true);

        form.add(categoryCombo, keyField, valueField, descriptionField, activeCheckbox);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (categoryCombo.getValue() == null || keyField.getValue().isBlank() || valueField.getValue().isBlank()) {
            append(I18n.t("regulation.error.fields.required"));
            return false;
        }
        parentView.showLoading(true);
        try {
            RegulationDto newReg = RegulationDto.builder()
                    .category(categoryCombo.getValue())
                    .key(keyField.getValue().trim())
                    .value(valueField.getValue().trim())
                    .description(descriptionField.getValue())
                    .active(activeCheckbox.getValue())
                    .build();
            service.save(newReg);
            append(I18n.t("regulation.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("regulation.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}