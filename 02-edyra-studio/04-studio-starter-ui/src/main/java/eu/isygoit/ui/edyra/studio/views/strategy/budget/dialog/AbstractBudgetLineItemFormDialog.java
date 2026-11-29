package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.enums.IEnumLineType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared form of the budget line create/update dialogs: every editable
 * {@link BudgetLineItemDto} field is declared here once. {@code id} is never
 * shown, {@code code} is always read-only (assigned by the server) and the
 * parent {@code budget} reference is read-only. Subclasses only decide how the
 * DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractBudgetLineItemFormDialog
        extends AbstractBudgetFileFormDialog<BudgetLineItemDto, BudgetLineLinkedFileDto> {

    private static final String CURRENCY_PLACEHOLDER = "EUR";

    final BudgetLineFacadeServiceApi lineService;

    TextField budgetField;
    TextField nameField;
    ComboBox<IEnumLineType.Types> typeCombo;
    ComboBox<IEnumBudgetLineCategory.Types> categoryCombo;
    NumberField positionField;
    NumberField plannedAmountField;
    NumberField actualAmountField;
    TextField currencyField;
    DatePicker dueDatePicker;
    DatePicker incurredDatePicker;
    DatePicker paymentDatePicker;
    NumberField assignedToIdField;
    NumberField resourceIdField;
    TextArea notesField;

    AbstractBudgetLineItemFormDialog(String title,
                                     Runnable onSuccess,
                                     String messagePrefix,
                                     boolean creating,
                                     BudgetLineFacadeServiceApi lineService) {
        super(title, onSuccess, messagePrefix, creating);
        this.lineService = lineService;
    }

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<BudgetLineLinkedFileDto> customizeFiles(
            AdditionalFilesManager<BudgetLineLinkedFileDto> manager) {
        return manager;
    }

    @Override
    final ResponseEntity<List<BudgetLineLinkedFileDto>> upload(Long id, MultipartFile file) {
        return lineService.uploadAdditionalFile(id, file);
    }

    @Override
    final ResponseEntity<Boolean> updateCategory(Long id, Long fileId, String category) {
        return lineService.updateAdditionalFileCategory(id, fileId, category);
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        additionalFilesManager = customizeFiles(stagedFiles()).build();

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildIdentificationSection(), buildFinancialSection(), buildLifecycleSection(),
                buildAssignmentSection(), buildNotesSection(), filesSection("budget.line.field.additional.files"));
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("budget.line.dialog.details.section.identification"), VaadinIcon.TAG);
        FormLayout form = StudioDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("budget.line.field.name"));
        nameField.setRequired(true);


        budgetField = new TextField(I18n.t("budget.field.budget"));
        budgetField.setReadOnly(true);

        typeCombo = new ComboBox<>(I18n.t("budget.line.field.type"));
        typeCombo.setItems(IEnumLineType.Types.values());
        typeCombo.setRequired(true);
        typeCombo.setItemLabelGenerator(t -> I18n.t("budget.line.type." + t.name()));

        categoryCombo = new ComboBox<>(I18n.t("budget.line.field.category"));
        categoryCombo.setItems(IEnumBudgetLineCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setItemLabelGenerator(c -> I18n.t("budget.lineCategory." + c.name()));

        positionField = idField("budget.line.field.position");

        form.add(nameField, typeCombo);
        form.add(categoryCombo, positionField);
        form.add(budgetField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildFinancialSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("budget.line.dialog.details.section.financial"), VaadinIcon.WALLET);
        FormLayout form = StudioDialogLayout.responsiveForm();

        plannedAmountField = amountField("budget.line.field.planned");
        actualAmountField = amountField("budget.line.field.actual");

        currencyField = new TextField(I18n.t("budget.line.field.currency"));
        currencyField.setMaxLength(3);
        currencyField.setPlaceholder(CURRENCY_PLACEHOLDER);
        // the currency is set once in the institution profile: shown here, not chosen per record
        currencyField.setReadOnly(true);
        currencyField.setValue(eu.isygoit.ui.edyra.studio.views.common.StudioMoney.currency().isoCode());

        form.add(plannedAmountField, actualAmountField);
        form.add(currencyField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildLifecycleSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("budget.line.dialog.details.section.lifecycle"), VaadinIcon.CALENDAR);
        FormLayout form = StudioDialogLayout.responsiveForm();

        dueDatePicker = new DatePicker(I18n.t("budget.line.field.dueDate"));
        MaskedDatePicker.applyMask(dueDatePicker);
        incurredDatePicker = new DatePicker(I18n.t("budget.line.field.incurredDate"));
        MaskedDatePicker.applyMask(incurredDatePicker);
        paymentDatePicker = new DatePicker(I18n.t("budget.line.field.paymentDate"));
        MaskedDatePicker.applyMask(paymentDatePicker);

        form.add(dueDatePicker, incurredDatePicker);
        form.add(paymentDatePicker);
        section.add(form);
        return section;
    }

    private VerticalLayout buildAssignmentSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("budget.line.dialog.details.section.assignment"), VaadinIcon.USER);
        FormLayout form = StudioDialogLayout.responsiveForm();

        assignedToIdField = idField("budget.line.field.assignedTo");
        resourceIdField = idField("budget.line.field.resource");

        form.add(assignedToIdField, resourceIdField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildNotesSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("budget.line.dialog.details.section.notes"), VaadinIcon.COMMENT);
        FormLayout form = StudioDialogLayout.responsiveForm();

        notesField = StudioDialogLayout.tall(new TextArea(I18n.t("budget.line.field.notes")));

        form.add(notesField, 2);
        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills every field from an existing budget line.
     */
    final void fillFrom(BudgetLineItemDto dto) {
        budgetField.setValue(safe(dto.getBudget()));
        nameField.setValue(safe(dto.getName()));
        typeCombo.setValue(dto.getType());
        categoryCombo.setValue(dto.getCategory());
        setNumber(positionField, dto.getPosition());

        setNumber(plannedAmountField, dto.getPlannedAmount());
        setNumber(actualAmountField, dto.getActualAmount());
        currencyField.setValue(eu.isygoit.ui.edyra.studio.views.common.StudioMoney.currency().isoCode());

        dueDatePicker.setValue(dto.getDueDate());
        incurredDatePicker.setValue(dto.getIncurredDate());
        paymentDatePicker.setValue(dto.getPaymentDate());

        setNumber(assignedToIdField, dto.getAssignedToId());
        setNumber(resourceIdField, dto.getResourceId());

        notesField.setValue(safe(dto.getNotes()));

        additionalFilesManager.setFiles(dto.getAdditionalFiles() != null
                ? new ArrayList<>(dto.getAdditionalFiles())
                : new ArrayList<>());
    }

    @Override
    final void applyTo(BudgetLineItemDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setType(typeCombo.getValue());
        dto.setCategory(categoryCombo.getValue());
        dto.setPosition(asInteger(positionField));
        dto.setPlannedAmount(asBigDecimal(plannedAmountField));
        dto.setActualAmount(asBigDecimal(actualAmountField));
        dto.setCurrency(currencyField.getValue());
        dto.setDueDate(dueDatePicker.getValue());
        dto.setIncurredDate(incurredDatePicker.getValue());
        dto.setPaymentDate(paymentDatePicker.getValue());
        dto.setAssignedToId(asLong(assignedToIdField));
        dto.setResourceId(asLong(resourceIdField));
        dto.setNotes(notesField.getValue());
    }

    @Override
    final boolean isValid() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("budget.line.error.name.required"));
            return false;
        }
        if (typeCombo.getValue() == null) {
            append(I18n.t("budget.line.error.type.required"));
            return false;
        }
        if (categoryCombo.getValue() == null) {
            append(I18n.t("budget.line.error.category.required"));
            return false;
        }
        return true;
    }
}
