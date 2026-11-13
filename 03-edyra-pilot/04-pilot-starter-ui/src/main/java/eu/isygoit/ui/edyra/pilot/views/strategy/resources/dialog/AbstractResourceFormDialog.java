package eu.isygoit.ui.edyra.pilot.views.strategy.resources.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.resources.ResourcesView;

import java.math.BigDecimal;

/**
 * Shared form of the resource create/update dialogs: every editable
 * {@link ResourceDto} field is declared here once. {@code id} is never shown and
 * {@code code} is always read-only (assigned by the server). Subclasses only
 * decide how the DTO is persisted.
 *
 * <p>Vaadin 24 refuses {@code null} on String-based fields: every
 * {@code setValue(...)} on such a field goes through {@link #safe(String)}.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractResourceFormDialog extends AbstractEditionDialog {

    final ResourcesView parentView;
    final ResourceServiceApi service;
    private final String messagePrefix;

    TextField codeField;
    TextField nameField;
    TextArea descriptionField;
    ComboBox<IEnumResourceCategory.Types> categoryCombo;
    TextField subCategoryField;
    ComboBox<IEnumResourceStatus.Types> statusCombo;

    /* assignment */
    NumberField serviceIdField;
    NumberField classIdField;
    NumberField roomIdField;
    NumberField responsibleIdField;
    NumberField assignedToIdField;

    /* stock */
    NumberField quantityField;
    TextField unitField;

    /* lifecycle and finance */
    DatePicker acquisitionDatePicker;
    NumberField lifetimeYearsField;
    NumberField purchaseCostField;
    TextField currencyField;
    NumberField supplierIdField;
    TextField serialNumberField;

    TextArea notesField;

    AbstractResourceFormDialog(String title,
                               Runnable onSuccess,
                               String messagePrefix,
                               ResourcesView parentView,
                               ResourceServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    private static NumberField idField(String labelKey) {
        NumberField field = new NumberField(I18n.t(labelKey));
        field.setMin(0);
        field.setStep(1);
        return field;
    }

    /**
     * Vaadin 24 refuses {@code null} on String-based fields: normalise to "".
     */
    static String safe(String value) {
        return value != null ? value : "";
    }

    private static Long asLong(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.longValue();
    }

    private static Integer asInteger(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.intValue();
    }

    private static BigDecimal asBigDecimal(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : BigDecimal.valueOf(v);
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract ResourceDto target();

    /**
     * Persists the DTO.
     */
    abstract void persist(ResourceDto dto);

    /**
     * Whether the category can be changed (identity of an existing resource is immutable).
     */
    boolean categoryEditable() {
        return true;
    }

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildIdentificationSection(), buildAssignmentSection(), buildStockSection(),
                buildLifecycleSection(), buildNotesSection());
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("resource.dialog.details.section.identification"), VaadinIcon.BOOK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("resource.field.code"));
        codeField.setReadOnly(true);

        nameField = new TextField(I18n.t("resource.field.name"));
        nameField.setRequired(true);

        categoryCombo = new ComboBox<>(I18n.t("resource.field.category"));
        categoryCombo.setItems(IEnumResourceCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(!categoryEditable());
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("resource.category." + cat.name()));

        subCategoryField = new TextField(I18n.t("resource.field.subCategory"));

        statusCombo = new ComboBox<>(I18n.t("resource.field.status"));
        statusCombo.setItems(IEnumResourceStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(status -> I18n.t("resource.status." + status.name()));

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("resource.field.description")));

        form.add(nameField, codeField);
        form.add(categoryCombo, subCategoryField);
        form.add(statusCombo);
        form.add(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildAssignmentSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("resource.dialog.details.section.assignment"), VaadinIcon.OFFICE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        serviceIdField = idField("resource.field.service");
        classIdField = idField("resource.field.class");
        roomIdField = idField("resource.field.room");
        responsibleIdField = idField("resource.field.responsible");
        assignedToIdField = idField("resource.field.assignedTo");

        form.add(serviceIdField, classIdField);
        form.add(roomIdField, responsibleIdField);
        form.add(assignedToIdField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildStockSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("resource.dialog.details.section.stock"), VaadinIcon.PACKAGE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        quantityField = new NumberField(I18n.t("resource.field.quantity"));
        quantityField.setMin(0);
        quantityField.setStep(1);

        unitField = new TextField(I18n.t("resource.field.unit"));
        unitField.setPlaceholder(I18n.t("resource.field.unit.placeholder"));

        form.add(quantityField, unitField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildLifecycleSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("resource.dialog.details.section.lifecycle"), VaadinIcon.CALENDAR);
        FormLayout form = PilotDialogLayout.responsiveForm();

        acquisitionDatePicker = new DatePicker(I18n.t("resource.field.acquisitionDate"));
        MaskedDatePicker.applyMask(acquisitionDatePicker);

        lifetimeYearsField = new NumberField(I18n.t("resource.field.lifetimeYears"));
        lifetimeYearsField.setMin(1);
        lifetimeYearsField.setMax(30);
        lifetimeYearsField.setStep(1);

        purchaseCostField = new NumberField(I18n.t("resource.field.purchaseCost"));
        purchaseCostField.setMin(0.0);
        purchaseCostField.setStep(0.01);

        currencyField = new TextField(I18n.t("resource.field.currency"));
        currencyField.setMaxLength(3);
        // the currency is set once in the institution profile: shown here, not chosen per record
        currencyField.setReadOnly(true);
        currencyField.setValue(eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.currency().isoCode());

        supplierIdField = idField("resource.field.supplier");

        serialNumberField = new TextField(I18n.t("resource.field.serialNumber"));

        form.add(acquisitionDatePicker, lifetimeYearsField);
        form.add(purchaseCostField, currencyField);
        form.add(supplierIdField, serialNumberField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildNotesSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("resource.dialog.details.section.notes"), VaadinIcon.COMMENT);
        FormLayout form = PilotDialogLayout.responsiveForm();

        notesField = PilotDialogLayout.tall(new TextArea(I18n.t("resource.field.notes")));

        form.add(notesField, 2);
        section.add(form);
        return section;
    }

    /**
     * Fills every field from an existing resource.
     */
    final void fillFrom(ResourceDto dto) {
        codeField.setValue(safe(dto.getCode()));
        nameField.setValue(safe(dto.getName()));
        descriptionField.setValue(safe(dto.getDescription()));
        categoryCombo.setValue(dto.getCategory());
        subCategoryField.setValue(safe(dto.getSubCategory()));
        statusCombo.setValue(dto.getStatus());

        if (dto.getServiceId() != null) serviceIdField.setValue(dto.getServiceId().doubleValue());
        if (dto.getClassId() != null) classIdField.setValue(dto.getClassId().doubleValue());
        if (dto.getRoomId() != null) roomIdField.setValue(dto.getRoomId().doubleValue());
        if (dto.getResponsibleId() != null) responsibleIdField.setValue(dto.getResponsibleId().doubleValue());
        if (dto.getAssignedToId() != null) assignedToIdField.setValue(dto.getAssignedToId().doubleValue());

        if (dto.getQuantity() != null) quantityField.setValue(dto.getQuantity().doubleValue());
        unitField.setValue(safe(dto.getUnit()));

        acquisitionDatePicker.setValue(dto.getAcquisitionDate());
        if (dto.getLifetimeYears() != null) lifetimeYearsField.setValue(dto.getLifetimeYears().doubleValue());
        if (dto.getPurchaseCost() != null) purchaseCostField.setValue(dto.getPurchaseCost().doubleValue());
        currencyField.setValue(eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.currency().isoCode());
        if (dto.getSupplierId() != null) supplierIdField.setValue(dto.getSupplierId().doubleValue());
        serialNumberField.setValue(safe(dto.getSerialNumber()));

        notesField.setValue(safe(dto.getNotes()));
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(ResourceDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        if (categoryEditable()) {
            dto.setCategory(categoryCombo.getValue());
        }
        dto.setSubCategory(subCategoryField.getValue());
        dto.setStatus(statusCombo.getValue());

        dto.setServiceId(asLong(serviceIdField));
        dto.setClassId(asLong(classIdField));
        dto.setRoomId(asLong(roomIdField));
        dto.setResponsibleId(asLong(responsibleIdField));
        dto.setAssignedToId(asLong(assignedToIdField));

        dto.setQuantity(asInteger(quantityField));
        dto.setUnit(unitField.getValue());

        dto.setAcquisitionDate(acquisitionDatePicker.getValue());
        dto.setLifetimeYears(asInteger(lifetimeYearsField));
        dto.setPurchaseCost(asBigDecimal(purchaseCostField));
        dto.setCurrency(currencyField.getValue());
        dto.setSupplierId(asLong(supplierIdField));
        dto.setSerialNumber(serialNumberField.getValue());

        dto.setNotes(notesField.getValue());
    }

    private boolean isValid() {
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
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            ResourceDto dto = target();
            applyTo(dto);
            persist(dto);
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
