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

/**
 * Édition d'une ressource.
 *
 * <p>Note Vaadin 24 : {@code AbstractSinglePropertyField} refuse les valeurs
 * {@code null} sur les champs texte. Tous les {@code setValue(...)} sur un
 * champ String passent par {@link #safe(String)}.</p>
 */
public class UpdateResourceDialog extends PilotActionDialog {

    private final ResourcesView parentView;
    private final ResourceServiceApi service;
    private final ResourceDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private TextArea descriptionField;
    private ComboBox<IEnumResourceCategory.Types> categoryCombo;
    private TextField subCategoryField;
    private ComboBox<IEnumResourceStatus.Types> statusCombo;

    private NumberField serviceIdField;
    private NumberField classIdField;
    private NumberField roomIdField;
    private NumberField responsibleIdField;
    private NumberField assignedToIdField;

    private NumberField quantityField;
    private TextField unitField;

    private DatePicker acquisitionDatePicker;
    private NumberField lifetimeYearsField;
    private NumberField purchaseCostField;
    private TextField currencyField;
    private NumberField supplierIdField;
    private TextField serialNumberField;

    private TextArea notesField;

    public UpdateResourceDialog(ResourcesView parentView, ResourceServiceApi service,
                                ResourceDto original, Runnable onSuccess) {
        super(I18n.t("resource.dialog.update.title", safe(original.getName())), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("resource.dialog.update.button"));
        setWidth("760px");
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
        codeField.setReadOnly(true); // identity immutable (aligné avec ResourceServiceApi.update)

        nameField = new TextField(I18n.t("resource.field.name"));
        nameField.setRequired(true);

        descriptionField = new TextArea(I18n.t("resource.field.description"));
        descriptionField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("resource.field.category"));
        categoryCombo.setItems(IEnumResourceCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(true); // identity immutable côté mock
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("resource.category." + cat.name()));

        subCategoryField = new TextField(I18n.t("resource.field.subCategory"));

        statusCombo = new ComboBox<>(I18n.t("resource.field.status"));
        statusCombo.setItems(IEnumResourceStatus.Types.values());
        statusCombo.setRequired(true);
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

        acquisitionDatePicker = new DatePicker(I18n.t("resource.field.acquisitionDate"));

        lifetimeYearsField = new NumberField(I18n.t("resource.field.lifetimeYears"));
        lifetimeYearsField.setMin(1);
        lifetimeYearsField.setMax(30);
        lifetimeYearsField.setStep(1);

        purchaseCostField = new NumberField(I18n.t("resource.field.purchaseCost"));
        purchaseCostField.setMin(0.0);
        purchaseCostField.setStep(0.01);

        currencyField = new TextField(I18n.t("resource.field.currency"));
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

    private void prefill() {
        codeField.setValue(safe(original.getCode()));
        nameField.setValue(safe(original.getName()));
        descriptionField.setValue(safe(original.getDescription()));
        categoryCombo.setValue(original.getCategory());
        subCategoryField.setValue(safe(original.getSubCategory()));
        statusCombo.setValue(original.getStatus());

        if (original.getServiceId() != null)     serviceIdField.setValue(original.getServiceId().doubleValue());
        if (original.getClassId() != null)       classIdField.setValue(original.getClassId().doubleValue());
        if (original.getRoomId() != null)        roomIdField.setValue(original.getRoomId().doubleValue());
        if (original.getResponsibleId() != null) responsibleIdField.setValue(original.getResponsibleId().doubleValue());
        if (original.getAssignedToId() != null)  assignedToIdField.setValue(original.getAssignedToId().doubleValue());

        if (original.getQuantity() != null) quantityField.setValue(original.getQuantity().doubleValue());
        unitField.setValue(safe(original.getUnit()));

        acquisitionDatePicker.setValue(original.getAcquisitionDate());
        if (original.getLifetimeYears() != null) lifetimeYearsField.setValue(original.getLifetimeYears().doubleValue());
        if (original.getPurchaseCost() != null)  purchaseCostField.setValue(original.getPurchaseCost().doubleValue());
        currencyField.setValue(safe(original.getCurrency()));
        if (original.getSupplierId() != null)    supplierIdField.setValue(original.getSupplierId().doubleValue());
        serialNumberField.setValue(safe(original.getSerialNumber()));

        notesField.setValue(safe(original.getNotes()));
    }

    /** Vaadin 24 refuses {@code null} on String-based fields — normalise to "". */
    private static String safe(String value) {
        return value != null ? value : "";
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("resource.error.name.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("resource.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setSubCategory(subCategoryField.getValue());
            original.setStatus(statusCombo.getValue());

            original.setServiceId(asLong(serviceIdField));
            original.setClassId(asLong(classIdField));
            original.setRoomId(asLong(roomIdField));
            original.setResponsibleId(asLong(responsibleIdField));
            original.setAssignedToId(asLong(assignedToIdField));

            original.setQuantity(asInteger(quantityField));
            original.setUnit(unitField.getValue());

            original.setAcquisitionDate(acquisitionDatePicker.getValue());
            original.setLifetimeYears(asInteger(lifetimeYearsField));
            original.setPurchaseCost(asBigDecimal(purchaseCostField));
            original.setCurrency(currencyField.getValue());
            original.setSupplierId(asLong(supplierIdField));
            original.setSerialNumber(serialNumberField.getValue());

            original.setNotes(notesField.getValue());

            service.update(original.getId(), original);
            append(I18n.t("resource.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("resource.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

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