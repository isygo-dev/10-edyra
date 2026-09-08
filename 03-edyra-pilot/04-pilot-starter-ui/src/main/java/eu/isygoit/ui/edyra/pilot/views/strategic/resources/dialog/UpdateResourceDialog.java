package eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ResourceService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.ResourcesView;

public class UpdateResourceDialog extends BaseActionDialog {

    private final ResourcesView parentView;
    private final ResourceService service;
    private final ResourceDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private TextArea descriptionField;
    private ComboBox<IEnumResourceCategory.Types> categoryCombo;
    private TextField subCategoryField;
    private ComboBox<IEnumResourceStatus.Types> statusCombo;
    private DatePicker acquisitionDatePicker;
    private NumberField lifetimeYearsField;
    private NumberField purchaseCostField;
    private TextField supplierField;
    private TextField serialNumberField;
    private TextField locationField;
    private TextField responsibleField;
    private TextField assignedToField;
    private TextArea notesField;

    public UpdateResourceDialog(ResourcesView parentView, ResourceService service,
                                ResourceDto original, Runnable onSuccess) {
        super(I18n.t("resource.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("resource.dialog.update.button"));
        setWidth("700px");
        buildForm();
        prefill();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        codeField = new TextField(I18n.t("resource.field.code"));
        codeField.setRequired(true);

        nameField = new TextField(I18n.t("resource.field.name"));
        nameField.setRequired(true);

        descriptionField = new TextArea(I18n.t("resource.field.description"));
        descriptionField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("resource.field.category"));
        categoryCombo.setItems(IEnumResourceCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("resource.category." + cat.name()));

        subCategoryField = new TextField(I18n.t("resource.field.subCategory"));

        statusCombo = new ComboBox<>(I18n.t("resource.field.status"));
        statusCombo.setItems(IEnumResourceStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(status -> I18n.t("resource.status." + status.name()));

        acquisitionDatePicker = new DatePicker(I18n.t("resource.field.acquisitionDate"));

        lifetimeYearsField = new NumberField(I18n.t("resource.field.lifetimeYears"));
        lifetimeYearsField.setMin(1);
        lifetimeYearsField.setMax(30);
        lifetimeYearsField.setStep(1);

        purchaseCostField = new NumberField(I18n.t("resource.field.purchaseCost"));
        purchaseCostField.setPrefixComponent(new com.vaadin.flow.component.html.Span("€"));
        purchaseCostField.setMin(0.0);
        purchaseCostField.setStep(0.01);

        supplierField = new TextField(I18n.t("resource.field.supplier"));
        serialNumberField = new TextField(I18n.t("resource.field.serialNumber"));
        locationField = new TextField(I18n.t("resource.field.location"));
        responsibleField = new TextField(I18n.t("resource.field.responsible"));
        assignedToField = new TextField(I18n.t("resource.field.assignedTo"));
        notesField = new TextArea(I18n.t("resource.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, nameField);
        form.add(descriptionField, 2);
        form.add(categoryCombo, subCategoryField);
        form.add(statusCombo, acquisitionDatePicker);
        form.add(lifetimeYearsField, purchaseCostField);
        form.add(supplierField, serialNumberField);
        form.add(locationField, responsibleField);
        form.add(assignedToField, 2);
        form.add(notesField, 2);

        add(form);
    }

    private void prefill() {
        codeField.setValue(original.getCode());
        nameField.setValue(original.getName());
        descriptionField.setValue(original.getDescription());
        categoryCombo.setValue(original.getCategory());
        subCategoryField.setValue(original.getSubCategory());
        statusCombo.setValue(original.getStatus());
        acquisitionDatePicker.setValue(original.getAcquisitionDate());
        if (original.getLifetimeYears() != null) {
            lifetimeYearsField.setValue(Double.valueOf(original.getLifetimeYears()));
        }
        purchaseCostField.setValue(original.getPurchaseCost());
        supplierField.setValue(original.getSupplier());
        serialNumberField.setValue(original.getSerialNumber());
        locationField.setValue(original.getLocation());
        responsibleField.setValue(original.getResponsible());
        assignedToField.setValue(original.getAssignedTo());
        notesField.setValue(original.getNotes());
    }

    @Override
    protected boolean onOk() {
        if (codeField.getValue().isBlank()) {
            append(I18n.t("resource.error.code.required"));
            return false;
        }
        if (nameField.getValue().isBlank()) {
            append(I18n.t("resource.error.name.required"));
            return false;
        }
        if (categoryCombo.getValue() == null) {
            append(I18n.t("resource.error.category.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("resource.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setCode(codeField.getValue().trim());
            original.setName(nameField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setCategory(categoryCombo.getValue());
            original.setSubCategory(subCategoryField.getValue());
            original.setStatus(statusCombo.getValue());
            original.setAcquisitionDate(acquisitionDatePicker.getValue());
            original.setLifetimeYears(lifetimeYearsField.getValue() != null ? lifetimeYearsField.getValue().intValue() : null);
            original.setPurchaseCost(purchaseCostField.getValue());
            original.setSupplier(supplierField.getValue());
            original.setSerialNumber(serialNumberField.getValue());
            original.setLocation(locationField.getValue());
            original.setResponsible(responsibleField.getValue());
            original.setAssignedTo(assignedToField.getValue());
            original.setNotes(notesField.getValue());
            service.save(original);
            append(I18n.t("resource.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("resource.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}