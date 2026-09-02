package eu.isygoit.ui.edyra.pilot.views.strategy.administration.scoollevel.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolLevelService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.SchoolLevelsPanel;

public class CreateSchoolLevelDialog extends BaseActionDialog {

    private final SchoolLevelsPanel parentView;
    private final SchoolLevelService service;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private ComboBox<String> cycleCombo;
    private TextField orderField;
    private Checkbox activeCheckbox;

    public CreateSchoolLevelDialog(SchoolLevelsPanel parentView, SchoolLevelService service, Runnable onSuccess) {
        super(I18n.t("level.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("level.dialog.create.button"));
        setWidth("500px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("level.field.name"));
        nameField.setRequired(true);

        codeField = new TextField(I18n.t("level.field.code"));
        codeField.setRequired(true);

        cycleCombo = new ComboBox<>(I18n.t("level.field.cycle"));
        cycleCombo.setItems("Collège", "Lycée");
        cycleCombo.setRequired(true);

        orderField = new TextField(I18n.t("level.field.order"));
        orderField.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("level.field.active"));
        activeCheckbox.setValue(true);

        form.add(nameField, codeField, cycleCombo, orderField, activeCheckbox);
        add(form);
    }

    @Override
    protected boolean onOk() {
        // Validation and save
        // Similar to CreateSchoolYearDialog...
        parentView.showLoading(true);
        try {
            SchoolLevelDto newLevel = SchoolLevelDto.builder()
                    .name(nameField.getValue().trim())
                    .code(codeField.getValue().trim())
                    .cycle(cycleCombo.getValue())
                    .orderIndex(Integer.valueOf(orderField.getValue()))
                    .active(activeCheckbox.getValue())
                    .build();
            service.save(newLevel);
            append(I18n.t("level.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("level.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}