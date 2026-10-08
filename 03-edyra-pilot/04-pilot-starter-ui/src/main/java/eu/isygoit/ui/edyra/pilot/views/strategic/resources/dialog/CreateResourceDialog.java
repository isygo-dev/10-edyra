package eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.ResourcesView;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateResourceDialog extends PilotActionDialog {

    private final ResourcesView parentView;
    private final ResourceServiceApi service;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private TextArea descriptionField;
    private ComboBox<IEnumResourceCategory.Types> categoryCombo;
    private TextField subCategoryField;
    private ComboBox<IEnumResourceStatus.Types> statusCombo;

    // Rattachement
    private NumberField serviceIdField;
    private NumberField classIdField;
    private NumberField roomIdField;
    private NumberField responsibleIdField;
    private NumberField assignedToIdField;

    // Stock
    private NumberField quantityField;
    private TextField unitField;

    // Financier / cycle de vie
    private DatePicker acquisitionDatePicker;
    private NumberField lifetimeYearsField;
    private NumberField purchaseCostField;
    private TextField currencyField;
    private NumberField supplierIdField;
    private TextField serialNumberField;

    private TextArea notesField;

    public CreateResourceDialog(ResourcesView parentView, ResourceServiceApi service, Runnable onSuccess) {
        super(I18n.t("resource.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("resource.dialog.create.button"));
        setWidth("760px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        codeField = new TextField(I18n.t("resource.field.code"));
        codeField.setRequired(true);
        codeField.setPlaceholder(I18n.t("resource.field.code.placeholder"));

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
        statusCombo.setValue(IEnumResourceStatus.Types.AVAILABLE);
        statusCombo.setItemLabelGenerator(status -> I18n.t("resource.status." + status.name()));

        serviceIdField = new NumberField(I18n.t("resource.field.service"));
        serviceIdField.setMin(0);
        serviceIdField.setStep(1);

        classIdField = new NumberField(I18n.t("resource.field.class"));
        classIdField.setMin(0);
        classIdField.setStep(1);

        roomIdField = new NumberField(I18n.t("resource.field.room"));
        roomIdField.setMin(0);
        roomIdField.setStep(1);

        responsibleIdField = new NumberField(I18n.t("resource.field.responsible"));
        responsibleIdField.setMin(0);
        responsibleIdField.setStep(1);

        assignedToIdField = new NumberField(I18n.t("resource.field.assignedTo"));
        assignedToIdField.setMin(0);
        assignedToIdField.setStep(1);

        quantityField = new NumberField(I18n.t("resource.field.quantity"));
        quantityField.setMin(0);
        quantityField.setStep(1);

        unitField = new TextField(I18n.t("resource.field.unit"));
        unitField.setPlaceholder(I18n.t("resource.field.unit.placeholder"));

        acquisitionDatePicker = new DatePicker(I18n.t("resource.field.acquisitionDate"));
        acquisitionDatePicker.setValue(LocalDate.now());

        lifetimeYearsField = new NumberField(I18n.t("resource.field.lifetimeYears"));
        lifetimeYearsField.setMin(1);
        lifetimeYearsField.setMax(30);
        lifetimeYearsField.setStep(1);

        purchaseCostField = new NumberField(I18n.t("resource.field.purchaseCost"));
        purchaseCostField.setMin(0.0);
        purchaseCostField.setStep(0.01);

        currencyField = new TextField(I18n.t("resource.field.currency"));
        currencyField.setValue("EUR");
        currencyField.setMaxLength(3);

        supplierIdField = new NumberField(I18n.t("resource.field.supplier"));
        supplierIdField.setMin(0);
        supplierIdField.setStep(1);

        serialNumberField = new TextField(I18n.t("resource.field.serialNumber"));

        notesField = new TextArea(I18n.t("resource.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, nameField);
        form.add(descriptionField, 2);
        form.add(categoryCombo, subCategoryField);
        form.add(statusCombo, acquisitionDatePicker);
        form.add(serviceIdField, classIdField);
        form.add(roomIdField, responsibleIdField);
        form.add(assignedToIdField, supplierIdField);
        form.add(quantityField, unitField);
        form.add(lifetimeYearsField, purchaseCostField);
        form.add(currencyField, serialNumberField);
        form.add(notesField, 2);

        add(form);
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
            ResourceDto newResource = ResourceDto.builder()
                    .code(codeField.getValue().trim())
                    .name(nameField.getValue().trim())
                    .description(descriptionField.getValue())
                    .category(categoryCombo.getValue())
                    .subCategory(subCategoryField.getValue())
                    .status(statusCombo.getValue())
                    .serviceId(asLong(serviceIdField))
                    .classId(asLong(classIdField))
                    .roomId(asLong(roomIdField))
                    .responsibleId(asLong(responsibleIdField))
                    .assignedToId(asLong(assignedToIdField))
                    .quantity(asInteger(quantityField))
                    .unit(unitField.getValue())
                    .acquisitionDate(acquisitionDatePicker.getValue())
                    .lifetimeYears(asInteger(lifetimeYearsField))
                    .purchaseCost(asBigDecimal(purchaseCostField))
                    .currency(currencyField.getValue())
                    .supplierId(asLong(supplierIdField))
                    .serialNumber(serialNumberField.getValue())
                    .notes(notesField.getValue())
                    .build();
            service.create(newResource);
            append(I18n.t("resource.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("resource.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    // ── Conversions NumberField → type cible ───────────────────────

    private Long asLong(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.longValue();
    }

    private Integer asInteger(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.intValue();
    }

    private BigDecimal asBigDecimal(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : BigDecimal.valueOf(v);
    }
}