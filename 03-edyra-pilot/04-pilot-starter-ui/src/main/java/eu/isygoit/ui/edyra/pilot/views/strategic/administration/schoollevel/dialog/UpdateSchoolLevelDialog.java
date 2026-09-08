package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolLevelService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolLevelsPanel;

public class UpdateSchoolLevelDialog extends BaseActionDialog {
    private final SchoolLevelsPanel parentView;
    private final SchoolLevelService service;
    private final SchoolLevelDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private ComboBox<String> cycleCombo;
    private TextField orderField;
    private Checkbox activeCheckbox;

    public UpdateSchoolLevelDialog(SchoolLevelsPanel parentView, SchoolLevelService service,
                                   SchoolLevelDto original, Runnable onSuccess) {
        super(I18n.t("level.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("level.dialog.update.button"));
        setWidth("500px");
        buildForm();
        prefill();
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
        form.add(nameField, codeField, cycleCombo, orderField, activeCheckbox);
        add(form);
    }

    private void prefill() {
        nameField.setValue(original.getName());
        codeField.setValue(original.getCode());
        cycleCombo.setValue(String.valueOf(original.getCycle()));
        orderField.setValue(String.valueOf(original.getOrderIndex()));
        activeCheckbox.setValue(original.getActive());
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank() || codeField.getValue().isBlank() ||
                cycleCombo.getValue() == null || orderField.getValue().isBlank()) {
            append(I18n.t("level.error.fields.required"));
            return false;
        }
        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setCode(codeField.getValue().trim());
            original.setCycle(IEnumSchoolCycle.Types.valueOf(cycleCombo.getValue()));
            original.setOrderIndex(Integer.parseInt(orderField.getValue().trim()));
            original.setActive(activeCheckbox.getValue());
            service.save(original);
            append(I18n.t("level.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("level.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}