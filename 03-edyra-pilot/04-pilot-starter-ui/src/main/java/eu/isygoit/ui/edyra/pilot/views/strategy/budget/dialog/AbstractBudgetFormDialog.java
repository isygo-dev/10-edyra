package eu.isygoit.ui.edyra.pilot.views.strategy.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.budget.BudgetView;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Shared form of the budget create/update dialogs: every editable
 * {@link BudgetDto} field is declared here once, in three tabs (general,
 * financial, files). {@code id} is never shown and {@code code} is always
 * read-only (assigned by the server). {@code variance}, {@code executionRate},
 * the submission / approval workflow fields, {@code projectName},
 * {@code lineItems} and {@code allocations} are server-managed and only shown
 * in the details dialog. Subclasses only decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractBudgetFormDialog extends AbstractBudgetFileFormDialog<BudgetDto, BudgetLinkedFileDto> {

    final BudgetView parentView;
    final BudgetFacadeServiceApi service;

    TextField nameField;
    TextField projectField;
    TextArea descriptionField;
    ComboBox<IEnumBudgetCategory.Types> categoryCombo;
    ComboBox<IEnumBudgetStatus.Types> statusCombo;
    NumberField yearField;
    TextField currencyField;
    DatePicker startDatePicker;
    DatePicker endDatePicker;
    NumberField plannedAmountField;
    NumberField actualAmountField;
    NumberField departmentIdField;
    NumberField responsibleIdField;
    TextField accountCodeField;
    TextArea notesField;

    AbstractBudgetFormDialog(String title,
                             Runnable onSuccess,
                             String messagePrefix,
                             boolean creating,
                             BudgetView parentView,
                             BudgetFacadeServiceApi service) {
        super(title, onSuccess, messagePrefix, creating);
        this.parentView = parentView;
        this.service = service;
    }

    /**
     * Whether category and year can be changed (identity of an existing budget is immutable).
     */
    boolean identityEditable() {
        return true;
    }

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<BudgetLinkedFileDto> customizeFiles(AdditionalFilesManager<BudgetLinkedFileDto> manager) {
        return manager;
    }

    @Override
    final ResponseEntity<List<BudgetLinkedFileDto>> upload(Long id, MultipartFile file) {
        return service.uploadAdditionalFile(id, file);
    }

    @Override
    final ResponseEntity<Boolean> updateCategory(Long id, Long fileId, String category) {
        return service.updateAdditionalFileCategory(id, fileId, category);
    }

    @Override
    final void loading(boolean show) {
        parentView.showLoading(show);
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        additionalFilesManager = customizeFiles(stagedFiles()).build();

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("pilot.dialog.tab.general")), buildGeneralTab());
        tabs.add(new Tab(I18n.t("budget.tab.financial")), buildFinancialTab());
        tabs.add(new Tab(I18n.t("budget.field.additional.files")), filesSection("budget.field.additional.files"));

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(tabs);
        add(root);
    }

    private Component buildGeneralTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("pilot.dialog.tab.general"), VaadinIcon.BOOK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("budget.field.name"));
        nameField.setRequired(true);


        categoryCombo = new ComboBox<>(I18n.t("budget.field.category"));
        categoryCombo.setItems(IEnumBudgetCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(!identityEditable());
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("budget.category." + cat.name()));

        statusCombo = new ComboBox<>(I18n.t("budget.field.status"));
        statusCombo.setItems(IEnumBudgetStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(s -> I18n.t("budget.status." + s.name()));

        yearField = new NumberField(I18n.t("budget.field.year"));
        yearField.setRequired(true);
        yearField.setReadOnly(!identityEditable());
        yearField.setMin(2000);
        yearField.setMax(2100);
        yearField.setStep(1);

        projectField = new TextField(I18n.t("budget.field.project"));

        departmentIdField = idField("budget.field.department");
        responsibleIdField = idField("budget.field.responsible");

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("budget.field.description")));
        notesField = PilotDialogLayout.tall(new TextArea(I18n.t("budget.field.notes")));

        form.add(nameField);
        form.add(categoryCombo, statusCombo);
        form.add(yearField, projectField);
        form.add(departmentIdField, responsibleIdField);
        form.add(descriptionField, 2);
        form.add(notesField, 2);
        section.add(form);
        return section;
    }

    private Component buildFinancialTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("budget.tab.financial"), VaadinIcon.WALLET);
        FormLayout form = PilotDialogLayout.responsiveForm();

        currencyField = new TextField(I18n.t("budget.field.currency"));
        currencyField.setMaxLength(3);
        // the currency is set once in the institution profile: shown here, not chosen per record
        currencyField.setReadOnly(true);
        currencyField.setValue(eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.currency().isoCode());

        accountCodeField = new TextField(I18n.t("budget.field.accountCode"));

        plannedAmountField = amountField("budget.field.planned");
        actualAmountField = amountField("budget.field.actual");

        startDatePicker = new DatePicker(I18n.t("budget.field.startDate"));
        MaskedDatePicker.applyMask(startDatePicker);
        endDatePicker = new DatePicker(I18n.t("budget.field.endDate"));
        MaskedDatePicker.applyMask(endDatePicker);
        DatePeriodBinder.bind(startDatePicker, endDatePicker);

        form.add(currencyField, accountCodeField);
        form.add(plannedAmountField, actualAmountField);
        form.add(startDatePicker, endDatePicker);
        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills every field from an existing budget.
     */
    final void fillFrom(BudgetDto dto) {
        nameField.setValue(safe(dto.getName()));
        projectField.setValue(safe(dto.getProject()));
        descriptionField.setValue(safe(dto.getDescription()));
        categoryCombo.setValue(dto.getCategory());
        statusCombo.setValue(dto.getStatus());
        setNumber(yearField, dto.getBudgetYear());

        currencyField.setValue(eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.currency().isoCode());
        startDatePicker.setValue(dto.getStartDate());
        endDatePicker.setValue(dto.getEndDate());
        setNumber(plannedAmountField, dto.getPlannedAmount());
        setNumber(actualAmountField, dto.getActualAmount());
        setNumber(departmentIdField, dto.getDepartmentId());
        setNumber(responsibleIdField, dto.getResponsibleId());

        accountCodeField.setValue(safe(dto.getAccountCode()));
        notesField.setValue(safe(dto.getNotes()));

        additionalFilesManager.setFiles(dto.getAdditionalFiles() != null
                ? new java.util.ArrayList<>(dto.getAdditionalFiles())
                : new java.util.ArrayList<>());
    }

    @Override
    final void applyTo(BudgetDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setProject(projectField.getValue());
        dto.setDescription(descriptionField.getValue());
        if (identityEditable()) {
            dto.setCategory(categoryCombo.getValue());
            dto.setBudgetYear(yearField.getValue().intValue());
        }
        dto.setStatus(statusCombo.getValue());
        dto.setCurrency(currencyField.getValue());
        dto.setStartDate(startDatePicker.getValue());
        dto.setEndDate(endDatePicker.getValue());
        dto.setPlannedAmount(asBigDecimal(plannedAmountField));
        dto.setActualAmount(asBigDecimal(actualAmountField));
        dto.setDepartmentId(asLong(departmentIdField));
        dto.setResponsibleId(asLong(responsibleIdField));
        dto.setAccountCode(accountCodeField.getValue());
        dto.setNotes(notesField.getValue());
    }

    @Override
    final boolean isValid() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("budget.error.name.required"));
            return false;
        }
        if (identityEditable() && categoryCombo.getValue() == null) {
            append(I18n.t("budget.error.category.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("budget.error.status.required"));
            return false;
        }
        if (identityEditable() && yearField.getValue() == null) {
            append(I18n.t("budget.error.year.required"));
            return false;
        }
        if (startDatePicker.getValue() != null && endDatePicker.getValue() != null
                && endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append("End date must not be before start date");
            return false;
        }
        return true;
    }
}
